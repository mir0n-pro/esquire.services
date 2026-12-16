/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/09/2026 mir0n  v2.0.5 -- created: spanOf(ContextView), the span of the server observation in the Reactor context
 */

package pro.mir0n.esquire.backend.o11y;

import io.micrometer.observation.Observation;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.handler.TracingObservationHandler;
import reactor.util.context.ContextView;

/**
 * The request's span in a reactive chain: the server observation WebFlux keeps in the Reactor context, for a step
 * that has no exchange in hand (an authentication converter, a socket's sign-in).
 */
public final class EsqReactiveTrace {

    private EsqReactiveTrace() {
    }

    public static Span spanOf(ContextView context) {
        Span ret = null;
        Observation observation = context.getOrDefault(ObservationThreadLocalAccessor.KEY, null);
        if (observation != null) {
            TracingObservationHandler.TracingContext tracing =
                    observation.getContext().get(TracingObservationHandler.TracingContext.class);
            if (tracing != null) {
                ret = tracing.getSpan();
            }
        }
        return ret;
    }
}
