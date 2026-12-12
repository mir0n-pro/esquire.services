/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the beans under esq.blinky-postern -- the biz bus client, the claims cache
 *                   over keySmith's /esq-claims with its eviction listener, the token decoder on the Keycloak keys
 *                   (jwk-set-uri), and the socket handler mapped on socket-path
 * 11/29/2026 mir0n  v2.0.4 -- esq.blinky-postern.service-times (default true); the socket handler gets
 *                   PosternMeters on the meter registry and the tracer, each taken only when observability built it
 * 11/29/2026 mir0n  v2.0.4 -- BizBusClient, ClaimsCache, EvictionListener and WebClientUserClaimsClient from common;
 *                   the claims cache counts under esq.biz.postern.oauth.total; esq.blinky-postern.max-in-flight
 *                   (default 100) and over-limit-wait-ms (default 0) to the socket handler
 * 12/09/2026 mir0n  v2.0.5 -- claimsCache(Environment, ObjectMapper, ObjectProvider<Tracer>): common's ClaimsCache
 *                   on the request-response bus, its settings read under esq.blinky-postern.oauth; the cache-idle-ms,
 *                   claims-uri, claims-timeout-ms and connect-timeout-ms fields, the WebClient building and the
 *                   EvictionListener bean out; bizBusClient() on BUS_KEY_BIZ
 * 12/11/2026 mir0n  v2.0.5 -- posternSignInCheck() and posternSignInFilter() beans; posternSocketHandler() takes the
 *                   PosternSignInCheck in place of the JWT decoder; socketService(): a WebFluxConfigurer hands WebFlux a
 *                   PosternSocketService around HandshakeWebSocketService, the webSocketHandlerAdapter() bean out
 */
package pro.mir0n.esquire.blinkyPostern;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.server.WebSocketService;
import org.springframework.web.reactive.socket.server.support.HandshakeWebSocketService;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.backend.security.claims.ClaimsCache;
import pro.mir0n.esquire.blinkyPostern.socket.PosternFrames;
import pro.mir0n.esquire.blinkyPostern.socket.PosternMeters;
import pro.mir0n.esquire.blinkyPostern.socket.PosternSignInCheck;
import pro.mir0n.esquire.blinkyPostern.socket.PosternSignInFilter;
import pro.mir0n.esquire.blinkyPostern.socket.PosternSocketHandler;
import pro.mir0n.esquire.blinkyPostern.socket.PosternSocketService;

import java.util.Map;

/**
 * The postern as a set of beans: the biz bus client, the claims cache with its eviction listener, the token
 * decoder on the Keycloak keys, the sign-in filter and the socket handler on its path.
 */
@Configuration
public class BlinkyPosternConfig {

    private static final Logger log = LoggerFactory.getLogger(BlinkyPosternConfig.class);

    //xxx: kept out of the ClaimsCache call -- the o11y scans take every esq.* literal there for a meter name
    private static final String CLAIMS_SETTINGS = "esq.blinky-postern.oauth";

    @Value("${esq.blinky-postern.socket-path:/socket}")
    private String socketPath;

    @Value("${esq.blinky-postern.app-role:BLINKY}")
    private String appRole;

    @Value("${esq.blinky-postern.jwk-set-uri:}")
    private String jwkSetUri;

    @Value("${esq.blinky-postern.biz-bus.timeout-seconds:30}")
    private long bizTimeoutSeconds;

    @Value("${esq.blinky-postern.biz-bus.max-pending:10000}")
    private int bizMaxPending;

    @Value("${esq.blinky-postern.biz-bus.sweep-ms:500}")
    private long bizSweepMs;

    @Value("${esq.blinky-postern.service-times:true}")
    private boolean serviceTimes;

    @Value("${esq.blinky-postern.max-in-flight:100}")
    private int maxInFlight;

    @Value("${esq.blinky-postern.over-limit-wait-ms:0}")
    private long overLimitWaitMs;

    @Bean(initMethod = "start", destroyMethod = "stop")
    public BizBusClient bizBusClient(ObjectProvider<Tracer> tracerProvider) {
        return new BizBusClient(EsqConstants.BUS_KEY_BIZ, bizTimeoutSeconds, bizMaxPending, bizSweepMs, tracerProvider);
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public ClaimsCache claimsCache(Environment environment, ObjectMapper objectMapper,
                                   ObjectProvider<Tracer> tracerProvider) {
        return new ClaimsCache(environment, CLAIMS_SETTINGS, objectMapper, tracerProvider,
                "esq.biz.postern.oauth.total");
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        required("esq.blinky-postern.jwk-set-uri", jwkSetUri);
        log.info("POSTERN | jwkSetUri={}", jwkSetUri);
        return NimbusReactiveJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }

    @Bean
    public PosternSignInCheck posternSignInCheck(ReactiveJwtDecoder jwtDecoder, ClaimsCache claimsCache) {
        return new PosternSignInCheck(jwtDecoder, claimsCache, appRole);
    }

    @Bean
    public PosternSignInFilter posternSignInFilter(PosternSignInCheck posternSignInCheck) {
        return new PosternSignInFilter(socketPath, posternSignInCheck);
    }

    //xxx: the registry and the tracer exist only while observability is on -- absent, the meters do nothing
    @Bean
    public PosternSocketHandler posternSocketHandler(PosternSignInCheck posternSignInCheck, ClaimsCache claimsCache,
                                                     BizBusClient bizBusClient, ObjectMapper objectMapper,
                                                     ObjectProvider<MeterRegistry> registryProvider,
                                                     ObjectProvider<Tracer> tracerProvider) {
        log.info("POSTERN | socketPath={} appRole={} serviceTimes={} maxInFlight={} overLimitWaitMs={}", socketPath,
                appRole, serviceTimes, maxInFlight, overLimitWaitMs);
        PosternMeters meters = new PosternMeters(registryProvider.getIfAvailable(), tracerProvider.getIfAvailable());
        return new PosternSocketHandler(posternSignInCheck, claimsCache, bizBusClient, new PosternFrames(objectMapper),
                appRole, meters, serviceTimes, maxInFlight, overLimitWaitMs);
    }

    @Bean
    public HandlerMapping socketMapping(PosternSocketHandler posternSocketHandler) {
        Map<String, WebSocketHandler> map = Map.of(socketPath, posternSocketHandler);
        return new SimpleUrlHandlerMapping(map, -1);
    }

    //xxx: WebFlux declares its own WebSocketHandlerAdapter and takes its service from here; a second adapter
    // bean would not be the one that runs
    @Bean
    public WebFluxConfigurer socketService() {
        WebSocketService service = new PosternSocketService(new HandshakeWebSocketService());
        return new WebFluxConfigurer() {
            @Override
            public WebSocketService getWebSocketService() {
                return service;
            }
        };
    }

    private static void required(String name, String value) {
        if (value == null || value.isBlank()) {
            log.error("POSTERN | {} is not set", name);
            throw new IllegalStateException(name + " is not set");
        }
    }
}
