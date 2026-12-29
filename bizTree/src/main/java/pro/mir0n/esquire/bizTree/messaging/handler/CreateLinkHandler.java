/*
 *  Esquire frameworks (tm)
 *  bizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: adds one shortcut to the tree, from the event with the id <parent
 *                   id>~<entity id>
 */

package pro.mir0n.esquire.bizTree.messaging.handler;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.esquire.bizTree.messaging.IBizTreeEventHandler;
import pro.mir0n.esquire.common.EsqConstants;

/** Adds one shortcut: the id of the event is {@code <parent id>~<entity id>}, its kind is the shortcut's. */
public class CreateLinkHandler implements IBizTreeEventHandler {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + CreateLinkHandler.class.getName());

    private final IBizTreeCacheRepository cacheRepository;

    public CreateLinkHandler(IBizTreeCacheRepository cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    @Override
    public void handle(String entityId, int entityKind, JsonNode textNode) throws Exception {
        int separator = entityId.indexOf(EsqConstants.SHORTCUT_SEPARATOR);
        cacheRepository.insertLinkNode(entityId.substring(0, separator), entityId.substring(separator + 1), entityKind);
        devLog.debug("CreateLinkHandler: added the shortcut {} kind={}", entityId, entityKind);
    }
}
