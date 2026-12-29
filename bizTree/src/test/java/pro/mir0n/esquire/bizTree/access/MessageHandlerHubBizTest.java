package pro.mir0n.esquire.bizTree.access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.messaging.BusConstants;

import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class MessageHandlerHubBizTest {

    private static final String FAMILY = "leaf";
    private static final int    KIND   = 970;

    private static final JsonNode BODY = new ObjectMapper().valueToTree(
            Map.of("parentId", "10", "path", "1.2.10.", "name", "L", "desc", "d", "status", "L"));

    private IBizTreeCacheRepository repo;

    @BeforeAll
    static void seedKindStorage() {
        EsqObjectKind.declareBizFamily(FAMILY);
        EsqObjectKind leaf = new EsqObjectKind();
        leaf.setId(KIND);
        leaf.setFamily(FAMILY, "true");
        EsqObjectKindStorage.getInstance().init(leaf);
    }

    @AfterEach
    void stopBiz() {
        BizLogic.getInstance().stop();
    }

    @BeforeEach
    void setUp() {
        repo = mock(IBizTreeCacheRepository.class);
    }

    private void dispatch(IEsqBiz biz, String eventType) {
        BizLogic.getInstance().start(biz);
        new MessageHandlerHub(repo).dispatch(eventType, "100", KIND, BODY, null);
    }

    @Test
    @DisplayName("a family the module owns: create, update, move and delete reach the cache")
    void ownedFamily_isHandled() {
        IEsqBiz biz = new EsqBizMock() {
            @Override
            public boolean ownsFamily(String family) {
                return FAMILY.equals(family);
            }

            @Override
            public int encodeStatus(int kind, String status) {
                return kind == KIND && "L".equals(status) ? 7 : STATUS_OK;
            }
        };
        dispatch(biz, BusConstants.EVENT_CREATE);
        dispatch(biz, BusConstants.EVENT_UPDATE);
        dispatch(biz, BusConstants.EVENT_UPDATE_PATH);
        dispatch(biz, BusConstants.EVENT_DELETE);

        verify(repo).insertBizNode(100L, KIND, "L", "d", 10L, "1.2.10.", 7);
        verify(repo).updateNode(100L, "L", "d", 7);
        verify(repo).moveBizNode(100L, KIND, "1.2.10.");
        verify(repo).deleteNodes("100");
    }

    @Test
    @DisplayName("one shortcut, on the mock too: create adds it, delete drops it, and the entity's change numbers are not touched")
    void shortcut_isHandled() {
        EsqObjectKind link = new EsqObjectKind();
        link.setId(35);
        link.setUsr(true);
        EsqObjectKindStorage.getInstance().init(link);
        BizLogic.getInstance().start(new EsqBizMock());

        MessageHandlerHub hub = new MessageHandlerHub(repo);
        hub.dispatch(BusConstants.EVENT_CREATE, "100~10", 35, BODY, 5L);
        hub.dispatch(BusConstants.EVENT_DELETE, "100~10", 35, BODY, 5L);
        hub.dispatch(BusConstants.EVENT_UPDATE, "100~10", 35, BODY, 5L);

        verify(repo).insertLinkNode("100", "10", 35);
        verify(repo).deleteNodes("100~10");
        verifyNoMoreInteractions(repo);
    }

    @Test
    @DisplayName("the mock: the event is skipped")
    void mock_isSkipped() {
        dispatch(new EsqBizMock(), BusConstants.EVENT_CREATE);
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("a user: the deleted flag becomes the number of the module's default, on create and on update")
    void user_deletedFlag_isEncoded() {
        EsqObjectKind usr = new EsqObjectKind();
        usr.setId(34);
        usr.setUsr(true);
        EsqObjectKindStorage.getInstance().init(usr);
        JsonNode body = new ObjectMapper().valueToTree(
                Map.of("parentId", "2", "path", "1.2.10.", "name", "U", "desc", "d", "deleted", "Y"));
        BizLogic.getInstance().start(new EsqBizMock());

        MessageHandlerHub hub = new MessageHandlerHub(repo);
        hub.dispatch(BusConstants.EVENT_CREATE, "10", 34, body, null);
        hub.dispatch(BusConstants.EVENT_UPDATE, "10", 34, body, null);

        verify(repo).insertUsrNode(10L, 34, "U", "d", 2L, "1.2.10.", 1);
        verify(repo).updateNode(10L, "U", "d", 1);
    }
}
