/*
 *  Esquire frameworks (tm)
 *  mesnie service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: the modules of the process, read from esquire.modules: their configurations,
 *                   bus keys and validators; a module that cannot be created, one named twice and an empty list stop
 *                   the start
 */
package pro.mir0n.esquire.mesnie;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;
import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.backend.validator.IValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The modules of this process, read once from {@code esquire.modules}: a list of class names. It answers for all of
 * them together.
 */
public class Household {

    private static final Logger devLog = LoggerFactory.getLogger("develop." + Household.class.getName());

    static final String PROP_MODULES = "esquire.modules";

    private static final Household INSTANCE = new Household();

    private List<IMicromodule> modules = List.of();

    Household() {
    }

    public static Household getInstance() {
        return INSTANCE;
    }

    //xxx: every fault here is thrown: a process without one of its modules must not start
    public void init(Environment env) {
        List<String> names = Binder.get(env).bind(PROP_MODULES, Bindable.listOf(String.class)).orElse(List.of());
        List<IMicromodule> list = new ArrayList<>();
        Set<String> known = new LinkedHashSet<>();
        for (String className : names) {
            IMicromodule module = create(className.trim());
            if (!known.add(module.name())) {
                throw new IllegalStateException(PROP_MODULES + ": the module '" + module.name() + "' is named twice");
            }
            list.add(module);
        }
        if (list.isEmpty()) {
            throw new IllegalStateException(PROP_MODULES + " is empty: the process has nothing to run");
        }
        this.modules = List.copyOf(list);
        devLog.info("modules: {}", known);
    }

    public List<IMicromodule> getModules() {
        return modules;
    }

    public String[] configurations() {
        String[] ret = new String[modules.size()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = modules.get(i).configuration().getName();
        }
        return ret;
    }

    public String[] busKeys() {
        Set<String> ret = new LinkedHashSet<>();
        for (IMicromodule module : modules) {
            ret.addAll(List.of(module.busKeys()));
        }
        return ret.toArray(new String[0]);
    }

    public Map<Integer, IValidator> validators() {
        Map<Integer, IValidator> ret = new HashMap<>();
        for (IMicromodule module : modules) {
            for (Map.Entry<Integer, IValidator> e : module.validators().entrySet()) {
                if (ret.put(e.getKey(), e.getValue()) != null) {
                    throw new IllegalStateException("two modules have a validator for the kind " + e.getKey()
                            + ", the second is '" + module.name() + "'");
                }
            }
        }
        return ret;
    }

    private static IMicromodule create(String className) {
        IMicromodule ret;
        try {
            Object o = Class.forName(className).getDeclaredConstructor().newInstance();
            if (!(o instanceof IMicromodule module)) {
                throw new IllegalStateException(PROP_MODULES + ": " + className + " is not an IMicromodule");
            }
            ret = module;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(PROP_MODULES + ": cannot create the module " + className, e);
        }
        return ret;
    }
}
