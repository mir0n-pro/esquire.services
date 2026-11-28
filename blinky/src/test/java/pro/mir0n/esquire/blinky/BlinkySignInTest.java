package pro.mir0n.esquire.blinky;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BlinkySignInTest {

    private HttpServer keycloak;
    private final AtomicReference<Map<String, String>> form = new AtomicReference<>();

    @AfterEach
    void tearDown() {
        if (keycloak != null) {
            keycloak.stop(0);
        }
    }

    private String start(int status, String body) throws Exception {
        keycloak = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        keycloak.createContext("/token", exchange -> {
            String text = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> fields = new HashMap<>();
            for (String pair : text.split("&")) {
                int eq = pair.indexOf('=');
                fields.put(pair.substring(0, eq), URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
            }
            form.set(fields);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        keycloak.start();
        return "http://localhost:" + keycloak.getAddress().getPort() + "/token";
    }

    @Test
    @DisplayName("a login id and password: the password grant on esq-socket; the token comes back")
    void password() throws Exception {
        String url = start(200, "{\"access_token\":\"t-1\"}");
        String token = BlinkySignIn.password(url, "main+admin", "p&ss").token(HttpClient.newHttpClient());
        assertEquals("t-1", token);
        assertEquals("password", form.get().get("grant_type"));
        assertEquals("esq-socket", form.get().get("client_id"));
        assertEquals("main+admin", form.get().get("username"));
        assertEquals("p&ss", form.get().get("password"));
    }

    @Test
    @DisplayName("a client id and secret: client_credentials on the caller's own client")
    void client() throws Exception {
        String url = start(200, "{\"access_token\":\"t-2\"}");
        String token = BlinkySignIn.client(url, "esq-hauberk", "s3cret").token(HttpClient.newHttpClient());
        assertEquals("t-2", token);
        assertEquals("client_credentials", form.get().get("grant_type"));
        assertEquals("esq-hauberk", form.get().get("client_id"));
        assertEquals("s3cret", form.get().get("client_secret"));
        assertFalse(form.get().containsKey("username"));
    }

    @Test
    @DisplayName("Keycloak saying no is a BlinkyException with its reason")
    void refused() throws Exception {
        String url = start(401, "{\"error\":\"invalid_grant\",\"error_description\":\"Invalid user credentials\"}");
        BlinkyException e = assertThrows(BlinkyException.class,
                () -> BlinkySignIn.password(url, "x", "y").token(HttpClient.newHttpClient()));
        assertTrue(e.getMessage().contains("Invalid user credentials"), e.getMessage());
    }
}
