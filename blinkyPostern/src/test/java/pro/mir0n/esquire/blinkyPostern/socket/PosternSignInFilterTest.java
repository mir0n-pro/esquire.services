package pro.mir0n.esquire.blinkyPostern.socket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.SslInfo;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.WebFilterChain;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.security.claims.ClaimsCache;
import pro.mir0n.esquire.backend.security.claims.IUserClaimsClient;
import pro.mir0n.esquire.common.EsqConstants;
import reactor.core.publisher.Mono;

import javax.security.auth.x500.X500Principal;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PosternSignInFilterTest {

    private static final Instant EXP = Instant.parse("2030-01-01T00:00:00Z");

    private volatile List<String> rolesNow = List.of("SUPERVIZOR", "TREE", "BLINKY");
    private final AtomicReference<MockServerWebExchange> passed = new AtomicReference<>();
    private final WebFilterChain chain = exchange -> {
        passed.set((MockServerWebExchange) exchange);
        return Mono.empty();
    };
    private PosternSignInFilter filter;

    @BeforeEach
    void setUp() {
        filter = filterWith(token -> decode(token),
                (loginId, span) -> Mono.just(new EsqUserClaims(loginId, "5", "1.5.", rolesNow, 1L)));
    }

    private static PosternSignInFilter filterWith(ReactiveJwtDecoder decoder, IUserClaimsClient client) {
        return new PosternSignInFilter("/socket", new PosternSignInCheck(decoder,
                new ClaimsCache(client, 60000, "esq.biz.postern.oauth.total"), "BLINKY"));
    }

    private static Mono<Jwt> decode(String token) {
        Mono<Jwt> ret;
        if (token.startsWith("good:")) {
            ret = Mono.just(Jwt.withTokenValue(token).header("alg", "none").subject("s").expiresAt(EXP)
                    .claim(EsqConstants.JWT_CLAIM_PREFERRED_USERNAME, token.substring(5)).build());
        } else if (token.equals("nologin")) {
            ret = Mono.just(Jwt.withTokenValue(token).header("alg", "none").subject("s").build());
        } else {
            ret = Mono.error(new BadJwtException("bad"));
        }
        return ret;
    }

    private static MockServerWebExchange exchange(String path, String authorization) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get(path);
        if (authorization != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        return MockServerWebExchange.from(request);
    }

    private MockServerWebExchange run(PosternSignInFilter target, String authorization) {
        MockServerWebExchange ret = exchange("/socket", authorization);
        target.filter(ret, chain).block(Duration.ofSeconds(5));
        return ret;
    }

    private String refusedWith(PosternSignInFilter target, String authorization, HttpStatus status, String reasonPart) {
        MockServerWebExchange done = run(target, authorization);
        assertEquals(status, done.getResponse().getStatusCode());
        String body = done.getResponse().getBodyAsString().block(Duration.ofSeconds(5));
        assertNotNull(body);
        assertTrue(body.contains(reasonPart), body);
        assertNull(passed.get(), "a refused sign-in never reaches the upgrade");
        return body;
    }

    @Test
    @DisplayName("a good token with the app role: on to the upgrade, the login id and the expiry in the exchange "
            + "attributes")
    void signedIn() {
        MockServerWebExchange done = run(filter, "Bearer good:mainadmin");
        assertSame(done, passed.get());
        assertEquals(new PosternSignIn("mainadmin", EXP, false), done.getAttributes().get(PosternSignInFilter.SIGN_IN));
        assertNull(done.getResponse().getStatusCode());
    }

    @Test
    @DisplayName("no token: 401, no upgrade")
    void noToken() {
        refusedWith(filter, null, HttpStatus.UNAUTHORIZED, "no token");
    }

    @Test
    @DisplayName("the 401 carries WWW-Authenticate: Bearer")
    void unauthorizedChallenge() {
        MockServerWebExchange done = run(filter, null);
        assertEquals("Bearer", done.getResponse().getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
    }

    @Test
    @DisplayName("a token that does not check out: 401, no upgrade")
    void badToken() {
        refusedWith(filter, "Bearer junk", HttpStatus.UNAUTHORIZED, "not valid");
    }

    @Test
    @DisplayName("a token with no login id: 401, no upgrade")
    void noLogin() {
        refusedWith(filter, "Bearer nologin", HttpStatus.UNAUTHORIZED, "no login id");
    }

    @Test
    @DisplayName("a login id with no access profile: 401, no upgrade")
    void noProfile() {
        PosternSignInFilter target = filterWith(token -> decode(token),
                (loginId, span) -> Mono.error(new BadCredentialsException("no access profile for the login id")));
        refusedWith(target, "Bearer good:nobody", HttpStatus.UNAUTHORIZED, "no access profile");
    }

    @Test
    @DisplayName("a caller without the app role: 403 naming the role, no upgrade")
    void noAppRole() {
        rolesNow = List.of("SUPERVIZOR", "TREE");
        refusedWith(filter, "Bearer good:mainadmin", HttpStatus.FORBIDDEN, "no BLINKY role");
    }

    @Test
    @DisplayName("the Keycloak keys not reached: 503, no upgrade")
    void keysDown() {
        PosternSignInFilter target = filterWith(token -> Mono.error(new JwtException("Couldn't retrieve remote JWK set")),
                (loginId, span) -> Mono.error(new IllegalStateException("not asked")));
        refusedWith(target, "Bearer good:mainadmin", HttpStatus.SERVICE_UNAVAILABLE, "sign-in failed");
    }

    @Test
    @DisplayName("keySmith not answering: 503, no upgrade")
    void claimsTimeout() {
        PosternSignInFilter target = filterWith(token -> decode(token),
                (loginId, span) -> Mono.error(new TimeoutException("rr-claims: no answer within 5000ms")));
        refusedWith(target, "Bearer good:mainadmin", HttpStatus.SERVICE_UNAVAILABLE, "could not finish");
    }

    @Test
    @DisplayName("the claims bus down: its 503 stands, no upgrade")
    void claimsBusDown() {
        PosternSignInFilter target = filterWith(token -> decode(token),
                (loginId, span) -> Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "rr-claims is down")));
        refusedWith(target, "Bearer good:mainadmin", HttpStatus.SERVICE_UNAVAILABLE, "could not finish");
    }

    @Test
    @DisplayName("any other fault in the sign-in: 500, no upgrade, and the fault's detail stays in the log")
    void otherFault() {
        PosternSignInFilter target = filterWith(token -> decode(token),
                (loginId, span) -> Mono.error(new IllegalStateException("broken")));
        String body = refusedWith(target, "Bearer good:mainadmin", HttpStatus.INTERNAL_SERVER_ERROR,
                "could not finish");
        assertFalse(body.contains("broken"), body);
    }

    @Test
    @DisplayName("another path is not the sign-in's: passed on untouched, no token asked for")
    void otherPath() {
        MockServerWebExchange other = exchange("/other", null);
        filter.filter(other, chain).block(Duration.ofSeconds(5));
        assertSame(other, passed.get());
        assertNull(other.getAttributes().get(PosternSignInFilter.SIGN_IN));
        assertNull(other.getResponse().getStatusCode());
    }

    private static final Instant NOT_AFTER = Instant.parse("2031-06-01T00:00:00Z");

    private static SslInfo tlsWith(String subject) {
        X509Certificate certificate = mock(X509Certificate.class);
        when(certificate.getSubjectX500Principal()).thenReturn(new X500Principal(subject));
        when(certificate.getNotAfter()).thenReturn(Date.from(NOT_AFTER));
        SslInfo sslInfo = mock(SslInfo.class);
        when(sslInfo.getPeerCertificates()).thenReturn(new X509Certificate[]{certificate});
        return sslInfo;
    }

    private MockServerWebExchange runTls(SslInfo sslInfo, String authorization) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get("/socket");
        request.sslInfo(sslInfo);
        if (authorization != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        MockServerWebExchange ret = MockServerWebExchange.from(request);
        filter.filter(ret, chain).block(Duration.ofSeconds(5));
        return ret;
    }

    @Test
    @DisplayName("a client certificate and no Authorization: signed in as the subject CN, the expiry is the "
            + "certificate's end")
    void certificateSignedIn() {
        MockServerWebExchange done = runTls(tlsWith("CN=mainadmin, O=Esquire test"), null);
        assertSame(done, passed.get());
        assertEquals(new PosternSignIn("mainadmin", NOT_AFTER, true), done.getAttributes().get(PosternSignInFilter.SIGN_IN));
    }

    @Test
    @DisplayName("a client certificate and a token: the token signs in")
    void tokenBeforeCertificate() {
        MockServerWebExchange done = runTls(tlsWith("CN=mainadmin"), "Bearer good:someoneelse");
        assertEquals("someoneelse",
                ((PosternSignIn) done.getAttributes().get(PosternSignInFilter.SIGN_IN)).loginId());
    }

    @Test
    @DisplayName("a client certificate for a user without the app role: 403")
    void certificateNoAppRole() {
        rolesNow = List.of("SUPERVIZOR");
        MockServerWebExchange done = runTls(tlsWith("CN=merchant"), null);
        assertEquals(HttpStatus.FORBIDDEN, done.getResponse().getStatusCode());
        assertNull(passed.get());
    }

    @Test
    @DisplayName("a client certificate with no CN: 401")
    void certificateNoCommonName() {
        MockServerWebExchange done = runTls(tlsWith("O=Esquire test"), null);
        assertEquals(HttpStatus.UNAUTHORIZED, done.getResponse().getStatusCode());
        String body = done.getResponse().getBodyAsString().block(Duration.ofSeconds(5));
        assertTrue(body.contains("no CN"), body);
    }

    @Test
    @DisplayName("TLS with no client certificate and no token: 401, as without TLS")
    void tlsNoCertificate() {
        SslInfo sslInfo = mock(SslInfo.class);
        MockServerWebExchange done = runTls(sslInfo, null);
        assertEquals(HttpStatus.UNAUTHORIZED, done.getResponse().getStatusCode());
    }
}
