package pro.mir0n.esquire.bizTree.cache;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BizTreeFoldersTest {

    private static final String FAMILY = "leaf";
    private static final int    PARENT = 934;

    private final Logger                      logger = (Logger) LoggerFactory.getLogger(BizTreeFolders.class);
    private final ListAppender<ILoggingEvent> logged = new ListAppender<>();

    private final IEsqBiz biz = new EsqBizMock() {
        @Override
        public boolean ownsFamily(String family) {
            return FAMILY.equals(family);
        }
    };

    @BeforeEach
    void setUp() {
        EsqObjectKind.declareBizFamily(FAMILY);
        kind(950, FAMILY, null);
        kind(951, FAMILY, null);
        kind(PARENT, "usr", List.of(950));
        logged.start();
        logger.addAppender(logged);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logged);
        kind(14, null, null);
        kind(PARENT, null, null);
    }

    private static void kind(int id, String family, List<Integer> childKinds) {
        EsqObjectKind ret = new EsqObjectKind();
        ret.setId(id);
        ret.setChildKinds(childKinds);
        if (FAMILY.equals(family)) {
            ret.setFamily(FAMILY, "true");
        } else if (family != null) {
            ret.setUsr(true);
        }
        EsqObjectKindStorage.getInstance().init(ret);
    }

    private List<String> warnings() {
        return logged.list.stream().filter(e -> e.getLevel() == Level.WARN).map(ILoggingEvent::getFormattedMessage).toList();
    }

    @Test
    @DisplayName("a folder that lists the shortcut kind: found, no warning")
    void shortcutKindListed() {
        kind(14, null, List.of(951));

        assertThat(new BizTreeFolders(biz).folderKindFor(950)).isEqualTo(14);
        assertThat(warnings()).isEmpty();
    }

    @Test
    @DisplayName("a folder that lists the entity kind by mistake: no shortcut, and a warning names both kinds")
    void entityKindListedByMistake() {
        kind(14, null, List.of(950));

        assertThat(new BizTreeFolders(biz).folderKindFor(950)).isNull();
        assertThat(warnings()).singleElement().asString().contains("950").contains("951");
    }
}
