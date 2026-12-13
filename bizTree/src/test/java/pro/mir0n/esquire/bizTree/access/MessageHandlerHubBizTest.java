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
    @DisplayName("a family the module owns: create, move and delete reach the cache")
    void ownedFamily_isHandled() {
        IEsqBiz biz = new EsqBizMock() {
            @Override
            public boolean ownsFamily(String family) {
                return FAMILY.equals(family);
            }
        };
        dispatch(biz, BusConstants.EVENT_CREATE);
        dispatch(biz, BusConstants.EVENT_UPDATE_PATH);
        dispatch(biz, BusConstants.EVENT_DELETE);

        verify(repo).insertBizNode(100L, KIND, "L", "d", 10L, "1.2.10.", 2);
        verify(repo).moveBizNode(100L, KIND, "1.2.10.");
        verify(repo).deleteNodes("100");
    }

    @Test
    @DisplayName("the mock: the event is skipped")
    void mock_isSkipped() {
        dispatch(new EsqBizMock(), BusConstants.EVENT_CREATE);
        verifyNoInteractions(repo);
    }
}
