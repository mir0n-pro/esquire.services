/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: the sign-in check for the upgrade and the token frame -- check(token),
 *                   checkRenewal(token, span), checkCertificate(certificate) (the subject CN is the login id); the
 *                   claims from the ClaimsCache, the app role required; statusOf(error): 401, 403, 503 or 500
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import io.micrometer.tracing.Span;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.o11y.EsqReactiveTrace;
import pro.mir0n.esquire.backend.security.claims.ClaimsCache;
import pro.mir0n.esquire.common.EsqConstants;
import reactor.core.publisher.Mono;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.concurrent.TimeoutException;

/**
 * The sign-in check, for the upgrade and for a token frame on an open connection: the token checked on the
 * Keycloak keys, or the client certificate the TLS handshake already checked (its subject CN is the login id);
 * then the claims from keySmith, the app role required.
 */
public class PosternSignInCheck {

    private static final String CN = "CN";

    private final ReactiveJwtDecoder decoder;
    private final ClaimsCache claims;
    private final String appRole;

    public PosternSignInCheck(ReactiveJwtDecoder decoder, ClaimsCache claims, String appRole) {
        this.decoder = decoder;
        this.claims = claims;
        this.appRole = appRole;
    }

    public Mono<PosternSignIn> check(String token) {
        return checkToken(token, null);
    }

    //xxx: a token frame comes with no request around it -- the claims call goes under the frame's own span
    public Mono<PosternSignIn> checkRenewal(String token, Span span) {
        return checkToken(token, span);
    }

    //xxx: only a BadJwtException is the token's fault -- a plain JwtException is the Keycloak keys not reached
    private Mono<PosternSignIn> checkToken(String token, Span span) {
        Mono<PosternSignIn> ret;
        if (token == null || token.isBlank()) {
            ret = Mono.error(new SignInRefusedException(HttpStatus.UNAUTHORIZED,
                    "no token: the upgrade request needs Authorization: Bearer, or a client certificate"));
        } else {
            ret = decoder.decode(token)
                    .onErrorMap(BadJwtException.class,
                            e -> new SignInRefusedException(HttpStatus.UNAUTHORIZED, "the token is not valid", e))
                    .flatMap(jwt -> admitted(jwt, span));
        }
        return ret;
    }

    //xxx: the handshake has checked the chain and the dates already; the certificate's end is the expiry
    public Mono<PosternSignIn> checkCertificate(X509Certificate certificate) {
        Mono<PosternSignIn> ret;
        String loginId = commonNameOf(certificate);
        if (loginId == null || loginId.isBlank()) {
            ret = Mono.error(new SignInRefusedException(HttpStatus.UNAUTHORIZED,
                    "the client certificate carries no CN"));
        } else {
            ret = signedIn(loginId, certificate.getNotAfter().toInstant(), true, null);
        }
        return ret;
    }

    private Mono<PosternSignIn> admitted(Jwt jwt, Span span) {
        Mono<PosternSignIn> ret;
        String loginId = jwt.getClaimAsString(EsqConstants.JWT_CLAIM_PREFERRED_USERNAME);
        if (loginId == null || loginId.isBlank()) {
            ret = Mono.error(new SignInRefusedException(HttpStatus.UNAUTHORIZED, "the token carries no login id"));
        } else {
            ret = signedIn(loginId, jwt.getExpiresAt(), false, span);
        }
        return ret;
    }

    //xxx: no span given -- the upgrade request's own, from the Reactor context
    private Mono<PosternSignIn> signedIn(String loginId, Instant expiresAt, boolean certificate, Span span) {
        Mono<EsqUserClaims> userClaims;
        if (span != null) {
            userClaims = claims.claimsOf(loginId, span);
        } else {
            userClaims = Mono.deferContextual(context -> claims.claimsOf(loginId, EsqReactiveTrace.spanOf(context)));
        }
        return userClaims.map(found -> new PosternSignIn(withAppRole(found), expiresAt, certificate));
    }

    private static String commonNameOf(X509Certificate certificate) {
        String ret = null;
        try {
            LdapName subject = new LdapName(certificate.getSubjectX500Principal().getName());
            for (Rdn rdn : subject.getRdns()) {
                if (CN.equalsIgnoreCase(rdn.getType())) {
                    ret = String.valueOf(rdn.getValue());
                }
            }
        } catch (InvalidNameException e) {
            ret = null;
        }
        return ret;
    }

    private String withAppRole(EsqUserClaims userClaims) {
        if (!userClaims.roles().contains(appRole)) {
            throw new SignInRefusedException(HttpStatus.FORBIDDEN, userClaims.loginId() + " has no " + appRole
                    + " role");
        }
        return userClaims.loginId();
    }

    //xxx: an unknown login id is a BadCredentialsException from the claims -- a 401, as on the gateway
    public static HttpStatus statusOf(Throwable error) {
        HttpStatus ret;
        if (error instanceof SignInRefusedException refused) {
            ret = refused.getStatus();
        } else if (error instanceof AuthenticationException) {
            ret = HttpStatus.UNAUTHORIZED;
        } else if (error instanceof JwtException || error instanceof TimeoutException) {
            ret = HttpStatus.SERVICE_UNAVAILABLE;
        } else if (error instanceof ResponseStatusException rse) {
            ret = HttpStatus.resolve(rse.getStatusCode().value());
            if (ret == null) {
                ret = HttpStatus.INTERNAL_SERVER_ERROR;
            }
        } else {
            ret = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return ret;
    }
}
