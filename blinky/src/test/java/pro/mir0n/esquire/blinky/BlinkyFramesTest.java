package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BlinkyFramesTest {

    private final BlinkyFrames frames = new BlinkyFrames();

    @Test
    @DisplayName("a command frame carries the correlation id and the command's parts; no cmd, no cmd key")
    @SuppressWarnings("unchecked")
    void commandFrame() throws Exception {
        String text = frames.commandFrame("c-1", BlinkyCommand.money(52, "11", Map.of("amount", 5)));
        Map<String, Object> frame = new ObjectMapper().readValue(text, Map.class);
        assertEquals("c-1", frame.get("correlationId"));
        assertEquals("esq-acct", frame.get("op"));
        assertEquals(52, frame.get("kind"));
        assertEquals("11", frame.get("id"));
        assertFalse(frame.containsKey("cmd"));
        assertEquals(5, ((Map<String, Object>) frame.get("fields")).get("amount"));
    }

    @Test
    @DisplayName("an answer frame: the status, the result, the times")
    void answer() {
        BlinkyAnswer answer = frames.answerOf(
                "{\"correlationId\":\"c-1\",\"status\":200,\"result\":{\"id\":\"t\"},\"innerMs\":3,\"outerMs\":5}");
        assertEquals("c-1", answer.correlationId());
        assertEquals(200, answer.status());
        assertTrue(answer.isOk());
        assertEquals("t", answer.result().get("id"));
        assertNull(answer.problem());
        assertEquals(3L, answer.innerMs());
        assertEquals(5L, answer.outerMs());
    }

    @Test
    @DisplayName("an error frame with no command behind it: no correlation id, the problem kept")
    void errorFrame() {
        BlinkyAnswer answer = frames.answerOf("{\"status\":400,\"problem\":{\"detail\":\"bad\"}}");
        assertNull(answer.correlationId());
        assertFalse(answer.isOk());
        assertEquals("bad", answer.problem().get("detail"));
    }

    @Test
    @DisplayName("a frame that is not JSON is a BlinkyException")
    void notJson() {
        assertThrows(BlinkyException.class, () -> frames.answerOf("nope"));
    }
}
