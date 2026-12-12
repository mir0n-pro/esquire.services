/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: a passed sign-in -- the login id, its expiry (the token's exp or the client
 *                   certificate's end) and whether a client certificate signed it in
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import java.time.Instant;

/**
 * A passed sign-in: the caller's login id, when it expires (the token's exp, or the client certificate's end;
 * null when the token carries no expiry), and whether a client certificate signed it in.
 */
public record PosternSignIn(String loginId, Instant expiresAt, boolean certificate) {
}
