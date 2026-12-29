/*
 *  Esquire frameworks (tm)
 *  mesnie service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: imports the Spring configuration of each module
 */
package pro.mir0n.esquire.mesnie;

import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;

/** Brings the Spring configuration of each module of the {@link Household} into the context. */
public class HouseholdImportSelector implements ImportSelector {

    @Override
    public String[] selectImports(AnnotationMetadata importingClassMetadata) {
        return Household.getInstance().configurations();
    }
}
