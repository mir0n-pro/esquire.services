/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/25/2026 mir0n  created: handles CREATE events for ACCT kinds
 * 06/23/2026 mir0n  EsqMsgConstants app constants -> common.EsqConstants (references repointed)
 * 12/13/2026 mir0n  v2.0.5 -- renamed from CreateAcctHandler: the CREATE of any biz family's kind, on
 *                   insertBizNode()
 * 12/27/2026 mir0n  v2.0.7 -- the status comes from the biz module's encodeStatus()
 */
package pro.mir0n.esquire.bizTree.messaging.handler;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.esquire.bizTree.messaging.IBizTreeEventHandler;
import pro.mir0n.esquire.common.EsqConstants;

/** Handles CREATE entity events for the kinds of a biz family. Inserts the main node under its user and the shortcut in the org's folder. */
public class CreateBizHandler implements IBizTreeEventHandler {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + CreateBizHandler.class.getName());

    private final IBizTreeCacheRepository cacheRepository;

    public CreateBizHandler(IBizTreeCacheRepository cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    @Override
    public void handle(String entityId, int entityKind, JsonNode textNode) throws Exception {
        String parentId   = textNode.has(EsqConstants.TEXT_PARENT_ID) && !textNode.get(EsqConstants.TEXT_PARENT_ID).isNull()
                            ? textNode.get(EsqConstants.TEXT_PARENT_ID).asText() : null;
        String entityPath = textNode.has(EsqConstants.TEXT_PATH) && !textNode.get(EsqConstants.TEXT_PATH).isNull()
                            ? textNode.get(EsqConstants.TEXT_PATH).asText() : null;
        if (parentId != null && entityPath != null) {
            long   pk         = Long.parseLong(entityId);
            long   usrPk      = Long.parseLong(parentId);
            String name       = textNode.has(EsqConstants.TEXT_NAME) && !textNode.get(EsqConstants.TEXT_NAME).isNull()
                                ? textNode.get(EsqConstants.TEXT_NAME).asText() : "";
            String desc       = textNode.has(EsqConstants.TEXT_DESC) && !textNode.get(EsqConstants.TEXT_DESC).isNull()
                                ? textNode.get(EsqConstants.TEXT_DESC).asText() : null;
            boolean hasStatus = textNode.has(EsqConstants.TEXT_STATUS) && !textNode.get(EsqConstants.TEXT_STATUS).isNull();
            int     statusCode = hasStatus ? BizLogic.getInstance().getBiz().encodeStatus(entityKind, textNode.get(EsqConstants.TEXT_STATUS).asText()) : IEsqBiz.STATUS_OK;

            cacheRepository.insertBizNode(pk, entityKind, name, desc, usrPk, entityPath, statusCode);
        }
    }
}
