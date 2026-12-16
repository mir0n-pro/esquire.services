/*
 *  Esquire frameworks (tm)
 *  PacMan service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *
 *  History:
 * 04/13/2026 mir0n  created: two-leg transfer processor (draft); debit source leg, credit target leg with -amount and skipValidation=true
 * 04/14/2026 mir0n  instanceof check bug fixed (was testing rawKind2, now rawId2);
 *                   same-account guard added (InvalidValueException); paper account restriction added
 * 04/20/2026 mir0n  FIELD_RATE required (must be > 0); credit amount = abs(debit) * rate;
 *                   shared pkTx links both legs; sourceCcy forwarded to credit leg
 * 06/05/2026 mir0n  XYRod ctor param added + forwarded to super (both transfer legs audit the balance change)
 * 06/15/2026 mir0n  audit-producer ctor param retyped messaging.xrod.IXRod (was common.xrod.XYRod)
 * 06/17/2026 mir0n  audit-producer ctor param IXRod -> AuditBusBridge
 * 06/18/2026 mir0n  audit module left common: AuditBusBridge moved to pro.mir0n.esquire.audit
 * 07/08/2026 mir0n  esquireCommandAcct() delegates to the new private esquireCommandTransfer(), wrapped in
 *                   TraceMark.around("esq.svc.acct.tx", "account transfer", ...) -- this processor is constructed
 *                   with new() by AcctTransactionService, so Spring never proxies it and @EsqTraced would not
 *                   be advised
 * 07/11/2026 mir0n  v1.2.11 O1/T8 -- esquireCommandAcct() counts esq.biz.acct.tx.total and times
 *                   esq.biz.acct.tx.duration (tags type, outcome) -- its OWN meters, because this override does
 *                   NOT call super, so the meters on AcctTransactionProcessorSingle never see a transfer and the
 *                   whole transfer path would have been silently missing from the money panel
 * 07/23/2026 mir0n  v1.2.11 -- credit leg promotes the shared fields map (AMOUNT overwritten with the credit
 *                   amount) and passes it straight through -- per-request map, deliberately not cloned
 * 08/26/2026 mir0n  the transfer reads BOTH accounts before it moves anything and raises ResourceNotFoundException
 *                   when either is absent
 * 10/19/2026 mir0n  v2.0.1 -- esquireCommandAcct / esquireCommandTransfer: the roles parameter removed
 * 12/10/2026 mir0n  v2.0.5 -- PacKinds.KIND_P_ACCT in place of AcctOperation.ACCT_KIND_PAPER; EsqAcctJpa from
 *                   pacMan.lib
 * 12/13/2026 mir0n  v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge
 */

package pro.mir0n.esquire.pacMan.acct.service;

import pro.mir0n.esquire.pacMan.PacKinds;
import pro.mir0n.esquire.backend.error.PermissionDeniedException;
import pro.mir0n.o11y.BizMeters;
import pro.mir0n.o11y.TraceMark;
import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.error.InvalidValueException;
import pro.mir0n.esquire.pacMan.service.IPacManService;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa;
import pro.mir0n.esquire.backend.error.ResourceNotFoundException;
import pro.mir0n.esquire.backend.service.RequestContextUtils;
import pro.mir0n.esquire.pacMan.acct.AcctOperation;
import pro.mir0n.esquire.pacMan.acct.dto.AcctTransactionSingle;
import pro.mir0n.esquire.pacMan.acct.jpa.EsqAcctTransactionRepository;
import pro.mir0n.esquire.pacMan.jpa.EsqAcctRepository;

import java.util.List;
import java.util.Map;

@Slf4j
public class AcctTransactionProcessorTransfer extends AcctTransactionProcessorSingle {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + AcctTransactionProcessorTransfer.class.getName());

    public AcctTransactionProcessorTransfer(EsqAcctRepository entityRepository, EsqAcctTransactionRepository transactionRepository, TransactionTemplate transactionTemplate, EntityManager em, pro.mir0n.messaging.bridge.ICommitBridge audit) {
        super(entityRepository, transactionRepository, transactionTemplate, em, audit);
    }

    public AcctTransactionSingle esquireCommandAcct(int kind, String id, AcctOperation.Code oper, Map<String, Object> fields, boolean skipValidation, String rootPath, String uid) {
        AcctTransactionSingle marked = null;
        // esq.biz.acct.tx.total / .duration (O1/T8 phase B). This override does NOT call super, so the meters on
        // AcctTransactionProcessorSingle.esquireCommandAcct never see a transfer -- it needs its own, or the
        // whole transfer path would be silently missing from the money panel.
        String outcome = "error";
        long startedAt = System.nanoTime();
        try {
            // Programmatic mark, not @EsqTraced: this processor is constructed with new() by
            // AcctTransactionService, so Spring never proxies it and the annotation would not be advised.
            marked = TraceMark.around("esq.svc.acct.tx", "account transfer", () ->
                    esquireCommandTransfer(kind, id, oper, fields, skipValidation, rootPath, uid));
            outcome = "ok";
        } catch (PermissionDeniedException e) {
            outcome = "denied";
            throw e;
        } finally {
            BizMeters.count("esq.biz.acct.tx.total", "type", operTag(oper), "outcome", outcome);
            BizMeters.time("esq.biz.acct.tx.duration", System.nanoTime() - startedAt, "type", operTag(oper));
        }
        return marked;
    }

    private AcctTransactionSingle esquireCommandTransfer(int kind, String id, AcctOperation.Code oper, Map<String, Object> fields, boolean skipValidation, String rootPath, String uid) {
        Object rawId2 = fields.get(AcctTransactionSingle.FIELD_ID2);
        Object rawKind2 = fields.get(AcctTransactionSingle.FIELD_KIND2);
        if (rawId2 == null || rawKind2 == null) {
            throw new IllegalArgumentException("acctTransaction: missing fields: " + AcctTransactionSingle.FIELD_ID2 + ", " + AcctTransactionSingle.FIELD_KIND2 );
        }
        int kind2 = rawKind2 instanceof Number ? ((Number) rawKind2).intValue() : Integer.parseInt(rawKind2.toString());
        String id2 = rawId2 instanceof String ? (String) rawId2 : rawId2.toString();
        if (id.equals(id2)) {
            throw new InvalidValueException("Transfer source and target must be different accounts", AcctTransactionSingle.FIELD_ID2, "id2", "1");
        }
        if (kind == PacKinds.KIND_P_ACCT || kind2 == PacKinds.KIND_P_ACCT) {
            throw new InvalidValueException("Paper accounts cannot be transferred", "kind", "kind", "1");
        }
        Object rawRate = fields.get(AcctTransactionSingle.FIELD_RATE);
        if (rawRate == null) {
            throw new InvalidValueException("Conversion rate is required", AcctTransactionSingle.FIELD_RATE, "rate", "1");
        }
        double rate = rawRate instanceof Number ? ((Number) rawRate).doubleValue() : Double.parseDouble(rawRate.toString());
        if (rate <= 0.0) {
            throw new InvalidValueException("Conversion rate must be positive", AcctTransactionSingle.FIELD_RATE, "rate", "1");
        }

        EsqObjectKind eek = validatePermissions(kind);
        EsqObjectKind eek2 = validatePermissions(kind2);

        EsqAcctJpa srcAcct = entityRepository.detailAcct(id, rootPath);
        if (srcAcct == null) {
            throw new ResourceNotFoundException("esquireCommandTransfer", "id", id);
        }
        EsqAcctJpa dstAcct = entityRepository.detailAcct(id2, rootPath);
        if (dstAcct == null) {
            throw new ResourceNotFoundException("esquireCommandTransfer", "id2", id2);
        }

        assertKindMatches("esquireCommandTransfer", kind, srcAcct.getKind(), id);
        assertKindMatches("esquireCommandTransfer", kind2, dstAcct.getKind(), id2);
        if (!EsqConstants.FLAG_OPEN.equals(srcAcct.getStatus())) {
            throw new InvalidValueException("Account is not open", IPacManService.FIELD_STATUS, "Status", "1");
        }
        if (!EsqConstants.FLAG_OPEN.equals(dstAcct.getStatus())) {
            throw new InvalidValueException("Target account is not open", AcctTransactionSingle.FIELD_ID2, "id2", "1");
        }
        String correlationId = RequestContextUtils.getCorrelationId();
        String requestId = RequestContextUtils.getRequestId();
        String pkTx = generateTransId();

        Object rawAmount = fields.get(AcctTransactionSingle.FIELD_AMOUNT);
        double amount = rawAmount instanceof Number ? ((Number) rawAmount).doubleValue() : Double.parseDouble(rawAmount.toString());

        AcctTransactionSingle ret = _esquireCommandAcct(eek, id, oper, fields, skipValidation, rootPath, uid, correlationId, requestId, rate, null, null, pkTx, id2);

        String sourceCcy = ret.getCcy();
        double debited = Math.abs(ret.getAmount());
        double creditAmount = roundAmount(debited * rate);
        fields.put(AcctTransactionSingle.FIELD_AMOUNT, creditAmount);
        _esquireCommandAcct(eek2, id2, oper, fields, true, rootPath, uid, correlationId, requestId, rate, debited, sourceCcy, pkTx, id);
        return ret;
    }
}
