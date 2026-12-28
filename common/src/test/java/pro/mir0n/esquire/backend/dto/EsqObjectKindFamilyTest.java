package pro.mir0n.esquire.backend.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.common.EsqConstants;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EsqObjectKindFamilyTest {

    private final XmlMapper xmlMapper = new XmlMapper();

    @BeforeAll
    static void declareFamilies() {
        EsqObjectKind.declareBizFamily("asset");
        EsqObjectKind.declareBizFamily("omnibus");
    }

    private EsqObjectKind read(String extra) throws Exception {
        String xml = "<kind><id>50</id><name>casset</name>" + extra + "</kind>";
        return xmlMapper.readValue(xml, EsqObjectKind.class);
    }

    @Test
    @DisplayName("a declared family element set true is the kind's biz family")
    void declaredFamily_isBizFamily() throws Exception {
        EsqObjectKind kind = read("<asset>true</asset><omnibus>false</omnibus>");

        assertThat(kind.inFamily("asset")).isTrue();
        assertThat(kind.inFamily("omnibus")).isFalse();
        assertThat(kind.inFamily("absent")).isFalse();
    }

    @Test
    @DisplayName("an undeclared family set true fails the load")
    void undeclaredFamily_fails() {
        assertThatThrownBy(() -> read("<somebody>true</somebody>"))
                .hasMessageContaining("not a declared biz family");
        assertThatThrownBy(() -> new EsqObjectKind().setFamily("somebody", "true"))
                .hasMessageContaining("not a declared biz family");
    }

    @Test
    @DisplayName("a second true family on one kind fails the load: a kind is in one family")
    void secondFamily_fails() {
        assertThatThrownBy(() -> read("<asset>true</asset><omnibus>true</omnibus>"))
                .hasMessageContaining("second biz family");
    }

    @Test
    @DisplayName("org and usr are the framework's own families, never a biz family")
    void frameworkFamily_asBizFamily_fails() {
        EsqObjectKind kind = new EsqObjectKind();
        assertThatThrownBy(() -> kind.setFamily("org", "true")).hasMessageContaining("framework's own family");
        assertThatThrownBy(() -> kind.setFamily("usr", "true")).hasMessageContaining("framework's own family");
    }

    @Test
    @DisplayName("an unknown element that is not true/false fails the load")
    void unknownNonBoolean_fails() {
        assertThatThrownBy(() -> read("<asset>yes</asset>"))
                .hasMessageContaining("<asset>");
        assertThatThrownBy(() -> read("<childKind><kind>20</kind></childKind>"))
                .hasMessageContaining("<childKind>");
    }

    @Test
    @DisplayName("listOnly, newAction and deleteAction are read from the file, and have defaults")
    void listActions_areFields() throws Exception {
        EsqObjectKind plain = read("");
        assertThat(plain.isListOnly()).isFalse();
        assertThat(plain.getNewAction()).isEqualTo("New");
        assertThat(plain.getDeleteAction()).isEqualTo("Delete");

        EsqObjectKind kind = read("<listOnly>true</listOnly><newAction>Add</newAction>"
                + "<deleteAction>Remove</deleteAction>");
        assertThat(kind.isListOnly()).isTrue();
        assertThat(kind.getNewAction()).isEqualTo("Add");
        assertThat(kind.getDeleteAction()).isEqualTo("Remove");
        assertThat(kind.isEntity()).isFalse();
    }

    @Test
    @DisplayName("pathParentOnly is a known element, not a biz family")
    void pathParentOnly_isField() throws Exception {
        EsqObjectKind kind = read("<pathParentOnly>true</pathParentOnly>");

        assertThat(kind.isPathParentOnly()).isTrue();
        assertThat(kind.getBizFamily()).isNull();
    }

    @Test
    @DisplayName("every declared biz family is written to JSON as a plain field, false by default")
    void declaredFamilies_writtenAsFields() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode assetJson = mapper.readTree(mapper.writeValueAsString(read("<asset>true</asset>")));
        JsonNode plainJson = mapper.readTree(mapper.writeValueAsString(read("")));

        assertThat(assetJson.get("asset").asBoolean()).isTrue();
        assertThat(assetJson.get("omnibus").asBoolean()).isFalse();
        assertThat(plainJson.get("asset").asBoolean()).isFalse();
        assertThat(assetJson.has("bizFamily")).isFalse();
        assertThat(assetJson.has("bizFamiliesAsFields")).isFalse();
    }

    @Test
    @DisplayName("a kind is an entity when it is in a family: org, usr or a biz family, and getFamily names it")
    void entity_isAKindInAFamily() throws Exception {
        assertThat(read("<asset>true</asset>").isEntity()).isTrue();
        assertThat(read("<org>true</org>").isEntity()).isTrue();
        assertThat(read("<usr>true</usr>").isEntity()).isTrue();
        assertThat(read("<asset>false</asset>").isEntity()).isFalse();
        assertThat(read("<asset>true</asset>").getFamily()).isSameAs("asset");
        assertThat(read("<org>true</org>").getFamily()).isSameAs(EsqConstants.FAMILY_ORG);
        assertThat(read("<usr>true</usr>").getFamily()).isSameAs(EsqConstants.FAMILY_USR);
        assertThat(read("<asset>false</asset>").getFamily()).isNull();
        ObjectMapper mapper = new ObjectMapper();
        assertThat(mapper.readTree(mapper.writeValueAsString(read("<org>true</org>"))).has("entity")).isFalse();
    }

    @Test
    @DisplayName("the native kinds file has no biz kind: a domain brings its own file")
    void kindsFile_nativeOnly() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        assertThat(EsqObjectKindStorage.getInstance().get(50).inFamily("asset"))
                .isFalse();
    }

    @Test
    @DisplayName("the kinds dictionary goes out in the kinds file shape: the declared families, then the kinds")
    void objectKinds_kindsFileShape() throws Exception {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode json = mapper.readTree(mapper.writeValueAsString(EsqObjectKindStorage.getInstance().getObjectKinds()));

        assertThat(json.get("bizFamilies").isArray()).isTrue();
        assertThat(mapper.convertValue(json.get("bizFamilies"), String[].class)).contains("asset");
        assertThat(json.get("kinds").isArray()).isTrue();
        assertThat(json.get("kinds").size()).isGreaterThan(0);
    }

    @Test
    @DisplayName("org, usr and biz are the framework's names: the kinds file cannot declare them")
    void reservedNames_cannotBeDeclared() {
        for (String name : new String[]{"org", "usr", "biz"}) {
            assertThatThrownBy(() -> EsqObjectKind.declareBizFamily(name))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("<" + name + ">");
        }
    }
}
