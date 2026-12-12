/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: ifDue -- a token frame with a fresh Test Driver token on the open socket,
 *                   checked for 200 and result.expiresAt; due on the first pass, then 60 s before the expiry or halfway
 *                   through what is left; never with the certificate sign-in
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.Session;
import pro.mir0n.esquire.hauberk.config.EsqHauberkConfig;
import pro.mir0n.hauberk.auth.KcTokenClient;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Renews the token of the virtual user's open socket before the postern closes it: a token frame with a fresh
 * Test Driver token, answered 200 with the new expiry. Due on the first pass (the connect token's expiry is not
 * known here), then 60 s before the expiry, or halfway through what is left when that is later. Never with
 * the certificate sign-in.
 */
public final class SocketRenew {

    private SocketRenew() {}

    private static final long LEAD_MS = 60_000L;

    private static final String FRAME =
        "{\"correlationId\":\"#{cid}\",\"op\":\"token\",\"token\":\"#{renewToken}\"}";

    //xxx: the token fetch blocks this virtual user's thread for one Keycloak call, once per token life
    public static final ChainBuilder ifDue =
        doIf(SocketRenew::due).then(
            exec(SocketFrames.newCorrelationId)
            .exec(session -> session.set("renewToken", KcTokenClient.fetchAccessToken()))
            .exec(ws("WS token (renew)").sendText(FRAME)
                .await(SocketFrames.AWAIT).on(
                    ws.checkTextMessage("token answer")
                        .matching(jsonPath("$.correlationId").isEL("#{cid}"))
                        .check(jsonPath("$.status").ofInt().is(200),
                               jsonPath("$.result.expiresAt").ofLong().saveAs("tokenExp"))))
            .exec(session -> session.set("renewAt", renewAt(session.getLong("tokenExp")))));

    //xxx: a certificate connection lives to the certificate's end; there is no token to renew
    private static boolean due(Session session) {
        boolean ret = EsqHauberkConfig.POSTERN_KEYSTORE.isEmpty();
        if (ret && session.contains("renewAt")) {
            ret = System.currentTimeMillis() >= session.getLong("renewAt");
        }
        return ret;
    }

    private static long renewAt(long expSeconds) {
        long now = System.currentTimeMillis();
        long left = expSeconds * 1000 - now;
        return now + Math.max(left / 2, left - LEAD_MS);
    }
}
