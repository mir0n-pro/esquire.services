package pro.mir0n.esquire.backend.security.claims;

import io.micrometer.tracing.Span;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClaimsCacheTest {

    private static final Duration WAIT = Duration.ofSeconds(2);
    private static final String METER = "esq.biz.test.oauth.total";
    private static final EsqUserClaims ADMIN =
            new EsqUserClaims("mainadmin", "5", "1.", List.of("SUPERVIZOR", "BLINKY"), 1L);

    private static class CountingClient implements IUserClaimsClient {
        private final AtomicInteger calls = new AtomicInteger();
        private final Mono<EsqUserClaims> answer;
        private volatile String askedFor;

        CountingClient(Mono<EsqUserClaims> answer) {
            this.answer = answer;
        }

        @Override
        public Mono<EsqUserClaims> fetch(String loginId, Span span) {
            calls.incrementAndGet();
            askedFor = loginId;
            return answer;
        }
    }

    @Test
    @DisplayName("cache: a miss asks keySmith once, the next request is a hit and asks nothing")
    void cache_missThenHit() {
        CountingClient client = new CountingClient(Mono.just(ADMIN));
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);

        assertThat(cache.claimsOf("mainadmin", null).block(WAIT)).isEqualTo(ADMIN);
        assertThat(cache.claimsOf("mainadmin", null).block(WAIT)).isEqualTo(ADMIN);
        assertThat(client.calls.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("cache: the login id goes in lower case -- one user whatever the token's case, keySmith asked in lower case")
    void cache_loginIdLowerCase() {
        CountingClient client = new CountingClient(Mono.just(ADMIN));
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);

        cache.claimsOf("Esq-Hauberk@mir0n.pro", null).block(WAIT);
        cache.claimsOf("esq-hauberk@mir0n.pro", null).block(WAIT);
        assertThat(client.calls.get()).isEqualTo(1);
        assertThat(client.askedFor).isEqualTo("esq-hauberk@mir0n.pro");
        assertThat(cache.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("cache: evict by uid removes the user, so the next request asks keySmith again")
    void cache_evict() {
        CountingClient client = new CountingClient(Mono.just(ADMIN));
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);

        cache.claimsOf("mainadmin", null).block(WAIT);
        cache.evict("5");
        assertThat(cache.size()).isZero();
        cache.claimsOf("mainadmin", null).block(WAIT);
        assertThat(client.calls.get()).isEqualTo(2);
    }

    @Test
    @DisplayName("cache: evict by uid removes the user under every login id it is held by, and no one else")
    void cache_evictByUidScans() {
        EsqUserClaims other = new EsqUserClaims("teller", "9", "1.3.", List.of("BLINKY"), 1L);
        IUserClaimsClient client = (loginId, span) -> Mono.just("teller".equals(loginId) ? other : ADMIN);
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);
        cache.claimsOf("mainadmin", null).block(WAIT);
        cache.claimsOf("main.admin@mir0n.pro", null).block(WAIT);
        cache.claimsOf("teller", null).block(WAIT);
        assertThat(cache.size()).isEqualTo(3);

        cache.evict("5");

        assertThat(cache.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("cache: a failed lookup is not cached -- the next request asks again")
    void cache_failureNotStored() {
        CountingClient client = new CountingClient(Mono.error(new BadCredentialsException("none")));
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);

        assertThatThrownBy(() -> cache.claimsOf("nobody", null).block(WAIT)).isInstanceOf(BadCredentialsException.class);
        assertThat(cache.size()).isZero();
        assertThatThrownBy(() -> cache.claimsOf("nobody", null).block(WAIT)).isInstanceOf(BadCredentialsException.class);
        assertThat(client.calls.get()).isEqualTo(2);
    }

    @Test
    @DisplayName("cache: an answer asked for before an eviction is not stored -- keySmith is asked again")
    void cache_evictedWhileAsked() {
        EsqUserClaims moved = new EsqUserClaims("mainadmin", "5", "1.2.", List.of("SUPERVIZOR", "BLINKY"), 1L);
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<ClaimsCache> holder = new AtomicReference<>();
        IUserClaimsClient client = (loginId, span) -> Mono.fromCallable(() -> {
            EsqUserClaims ret = moved;
            if (calls.incrementAndGet() == 1) {
                holder.get().evict("5");
                ret = ADMIN;
            }
            return ret;
        });
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);
        holder.set(cache);

        assertThat(cache.claimsOf("mainadmin", null).block(WAIT)).isEqualTo(moved);
        assertThat(calls.get()).isEqualTo(2);
        assertThat(cache.claimsOf("mainadmin", null).block(WAIT)).isEqualTo(moved);
        assertThat(calls.get()).isEqualTo(2);
    }

    @Test
    @DisplayName("listener: an access-profile DELETE evicts the uid; any other event is ignored")
    void listener_evicts() {
        CountingClient client = new CountingClient(Mono.just(ADMIN));
        ClaimsCache cache = new ClaimsCache(client, 60_000L, METER);
        EvictionListener listener = new EvictionListener(cache);
        cache.claimsOf("mainadmin", null).block(WAIT);

        listener.onEvent(new RodEvent(RodEvent.Op.UPDATE, EsqConstants.KIND_ACCESS_PROFILE, "5", null, null,
                0L, null, null, null, null, BusConstants.MSG_TYPE_ENTITY_BROADCASTS, Map.of()));
        assertThat(cache.size()).isEqualTo(1);
        listener.onEvent(new RodEvent(RodEvent.Op.DELETE, EsqConstants.KIND_ACCESS_PROFILE, "5", null, null,
                0L, null, null, null, null, BusConstants.MSG_TYPE_ENTITY_BROADCASTS, Map.of()));
        assertThat(cache.size()).isZero();
    }
}
