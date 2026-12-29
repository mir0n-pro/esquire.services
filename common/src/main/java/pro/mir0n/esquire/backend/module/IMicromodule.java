/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: one service as a part of a process: its name, Spring configuration, bus keys,
 *                   own meters, routes and validators
 */
package pro.mir0n.esquire.backend.module;

import pro.mir0n.esquire.backend.validator.IValidator;

import java.util.Map;

/**
 * One service as a part of a process: what the process has to know to run it next to others.
 * <p>
 * The process reads the list of its modules from the configuration and does once what a process needs once: the
 * storages, the roles, the audit bridge and the bus lifecycle.
 */
public interface IMicromodule {

    /** The name of the service: the value of the tag {@code service} on its meters. */
    String name();

    /** The Spring configuration that names the packages and the beans of the service. */
    Class<?> configuration();

    /** The bus keys the service speaks on. A key that several modules name is built once, and they share its rod. */
    String[] busKeys();

    /** The bus keys whose meters are the service's own. A bus that the modules share is not one of them. */
    default String[] ownBusKeys() {
        return new String[0];
    }

    /** The first letters of the names of the meters that only this service emits. */
    default String[] meterPrefixes() {
        return new String[0];
    }

    /** The routes the service answers, as they are in the tags of the request meters. */
    default String[] routes() {
        return new String[0];
    }

    /** The validators of the service by entity kind. Two modules must not name the same kind. */
    default Map<Integer, IValidator> validators() {
        return Map.of();
    }
}
