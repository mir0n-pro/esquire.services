/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- bizFamilies (<bizFamilies><family>), each declared as the list is read
 */

package pro.mir0n.esquire.backend.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

//import java.lang.foreign.SymbolLookup;
import java.util.ArrayList;
import java.util.List;

@Schema(
        name = "EsqObjectKinds",
        description = "List of Object Kinds"
)
@Data @Getter @Setter
@JacksonXmlRootElement(localName = "object-kinds")
public class EsqObjectKinds {
    @Schema(
            description = "The biz families a kind may be in, declared above the kinds"
    )
    @JacksonXmlElementWrapper(localName = "bizFamilies")
    @JacksonXmlProperty(localName = "family")
    private List<String> bizFamilies = new ArrayList<>();

    @Schema(
            description = "List of object kinds"
    )

    @JacksonXmlElementWrapper(localName = "kinds") // Wrapper element for the list
    @JacksonXmlProperty(localName = "kind")
    private List<EsqObjectKind> kinds = new ArrayList<>();

    //xxx: declared as soon as the list is read, before the kinds below it: each kind's family is checked against it
    public void setBizFamilies(List<String> bizFamilies) {
        this.bizFamilies = bizFamilies;
        for (String name : bizFamilies) {
            EsqObjectKind.declareBizFamily(name);
        }
    }

};



