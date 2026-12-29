/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: serves one request of the biz bus; the general part of paacMan's BizRequestHandler. A
 *                   service implements _execute()
 */

package pro.mir0n.esquire.backend.messaging.biz;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import pro.mir0n.esquire.backend.error.GenericExceptionHandler;
import pro.mir0n.esquire.backend.error.GenericRuntimeException;
import pro.mir0n.esquire.backend.error.ProblemDetailMill;
import pro.mir0n.esquire.backend.messaging.IBusServer;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.backend.service.EsqRequestContext;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.backend.service.PerformanceHolder;
import pro.mir0n.esquire.backend.service.RequestPerformance;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Serves one biz request from the bus, the way the servlet chain serves a REST call: the caller's claims from
 * the message, the per-request context and MDC, the JPA timing, the INCOMING / OUTGOING lines and the
 * esq.srv.outer / esq.srv.inner meters -- then the service's own command, then one answer back: URS on a 2xx, URR
 * otherwise. It runs on the rod's receive pool, so that pool bounds how many requests run at once.
 */
public abstract class ABizRequestHandler implements IBusServer {

    private final Logger log    = LoggerFactory.getLogger(getClass());
    private final Logger devLog = LoggerFactory.getLogger("develop." + getClass().getName());

    private final ObjectMapper objectMapper;
    private final EsqRequestScope scope;
    private volatile Consumer<RodEvent> resultHandler;

    protected ABizRequestHandler(ObjectMapper objectMapper, EsqRequestScope scope) {
        this.objectMapper = objectMapper;
        this.scope = scope;
    }

    /**
     * Runs the command of the request, in the caller's context. The answer is its result, null for none; an exception
     * is answered with the status REST gives it. {@code cmd} is null when the request has none, {@code fields} is never null.
     */
    protected abstract Object _execute(String operation, Integer kind, String id, String cmd, Map<String, Object> fields);

    /** The exception for an operation the service does not have. */
    protected static GenericRuntimeException unknownOperation(String operation) {
        return new GenericRuntimeException("Unknown operation: " + operation);
    }

    @Override
    public void setResultHandler(Consumer<RodEvent> handler) {
        this.resultHandler = handler;
    }

    @Override
    public void serve(RodEvent request) {
        long startTime = System.currentTimeMillis();
        Map<String, Object> body = request.body() != null ? request.body() : Map.of();
        String operation = String.valueOf(body.get(EsqConstants.BIZ_KEY_OPERATION));
        RequestPerformance performance = new RequestPerformance();
        performance.setMetricsCaptured(Boolean.TRUE.equals(body.get(EsqConstants.BIZ_KEY_CAPTURE)));
        PerformanceHolder.set(performance);
        EsqContextHolder.applyMessage(request);

        HttpStatus status = HttpStatus.OK;
        Object result = null;
        ProblemDetail problem = null;
        try {
            // Log arrival AFTER the MDC ids are set, so the INCOMING line carries them like every other line.
            scope.incoming(log, "BUS " + operation);
            String uid = request.uid();
            Object rootPath = body.get(EsqConstants.BIZ_KEY_ROOT_PATH);
            List<String> roles = rolesOf(body);
            if (!EsqRequestScope.claimsComplete(uid, rootPath, roles)) {
                devLog.debug("Missing required claims: {}={}, {}={}, {}={}", EsqConstants.PD_UID, uid != null,
                        EsqConstants.BIZ_KEY_ROOT_PATH, rootPath != null,
                        EsqConstants.BIZ_KEY_ROLES, roles != null && !roles.isEmpty());
                status = HttpStatus.UNAUTHORIZED;
                problem = ProblemDetailMill.createProblemDetail(operation, request.correlationId(),
                        request.requestId(), performance.isMetricsCaptured(), status, "Authentication Failed",
                        "Missing required claims", null);
            } else {
                EsqRequestScope.bind(new EsqRequestContext(request.correlationId(), request.requestId(), uid,
                        rootPath.toString(), roles));
                result = _execute(operation, request.kind(), request.entityId(), textOf(body, EsqConstants.BIZ_KEY_CMD),
                        fieldsOf(body));
            }
        } catch (Exception ex) {
            status = GenericExceptionHandler.statusOf(ex);
            if (ex instanceof GenericRuntimeException) {
                log.error(ex.getClass().getSimpleName() + ": BUS {}: {}", operation, ex.getMessage());
                devLog.error(ex.getClass().getSimpleName() + ": BUS {}: {}", operation, ex.getMessage(), ex);
            } else {
                log.error("Unhandled exception: BUS {}", operation);
                devLog.error("Unhandled exception: BUS {}", operation, ex);
            }
            problem = ProblemDetailMill.createProblemDetail(operation, request.correlationId(), request.requestId(),
                    performance.isMetricsCaptured(), status, GenericExceptionHandler.titleOf(ex), null, ex);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            answer(request, status, result, problem, performance, duration);
            scope.outgoing(log, "BUS " + operation, operation, status.value(), duration, performance);

            // a pooled receive thread must never carry one caller's identity or timing into the next request
            EsqRequestScope.unbind();
            PerformanceHolder.clear();
        }
    }

    private static String textOf(Map<String, Object> body, String key) {
        Object value = body.get(key);
        return value != null ? value.toString() : null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> rolesOf(Map<String, Object> body) {
        Object roles = body.get(EsqConstants.BIZ_KEY_ROLES);
        return roles instanceof List ? (List<String>) roles : null;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> fieldsOf(Map<String, Object> body) {
        Object fields = body.get(EsqConstants.BIZ_KEY_FIELDS);
        return fields instanceof Map ? (Map<String, Object>) fields : Map.of();
    }

    private void answer(RodEvent request, HttpStatus status, Object result, ProblemDetail problem,
                        RequestPerformance performance, long duration) {
        Consumer<RodEvent> sink = this.resultHandler;
        if (sink != null) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put(EsqConstants.BIZ_KEY_STATUS, status.value());
            if (problem != null) {
                body.put(EsqConstants.BIZ_KEY_PROBLEM, objectMapper.convertValue(problem, Map.class));
            } else if (result != null) {
                body.put(EsqConstants.BIZ_KEY_RESULT, objectMapper.convertValue(result, Object.class));
            }
            if (performance.isMetricsCaptured()) {
                body.put(EsqConstants.BIZ_KEY_OUTER_MS, duration);
                body.put(EsqConstants.BIZ_KEY_INNER_MS, performance.getTotalJpaTime());
            }
            String msgType = status.is2xxSuccessful() ? BusConstants.MSG_TYPE_RESPONSE : BusConstants.MSG_TYPE_REJECT;
            sink.accept(new RodEvent(request.op(), request.kind(), request.entityId(), null, null,
                    System.currentTimeMillis(), request.correlationId(), request.requestId(), null,
                    request.rodId(), msgType, body));
        }
    }
}
