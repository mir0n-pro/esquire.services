package pro.mir0n.esquire.backend.dto.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.dto.EsqEntityDictionary;
import pro.mir0n.esquire.backend.dto.EsqEntityField;
import pro.mir0n.esquire.backend.dto.EsqEntityLayer;
import pro.mir0n.esquire.backend.dto.EsqThing;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EsqUsrChildListTest {

    private static final int KIND_WITH_LIST = 9034;
    private static final int KIND_WITHOUT_DICT = 9036;

    @BeforeAll
    static void dictionary() {
        EsqEntityField list = new EsqEntityField();
        list.setName("accounts");
        list.setType("tab-ikn-list");
        EsqEntityLayer layer = new EsqEntityLayer();
        layer.setLayer(6);
        layer.setTitle("Accounts");
        layer.setFields(List.of(list));
        EsqEntityDictionary dict = new EsqEntityDictionary();
        dict.setKind(KIND_WITH_LIST);
        dict.getLayers().add(layer);
        EsqEntityDictionaryStorage.getInstance().init(dict);
    }

    private static EsqUsr usrWithOneChild(int kind) {
        EsqUsr ret = new EsqUsr();
        ret.setKind(kind);
        EsqThing child = new EsqThing();
        child.setId("77");
        child.setName("acct-77");
        child.setKind(50);
        ret.getChildren().add(child);
        return ret;
    }

    @Test
    @DisplayName("the child nodes go out under the dictionary's list field name, never as children")
    void childList_underDictionaryName() throws Exception {
        JsonNode json = new ObjectMapper().valueToTree(usrWithOneChild(KIND_WITH_LIST));
        assertThat(json.has("children")).isFalse();
        assertThat(json.get("accounts").size()).isEqualTo(1);
        assertThat(json.get("accounts").get(0).get("id").asText()).isEqualTo("77");
    }

    @Test
    @DisplayName("a kind with no dictionary writes no child list")
    void childList_noDictionary() throws Exception {
        JsonNode json = new ObjectMapper().valueToTree(usrWithOneChild(KIND_WITHOUT_DICT));
        assertThat(json.has("children")).isFalse();
        assertThat(json.has("accounts")).isFalse();
    }
}
