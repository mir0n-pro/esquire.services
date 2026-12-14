/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: IEventContext (herald-messaging) over EsqContextHolder
 */
package pro.mir0n.esquire.backend.service;

import pro.mir0n.messaging.bridge.IEventContext;

/** The ids of an event from the request context of the current thread, {@code null} when there is none. */
public final class EsqEventContext implements IEventContext {

    //xxx: the context only, not RequestContextUtils.getCorrelationId(): that one falls back to the HTTP headers
    @Override
    public String correlationId() {
        EsqRequestContext ctx = EsqContextHolder.get();
        return ctx != null ? ctx.correlationId() : null;
    }

    @Override
    public String requestId() {
        EsqRequestContext ctx = EsqContextHolder.get();
        return ctx != null ? ctx.requestId() : null;
    }

    @Override
    public String uid() {
        EsqRequestContext ctx = EsqContextHolder.get();
        return ctx != null ? ctx.uid() : null;
    }
}
