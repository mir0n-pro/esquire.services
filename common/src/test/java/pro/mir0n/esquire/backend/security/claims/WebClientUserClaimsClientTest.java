package pro.mir0n.esquire.backend.security.claims;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WebClientUserClaimsClientTest {

    private static final Duration WAIT = Duration.ofSeconds(2);
    private static final String CLAIMS_URI = "http://keysmith:3002/esq-claims";
    private static final String ADMIN_JSON =
            "{\"loginId\":\"mainadmin\",\"uid\":\"5\",\"rootPath\":\"1.\",\"roles\":[\"BLINKY\"],\"changeNo\":1}";

    private static WebClient keySmith(HttpStatus status, String body, AtomicReference<URI> asked) {
        return WebClient.builder()
                .exchangeFunction(request -> {
                    asked.set(request.url());
                    return Mono.just(ClientResponse.create(status)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(body)
                            .build());
                })
                .build();
    }

    @Test
    @DisplayName("an answer is read into the claims")
    void answer() {
        AtomicReference<URI> asked = new AtomicReference<>();
        WebClientUserClaimsClient client =
                new WebClientUserClaimsClient(keySmith(HttpStatus.OK, ADMIN_JSON, asked), CLAIMS_URI);

        EsqUserClaims claims = client.fetch("mainadmin").block(WAIT);

        assertThat(claims.uid()).isEqualTo("5");
        assertThat(claims.roles()).containsExactly("BLINKY");
        assertThat(asked.get().toString()).isEqualTo(CLAIMS_URI + "?loginId=mainadmin");
    }

    @Test
    @DisplayName("keySmith's 404 -- no access profile for the login id -- is a refused login, not a fault")
    void notFoundIsRefused() {
        WebClientUserClaimsClient client =
                new WebClientUserClaimsClient(keySmith(HttpStatus.NOT_FOUND, "{}", new AtomicReference<>()), CLAIMS_URI);

        assertThatThrownBy(() -> client.fetch("nobody").block(WAIT)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("a '+' in the login id reaches keySmith encoded, not as a space")
    void plusEncoded() {
        AtomicReference<URI> asked = new AtomicReference<>();
        WebClientUserClaimsClient client =
                new WebClientUserClaimsClient(keySmith(HttpStatus.OK, ADMIN_JSON, asked), CLAIMS_URI);

        client.fetch("main+admin@mir0n.pro").block(WAIT);

        assertThat(asked.get().getRawQuery()).isEqualTo("loginId=main%2Badmin%40mir0n.pro");
    }
}
