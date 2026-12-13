/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 04/02/2026 mir0n  created: handles ACCT entity MOVE (UPDATE_PATH) events
 * 06/23/2026 mir0n  EsqMsgConstants app constants -> common.EsqConstants (references repointed)
 * 12/13/2026 mir0n  v2.0.5 -- renamed from MoveAcctHandler: the move of any biz family's kind, on moveBizNode()
 *                   with the kind
 */
package pro.mir0n.esquire.bizTree.messaging.handler;

import com.fasterxml.jackson.databind.JsonNode;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.esquire.bizTree.messaging.IBizTreeEventHandler;
import pro.mir0n.esquire.common.EsqConstants;

/** Handles UPDATE_PATH (X) events for the kinds of a biz family. */
public class MoveBizHandler implements IBizTreeEventHandler {

    private final IBizTreeCacheRepository cacheRepository;

    public MoveBizHandler(IBizTreeCacheRepository cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    @Override
    public void handle(String entityId, int entityKind, JsonNode textNode) throws Exception {
        String newEntityPath = textNode.path(EsqConstants.TEXT_PATH).asText(null);
        if (newEntityPath != null) {
            cacheRepository.moveBizNode(Long.parseLong(entityId), entityKind, newEntityPath);
        }
    }
}
