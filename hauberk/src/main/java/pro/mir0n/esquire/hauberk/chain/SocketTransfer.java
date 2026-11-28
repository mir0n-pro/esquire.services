/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: the transfer (typeId 3, the amount negated, id2 / kind2 / rate 1) as a
 *                   socket frame, awaiting its answer
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;
import pro.mir0n.esquire.hauberk.config.EntityKinds;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * A transfer (typeId 3, the amount negated, rate 1) from acctId to acctId2 over the blinkyPostern socket --
 * the same command as the REST {@link Transfer} chain, as a frame.
 *
 * Session inputs: acctId (debited), acctId2 (credited), txAmount.
 */
public final class SocketTransfer {

    private SocketTransfer() {}

    public static final ChainBuilder chain =
        exec(SocketFrames.newCorrelationId)
        .exec(ws("WS esq-acct (transfer)")
            .sendText(SocketFrames.money(
                "{\"typeId\":3,"
              + "\"amount\":-#{txAmount},"
              + "\"id2\":\"#{acctId2}\","
              + "\"kind2\":" + EntityKinds.ACCT_CLIENT + ","
              + "\"rate\":1,"
              + "\"refCode\":\"other\","
              + "\"refCode2\":\"TSHIRT-XFR\","
              + "\"desc\":\"hauberk socket transfer\"}"))
            .await(SocketFrames.AWAIT).on(SocketFrames.answer("transfer answer")));
}
