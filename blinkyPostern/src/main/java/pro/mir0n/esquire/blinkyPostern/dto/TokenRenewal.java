/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: a token frame -- the client's correlation id and the fresh token
 */

package pro.mir0n.esquire.blinkyPostern.dto;

/**
 * A token frame: a fresh token for the open connection, with the client's correlation id.
 */
public record TokenRenewal(String correlationId, String token) {
}
