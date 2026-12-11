package pro.mir0n.esquire.blinkyPostern.socket;

import pro.mir0n.esquire.blinkyPostern.dto.SocketCommand;
import pro.mir0n.esquire.pacMan.PacManConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.common.EsqConstants;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PosternFramesTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final PosternFrames frames = new PosternFrames(mapper);

    @Test
    @DisplayName("a money command frame becomes a command; no fields is an empty map")
    void command() {
        SocketCommand command = frames.commandOf(
                "{\"correlationId\":\"c-1\",\"op\":\"esq-acct\",\"kind\":52,\"id\":\"11\",\"cmd\":\"x\"}");
        assertEquals("c-1", command.correlationId());
        assertEquals(PacManConstants.BIZ_OP_ACCT, command.op());
        assertEquals(52, command.kind());
        assertEquals("11", command.id());
        assertEquals("x", command.cmd());
        assertTrue(command.fields().isEmpty());
    }

    @Test
    @DisplayName("an operation other than the money one is a 403, with the client's correlation id")
    void notMoney() {
        BadFrameException e = assertThrows(BadFrameException.class, () -> frames.commandOf(
                "{\"correlationId\":\"c-2\",\"op\":\"esq-cmd\",\"kind\":52,\"id\":\"11\"}"));
        assertEquals(403, e.getStatus());
        assertEquals("c-2", e.getCorrelationId());
    }

    @Test
    @DisplayName("a frame that cannot be a command is a 400: not JSON, no correlation id, no numeric kind, no id, "
            + "fields not an object")
    void bad() {
        String[] texts = {
            "nope",
            "{\"op\":\"esq-acct\",\"kind\":52,\"id\":\"11\"}",
            "{\"correlationId\":\"c\",\"op\":\"esq-acct\",\"kind\":\"52\",\"id\":\"11\"}",
            "{\"correlationId\":\"c\",\"op\":\"esq-acct\",\"kind\":52}",
            "{\"correlationId\":\"c\",\"op\":\"esq-acct\",\"kind\":52,\"id\":\"11\",\"fields\":[1]}",
        };
        for (String text : texts) {
            BadFrameException e = assertThrows(BadFrameException.class, () -> frames.commandOf(text), text);
            assertEquals(400, e.getStatus(), text);
        }
    }

    @Test
    @DisplayName("an answer frame: the client's correlation id, the status, the result and the times")
    @SuppressWarnings("unchecked")
    void answer() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_STATUS, 200);
        body.put(EsqConstants.BIZ_KEY_RESULT, Map.of("id", "t"));
        body.put(EsqConstants.BIZ_KEY_INNER_MS, 3);
        body.put(EsqConstants.BIZ_KEY_OUTER_MS, 5);
        Map<String, Object> frame = mapper.readValue(frames.answer("c-1", body), Map.class);
        assertEquals("c-1", frame.get("correlationId"));
        assertEquals(200, frame.get("status"));
        assertEquals("t", ((Map<String, Object>) frame.get("result")).get("id"));
        assertFalse(frame.containsKey("problem"));
        assertEquals(3, frame.get("innerMs"));
        assertEquals(5, frame.get("outerMs"));
    }

    @Test
    @DisplayName("an answer with a problem carries the problem, not a result; no status is a 502")
    @SuppressWarnings("unchecked")
    void answerProblem() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_PROBLEM, Map.of("detail", "no"));
        Map<String, Object> frame = mapper.readValue(frames.answer("c-1", body), Map.class);
        assertEquals(502, frame.get("status"));
        assertEquals("no", ((Map<String, Object>) frame.get("problem")).get("detail"));
        assertFalse(frame.containsKey("result"));
    }

    @Test
    @DisplayName("an error frame with no command behind it has no correlation id")
    @SuppressWarnings("unchecked")
    void error() throws Exception {
        Map<String, Object> frame = mapper.readValue(frames.error(null, 400, "Bad frame", "why"), Map.class);
        assertFalse(frame.containsKey("correlationId"));
        assertEquals(400, frame.get("status"));
        assertEquals("why", ((Map<String, Object>) frame.get("problem")).get("detail"));
    }
}
