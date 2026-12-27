/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/25/2026 mir0n  created: handles UPDATE events for ORG/USR/ACCT; decodeStatus() moved from consumer
 * 06/23/2026 mir0n  EsqMsgConstants app constants -> common.EsqConstants (references repointed)
 * 12/27/2026 mir0n  v2.0.7 -- the status comes from the biz module's encodeStatus()
 */
package pro.mir0n.esquire.bizTree.messaging.handler;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.esquire.bizTree.messaging.IBizTreeEventHandler;
import pro.mir0n.esquire.common.EsqConstants;

/** Handles UPDATE entity events for ORG, USR and biz kinds. */
public class UpdateEntityHandler implements IBizTreeEventHandler {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + UpdateEntityHandler.class.getName());

    private final IBizTreeCacheRepository cacheRepository;

    public UpdateEntityHandler(IBizTreeCacheRepository cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    @Override
    public void handle(String entityId, int entityKind, JsonNode textNode) throws Exception {
        boolean hasName    = textNode.has(EsqConstants.TEXT_NAME)    && !textNode.get(EsqConstants.TEXT_NAME).isNull();
        boolean hasDesc    = textNode.has(EsqConstants.TEXT_DESC);  // can be null
        boolean hasStatus  = textNode.has(EsqConstants.TEXT_STATUS)  && !textNode.get(EsqConstants.TEXT_STATUS).isNull();   // the status of a biz entity
        boolean hasDeleted = textNode.has(EsqConstants.TEXT_DELETED) && !textNode.get(EsqConstants.TEXT_DELETED).isNull();  // usr_deleted_flg (enyMan/USR)
        if (hasName || hasDesc || hasStatus || hasDeleted) {
            long    pk         = Long.parseLong(entityId);
            String  name       = hasName    ? textNode.get(EsqConstants.TEXT_NAME).asText() : null;
            String  desc       = hasDesc    ? (textNode.get(EsqConstants.TEXT_DESC).isNull() ? null : textNode.get(EsqConstants.TEXT_DESC).asText()) : IBizTreeCacheRepository.SKIP;
            Integer statusCode = null;
            if (hasStatus) {
                statusCode = BizLogic.getInstance().getBiz().encodeStatus(entityKind, textNode.get(EsqConstants.TEXT_STATUS).asText());
            } else if (hasDeleted) {
                statusCode = BizLogic.getInstance().getBiz().encodeStatus(entityKind, textNode.get(EsqConstants.TEXT_DELETED).asText());
            }
            cacheRepository.updateNode(pk, name, desc, statusCode);
        }
    }
}
