package pro.mir0n.esquire.blinkyPostern.socket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.Disposable;
import reactor.core.Disposables;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PosternSessionTest {

    @Test
    @DisplayName("a correlation id already in flight is refused; untracked, it can be used again")
    void track() {
        PosternSession session = new PosternSession("s1", "mainadmin");
        Disposable first = Disposables.single();
        assertTrue(session.track("c-1", first));
        assertFalse(session.track("c-1", Disposables.single()));
        session.untrack("c-1", first);
        assertTrue(session.track("c-1", Disposables.single()));
    }

    @Test
    @DisplayName("closing drops the commands in flight, ends the frames, and nothing goes out after")
    void close() {
        PosternSession session = new PosternSession("s1", "mainadmin");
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
}
