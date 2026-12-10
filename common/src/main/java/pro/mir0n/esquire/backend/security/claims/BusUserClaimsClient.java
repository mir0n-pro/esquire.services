/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/09/2026 mir0n  v2.0.5 -- created: IUserClaimsClient on the request-response bus: the esq-claims request with the
 *                   login id, the trace id as its correlation id; 404 -> BadCredentialsException, any other status but
 *                   200 -> 502
 */

package pro.mir0n.esquire.backend.security.claims;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Span;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.common.EsqUtils;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Asks for a user's claims on the claims slot of the request-response bus: the login id in, the claims out.
 */
public class BusUserClaimsClient implements IUserClaimsClient {

    private final BizBusClient bus;
    private final ObjectMapper objectMapper;

    public BusUserClaimsClient(BizBusClient bus, ObjectMapper objectMapper) {
        this.bus = bus;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<EsqUserClaims> fetch(String loginId, Span span) {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_OPERATION, EsqConstants.RR_OP_CLAIMS);
        body.put(EsqConstants.RR_KEY_LOGIN_ID, loginId);
        RodEvent request = new RodEvent(null, 0, null, null, null, System.currentTimeMillis(),
                correlationIdOf(span), UUID.randomUUID().toString(), null, null, BusConstants.MSG_TYPE_REQUEST, body);
        return bus.send(request, span).map(this::claimsOf);
    }

    //xxx: a 404 means no access profile for the login id -- a refused login, not a fault
    EsqUserClaims claimsOf(RodEvent answer) {
        Map<String, Object> body = answer.body();
        if (body == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "claims answer with no body");
        }
        int status = statusOf(body.get(EsqConstants.BIZ_KEY_STATUS));
        if (status == HttpStatus.NOT_FOUND.value()) {
            throw new BadCredentialsException("no access profile for the login id");
        }
        if (status != HttpStatus.OK.value() || body.get(EsqConstants.BIZ_KEY_RESULT) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "claims answer with status " + status);
        }
        return objectMapper.convertValue(body.get(EsqConstants.BIZ_KEY_RESULT), EsqUserClaims.class);
    }

    private static int statusOf(Object value) {
        int ret = HttpStatus.BAD_GATEWAY.value();
        if (value instanceof Number) {
            ret = ((Number) value).intValue();
        } else if (value != null) {
            ret = Integer.parseInt(value.toString());
        }
        return ret;
    }

    //xxx: the trace id where there is a trace, so the bus hop joins it; a fresh one otherwise
    private static String correlationIdOf(Span span) {
        String ret;
        if (span != null) {
            ret = span.context().traceId();
        } else {
            ret = EsqUtils.generateCorrelationId();
        }
        return ret;
    }
}
