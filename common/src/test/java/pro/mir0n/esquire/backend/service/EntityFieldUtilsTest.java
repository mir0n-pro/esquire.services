package pro.mir0n.esquire.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.dto.EsqEntityDictionary;
import pro.mir0n.esquire.backend.dto.EsqEntityField;
import pro.mir0n.esquire.backend.dto.EsqEntityLayer;
import lombok.Getter;
import lombok.Setter;
import pro.mir0n.esquire.backend.error.InvalidValueException;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EntityFieldUtilsTest {

    @Getter @Setter
    public static class SampleJpa extends EsqEntityJpa {
        private String status;
        private String ccy;
    }

    private EsqEntityLayer layer;

    private EsqEntityField field(String name, String nullable, String defaultValue) {
        EsqEntityField ret = new EsqEntityField();
        ret.setName(name);
        ret.setNullable(nullable);
        ret.setDefaultValue(defaultValue);
        return ret;
    }

    @BeforeEach
    void setUp() {
        layer = new EsqEntityLayer();
        layer.setLayer(1);
        layer.setTitle("Generic");
        layer.setFields(new ArrayList<>());
    }

    // ---- enforceDefaults: non-nullable field, null on entity -> default applied ----

    @Test
    @DisplayName("enforceDefaults: non-nullable field, null on entity -> default applied")
    void enforceDefaults_nonNullable_nullOnEntity_appliesDefault() {
        layer.getFields().add(field("status", "N", "O"));
        SampleJpa asset = new SampleJpa();
        asset.setStatus(null);

        EntityFieldUtils.enforceDefaults(layer, asset);

        assertThat(asset.getStatus()).isEqualTo("O");
    }

    // ---- enforceDefaults: non-nullable field, already set -> not overwritten ----

    @Test
    @DisplayName("enforceDefaults: non-nullable field, already set -> not overwritten")
    void enforceDefaults_nonNullable_alreadySet_doesNotOverwrite() {
        layer.getFields().add(field("status", "N", "O"));
        SampleJpa asset = new SampleJpa();
        asset.setStatus("C");

        EntityFieldUtils.enforceDefaults(layer, asset);

        assertThat(asset.getStatus()).isEqualTo("C");
    }

    // ---- enforceDefaults: nullable field, null on entity -> not touched ----

    @Test
    @DisplayName("enforceDefaults: nullable field, null on entity -> not touched")
    void enforceDefaults_nullable_nullOnEntity_doesNotApply() {
        layer.getFields().add(field("ccy", "Y", "USD"));
        SampleJpa asset = new SampleJpa();
        asset.setCcy(null);

        EntityFieldUtils.enforceDefaults(layer, asset);

        assertThat(asset.getCcy()).isNull();
    }

    // ---- enforceDefaults: non-nullable, no defaultValue -> not touched ----

    @Test
    @DisplayName("enforceDefaults: non-nullable field with no defaultValue -> not touched")
    void enforceDefaults_nonNullable_noDefault_doesNotApply() {
        layer.getFields().add(field("ccy", "N", null));
        SampleJpa asset = new SampleJpa();
        asset.setCcy(null);

        EntityFieldUtils.enforceDefaults(layer, asset);

        assertThat(asset.getCcy()).isNull();
    }

    // ---- enforceDefaults: null layer -> no exception ----

    @Test
    @DisplayName("enforceDefaults: null layer -> no exception")
    void enforceDefaults_nullLayer_noException() {
        SampleJpa asset = new SampleJpa();
        assertThatCode(() -> EntityFieldUtils.enforceDefaults(null, asset)).doesNotThrowAnyException();
    }

    // ---- enforceDefaults: null entity -> no exception ----

    @Test
    @DisplayName("enforceDefaults: null entity -> no exception")
    void enforceDefaults_nullEntity_noException() {
        layer.getFields().add(field("status", "N", "O"));
        assertThatCode(() -> EntityFieldUtils.enforceDefaults(layer, null)).doesNotThrowAnyException();
    }

    // ---- enforceDefaults: unknown field name (no matching property) -> silently skipped ----

    @Test
    @DisplayName("enforceDefaults: unknown field name on entity -> silently skipped")
    void enforceDefaults_unknownField_silentlySkipped() {
        layer.getFields().add(field("nonExistentField", "N", "X"));
        SampleJpa asset = new SampleJpa();
        assertThatCode(() -> EntityFieldUtils.enforceDefaults(layer, asset)).doesNotThrowAnyException();
    }

    // ---- requireFields: a create without a required field ----

    private static final int KIND = 9060;

    private void dictionary(EsqEntityField field, Integer readwrite) {
        field.setType("string");
        field.setLabel("Price");
        field.setReadwrite(readwrite);
        layer.getFields().add(field);
        EsqEntityDictionary dict = new EsqEntityDictionary();
        dict.setKind(KIND);
        dict.getLayers().add(layer);
        EsqEntityDictionaryStorage.getInstance().init(dict);
    }

    @Test
    @DisplayName("requireFields: a required field that is not sent -> InvalidValueException, value is required")
    void requireFields_missing_throws() {
        dictionary(field("price", "N", null), 3);

        assertThatThrownBy(() -> EntityFieldUtils.requireFields(KIND, new HashMap<>(), 0))
                .isInstanceOf(InvalidValueException.class).hasMessageContaining("value is required");
        assertThatThrownBy(() -> EntityFieldUtils.requireFields(KIND, null, 0))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    @DisplayName("requireFields: a required field that is sent -> passes")
    void requireFields_sent_passes() {
        dictionary(field("price", "N", null), 3);

        assertThatCode(() -> EntityFieldUtils.requireFields(KIND, Map.of("price", 5), 0)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("requireFields: a default, an optional or a read-only field is not asked for")
    void requireFields_notRequired_passes() {
        dictionary(field("status", "N", "O"), 3);
        dictionary(field("desc", "Y", null), 3);
        dictionary(field("balance", "N", null), 1);

        assertThatCode(() -> EntityFieldUtils.requireFields(KIND, new HashMap<>(), 0)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("requireFields: a kind without a dictionary -> passes")
    void requireFields_noDictionary_passes() {
        assertThatCode(() -> EntityFieldUtils.requireFields(9999, new HashMap<>(), 0)).doesNotThrowAnyException();
    }
}
