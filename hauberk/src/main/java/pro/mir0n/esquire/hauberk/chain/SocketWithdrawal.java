/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: the withdrawal (typeId 2, the amount negated) as a socket frame, awaiting
 *                   its answer
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * A withdrawal (typeId 2, the amount negated) over the blinkyPostern socket -- the same command as the REST {@link Withdrawal} chain, as a frame.
 *
 * Session inputs: acctId, txAmount.
 */
public final class SocketWithdrawal {

    private SocketWithdrawal() {}

    public static final ChainBuilder chain =
        exec(SocketFrames.newCorrelationId)
        .exec(ws("WS esq-acct (withdrawal)")
            .sendText(SocketFrames.money(
                "{\"typeId\":2,"
              + "\"amount\":-#{txAmount},"
              + "\"refCode\":\"cc\","
              + "\"refCode2\":\"TSHIRT-WDR\","
              + "\"desc\":\"hauberk socket withdrawal\"}"))
            .await(SocketFrames.AWAIT).on(SocketFrames.answer("withdrawal answer")));
}
