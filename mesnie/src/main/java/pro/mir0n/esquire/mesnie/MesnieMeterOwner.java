/*
 *  Esquire frameworks (tm)
 *  Mesnie service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 08/16/2026 mir0n  created: v1.2.13 T3.1 -- which of the three the household's meters belong to, read off the
 *                   meter id: its name, the route it was served on, or the bus it travelled
 * 12/29/2026 mir0n  v2.0.7 -- the names, the routes and the buses come from the modules
 */

package pro.mir0n.esquire.mesnie;

import io.micrometer.core.instrument.Meter;
import org.springframework.core.env.Environment;
import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.backend.o11y.IMeterOwner;
import pro.mir0n.messaging.BusConstants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which module produced a meter, in the one process that runs them all.
 *
 * Three ways of knowing, in order: the meter NAME (a business or service meter is emitted by exactly one
 * service), the ROUTE it was served on, and the BUS it travelled. Each module says which are its own. Anything
 * else -- the JVM, the pool, the audit keep, the permission checks the modules share -- is the household's own
 * and answers null, which leaves it tagged with the process.
 *
 * The names are the code half of {@code doc/Esquire.ObservabilityStack.Inventory.csv}: its
 * {@code emitted_by} column is the same statement. A new meter belongs in both.
 */
public class MesnieMeterOwner implements IMeterOwner {

    private static final String TAG_URI = "uri";
    private static final String TAG_ROUTE = "route";
    private static final String TAG_BUS_ID = "bus-id";

    private final Map<String, String> byPrefix = new HashMap<>();
    private final Map<String, String> byRoute = new HashMap<>();
    private final Map<String, String> byBus = new HashMap<>();

    public MesnieMeterOwner(List<IMicromodule> modules, Environment env) {
        for (IMicromodule module : modules) {
            for (String prefix : module.meterPrefixes()) {
                byPrefix.put(prefix, module.name());
            }
            for (String route : module.routes()) {
                byRoute.put(route, module.name());
            }
            for (String busKey : module.ownBusKeys()) {
                //xxx: the meters carry the bus-id, the modules name the key: both sides read the same property
                String busId = env.getProperty(BusConstants.CONFIG_ROOT + "." + busKey + ".messaging-bus.bus-id");
                if (busId != null) {
                    byBus.put(busId, module.name());
                }
            }
        }
    }

    @Override
    public String ownerOf(Meter.Id id) {
        String ret = byName(id.getName());
        if (ret == null) {
            ret = byTag(byRoute, id.getTag(TAG_URI));
        }
        if (ret == null) {
            ret = byTag(byRoute, id.getTag(TAG_ROUTE));
        }
        if (ret == null) {
            ret = byTag(byBus, id.getTag(TAG_BUS_ID));
        }
        return ret;
    }

    private String byName(String name) {
        String ret = null;
        for (Map.Entry<String, String> e : byPrefix.entrySet()) {
            if (name.startsWith(e.getKey())) {
                ret = e.getValue();
                break;
            }
        }
        return ret;
    }

    private static String byTag(Map<String, String> table, String value) {
        return value != null ? table.get(value) : null;
    }
}
