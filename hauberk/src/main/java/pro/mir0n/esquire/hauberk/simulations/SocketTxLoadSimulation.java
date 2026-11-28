/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/28/2026 mir0n  v2.0.4 -- created: socket-tx-load -- LoadScenarios.SOCKET_TX on super.tx.workers for
 *                   super.duration.seconds; postern.socket required
 */
package pro.mir0n.esquire.hauberk.simulations;

import pro.mir0n.hauberk.simulations.SimulationInfo;

import pro.mir0n.esquire.hauberk.config.EsqHauberkConfig;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;

/**
 * The tx-load cycle over the blinkyPostern socket: the {@link LoadScenarios#SOCKET_TX} scenario with the same
 * knobs as {@link TxLoadSimulation} (super.tx.workers, super.duration.seconds), so the two fronts run the same
 * commands and land in the same kind of report.
 */
@SimulationInfo("Socket tx cycle load: the tx-load cycle over the blinkyPostern socket, a socket per worker")
public class SocketTxLoadSimulation extends AEsqSimulation {

    {
        int w = EsqHauberkConfig.SUPER_TX_WORKERS;
        if (w < 1) {
            throw new IllegalStateException(
                "SocketTxLoadSimulation: super.tx.workers must be >= 1.");
        }
        if (EsqHauberkConfig.POSTERN_SOCKET.isEmpty()) {
            throw new IllegalStateException(
                "SocketTxLoadSimulation: postern.socket is not set for this target.");
        }
        setUp(LoadScenarios.SOCKET_TX.injectOpen(atOnceUsers(w)))
            .maxDuration(Duration.ofSeconds(EsqHauberkConfig.SUPER_DURATION_SECONDS))
            .protocols(httpProtocol);
    }
}
