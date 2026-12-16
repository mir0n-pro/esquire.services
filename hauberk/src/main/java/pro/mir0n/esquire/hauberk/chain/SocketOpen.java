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
 * 12/11/2026 mir0n  v2.0.5 -- the probe frame out -- a refused sign-in answers 401 or 403 in place of the upgrade; with
 *                   postern.keystore set, the connect drops the Authorization header (ignoreProtocolHeaders) and signs
 *                   in with the certificate
 */
package pro.mir0n.esquire.hauberk.chain;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.http.WsConnectActionBuilder;
import pro.mir0n.esquire.hauberk.config.EsqHauberkConfig;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Opens the blinkyPostern socket for the virtual user. The upgrade request carries the protocol's headers, so
 * the Test Driver's Bearer token signs it in; the postern checks the token and the BLINKY role once, here,
 * before the upgrade. A refused sign-in answers 401 or 403 in place of the upgrade, and the connect fails.
 */
public final class SocketOpen {

    private SocketOpen() {}

    public static final ChainBuilder chain = exec(connect());

    //xxx: with a certificate the Authorization header is dropped -- a token wins over the certificate
    private static WsConnectActionBuilder connect() {
        WsConnectActionBuilder ret = ws("WS /socket (open)").connect(EsqHauberkConfig.POSTERN_SOCKET);
        if (!EsqHauberkConfig.POSTERN_KEYSTORE.isEmpty()) {
            ret = ret.ignoreProtocolHeaders();
        }
        return ret;
    }
}
