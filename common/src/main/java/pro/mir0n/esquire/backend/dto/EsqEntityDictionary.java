/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 02/01/2026 mir0n removed @AllArgsConstructor
 * 03/06/2026 mir0n findField() and fillKindFieldLayer() methods added; @Slf4j added
 * 03/08/2026 mir0n  fillKindFieldLayer(): setLayerTitle() called to populate layer title context
 * 03/10/2026 mir0n  fillKindFieldLayer() renamed: the leading K of the name had been a Cyrillic letter, now ASCII K
 * 06/27/2026 mir0n  completed field made volatile -- AEnyManService double-checks it OUTSIDE the lock, so the warm
 *                   fast-path read must see the completing thread's merged layers (happens-before)
 * 12/10/2026 mir0n  v2.0.5 -- findChildListField(): the name of the first tab-ikn-list field, null when none
 */

package pro.mir0n.esquire.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.extern.slf4j.Slf4j;

//import java.lang.foreign.SymbolLookup;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Schema(
        name = "dictionary",
        description = "Entity dictionary"
)
@Slf4j
@Data @Getter @Setter @NoArgsConstructor
@JacksonXmlRootElement(localName = "dictionary")
@JsonIgnoreProperties({"completed"})
public class EsqEntityDictionary {
    // not transportable

    // volatile: lazy completion (AEnyManService.completedDictionary) double-checks this flag outside the lock,
    // so the fast-path read must see the completing thread's writes (the merged layers) via happens-before.
    private volatile boolean completed = false;

    @Schema(
            description = "Entity Kind", example = "1"
    )
    private Integer kind = 0;

    @Schema(
            description = "List of layers"
    )
    @JacksonXmlElementWrapper(localName = "layers") // Wrapper element for the list
    @JacksonXmlProperty(localName = "layer")
    private List<EsqEntityLayer> layers = new ArrayList<>();

    public void sortLayers() {
         layers.sort(Comparator.comparing(EsqEntityLayer::getLayer));
     }

    public EsqEntityLayer findLayer(Integer id) {
        EsqEntityLayer ret = null;
        for (EsqEntityLayer layer : layers) {
            if (layer.getLayer().equals(id)) {
                ret =  layer;
                break;
            }
        }
        return ret;
    }
    public EsqEntityField findField( String name) {
        EsqEntityField ret = null;
        for (EsqEntityLayer layer : getLayers()) {
            if (layer.getFields() != null) {
                for (EsqEntityField f : layer.getFields()) {
                    if (name.equals(f.getName())) {
                        ret = f;
                        break;
                    }
                }
            }
            if (ret != null) {
                break;
            }
        }
        return ret;
    }

    //xxx: a kind's child nodes are shown under its first tab-ikn-list field: the dictionary names that field
    public String findChildListField() {
        String ret = null;
        for (EsqEntityLayer layer : getLayers()) {
            if (layer.getFields() != null) {
                for (EsqEntityField f : layer.getFields()) {
                    if ("tab-ikn-list".equals(f.getType())) {
                        ret = f.getName();
                        break;
                    }
                }
            }
            if (ret != null) {
                break;
            }
        }
        return ret;
    }

    public EsqEntityKindFieldLayer fillKindFieldLayer(String name,EsqEntityKindFieldLayer given) {
        EsqEntityKindFieldLayer ret = given;
        if (ret == null) {
            ret = new EsqEntityKindFieldLayer();
        } else {
            //given.setEntityKind(0);
            given.setField(null);
            //given.setLayer(0);
        }
        for (EsqEntityLayer layer : getLayers()) {
            if (layer.getFields() != null) {
                for (EsqEntityField f : layer.getFields()) {
                    if (name.equals(f.getName())) {
                        ret.setEntityKind(getKind());
                        ret.setLayer(layer.getLayer());
                        ret.setField(f);
                        ret.setLayerTitle(layer.getTitle());
                        break;
                    }
                }
            }
            if (ret.getField() != null) {
                break;
            }
        }
        return ret;
    }
}



