package pro.mir0n.esquire.backend.security.claims;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.error.ResourceNotFoundException;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.backend.storage.claims.IClaimsService;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClaimsBusServerTest {

    private IClaimsService claimsService;
    private ClaimsBusServer server;
    private final List<RodEvent> answers = new ArrayList<>();

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        claimsService = mock(IClaimsService.class);
        ObjectProvider<MeterRegistry> registry = mock(ObjectProvider.class);
        server = new ClaimsBusServer(claimsService, new EsqRequestScope(registry, false), new ObjectMapper());
        server.setResultHandler(answers::add);
    }

    private static RodEvent request(String loginId) {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_OPERATION, EsqConstants.RR_OP_CLAIMS);
        if (loginId != null) {
            body.put(EsqConstants.RR_KEY_LOGIN_ID, loginId);
        }
        return new RodEvent(null, 0, null, null, null, 0L, "corr-1", "req-1", null, "gateway.0.claims",
                BusConstants.MSG_TYPE_REQUEST, body);
    }

    @Test
    @DisplayName("a known login id is answered 200 with the claims, back to the asking rod")
    void knownLoginId() {
        when(claimsService.claimsOf("anna")).thenReturn(new EsqUserClaims("anna", "u1", "/1/", List.of("ADMIN"), 3));

        server.serve(request("anna"));

        assertThat(answers).hasSize(1);
        RodEvent answer = answers.get(0);
        assertThat(answer.msgType()).isEqualTo(BusConstants.MSG_TYPE_RESPONSE);
        assertThat(answer.rodId()).isEqualTo("gateway.0.claims");
        assertThat(answer.correlationId()).isEqualTo("corr-1");
        assertThat(answer.body().get(EsqConstants.BIZ_KEY_STATUS)).isEqualTo(200);
        Map<?, ?> result = (Map<?, ?>) answer.body().get(EsqConstants.BIZ_KEY_RESULT);
        assertThat(result.get("uid")).isEqualTo("u1");
    }

    @Test
    @DisplayName("no access profile (null) is answered 404 with no result")
    void unknownLoginIdNull() {
        server.serve(request("ghost"));

        assertThat(answers.get(0).body().get(EsqConstants.BIZ_KEY_STATUS)).isEqualTo(404);
        assertThat(answers.get(0).body()).doesNotContainKey(EsqConstants.BIZ_KEY_RESULT);
        assertThat(answers.get(0).msgType()).isEqualTo(BusConstants.MSG_TYPE_REJECT);
    }

    @Test
    @DisplayName("a not-found thrown by the service is answered 404")
    void unknownLoginIdThrown() {
        when(claimsService.claimsOf("ghost")).thenThrow(new ResourceNotFoundException("claims", "loginId", "ghost"));

        server.serve(request("ghost"));

        assertThat(answers.get(0).body().get(EsqConstants.BIZ_KEY_STATUS)).isEqualTo(404);
    }

    @Test
    @DisplayName("a request with no login id is answered 400")
    void noLoginId() {
        server.serve(request(null));

        assertThat(answers.get(0).body().get(EsqConstants.BIZ_KEY_STATUS)).isEqualTo(400);
    }

    @Test
    @DisplayName("a fault in the service is answered 500")
    void fault() {
        when(claimsService.claimsOf("anna")).thenThrow(new IllegalStateException("db down"));

        server.serve(request("anna"));

        assertThat(answers.get(0).body().get(EsqConstants.BIZ_KEY_STATUS)).isEqualTo(500);
    }
}
