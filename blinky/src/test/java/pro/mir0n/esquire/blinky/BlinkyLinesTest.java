package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BlinkyLinesTest {

    private final BlinkyLines lines = new BlinkyLines();

    @Test
    @DisplayName("a deposit line: type 1, the amount as typed, the extra fields kept")
    void deposit() {
        BlinkyCommand command = lines.commandOf("deposit 52 11 5.25 refCode2=R memo=hello");
        assertEquals(BlinkyCommand.OP_ACCT, command.op());
        assertEquals(52, command.kind());
        assertEquals("11", command.id());
        assertEquals(BlinkyLines.TYPE_DEPOSIT, command.fields().get("typeId"));
        assertEquals(new BigDecimal("5.25"), command.fields().get("amount"));
        assertEquals("R", command.fields().get("refCode2"));
        assertEquals("hello", command.fields().get("memo"));
    }

    @Test
    @DisplayName("a withdrawal and a transfer send the amount negative, as the explorer's dialogs do")
    void negativeVerbs() {
        BlinkyCommand withdrawal = lines.commandOf("withdrawal 52 11 5");
        BlinkyCommand transfer = lines.commandOf("transfer 52 11 10 id2=12 kind2=50 rate=1.18");
        assertEquals(new BigDecimal("-5"), withdrawal.fields().get("amount"));
        assertEquals(BlinkyLines.TYPE_WITHDRAWAL, withdrawal.fields().get("typeId"));
        assertEquals(new BigDecimal("-10"), transfer.fields().get("amount"));
        assertEquals(BlinkyLines.TYPE_TRANSFER, transfer.fields().get("typeId"));
        assertEquals("12", transfer.fields().get("id2"));
        assertEquals("50", transfer.fields().get("kind2"));
    }

    @Test
    @DisplayName("a JSON line is taken as it is; op defaults to esq-acct")
    void json() {
        BlinkyCommand command = lines.commandOf("{\"kind\":50,\"id\":\"12\",\"cmd\":\"x\",\"fields\":{\"a\":1}}");
        assertEquals(BlinkyCommand.OP_ACCT, command.op());
        assertEquals(50, command.kind());
        assertEquals("12", command.id());
        assertEquals("x", command.cmd());
        assertEquals(1, command.fields().get("a"));
    }

    @Test
    @DisplayName("a blank line and a comment are no command")
    void notCommands() {
        assertNull(lines.commandOf("   "));
        assertNull(lines.commandOf("# deposit 52 11 5"));
    }

    @Test
    @DisplayName("a wrong line is refused with the reason")
    void refused() {
        assertThrows(BlinkyException.class, () -> lines.commandOf("deposit 52 11"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("borrow 52 11 5"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("deposit x 11 5"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("deposit 52 11 -5"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("deposit 52 11 5 memo"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("transfer 52 11 5 id2=12"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("{\"id\":\"12\"}"));
        assertThrows(BlinkyException.class, () -> lines.commandOf("{not json"));
    }
}
