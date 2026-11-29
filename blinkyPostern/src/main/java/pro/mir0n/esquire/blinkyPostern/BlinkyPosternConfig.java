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
 */
package pro.mir0n.esquire.blinkyPostern;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.tracing.Tracer;
import io.netty.channel.ChannelOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;
import pro.mir0n.esquire.blinkyPostern.bus.BizBusClient;
import pro.mir0n.esquire.blinkyPostern.oauth.ClaimsCache;
import pro.mir0n.esquire.blinkyPostern.oauth.EvictionListener;
import pro.mir0n.esquire.blinkyPostern.oauth.WebClientUserClaimsClient;
import pro.mir0n.esquire.blinkyPostern.socket.PosternFrames;
import pro.mir0n.esquire.blinkyPostern.socket.PosternMeters;
import pro.mir0n.esquire.blinkyPostern.socket.PosternSocketHandler;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.Map;

/**
 * The postern as a set of beans: the biz bus client, the claims cache with its eviction listener, the token
 * decoder on the Keycloak keys, and the socket handler on its path.
 */
@Configuration
public class BlinkyPosternConfig {

    private static final Logger log = LoggerFactory.getLogger(BlinkyPosternConfig.class);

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

    @Value("${esq.blinky-postern.oauth.cache-idle-ms:60000}")
    private long claimsCacheIdleMs;

    @Value("${esq.blinky-postern.oauth.claims-uri:}")
    private String claimsUri;

    @Value("${esq.blinky-postern.oauth.claims-timeout-ms:5000}")
    private long claimsTimeoutMs;

    @Value("${esq.blinky-postern.oauth.connect-timeout-ms:2000}")
    private int claimsConnectTimeoutMs;

    @Value("${esq.blinky-postern.service-times:true}")
    private boolean serviceTimes;

    @Bean(initMethod = "start", destroyMethod = "stop")
    public BizBusClient bizBusClient(ObjectProvider<Tracer> tracerProvider) {
        return new BizBusClient(bizTimeoutSeconds, bizMaxPending, bizSweepMs, tracerProvider);
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public ClaimsCache claimsCache() {
        required("esq.blinky-postern.oauth.claims-uri", claimsUri);
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, claimsConnectTimeoutMs)
                .responseTimeout(Duration.ofMillis(claimsTimeoutMs));
        WebClient webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        log.info("OAUTH | claimsUri={} cacheIdleMs={} connectTimeoutMs={} claimsTimeoutMs={}",
                claimsUri, claimsCacheIdleMs, claimsConnectTimeoutMs, claimsTimeoutMs);
        return new ClaimsCache(new WebClientUserClaimsClient(webClient, claimsUri), claimsCacheIdleMs);
    }

    @Bean(initMethod = "start")
    public EvictionListener evictionListener(ClaimsCache claimsCache) {
        return new EvictionListener(claimsCache);
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        required("esq.blinky-postern.jwk-set-uri", jwkSetUri);
        log.info("POSTERN | jwkSetUri={}", jwkSetUri);
        return NimbusReactiveJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }

    @Bean
    //xxx: the registry and the tracer exist only while observability is on -- absent, the meters do nothing
    public PosternSocketHandler posternSocketHandler(ReactiveJwtDecoder jwtDecoder, ClaimsCache claimsCache,
                                                     BizBusClient bizBusClient, ObjectMapper objectMapper,
                                                     ObjectProvider<MeterRegistry> registryProvider,
                                                     ObjectProvider<Tracer> tracerProvider) {
        log.info("POSTERN | socketPath={} appRole={} serviceTimes={}", socketPath, appRole, serviceTimes);
        PosternMeters meters = new PosternMeters(registryProvider.getIfAvailable(), tracerProvider.getIfAvailable());
        return new PosternSocketHandler(jwtDecoder, claimsCache, bizBusClient, new PosternFrames(objectMapper),
                appRole, meters, serviceTimes);
    }

    @Bean
    public HandlerMapping socketMapping(PosternSocketHandler posternSocketHandler) {
        Map<String, WebSocketHandler> map = Map.of(socketPath, posternSocketHandler);
        return new SimpleUrlHandlerMapping(map, -1);
    }

    @Bean
    public WebSocketHandlerAdapter webSocketHandlerAdapter() {
        return new WebSocketHandlerAdapter();
    }

    private static void required(String name, String value) {
        if (value == null || value.isBlank()) {
            log.error("POSTERN | {} is not set", name);
            throw new IllegalStateException(name + " is not set");
        }
    }
}
