/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the Keycloak token for the socket -- password() on the app client esq-
 *                   socket, client() on client_credentials
 */

package pro.mir0n.esquire.blinky;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/**
 * How the client signs in: it asks Keycloak for a token itself, and blinkyPostern sees only the token. A login
 * id and password use the password grant on the app's client ({@code esq-socket}); a service account uses
 * client_credentials on its own client and secret.
 */
public class BlinkySignIn {

    public static final String APP_CLIENT = "esq-socket";

    private static final String GRANT_PASSWORD = "password";
    private static final String GRANT_CLIENT = "client_credentials";

    private final String tokenUrl;
    private final String grant;
    private final String clientId;
    private final String name;
    private final String secret;

    private BlinkySignIn(String tokenUrl, String grant, String clientId, String name, String secret) {
        this.tokenUrl = tokenUrl;
        this.grant = grant;
        this.clientId = clientId;
        this.name = name;
        this.secret = secret;
    }

    public static BlinkySignIn password(String tokenUrl, String loginId, String password) {
        return new BlinkySignIn(tokenUrl, GRANT_PASSWORD, APP_CLIENT, loginId, password);
    }

    public static BlinkySignIn client(String tokenUrl, String clientId, String clientSecret) {
        return new BlinkySignIn(tokenUrl, GRANT_CLIENT, clientId, clientId, clientSecret);
    }

    public String getName() {
        return name;
    }

    @SuppressWarnings("unchecked")
    public String token(HttpClient http) {
        String form;
        if (GRANT_PASSWORD.equals(grant)) {
            form = "grant_type=" + GRANT_PASSWORD + "&client_id=" + encode(clientId)
                    + "&username=" + encode(name) + "&password=" + encode(secret);
        } else {
            form = "grant_type=" + GRANT_CLIENT + "&client_id=" + encode(clientId)
                    + "&client_secret=" + encode(secret);
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(tokenUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        String ret;
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> body = new ObjectMapper().readValue(response.body(), Map.class);
            Object token = body.get("access_token");
            if (response.statusCode() != 200 || token == null) {
                throw new BlinkyException("Keycloak gave no token for " + name + ": " + response.statusCode()
                        + " " + body.get("error_description"));
            }
            ret = String.valueOf(token);
        } catch (BlinkyException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BlinkyException("interrupted while asking Keycloak for a token", e);
        } catch (Exception e) {
            throw new BlinkyException("Keycloak cannot be asked for a token at " + tokenUrl + ": " + e, e);
        }
        return ret;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
