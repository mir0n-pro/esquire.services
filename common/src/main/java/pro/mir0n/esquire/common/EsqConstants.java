/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 02/01/2026 mir0n added DICT_ACCESS_PROFILE as a virtual entity kind for dictionary
 * 02/12/2026 mir0n  removed CMD_DETAILS
 *                   DICT_ACCESS_PROFILE renamed with KIND_ACCESS_PROFILE
 * 02/28/2026 mir0n  KIND_ADDRESS_POSTAL/BIZ, KIND_PERSON_PRIMARY/SECONDARY/JOINT added
 *                   SUBENTITY_PERSON, SUBENTITY_ADDRESS, SUBENTITY_ADDRESS2 added
 * 03/06/2026 mir0n  KIND_ADMIN_ROLE = 980 added
 * 03/09/2026 mir0n  JWT_CLAIM_REALM_ACCESS and JWT_CLAIM_REALM_ACCESS_ROLES added
 * 05/14/2026 mir0n  observability header constants: ESQ_GW_INNER_START_TIME + ESQ_GW_INNER_TIME added;
 *                   ESQ_SERVICE_TIME renamed to ESQ_SRV_OUTER_TIME; ESQ_BACKEND_TIME renamed to
 *                   ESQ_SRV_INNER_TIME; ESQ_CAPTURE_METRICS added for the hauberk trigger
 * 06/04/2026 mir0n  PD_UID ("uid") added: MDC key for the acting user (unified request context)
 * 06/05/2026 mir0n  KIND_ORG_PAR (972) / KIND_USR_PAR (970) added: synthetic x-Rod routing kinds for
 *                   parameter sub-entity audit events (route to the *_par_log writer; param et_pk rides the body)
 * 06/23/2026 mir0n  BUS_KEY_AUDIT/KC/ENTITY, TEXT_* (id/kind/parentId/path/name/desc/status/deleted/ccy),
 *                   FLAG_OPEN, CCY_DEFAULT moved here from common.EsqMsgConstants (the non-wire app constants)
 * 07/08/2026 mir0n  TRACEPARENT ("traceparent") added: the W3C Trace Context header name
 * 08/26/2026 mir0n  TEXT_PATH_CHANGE_NO added -- the path change number carried in a broadcast body
 * 10/19/2026 mir0n  v2.0.1 -- BUS_KEY_BIZ ("biz-bus"); the biz bus operations BIZ_OP_ACCT / BIZ_OP_CMD /
 *                   BIZ_OP_CMD_SAVE / BIZ_OP_CMD_DEL and the command and answer keys BIZ_KEY_*; the bus-key comment
 *                   names herald.<key>.messaging-bus
 * 11/18/2026 mir0n  v2.0.2 -- pure OAuth (lab): X_ESQ_UID / X_ESQ_ROOT_PATH / X_ESQ_ROLES, BUS_KEY_CLAIMS,
 *                   PROP_PURE_OAUTH and PROP_PURE_OAUTH_CLIENTS
 * 11/23/2026 mir0n  v2.0.3 -- JWT_CLAIM_PREFERRED_USERNAME added; PROP_PURE_OAUTH_CLIENTS,
 *                   JWT_CLAIM_REALM_ACCESS and JWT_CLAIM_REALM_ACCESS_ROLES removed
 * 11/24/2026 mir0n  v2.0.3 -- PROP_PURE_OAUTH, ESQ_GW_INNER_START_TIME and PD_DETAILS removed
 * 11/25/2026 mir0n  v2.0.3 -- JWT_CLAIM_ENTITY_ID and JWT_CLAIM_ENTITY_ROOTPATH removed;
 * 12/09/2026 mir0n  v2.0.5 -- BUS_KEY_RR_CLAIMS (rr-claims), RR_OP_CLAIMS (esq-claims), RR_KEY_LOGIN_ID
 * 12/10/2026 mir0n  v2.0.5 -- FAMILY_ORG and FAMILY_USR added; BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE and
 *                   BIZ_OP_CMD_DEL moved to pacMan.lib (PacManConstants)
 * 12/13/2026 mir0n  v2.0.5 -- FAMILY_BIZ (biz) added
 * 12/28/2026 mir0n  v2.0.7 -- SHORTCUT_SEPARATOR (~): the id of a shortcut is <parent id>~<entity id>
 */
package pro.mir0n.esquire.common;


public class EsqConstants {
	private EsqConstants() {}

    public static final String ESQ_CORRELATION_ID = "Esq-Correlation-ID";
    public static final String ESQ_START_TIME = "Esq-Start-Time";
    public static final String ESQ_GW_INNER_TIME = "Esq-Gw-Inner-Time";
    public static final String ESQ_SRV_OUTER_TIME = "Esq-Srv-Outer-Time";
    public static final String ESQ_SRV_INNER_TIME = "Esq-Srv-Inner-Time";
    public static final String ESQ_CAPTURE_METRICS = "Esq-Capture-Metrics";

    public static final String X_CORRELATION_ID = "X-Correlation-ID";
    public static final String X_REQUEST_ID = "X-Request-ID";
    //xxx: set by the gateway only (inbound copies are stripped there), from the caller's claims in keySmith
    public static final String X_ESQ_UID = "X-Esq-UID";
    public static final String X_ESQ_ROOT_PATH = "X-Esq-Root-Path";
    public static final String X_ESQ_ROLES = "X-Esq-Roles";
    public static final String TRACEPARENT = "traceparent"; // W3C Trace Context: 00-<traceId>-<spanId>-<flags>
    public static final String X_RESPONSE_TIME = "X-Response-Time";
    public static final String X_CAPTURE_METRICS = "X-Capture-Metrics"; // The trigger

    public static final String PD_TRACE_ID = "traceId";
    public static final String PD_TIMESTAMP = "timestamp";
    public static final String PD_CORRELATION_ID = "correlationId";
    public static final String PD_REQUEST_ID = "requestId";
    public static final String PD_UID = "uid";
    public static final String PD_ERRORS = "errors";
    public static final String PD_STACK_TRACE = "stackTrace";
    public static final String PD_PROCESSING_TIME = "processingTime";


    public static final String  JWT_CLAIM_PREFERRED_USERNAME = "preferred_username";

    public static final int  KIND_ADDRESS_POSTAL = 988;
    public static final int  KIND_ADDRESS_BIZ = 990;
    public static final int  KIND_PERSON_PRIMARY = 992;
    public static final int  KIND_PERSON_SECONDARY = 994;
    public static final int  KIND_PERSON_JOINT = 996;
    public static final int  KIND_ACCESS_PROFILE = 998;
    public static final int  KIND_ADMIN_ROLE = 980;

    // x-Rod synthetic routing kinds for parameter (sub-entity) audit events. Not real entity
    // kinds -- they only route a RodEvent to the matching *_par_log writer in the registry; the
    // parameter's own et_pk travels in the RodEvent body.
    public static final int  KIND_ORG_PAR = 972;
    public static final int  KIND_USR_PAR = 970;

    // the framework's kind families, named as their elements in the kinds file; EsqObjectKind.inFamily compares
    // by identity, so a caller passes these constants
    public static final String  FAMILY_ORG = "org";
    public static final String  FAMILY_USR = "usr";
    /** Any biz family, whichever the kinds file declares. */
    public static final String  FAMILY_BIZ = "biz";

    public static final String  SUBENTITY_PERSON = "person";
    public static final String  SUBENTITY_ADDRESS = "addr";
    public static final String  SUBENTITY_ADDRESS2 = "bizaddr";

    // --- logical bus KEYS a service uses to look up its ref (herald.<key>.messaging-bus -> {bus-id, slot-id}).
    //     The bus-id / slot-id VALUES are configurable (the topology + refs), NOT hardcoded here. ---
    public static final String BUS_KEY_AUDIT            = "audit-bus";
    public static final String BUS_KEY_KC               = "kc-bus";
    public static final String BUS_KEY_ENTITY           = "entity-bus";
    public static final String BUS_KEY_BIZ              = "biz-bus";
    public static final String BUS_KEY_CLAIMS           = "claims-bus";
    public static final String BUS_KEY_RR_CLAIMS        = "rr-claims";

    // --- the claims request on the request-response bus: the login id in, the user's claims out (the answer
    //     carries BIZ_KEY_STATUS and BIZ_KEY_RESULT or BIZ_KEY_PROBLEM). ---
    public static final String RR_OP_CLAIMS       = "esq-claims";
    public static final String RR_KEY_LOGIN_ID    = "loginId";

    // --- the biz request-response bus: a command names its operation (the REST path it stands for; the
    //     operations are the domain's own) and carries the caller's claims (uid in the event header, root path
    //     and roles here), the cmd and the body; the answer carries the status, the result or the problem, and
    //     the two service times. ---
    public static final String BIZ_KEY_OPERATION  = "operation";
    public static final String BIZ_KEY_CMD        = "cmd";
    public static final String BIZ_KEY_FIELDS     = "fields";
    public static final String BIZ_KEY_ROOT_PATH  = "rootPath";
    public static final String BIZ_KEY_ROLES      = "roles";
    public static final String BIZ_KEY_CAPTURE    = "capture";
    public static final String BIZ_KEY_STATUS     = "status";
    public static final String BIZ_KEY_RESULT     = "result";
    public static final String BIZ_KEY_PROBLEM    = "problem";
    public static final String BIZ_KEY_OUTER_MS   = "outerMs";
    public static final String BIZ_KEY_INNER_MS   = "innerMs";

    // --- Text JSON field names (entity state snapshot fields) ---
    //xxx: the id of a shortcut in the tree is <parent id>~<entity id>, on the entity broadcast too
    public static final String SHORTCUT_SEPARATOR = "~";

    public static final String TEXT_ID        = "id";
    public static final String TEXT_KIND      = "kind";
    public static final String TEXT_PARENT_ID = "parentId";
    public static final String TEXT_PATH      = "path";
    public static final String TEXT_NAME      = "name";
    public static final String TEXT_DESC      = "desc";
    public static final String TEXT_STATUS    = "status";
    public static final String TEXT_DELETED   = "deleted";
    public static final String TEXT_CCY       = "ccy";
    public static final String TEXT_PATH_CHANGE_NO = "pathChangeNo";

    // --- Default field values ---
    public static final String FLAG_OPEN      = "O";
    public static final String CCY_DEFAULT    = "USD";

}
