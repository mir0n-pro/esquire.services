/*
 *  Esquire frameworks (tm)
 *  EnyMan service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 06/01/2026 mir0n  created: account CREATE service on enyMan side
 * 06/04/2026 mir0n  esquireCommandNew reads uid via RequestContextUtils; rootPath / uid params dropped
 *                   from the IEnyManService overrides
 * 06/05/2026 mir0n  XYRod injected; account CREATE posts an x-Rod audit event (enyMan owns CREATE;
 *                   pacMan owns UPDATE / DELETE / balance)
 * 06/15/2026 mir0n  audit dep XYRod -> IXRod (import common.xrod -> messaging.xrod); CREATE post() passes an
 *                   explicit msgType (EsqMsgConstants.MSG_TYPE_AUDIT).
 * 06/17/2026 mir0n  audit dep IXRod -> AuditBusBridge; the CREATE post() drops the trailing MSG_TYPE_AUDIT arg
 * 06/18/2026 mir0n  audit module left common: AuditBusBridge moved to pro.mir0n.esquire.audit
 * 06/22/2026 mir0n  RodEvent import retargeted messaging.xrod.RodEvent -> messaging.RodEvent (package move).
 * 06/23/2026 mir0n  EsqMsgConstants app constants -> common.EsqConstants (references repointed)
 * 07/23/2026 mir0n  v1.2.11 -- createAcct reads rootPath (RequestContextUtils) and passes it to
 *                   acctPath(parentId, rootPath) -- the parent lookup is now tenant-scoped, like org/usr create
 * 08/11/2026 mir0n  v1.2.12 -- esquireCommandDelete returns the delete's change number; a created account
 *                   is stamped with 1, the column default, for its CREATE event
 * 10/19/2026 mir0n  v2.0.1 -- esquireCommandSave / esquireCommandNew / esquireCommandDelete / esquireCommandMove:
 *                   the roles parameter removed
 * 12/10/2026 mir0n  v2.0.5 -- userChildren(id, rootPath): a user's child nodes as List<EsqEntityJpa>; EsqAcctJpa from
 *                   pacMan.lib
 * 12/13/2026 mir0n  v2.0.5 -- renamed from AcctService: the CREATE of any biz entity; the empty row and its insert
 *                   come from the biz module, a kind the module does not own is a ResourceNotFoundException;
 *                   userChildren() removed
 * 12/13/2026 mir0n  v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge
 * 12/23/2026 mir0n  v2.0.6 -- newEntityId() in place of generateEntityId(); requireFields() at a create
 * 12/28/2026 mir0n  v2.0.7 -- the create takes the name from the caller when the dictionary lets the caller write
 *                   it; else the name is made from the kind and the id, as before
 */

package pro.mir0n.esquire.enyMan.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import java.util.*;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.dto.*;
import pro.mir0n.esquire.backend.jpa.*;
import pro.mir0n.esquire.backend.service.EntityFieldUtils;
import pro.mir0n.esquire.backend.service.RequestContextUtils;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.error.ResourceNotFoundException;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.RodEvent;
import pro.mir0n.messaging.bridge.ICommitBridge;
import pro.mir0n.esquire.enyMan.jpa.EsqBizPathRepository;
import pro.mir0n.esquire.enyMan.service.EntityIdGenerator;
import pro.mir0n.esquire.enyMan.jpa.EsqEntityDictionaryRepository;
import pro.mir0n.esquire.enyMan.jpa.EsqMoveRecord;
import org.springframework.transaction.support.TransactionTemplate;

/** The CREATE of a biz module's entity: the general part is here, the entity's own row is the module's. */
@Slf4j
public class BizService extends AEnyManService {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + BizService.class.getName());

    private final EsqBizPathRepository pathRepository;
    private final TransactionTemplate transactionTemplate;
    private final EntityManager em;
    private final ICommitBridge audit;

    public BizService(EsqEntityDictionaryRepository entityDictionaryRepository,
                      EsqBizPathRepository pathRepository,
                      TransactionTemplate transactionTemplate,
                      EntityManager em,
                      ICommitBridge audit) {
        super(entityDictionaryRepository);
        this.pathRepository = pathRepository;
        this.transactionTemplate = transactionTemplate;
        this.em = em;
        this.audit = audit;
    }

    // READ/UPDATE/DELETE stay in the domain's own service; enyMan owns CREATE only.
    @Override
    public EsqEntity esquireCommand(int kind, String id, String cmd) {
        throw new UnsupportedOperationException("esquireCommand(biz) is owned by the domain service");
    }

    @Override
    public EsqEntity esquireCommandSave(int kind, String id, String cmd, Map<String, Object> fields) {
        throw new UnsupportedOperationException("esquireCommandSave(biz) is owned by the domain service");
    }

    @Override
    public Long esquireCommandDelete(int kind, String id, String cmd) {
        throw new UnsupportedOperationException("esquireCommandDelete(biz) is owned by the domain service");
    }

    @Override
    public List<EsqMoveRecord> esquireCommandMove(int kind, String id, String distId) {
        throw new UnsupportedOperationException("esquireCommandMove(biz) not supported");
    }

    @Override
    public EsqEntity esquireCommandNew(int kind, String parentId, String cmd, Map<String, Object> fields) {
        EsqEntity ret = null;
        String correlationId = RequestContextUtils.getCorrelationId();
        String requestId = RequestContextUtils.getRequestId();
        String uid = RequestContextUtils.getUid();
        String rootPath = RequestContextUtils.getRootPath();
        devLog.debug("srvc: esquireCommandNew(biz): kind:{}, parentId:{}, cmd:{}, rootPath:{}, uid:{}", kind, parentId, cmd, rootPath, uid);

        EsqEntityJpa entity = BizLogic.getInstance().getBiz().createEntityJpa(kind);
        if (entity == null) {
            throw new ResourceNotFoundException("esquireCommandNew", "kind", String.valueOf(kind));
        }

        transactionTemplate.execute(status -> {
            em.setFlushMode(FlushModeType.COMMIT);
            createBiz(entity, kind, parentId, fields, rootPath, uid, correlationId, requestId);
            return null;
        });

        ret = EsqEntityFactory.getInstance().createEntity(entity, null, null);
        devLog.debug("srvc: esquireCommandNew(biz)(2): entity:{}", ret);
        return ret;
    }

    // A biz entity is a leaf: its ep_path equals the parent's path
    // (no own-pk segment appended). Mirrors EsqObjectKind.isPathParentOnly().
    private void createBiz(EsqEntityJpa entity, int kind, String parentId, Map<String, Object> fields,
                           String rootPath, String uid, String correlationId, String requestId) {
        String path = pathRepository.bizPath(parentId, rootPath);
        if (path == null) {
            throw new ResourceNotFoundException("createBiz", "parentId", parentId);
        }
        long newId = EntityIdGenerator.newEntityId();

        fields.put(EsqConstants.TEXT_PATH, path);

        EsqEntityDictionary dict = EsqEntityDictionaryStorage.getInstance().get(kind);
        if (dict != null) {
            for (EsqEntityLayer layer : dict.getLayers()) {
                layer.injectDefaults(fields);
            }
        }

        EntityFieldUtils.requireFields(kind, fields, 0);
        EntityFieldUtils.applyFields(entity, fields);
        if (dict != null) {
            for (EsqEntityLayer layer : dict.getLayers()) {
                EntityFieldUtils.enforceDefaults(layer, entity);
            }
        }

        //xxx: applyFields() takes a name only when the dictionary lets the caller write it; else the name is made here
        if (entity.getName() == null) {
            String prefix = EsqObjectKindStorage.getInstance().get(kind).getName().substring(0, 1).toUpperCase();
            entity.setName(prefix + newId);
        }
        fields.put(EsqConstants.TEXT_NAME, entity.getName());

        entity.setId(String.valueOf(newId));
        entity.setParentId(parentId);

        pathRepository.insertBizPath(newId, kind, path);
        BizLogic.getInstance().getBiz().insert(entity, uid, correlationId, requestId);
        // The INSERT left the row at 1 (column default) and no create-time UPDATE follows. The object still
        // has to carry it -- the CREATE audit event below is built from this object.
        entity.setChangeNo(1L);

        // x-Rod audit: the CREATE (enyMan owns it; the other operations are the domain service's).
        audit.post(RodEvent.Op.CREATE, entity.getKind(), entity.getId(), null, entity);
    }
}
