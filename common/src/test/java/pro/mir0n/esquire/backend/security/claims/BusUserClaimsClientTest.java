package pro.mir0n.esquire.backend.security.claims;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class BusUserClaimsClientTest {

    private final BusUserClaimsClient client = new BusUserClaimsClient(mock(BizBusClient.class), new ObjectMapper());

    private static RodEvent answer(Object status, Object result) {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_STATUS, status);
        if (result != null) {
            body.put(EsqConstants.BIZ_KEY_RESULT, result);
        }
        return new RodEvent(null, 0, null, null, null, 0L, "corr-1", "req-1", null, "gateway.0.claims",
                BusConstants.MSG_TYPE_RESPONSE, body);
    }

    @Test
    @DisplayName("a 200 answer becomes the claims")
    void ok() {
        Map<String, Object> result = new HashMap<>();
        result.put("loginId", "anna");
        result.put("uid", "u1");
        result.put("rootPath", "/1/");
        result.put("roles", List.of("ADMIN"));
        result.put("changeNo", 3);

        EsqUserClaims claims = client.claimsOf(answer(200, result));

        assertThat(claims).isEqualTo(new EsqUserClaims("anna", "u1", "/1/", List.of("ADMIN"), 3));
    }

    @Test
    @DisplayName("a 404 answer is a refused login")
    void notFound() {
        assertThatThrownBy(() -> client.claimsOf(answer(404, null))).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("any other status is a 502")
    void otherStatus() {
        assertThatThrownBy(() -> client.claimsOf(answer("500", null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("502");
    }
}
