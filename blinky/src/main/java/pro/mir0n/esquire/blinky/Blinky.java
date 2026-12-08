/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the picocli command line -- signs in (a login id and password on esq-socket,
 *                   or a client id and secret), opens the socket, sends one command per line from a file or the
 *                   input, prints each answer; exit 0 when every answer is a 2xx, 1 when one is not, 2 when the
 *                   client could not run. The password and the secret come from the environment or a prompt, never
 *                   the command line
 * 11/29/2026 mir0n  v2.0.4 -- the frame types from blinky.dto
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import pro.mir0n.esquire.blinky.dto.BlinkyClosed;
import picocli.CommandLine;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * The blinky command line: signs in, opens the socket, sends one command per line (from a file or the input),
 * prints each answer as it comes, and closes once every command has its answer. The exit code is 0 when
 * every answer is a 2xx, 1 when one is not, 2 when the client could not run.
 */
@Command(name = "blinky",
        mixinStandardHelpOptions = true,
        usageHelpWidth = 100,
        versionProvider = Blinky.Version.class,
        description = "The blinky app: money commands over the blinkyPostern socket, one per line.",
        footer = {
            "",
            "A line is a money verb or a JSON command:",
            "  deposit|withdrawal <kind> <id> <amount> [name=value ...]",
            "  transfer <kind> <id> <amount> id2=<account> kind2=<kind> [rate=<rate>] [name=value ...]",
            "  {\"op\":\"esq-acct\",\"kind\":52,\"id\":\"11\",\"fields\":{...}}",
            "The amount is typed positive; a withdrawal and a transfer send it negative.",
            "Exit: 0 every answer 2xx, 1 one is not, 2 the client could not run."
        })
public class Blinky implements Callable<Integer> {

    private static final String PASSWORD_ENV = "BLINKY_PASSWORD";
    private static final String SECRET_ENV = "BLINKY_SECRET";

    static class SignInOption {
        @Option(names = "--login", paramLabel = "<loginId>", required = true,
                description = "sign in with a password: the " + PASSWORD_ENV + " environment variable, or asked for")
        String login;

        @Option(names = "--client", paramLabel = "<clientId>", required = true,
                description = "sign in as a service account: the secret from " + SECRET_ENV)
        String client;
    }

    @ArgGroup(exclusive = true, multiplicity = "1")
    SignInOption signInOption;

    @Option(names = "--socket", paramLabel = "<ws-url>", defaultValue = "ws://localhost:7071/socket",
            description = "the blinkyPostern socket (default: ${DEFAULT-VALUE})")
    String socket;

    @Option(names = "--token-url", paramLabel = "<url>",
            defaultValue = "http://localhost:8081/kc-auth/realms/esquire/protocol/openid-connect/token",
            description = "Keycloak's token endpoint (default: ${DEFAULT-VALUE})")
    String tokenUrl;

    @Option(names = "--file", paramLabel = "<path>", description = "the commands, one per line (default: the input)")
    Path file;

    @Option(names = "--timeout", paramLabel = "<seconds>", defaultValue = "35",
            description = "how long a command waits for its answer (default: ${DEFAULT-VALUE})")
    long timeoutSeconds;

    @Spec
    CommandSpec spec;

    public static void main(String[] args) {
        System.exit(new CommandLine(new Blinky()).execute(args));
    }

    @Override
    public Integer call() {
        int ret;
        PrintStream out = System.out;
        try {
            BlinkySignIn signIn;
            if (signInOption.login != null) {
                signIn = BlinkySignIn.password(tokenUrl, signInOption.login, passwordOf(signInOption.login));
            } else {
                signIn = BlinkySignIn.client(tokenUrl, signInOption.client, secretOf());
            }
            List<BlinkyCommand> commands = commandsOf(file);
            ret = send(URI.create(socket), signIn, commands, Duration.ofSeconds(timeoutSeconds), out);
        } catch (BlinkyException e) {
            spec.commandLine().getErr().println("blinky: " + e.getMessage());
            ret = 2;
        }
        return ret;
    }

    //xxx: the version is the jar's own (the shade plugin writes it into the manifest)
    static class Version implements CommandLine.IVersionProvider {
        @Override
        public String[] getVersion() {
            String version = Blinky.class.getPackage().getImplementationVersion();
            if (version == null) {
                version = "(not from the jar)";
            }
            return new String[]{"blinky " + version};
        }
    }

    private int send(URI socket, BlinkySignIn signIn, List<BlinkyCommand> commands, Duration timeout,
                     PrintStream out) {
        int ret = 0;
        try (BlinkyClient client = BlinkyClient.connect(socket, signIn, timeout,
                answer -> out.println("unmatched " + answer.text()))) {
            out.println("open " + socket + " as " + signIn.getName());
            List<CompletableFuture<BlinkyAnswer>> answers = new ArrayList<>();
            for (BlinkyCommand command : commands) {
                answers.add(client.send(command).whenComplete((answer, error) -> print(out, answer, error)));
            }
            for (CompletableFuture<BlinkyAnswer> answer : answers) {
                BlinkyAnswer done = answer.exceptionally(error -> null).join();
                if (done == null || !done.isOk()) {
                    ret = 1;
                }
            }
            if (commands.isEmpty() || client.closed().isDone()) {
                ret = closedResult(client, out, ret);
            }
        }
        return ret;
    }

    //xxx: a refused sign-in is a socket the postern accepted and closed at once -- wait a moment to see it
    private static int closedResult(BlinkyClient client, PrintStream out, int ret) {
        int code = ret;
        BlinkyClosed how = client.closed().completeOnTimeout(null, 2, TimeUnit.SECONDS).join();
        if (how != null) {
            out.println("closed " + how.code() + " " + how.reason());
            if (how.code() != BlinkyClosed.NORMAL) {
                code = 1;
            }
        }
        return code;
    }

    private static synchronized void print(PrintStream out, BlinkyAnswer answer, Throwable error) {
        if (answer != null) {
            out.println(answer.text());
        } else {
            out.println("failed " + error.getMessage());
        }
    }

    private static List<BlinkyCommand> commandsOf(Path file) {
        BlinkyLines lines = new BlinkyLines();
        List<BlinkyCommand> ret = new ArrayList<>();
        try (BufferedReader reader = file != null
                ? Files.newBufferedReader(file, StandardCharsets.UTF_8)
                : new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                BlinkyCommand command = lines.commandOf(line);
                if (command != null) {
                    ret.add(command);
                }
                line = reader.readLine();
            }
        } catch (java.io.IOException e) {
            throw new BlinkyException("the commands cannot be read: " + e.getMessage(), e);
        }
        return ret;
    }

    //xxx: never a password on the command line -- it would stay in the shell history and the process list
    private static String passwordOf(String login) {
        String ret = System.getenv(PASSWORD_ENV);
        if (ret == null) {
            Console console = System.console();
            if (console == null) {
                throw new BlinkyException("no password: set " + PASSWORD_ENV + " or run in a console");
            }
            char[] typed = console.readPassword("password for %s: ", login);
            ret = typed == null ? "" : new String(typed);
        }
        return ret;
    }

    private static String secretOf() {
        String ret = System.getenv(SECRET_ENV);
        if (ret == null || ret.isEmpty()) {
            throw new BlinkyException("no client secret: set " + SECRET_ENV);
        }
        return ret;
    }

}
