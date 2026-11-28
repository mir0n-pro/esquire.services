/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: the deposit (typeId 1) as a socket frame, awaiting its answer
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * A deposit (typeId 1) over the blinkyPostern socket -- the same command as the REST {@link Deposit} chain, as a frame.
 *
 * Session inputs: acctId, txAmount.
 */
public final class SocketDeposit {

    private SocketDeposit() {}

    public static final ChainBuilder chain =
        exec(SocketFrames.newCorrelationId)
        .exec(ws("WS esq-acct (deposit)")
            .sendText(SocketFrames.money(
                "{\"typeId\":1,"
              + "\"amount\":#{txAmount},"
              + "\"refCode\":\"cc\","
              + "\"refCode2\":\"TSHIRT-DEP\","
              + "\"desc\":\"hauberk socket deposit\"}"))
            .await(SocketFrames.AWAIT).on(SocketFrames.answer("deposit answer")));
}
