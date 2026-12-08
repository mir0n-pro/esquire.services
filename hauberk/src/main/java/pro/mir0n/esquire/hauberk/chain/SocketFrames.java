/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: what the socket chains share -- newCorrelationId (cid), money() the esq-acct
 *                   frame on kind 50, AWAIT 35 s, answer() the check matching the cid and status 200
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.http.WsFrameCheck;
import pro.mir0n.esquire.hauberk.config.EntityKinds;

import java.time.Duration;
import java.util.UUID;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * What the socket chains share: a fresh correlation id per command, the money command frame on account
 * kind 50 (the same command the REST chains post), and the check that waits for its answer.
 *
 * Session inputs: acctId (and acctId2 for a transfer), txAmount. Session output: cid.
 */
public final class SocketFrames {

    private SocketFrames() {}

    /** As long as the postern waits for the bus answer, plus a margin. */
    public static final Duration AWAIT = Duration.ofSeconds(35);

    public static final ChainBuilder newCorrelationId =
        exec(session -> session.set("cid", UUID.randomUUID().toString()));

    public static String money(String fields) {
        return "{\"correlationId\":\"#{cid}\","
             + "\"op\":\"esq-acct\","
             + "\"kind\":" + EntityKinds.ACCT_CLIENT + ","
             + "\"id\":\"#{acctId}\","
             + "\"cmd\":\"acct\","
             + "\"fields\":" + fields + "}";
    }

    //xxx: isEL, not is -- is() compares with the text "#{cid}" itself, so no answer would ever match
    public static WsFrameCheck answer(String name) {
        return ws.checkTextMessage(name)
            .matching(jsonPath("$.correlationId").isEL("#{cid}"))
            .check(jsonPath("$.status").ofInt().is(200));
    }
}
