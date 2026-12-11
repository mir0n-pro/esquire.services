/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the JSON text frames -- commandOf() reads a command frame (correlationId, op
 *                   esq-acct only, kind, id, cmd, fields), answer() and error() write the answer and the problem
 *                   frames
 * 11/29/2026 mir0n  v2.0.4 -- statusOf(): the answer body's status, 502 when it has none; answer() reads it
 * 11/29/2026 mir0n  v2.0.4 -- SocketCommand from blinkyPostern.dto
 * 12/10/2026 mir0n  v2.0.5 -- BIZ_OP_ACCT from PacManConstants (pacMan.lib)
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import pro.mir0n.esquire.blinkyPostern.dto.SocketCommand;
import pro.mir0n.esquire.pacMan.PacManConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import pro.mir0n.esquire.common.EsqConstants;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The JSON text frames of the socket: a command in; an answer, or an error, out.
 */
public class PosternFrames {

    public static final String CORRELATION_ID = "correlationId";
    public static final String OP             = "op";
    public static final String KIND           = "kind";
    public static final String ID             = "id";
    public static final String CMD            = "cmd";
    public static final String FIELDS         = "fields";
    public static final String STATUS         = "status";
    public static final String RESULT         = "result";
    public static final String PROBLEM        = "problem";
    public static final String INNER_MS       = "innerMs";
    public static final String OUTER_MS       = "outerMs";

    private final ObjectMapper mapper;

    public PosternFrames(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @SuppressWarnings("unchecked")
    public SocketCommand commandOf(String text) {
        Map<String, Object> frame;
        try {
            frame = mapper.readValue(text, Map.class);
        } catch (Exception e) {
            throw new BadFrameException(400, null, "the frame is not a JSON object");
        }
        String correlationId = stringOf(frame.get(CORRELATION_ID));
        if (correlationId == null || correlationId.isBlank()) {
            throw new BadFrameException(400, null, "correlationId is required");
        }
        String op = stringOf(frame.get(OP));
        if (!PacManConstants.BIZ_OP_ACCT.equals(op)) {
            throw new BadFrameException(403, correlationId,
                    "the postern passes the money commands only (op " + PacManConstants.BIZ_OP_ACCT + "), not: " + op);
        }
        Object kind = frame.get(KIND);
        if (!(kind instanceof Number)) {
            throw new BadFrameException(400, correlationId, "kind is required and must be a number");
        }
        String id = stringOf(frame.get(ID));
        if (id == null || id.isBlank()) {
            throw new BadFrameException(400, correlationId, "id is required");
        }
        Object fields = frame.get(FIELDS);
        if (fields != null && !(fields instanceof Map)) {
            throw new BadFrameException(400, correlationId, "fields must be a JSON object");
        }
        Map<String, Object> fieldMap = fields != null ? (Map<String, Object>) fields : Map.of();
        return new SocketCommand(correlationId, op, ((Number) kind).intValue(), id, stringOf(frame.get(CMD)),
                fieldMap);
    }

    public String answer(String correlationId, Map<String, Object> answerBody) {
        Map<String, Object> frame = new LinkedHashMap<>();
        frame.put(CORRELATION_ID, correlationId);
        frame.put(STATUS, statusOf(answerBody));
        Object problem = answerBody.get(EsqConstants.BIZ_KEY_PROBLEM);
        if (problem != null) {
            frame.put(PROBLEM, problem);
        } else {
            frame.put(RESULT, answerBody.get(EsqConstants.BIZ_KEY_RESULT));
        }
        frame.put(INNER_MS, answerBody.get(EsqConstants.BIZ_KEY_INNER_MS));
        frame.put(OUTER_MS, answerBody.get(EsqConstants.BIZ_KEY_OUTER_MS));
        return write(frame);
    }

    //xxx: an answer with no numeric status is paacMan's fault, not the client's -- 502
    public int statusOf(Map<String, Object> answerBody) {
        int ret = 502;
        Object status = answerBody.get(EsqConstants.BIZ_KEY_STATUS);
        if (status instanceof Number number) {
            ret = number.intValue();
        }
        return ret;
    }

    public String error(String correlationId, int status, String title, String detail) {
        Map<String, Object> problem = new LinkedHashMap<>();
        problem.put("type", "about:blank");
        problem.put("title", title);
        problem.put("status", status);
        problem.put("detail", detail);
        Map<String, Object> frame = new LinkedHashMap<>();
        if (correlationId != null) {
            frame.put(CORRELATION_ID, correlationId);
        }
        frame.put(STATUS, status);
        frame.put(PROBLEM, problem);
        return write(frame);
    }

    private String write(Map<String, Object> frame) {
        String ret;
        try {
            ret = mapper.writeValueAsString(frame);
        } catch (Exception e) {
            throw new IllegalStateException("the frame cannot be written", e);
        }
        return ret;
    }

    private static String stringOf(Object value) {
        String ret = null;
        if (value != null) {
            ret = String.valueOf(value);
        }
        return ret;
    }
}
