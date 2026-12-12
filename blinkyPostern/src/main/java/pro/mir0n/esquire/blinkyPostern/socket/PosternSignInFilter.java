/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: a WebFilter on the socket path that signs in before the upgrade -- the bearer
 *                   token, or the client certificate when the request carries no Authorization; a pass puts the
 *                   PosternSignIn in the exchange attributes, a refusal answers 401 or 403 with the reason, a 5xx a
 *                   fixed text with the request id
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.SslInfo;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;

/**
 * The sign-in on the socket path, before the upgrade ({@link PosternSignInCheck}): the bearer token, or the
 * client certificate when the request carries no Authorization. A pass puts the
 * {@link PosternSignIn} in the exchange attributes and goes on to the upgrade; a refusal answers 401 or 403, and
 * a sign-in the server cannot finish 502, 503 or 500, with no upgrade.
 */
public class PosternSignInFilter implements WebFilter {

    public static final String SIGN_IN = "esq.postern.signIn";

    private static final Logger log = LoggerFactory.getLogger(PosternSignInFilter.class);

    private static final String BEARER = "Bearer ";

    private final String socketPath;
    private final PosternSignInCheck check;

    public PosternSignInFilter(String socketPath, PosternSignInCheck check) {
        this.socketPath = socketPath;
        this.check = check;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        Mono<Void> ret;
        if (socketPath.equals(exchange.getRequest().getPath().pathWithinApplication().value())) {
            //xxx: refuse() covers the sign-in only -- the chain after it is the upgrade and the socket's life
            ret = signInOf(exchange.getRequest())
                    .onErrorResume(error -> refuse(exchange, error).then(Mono.<PosternSignIn>empty()))
                    .flatMap(signIn -> admit(exchange, chain, signIn));
        } else {
            ret = chain.filter(exchange);
        }
        return ret;
    }

    //xxx: a token when Authorization is there, else the client certificate; a token client on TLS sends none
    private Mono<PosternSignIn> signInOf(ServerHttpRequest request) {
        Mono<PosternSignIn> ret;
        HttpHeaders headers = request.getHeaders();
        X509Certificate certificate = certificateOf(request.getSslInfo());
        if (headers.getFirst(HttpHeaders.AUTHORIZATION) == null && certificate != null) {
            ret = check.checkCertificate(certificate);
        } else {
            ret = check.check(bearerOf(headers));
        }
        return ret;
    }

    private static X509Certificate certificateOf(SslInfo sslInfo) {
        X509Certificate ret = null;
        if (sslInfo != null) {
            X509Certificate[] chain = sslInfo.getPeerCertificates();
            if (chain != null && chain.length > 0) {
                ret = chain[0];
            }
        }
        return ret;
    }

    private Mono<Void> admit(ServerWebExchange exchange, WebFilterChain chain, PosternSignIn signIn) {
        exchange.getAttributes().put(SIGN_IN, signIn);
        return chain.filter(exchange);
    }

    private Mono<Void> refuse(ServerWebExchange exchange, Throwable error) {
        HttpStatus status = PosternSignInCheck.statusOf(error);
        String reason = reasonOf(status, error, exchange.getRequest().getId());
        if (status.is4xxClientError()) {
            log.info("POSTERN | refused | {} | {} | {}", exchange.getRequest().getId(), status.value(), reason);
        } else {
            log.error("POSTERN | sign-in failed | {} | {} | {}", exchange.getRequest().getId(), status.value(),
                    error.toString());
        }
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        response.getHeaders().setContentType(MediaType.TEXT_PLAIN);
        DataBuffer body = response.bufferFactory().wrap(reason.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(body));
    }

    //xxx: a 5xx detail stays in the log -- it can name internal hosts; the request id finds it there
    private static String reasonOf(HttpStatus status, Throwable error, String requestId) {
        String ret;
        if (status.is4xxClientError()) {
            ret = "sign-in refused: " + error.getMessage();
        } else {
            ret = "sign-in failed: the server could not finish the sign-in (request " + requestId + ")";
        }
        return ret;
    }

    private static String bearerOf(HttpHeaders headers) {
        String ret = null;
        String authorization = headers.getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith(BEARER)) {
            ret = authorization.substring(BEARER.length()).trim();
        }
        return ret;
    }
}
