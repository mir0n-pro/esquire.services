package pro.mir0n.esquire.blinkyPostern.socket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.Disposable;
import reactor.core.Disposables;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PosternSessionTest {

    @Test
    @DisplayName("expiry: a later expiry replaces the timer; an earlier one, checked late, is disposed and the "
            + "later one holds")
    void laterExpiryHolds() {
        PosternSession session = new PosternSession("s1", "mainadmin", 0);
        Instant first = Instant.parse("2030-01-01T00:00:00Z");
        Disposable firstTimer = Disposables.single();
        Disposable laterTimer = Disposables.single();
        Disposable earlierTimer = Disposables.single();
        assertEquals(first, session.expireWith(first, firstTimer));
        assertEquals(first.plusSeconds(300), session.expireWith(first.plusSeconds(300), laterTimer));
        assertTrue(firstTimer.isDisposed());
        assertEquals(first.plusSeconds(300), session.expireWith(first.plusSeconds(100), earlierTimer));
        assertTrue(earlierTimer.isDisposed());
        assertFalse(laterTimer.isDisposed());
    }

    @Test
    @DisplayName("a correlation id already in flight is refused; untracked, it can be used again")
    void track() {
        PosternSession session = new PosternSession("s1", "mainadmin", 0);
        Disposable first = Disposables.single();
        assertTrue(session.track("c-1", first));
        assertFalse(session.track("c-1", Disposables.single()));
        session.untrack("c-1", first);
        assertTrue(session.track("c-1", Disposables.single()));
    }

    @Test
    @DisplayName("closing drops the commands in flight, ends the frames, and nothing goes out after")
    void close() {
        PosternSession session = new PosternSession("s1", "mainadmin", 0);
        Disposable a = Disposables.single();
        Disposable b = Disposables.single();
        session.track("c-1", a);
        session.track("c-2", b);
        session.emit("one");
        session.close();
        session.emit("two");
        assertTrue(a.isDisposed());
        assertTrue(b.isDisposed());
        assertEquals(0, session.inFlightCount());
        List<String> frames = session.frames().collectList().block(Duration.ofSeconds(2));
        assertEquals(List.of("one"), frames);
    }

    @Test
    @DisplayName("limit: places on the bus go to held commands oldest first; a closed socket drops the held ones")
    void limitOrder() {
        PosternSession session = new PosternSession("s1", "mainadmin", 1);
        List<String> started = new ArrayList<>();
        assertTrue(session.admit());
        assertFalse(session.admit());
        Runnable second = () -> started.add("second");
        Runnable third = () -> started.add("third");
        session.hold(second);
        session.hold(third);
        session.release();
        assertEquals(List.of("second"), started);
        session.close();
        session.release();
        assertEquals(List.of("second"), started, "a closed socket starts nothing more");
        assertEquals(0, session.heldCount());
    }
}
