/*
 *  Esquire frameworks (tm)
 *  enyMan service -- tests
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 */
package pro.mir0n.esquire.enyMan.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.dto.EsqEntityDictionary;
import pro.mir0n.esquire.backend.dto.EsqEntityField;
import pro.mir0n.esquire.backend.dto.EsqEntityLayer;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.backend.service.EsqRequestContext;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.enyMan.jpa.EsqBizPathRepository;
import pro.mir0n.esquire.enyMan.service.impl.BizService;
import pro.mir0n.messaging.bridge.ICommitBridge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** The name of a new biz entity: the caller's when the dictionary lets the caller write it, else made here. */
class BizServiceTest {

    private static final int KIND = 990;

    private EsqEntityJpa inserted;
    private BizService service;

    private static class RowJpa extends EsqEntityJpa {
    }

    @BeforeEach
    void setUp() {
        EsqObjectKindStorage.getInstance().init(
            new EsqObjectKind(KIND, "thing", "Thing", "things", "A thing",
                false, false, "", false, false, "", null, null, null, false, true, false, "New", "Delete", "thing"));
        BizLogic.getInstance().start(new EsqBizMock() {
            @Override
            public boolean ownsFamily(String family) {
                return true;
            }

            @Override
            public EsqEntityJpa createEntityJpa(int kind) {
                EsqEntityJpa ret = new RowJpa();
                ret.setKind(kind);
                return ret;
            }

            @Override
            public void insert(EsqEntityJpa entity, String uid, String correlationId, String requestId) {
                inserted = entity;
            }
        });
        EsqBizPathRepository paths = Mockito.mock(EsqBizPathRepository.class);
        when(paths.bizPath("2", "1.")).thenReturn("1.2.");
        TransactionTemplate transaction = Mockito.mock(TransactionTemplate.class);
        when(transaction.execute(any())).thenAnswer(call ->
                ((TransactionCallback<?>) call.getArgument(0)).doInTransaction(null));
        service = new BizService(null, paths, transaction, Mockito.mock(EntityManager.class), Mockito.mock(ICommitBridge.class));
        EsqContextHolder.set(new EsqRequestContext(null, "req-test", "99", "1.", List.of()));
    }

    @AfterEach
    void tearDown() {
        EsqContextHolder.clear();
        BizLogic.getInstance().stop();
    }

    private Map<String, Object> create(int readwrite) {
        EsqEntityField name = new EsqEntityField();
        name.setName("name");
        name.setType("string");
        name.setReadwrite(readwrite);
        EsqEntityLayer layer = new EsqEntityLayer();
        layer.setLayer(1);
        layer.setTitle("Generic");
        layer.setFields(List.of(name));
        EsqEntityDictionary dictionary = new EsqEntityDictionary();
        dictionary.setKind(KIND);
        dictionary.getLayers().add(layer);
        EsqEntityDictionaryStorage.getInstance().init(dictionary);

        Map<String, Object> ret = new HashMap<>(Map.of("name", "typed"));
        service.esquireCommandNew(KIND, "2", "new", ret);
        return ret;
    }

    @Test
    @DisplayName("a name the caller may write is kept, in the row and in the event")
    void writableName_kept() {
        Map<String, Object> fields = create(3);

        assertThat(inserted.getName()).isEqualTo("typed");
        assertThat(fields).containsEntry("name", "typed").containsEntry("path", "1.2.");
    }

    @Test
    @DisplayName("a read-only name is made here: the first letter of the kind and the id")
    void readOnlyName_made() {
        Map<String, Object> fields = create(1);

        assertThat(inserted.getName()).isEqualTo("T" + inserted.getId());
        assertThat(fields).containsEntry("name", inserted.getName());
    }
}
