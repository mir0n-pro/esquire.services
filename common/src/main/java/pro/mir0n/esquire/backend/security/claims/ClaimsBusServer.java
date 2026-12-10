/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/09/2026 mir0n  v2.0.5 -- created: IBusServer for the esq-claims request: EsqRequestScope MDC, INCOMING / OUTGOING,
 *                   esq.srv.outer / esq.srv.inner meters; answers 200 with the claims, 404 with no access profile, 400
 *                   with no login id, statusOf(ex) on an error
 */

package pro.mir0n.esquire.backend.security.claims;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.error.GenericExceptionHandler;
import pro.mir0n.esquire.backend.messaging.IBusServer;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.backend.service.PerformanceHolder;
import pro.mir0n.esquire.backend.service.RequestPerformance;
import pro.mir0n.esquire.backend.storage.claims.IClaimsService;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Serves the claims request from the claims slot of the request-response bus, the way a REST call is served:
 * the request's ids and MDC, the INCOMING / OUTGOING lines and the esq.srv.outer / esq.srv.inner meters, then one
 * answer: 200 with the claims, 404 when no access profile has the login id. Runs on the rod's receive pool.
 */
public class ClaimsBusServer implements IBusServer {

    private static final Logger log    = LoggerFactory.getLogger(ClaimsBusServer.class);
    private static final Logger devLog = LoggerFactory.getLogger("develop." + ClaimsBusServer.class.getName());
    private static final String WHAT = "BUS " + EsqConstants.RR_OP_CLAIMS;

    private final IClaimsService claimsService;
    private final EsqRequestScope scope;
    private final ObjectMapper objectMapper;
    private volatile Consumer<RodEvent> resultHandler;

    public ClaimsBusServer(IClaimsService claimsService, EsqRequestScope scope, ObjectMapper objectMapper) {
        this.claimsService = claimsService;
        this.scope = scope;
        this.objectMapper = objectMapper;
    }

    @Override
    public void setResultHandler(Consumer<RodEvent> handler) {
        this.resultHandler = handler;
    }

    @Override
    public void serve(RodEvent request) {
        long startTime = System.currentTimeMillis();
        RequestPerformance performance = new RequestPerformance();
        PerformanceHolder.set(performance);
        EsqContextHolder.applyMessage(request);

        HttpStatus status = HttpStatus.OK;
        EsqUserClaims claims = null;
        try {
            scope.incoming(log, WHAT);
            String loginId = loginIdOf(request);
            if (loginId == null) {
                status = HttpStatus.BAD_REQUEST;
            } else {
                claims = claimsService.claimsOf(loginId);
                if (claims == null) {
                    status = HttpStatus.NOT_FOUND;
                }
            }
        } catch (Exception ex) {
            status = GenericExceptionHandler.statusOf(ex);
            log.error(ex.getClass().getSimpleName() + ": {}: {}", WHAT, ex.getMessage());
            devLog.error(ex.getClass().getSimpleName() + ": {}: {}", WHAT, ex.getMessage(), ex);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            answer(request, status, claims);
            scope.outgoing(log, WHAT, EsqConstants.RR_OP_CLAIMS, status.value(), duration, performance);

            //xxx: a pooled receive thread must never carry one request's ids or timing into the next
            EsqRequestScope.unbind();
            PerformanceHolder.clear();
        }
    }

    private static String loginIdOf(RodEvent request) {
        String ret = null;
        if (request.body() != null) {
            Object value = request.body().get(EsqConstants.RR_KEY_LOGIN_ID);
            if (value != null) {
                ret = value.toString();
            }
        }
        return ret;
    }

    private void answer(RodEvent request, HttpStatus status, EsqUserClaims claims) {
        Consumer<RodEvent> sink = this.resultHandler;
        if (sink != null) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put(EsqConstants.BIZ_KEY_STATUS, status.value());
            if (claims != null) {
                body.put(EsqConstants.BIZ_KEY_RESULT, objectMapper.convertValue(claims, Map.class));
            }
            String msgType = BusConstants.MSG_TYPE_REJECT;
            if (status.is2xxSuccessful()) {
                msgType = BusConstants.MSG_TYPE_RESPONSE;
            }
            sink.accept(new RodEvent(request.op(), request.kind(), request.entityId(), null, null,
                    System.currentTimeMillis(), request.correlationId(), request.requestId(), null,
                    request.rodId(), msgType, body));
        }
    }
}
