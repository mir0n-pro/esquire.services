/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the JSON text frames, the client's side -- commandFrame() and answerOf(),
 *                   the field names of blinkyPostern
 * 11/29/2026 mir0n  v2.0.4 -- the frame types from blinky.dto
 * 12/11/2026 mir0n  v2.0.5 -- tokenFrame(): the op token frame; expiryOf(): the token's exp claim, read with no
 *                   signature check, -1 when none
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The JSON text frames, the client's side: a command out, an answer in. The field names are blinkyPostern's.
 */
public class BlinkyFrames {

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
    public static final String TOKEN          = "token";

    public static final String OP_TOKEN = "token";
    private static final String EXP = "exp";

    private final ObjectMapper mapper = new ObjectMapper();

    public String commandFrame(String correlationId, BlinkyCommand command) {
        Map<String, Object> frame = new LinkedHashMap<>();
        frame.put(CORRELATION_ID, correlationId);
        frame.put(OP, command.op());
        frame.put(KIND, command.kind());
        frame.put(ID, command.id());
        if (command.cmd() != null) {
            frame.put(CMD, command.cmd());
        }
        Map<String, Object> fields = command.fields();
        if (fields == null) {
            fields = Map.of();
        }
        frame.put(FIELDS, fields);
        String ret;
        try {
            ret = mapper.writeValueAsString(frame);
        } catch (Exception e) {
            throw new BlinkyException("the command cannot be written as JSON", e);
        }
        return ret;
    }

    public String tokenFrame(String correlationId, String token) {
        Map<String, Object> frame = new LinkedHashMap<>();
        frame.put(CORRELATION_ID, correlationId);
        frame.put(OP, OP_TOKEN);
        frame.put(TOKEN, token);
        String ret;
        try {
            ret = mapper.writeValueAsString(frame);
        } catch (Exception e) {
            throw new BlinkyException("the token frame cannot be written as JSON", e);
        }
        return ret;
    }

    //xxx: the token's own exp claim, read without a signature check -- only to know when to renew; -1 when the
    // token carries none or is not a JWT
    @SuppressWarnings("unchecked")
    public long expiryOf(String token) {
        long ret = -1;
        String[] parts = token.split("\\.");
        if (parts.length == 3) {
            try {
                byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
                Object exp = mapper.readValue(payload, Map.class).get(EXP);
                if (exp instanceof Number n) {
                    ret = n.longValue();
                }
            } catch (Exception e) {
                ret = -1;
            }
        }
        return ret;
    }

    @SuppressWarnings("unchecked")
    public BlinkyAnswer answerOf(String text) {
        Map<String, Object> frame;
        try {
            frame = mapper.readValue(text, Map.class);
        } catch (Exception e) {
            throw new BlinkyException("the frame is not a JSON object: " + text, e);
        }
        Object status = frame.get(STATUS);
        int code = 0;
        if (status instanceof Number n) {
            code = n.intValue();
        }
        Object correlationId = frame.get(CORRELATION_ID);
        String id = null;
        if (correlationId != null) {
            id = String.valueOf(correlationId);
        }
        return new BlinkyAnswer(id, code, mapOf(frame.get(RESULT)), mapOf(frame.get(PROBLEM)),
                longOf(frame.get(INNER_MS)), longOf(frame.get(OUTER_MS)), text);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapOf(Object value) {
        Map<String, Object> ret = null;
        if (value instanceof Map) {
            ret = (Map<String, Object>) value;
        }
        return ret;
    }

    private static Long longOf(Object value) {
        Long ret = null;
        if (value instanceof Number n) {
            ret = n.longValue();
        }
        return ret;
    }
}
