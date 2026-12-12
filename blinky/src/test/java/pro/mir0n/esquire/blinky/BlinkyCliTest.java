package pro.mir0n.esquire.blinky;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import java.nio.file.Files;
import java.nio.file.Path;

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

    @Test
    @DisplayName("--cert without --key: the client cannot run, exit 2, and the message says why")
    void certificateNeedsKey(@TempDir Path dir) throws Exception {
        Path empty = Files.createFile(dir.resolve("none.txt"));
        assertEquals(2, run("--cert", "c.crt", "--socket", "wss://localhost:1/socket", "--file", empty.toString()));
        assertTrue(err.toString().contains("--key"), err.toString());
    }

    @Test
    @DisplayName("--key without --cert: refused, exit 2, before any sign-in")
    void keyNeedsCertificate(@TempDir Path dir) throws Exception {
        Path empty = Files.createFile(dir.resolve("none.txt"));
        assertEquals(2, run("--client", "svc", "--key", "k.pem", "--socket", "ws://localhost:1/socket", "--file",
                empty.toString()));
        assertTrue(err.toString().contains("--key goes with --cert"), err.toString());
    }
}
