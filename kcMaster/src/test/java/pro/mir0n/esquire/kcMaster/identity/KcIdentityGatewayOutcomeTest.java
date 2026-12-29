/*
 *  Esquire frameworks (tm)
 *  kcMaster service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 08/26/2026 mir0n  created: the rig's error listener answers the REJECT -- serve() no longer catches
 */
package pro.mir0n.esquire.kcMaster.identity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;
import pro.mir0n.esquire.kcMaster.messaging.KcRequestHandler;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

/** What serve() answers: a RESPONSE for work done, a REJECT for a failure of any kind, and the failure goes on. */
class KcIdentityGatewayOutcomeTest {

    private static final int KIND = 20;

    private final KcRequestHandler handler = mock(KcRequestHandler.class);
    private final List<RodEvent> answered = new ArrayList<>();

    private KcIdentityGateway gateway() {
        MockEnvironment env = new MockEnvironment();
        env.setProperty("keycloak.admin.base-url", "http://localhost:8080/kc-auth");
        env.setProperty("keycloak.admin.realm", "esquire");
        KcIdentityGateway ret = new KcIdentityGateway(env);
        ReflectionTestUtils.setField(ret, "handler", handler);
        return ret;
    }

    private RodEvent request() {
        return new RodEvent(RodEvent.Op.CREATE, KIND, "42", null, null, System.currentTimeMillis(),
                "cid-1", "rid-1", null, "kcmaster.0", BusConstants.MSG_TYPE_REQUEST,
                Map.of("loginId", "jdoe"));
    }

    private void fail(Throwable error) {
        doThrow(error).when(handler).handle(any(), any(), any(), any());
    }

    @Test
    @DisplayName("work done is answered with a RESPONSE")
    void done_answersResponse() {
        KcIdentityGateway gw = gateway();
        gw.setResultHandler(answered::add);

        gw.serve(request());

        assertThat(answered).hasSize(1);
        assertThat(answered.get(0).msgType()).isEqualTo(BusConstants.MSG_TYPE_RESPONSE);
        assertThat(answered.get(0).requestId()).isEqualTo("rid-1");
    }

    @Test
    @DisplayName("a failure is answered with one REJECT that carries the detail, and is thrown on")
    void failure_answersReject() {
        KcIdentityGateway gw = gateway();
        gw.setResultHandler(answered::add);
        fail(new IllegalStateException("KC is down"));

        assertThatThrownBy(() -> gw.serve(request())).hasMessage("KC is down");

        assertThat(answered).hasSize(1);
        assertThat(answered.get(0).msgType()).isEqualTo(BusConstants.MSG_TYPE_REJECT);
        assertThat(answered.get(0).correlationId()).isEqualTo("cid-1");
        assertThat(answered.get(0).requestId()).isEqualTo("rid-1");
        Object error = answered.get(0).body().get("error");
        assertThat(error).isInstanceOf(Map.class);
        assertThat(((Map<?, ?>) error).get("detail")).isEqualTo("KC is down");
    }

    @Test
    @DisplayName("an Error is answered too")
    void error_answersReject() {
        KcIdentityGateway gw = gateway();
        gw.setResultHandler(answered::add);
        fail(new StackOverflowError("deep"));

        assertThatThrownBy(() -> gw.serve(request())).isInstanceOf(StackOverflowError.class);

        assertThat(answered).hasSize(1);
        assertThat(answered.get(0).msgType()).isEqualTo(BusConstants.MSG_TYPE_REJECT);
    }

    @Test
    @DisplayName("no result handler wired: the failure itself is what comes out")
    void withoutResultHandler() {
        KcIdentityGateway gw = gateway();
        fail(new IllegalStateException("boom"));

        assertThatThrownBy(() -> gw.serve(request())).hasMessage("boom");
    }
}
