/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: ws connect to postern.socket, then a probe frame with no id that must come
 *                   back 400 with the same correlationId -- a refused sign-in fails here
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;
import pro.mir0n.esquire.hauberk.config.EntityKinds;
import pro.mir0n.esquire.hauberk.config.EsqHauberkConfig;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Opens the blinkyPostern socket for the virtual user. The upgrade request carries the protocol's headers, so
 * the Test Driver's Bearer token signs it in; the postern checks the token and the BLINKY role once, here.
 * Then a probe proves the sign-in: a frame without an id, which the postern answers with 400 before anything
 * reaches the bus.
 */
public final class SocketOpen {

    private SocketOpen() {}

    private static final Duration PROBE_AWAIT = Duration.ofSeconds(10);

    //xxx: the upgrade succeeds even for a refused sign-in -- the refusal is a close 1008 right after it. Only an
    // answer proves the postern took the socket; without the probe a refused socket passes as opened
    private static final String PROBE =
        "{\"correlationId\":\"#{cid}\",\"op\":\"esq-acct\",\"kind\":" + EntityKinds.ACCT_CLIENT + "}";

    public static final ChainBuilder chain =
        exec(ws("WS /socket (open)").connect(EsqHauberkConfig.POSTERN_SOCKET))
        .exec(SocketFrames.newCorrelationId)
        .exec(ws("WS /socket (signed in)").sendText(PROBE)
            .await(PROBE_AWAIT).on(
                ws.checkTextMessage("probe answer")
                    .matching(jsonPath("$.correlationId").isEL("#{cid}"))
                    .check(jsonPath("$.status").ofInt().is(400))));
}
