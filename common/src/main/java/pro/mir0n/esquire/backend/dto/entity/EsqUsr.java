/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/27/2025  mir0n extend EsqEntity correctly
 * 01/14/2026 mir0n  email field added
 * 01/18/2026 mir0n  minor touch
 * 02/01/2026 mir0n List<String>> children replaced with List<EsqEntity>
 *                  "accounts" field does not require custom JsonAnyGetter anymore
 * 02/03/2026 mir0n accounts are things
 * 02/12/2026 mir0n use EsqObjectKind instead of EsqEntityKind
 * 02/13/2026 mir0n  use EsqEntityJpa for children
 * 02/28/2026 mir0n  person, addr, bizaddr subentity fields added
 *                   fillPerson/fillAddress/fillBizAddress implemented
 * 04/07/2026 mir0n  removed dead findKind() helper; removed debug println
 * 04/09/2026 mir0n  deleted @Schema example corrected: "false" -> "N"
 * 12/10/2026 mir0n  v2.0.5 -- accounts -> children (@JsonIgnore); getAttributesAsFields() writes the children under
 *                   the name of the kind's dictionary list field (findChildListField())
 */

package pro.mir0n.esquire.backend.dto.entity;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pro.mir0n.esquire.backend.dto.*;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.jpa.EsqNameValueJpa;
import pro.mir0n.esquire.backend.jpa.entity.EsqUsrJpa;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data //xxx:important
@Schema(
        name = "EsqUsr",
        description = "Holds User entity state, possible custom fields. Extends EsqEntity"
)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class EsqUsr extends EsqEntity {
    public EsqUsr() {
        super();
        children = new ArrayList<>();
    }
    @Schema(
            description = "Login Id", example = "pupkin"
    )
    private String loginId;

    @Schema(
            description = "Registration option", example = "individual"
    )
    private String registration;

    @Schema(
            description = "Deleted flag", example = "N"
    )
    private String deleted;

    @Schema(
            description = "Email address", example = "pupkin@example.com"
    )
    private String email;

    @JsonIgnore
    private List<EsqThing> children;

    @Schema(
            description = "Personal information"
    )
    private EsqThing person;

    @Schema(
            description = "Postal address"
    )
    private EsqThing addr;

    @Schema(
            description = "Biz address"
    )
    private EsqThing bizaddr;

    @JsonIgnore
    private List<EsqNameValue> customFields;

    @JsonAnyGetter
    public Map<String, Object> getAttributesAsFields() {
        // Converts List<Attribute> into a Map for serialization as fields
        Map<String, Object> allFields = new HashMap<>();
        if(customFields != null) {
            allFields.putAll(customFields.stream()
                    .collect(Collectors.toMap(EsqNameValue::getName, EsqNameValue::getValue)));
        }
        //xxx: the child nodes go out under the name the kind's dictionary gives its list field, not as "children"
        EsqEntityDictionary dict = EsqEntityDictionaryStorage.getInstance().get(getKind());
        if (dict != null) {
            String listField = dict.findChildListField();
            if (listField != null) {
                allFields.put(listField, children);
            }
        }
        return allFields;
    }


   @Override
    protected  void fillDetails(EsqEntityJpa jpa) {
        this.loginId = ((EsqUsrJpa)jpa).getLoginId();
        this.registration = ((EsqUsrJpa)jpa).getRegistration();
        this.deleted = ((EsqUsrJpa)jpa).getDeleted();
        this.email = ((EsqUsrJpa)jpa).getEmail();
    }

    @Override
    protected void fillCustom(List<EsqNameValueJpa> custom) {
        customFields = new ArrayList<>();
        for (EsqNameValueJpa customField : custom) {
            customFields.add(new EsqNameValue(customField.getName(), customField.getValue()));
        }
    }

    @Override
    protected void fillChildren(List<EsqEntityJpa> childNodes) {
        if (childNodes != null) {
            for (EsqEntityJpa node : childNodes) {
                EsqThing child = new EsqThing();
                child.setId(node.getId());
                child.setName(node.getName());
                child.setKind(node.getKind());
                children.add(child);
            }
        }
    }
    @Override
    protected void fillPerson(EsqEntityJpa person) {
        if (person != null) {
            EsqPerson psn = new EsqPerson();
            psn.fill(person);
            this.person = psn;
            System.out.println("fillPerson: this.person:"+ this.person);
        }
    }
    @Override
    protected void fillAddress(EsqEntityJpa address) {
        if (address != null) {
            EsqAddress a = new EsqAddress();
            a.fill(address);
            this.addr = a;
        }
    }
    @Override
    protected void fillBizAddress(EsqEntityJpa address) {
        if (address != null) {
            EsqAddress a = new EsqAddress();
            a.fill(address);
            this.bizaddr = a;
        }

    }

}

