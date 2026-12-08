package pro.mir0n.esquire.blinky;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class BlinkyCliTest {

    private final StringWriter out = new StringWriter();
    private final StringWriter err = new StringWriter();

    private int run(String... args) {
        CommandLine cli = new CommandLine(new Blinky());
        cli.setOut(new PrintWriter(out));
        cli.setErr(new PrintWriter(err));
        return cli.execute(args);
    }

    @Test
    @DisplayName("--help prints the options and the line format, exit 0")
    void help() {
        assertEquals(0, run("--help"));
        assertTrue(out.toString().contains("--login"), out.toString());
        assertTrue(out.toString().contains("--client"), out.toString());
        assertTrue(out.toString().contains("deposit|withdrawal"), out.toString());
    }

    @Test
    @DisplayName("no sign-in option is a usage error, exit 2")
    void noSignIn() {
        assertEquals(2, run("--socket", "ws://localhost:1/socket"));
        assertTrue(err.toString().contains("--login"), err.toString());
    }

    @Test
    @DisplayName("--login and --client together is a usage error, exit 2")
    void bothSignIns() {
        assertEquals(2, run("--login", "a", "--client", "b"));
        assertTrue(err.toString().contains("mutually exclusive"), err.toString());
    }

    @Test
    @DisplayName("an unknown option is a usage error, exit 2")
    void unknownOption() {
        assertEquals(2, run("--login", "a", "--nope"));
    }
}
