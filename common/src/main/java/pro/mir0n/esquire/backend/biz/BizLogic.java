/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the service's one biz module, created from the class name in
 *                   esquire.biz.module; start() checks it against the declared biz families (a family with no
 *                   module, or one the module does not own, fails the start), stop(); EsqBizMock before the start
 *                   and after the stop
 * 12/13/2026 mir0n  v2.0.5 -- esquire.biz.queries: start() fails when the setting is not the folder the module's
 *                   queries() names; no setting, no check
 */

package pro.mir0n.esquire.backend.biz;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;

import java.util.Set;

/**
 * The service's one biz module: started from the class name in {@code esquire.biz.module}, stopped at shutdown.
 * Until it is started, and after it is stopped, the module is {@link EsqBizMock}.
 */
public final class BizLogic {

    public static final String MODULE_PROPERTY = "esquire.biz.module";
    public static final String QUERIES_PROPERTY = "esquire.biz.queries";

    private static final Logger log = LoggerFactory.getLogger(BizLogic.class);

    private static final BizLogic itSelf = new BizLogic();

    private volatile IEsqBiz biz = new EsqBizMock();

    private BizLogic() {
    }

    public static BizLogic getInstance() {
        return itSelf;
    }

    public IEsqBiz getBiz() {
        return biz;
    }

    //xxx: after the kinds file is loaded: the checks read the biz families it declares
    public void start(Environment env) {
        start(env.getProperty(MODULE_PROPERTY), env.getProperty(QUERIES_PROPERTY), EsqObjectKind.getDeclaredBizFamilies());
    }

    void start(String moduleName, String queries, Set<String> families) {
        IEsqBiz module;
        if (moduleName == null || moduleName.isBlank()) {
            //xxx: without this stop a lost setting hides every entity of the domain, with no error anywhere
            if (!families.isEmpty()) {
                throw new IllegalStateException("the kinds file declares the biz families " + families + " and "
                        + MODULE_PROPERTY + " names no module");
            }
            module = new EsqBizMock();
        } else {
            module = create(moduleName.trim());
            if (module instanceof EsqBizMock) {
                log.warn("BIZ | the mock module is on: the biz families {} are not served", families);
            } else {
                checkFamilies(module, families);
            }
        }
        checkQueries(module, queries);
        start(module);
    }

    /** Starts with {@code module} as it is, without the checks against the kinds file. */
    public void start(IEsqBiz module) {
        biz = module;
        log.info("BIZ | started | {}", module.getClass().getName());
    }

    public void stop() {
        IEsqBiz module = biz;
        biz = new EsqBizMock();
        module.stop();
        log.info("BIZ | stopped | {}", module.getClass().getName());
    }

    private static IEsqBiz create(String moduleName) {
        try {
            return Class.forName(moduleName).asSubclass(IEsqBiz.class).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | ClassCastException | LinkageError e) {
            throw new IllegalStateException(MODULE_PROPERTY + ": " + moduleName + " cannot be used as a biz module", e);
        }
    }

    //xxx: a service without the setting loads no module queries at all (the audit keeper): nothing to compare
    private static void checkQueries(IEsqBiz module, String queries) {
        if (queries != null && !module.queries().equals(queries.trim())) {
            throw new IllegalStateException(QUERIES_PROPERTY + " is " + queries + " and " + module.getClass().getName()
                    + " needs " + module.queries());
        }
    }

    private static void checkFamilies(IEsqBiz module, Set<String> families) {
        for (String family : families) {
            if (!module.ownsFamily(family)) {
                throw new IllegalStateException("the kinds file declares the biz family " + family + " and "
                        + module.getClass().getName() + " does not serve it");
            }
        }
    }
}
