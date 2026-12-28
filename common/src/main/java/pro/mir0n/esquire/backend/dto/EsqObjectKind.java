/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 02/28/2026 mir0n  address boolean field added
 * 04/06/2026 mir0n  isPathParentOnly(): true for admin kinds (30/32) -- ep_path equals parent org path, own PK not appended
 * 12/10/2026 mir0n  v2.0.5 -- acct removed; pathParentOnly read from the kinds file in place of the hardcoded
 *                   isPathParentOnly(); the biz family: declareBizFamily(), isBizFamilyDeclared(), inFamily() (by
 *                   identity), isEntity(), getFamily(), getBizFamily(); an element common does not know is a biz
 *                   family flag (setFamily(): true or false only, declared, one per kind, never org or usr);
 *                   getBizFamiliesAsFields() writes the declared families to the JSON
 * 12/13/2026 mir0n  v2.0.5 -- inFamily(biz): true for any biz family; declareBizFamily() refuses org, usr and biz;
 *                   isBizFamilyDeclared() replaced by getDeclaredBizFamilies(); @Schema description of childKinds:
 *                   for a folder, the kinds it lists
 * 12/19/2026 mir0n  v2.0.6 -- the @Schema example of listHeaders: [[name,Name], [desc,Description]]
 * 12/27/2026 mir0n  v2.0.7 -- listOnly (false), newAction (New), deleteAction (Delete)
 */

package pro.mir0n.esquire.backend.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import pro.mir0n.esquire.common.EsqConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Data
@Schema(
        name = "EsqObjectKind",
        description = "Esq Object Kind metadata"
)
@JacksonXmlRootElement(localName = "kind")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class EsqObjectKind {

    @Schema(
            description = "Object Kind ID", example = "1"
    )
    @JacksonXmlProperty(localName = "id")
    private int id =-1;

    @Schema(
            description = "Name of kind, in lower case", example = "system"
    )
    @JacksonXmlProperty(localName = "name")
    private String name;

    @Schema(
            description = "Verbal name of kind", example = "System"
    )
    @JacksonXmlProperty(localName = "title")
    private String title;

    @Schema(
            description = "Plural name, in lower case", example = "systems"
    )
    @JacksonXmlProperty(localName = "plural")
    private String plural = "";


    @Schema(
            description = "Description of kind", example = "Esquire system root"
    )
    @JacksonXmlProperty(localName = "desc")
    private String desc = "";

    @Schema(
            description = "Defines Organization kind", example = "true"
    )
    @JacksonXmlProperty(localName = "org")
    private boolean org = false;

    @Schema(
            description = "Defines User kind", example = "false"
    )
    @JacksonXmlProperty(localName = "usr")
    private boolean usr = false;

    @Schema(
            description = "Name of type icon", example = "img/system.ico"
    )
    @JacksonXmlProperty(localName = "icon")
    private String icon = "";

    @Schema(
            description = "Flags an entity, has details", example = "false"
    )
    @JacksonXmlProperty(localName = "detailed")
    private boolean detailed = false;

    @Schema(
            description = "Flags possible has children listed in details screen", example = "false"
    )
    @JacksonXmlProperty(localName = "childrenDetailed")
    private boolean childrenDetailed = false;

    @Schema(
            description = "Tree flags", example = "BTb"
    )
    @JacksonXmlProperty(localName = "treeFlags")
    private String treeFlags = "";

    @Schema(
            description = "List of heading columns for list view {column name, column header}", example = "[[name,Name], [desc,Description]]"
    )
    @JacksonXmlElementWrapper(localName = "listHeaders")
    @JacksonXmlProperty(localName = "column-header")
    private  List<EsqColumnHeaderDef> listHeaders = null;

    @Schema(
            description = "List of entity kinds can be created within the entity; for a folder, the kinds it lists", example = "[20]"
    )
    @JacksonXmlElementWrapper(localName = "childKinds") // Wrapper element for the list
    @JacksonXmlProperty(localName = "kind")
    private List<Integer> childKinds = null;

    @Schema(
            description = "List of entity commands", example = "[move,key]"
    )
    @JacksonXmlElementWrapper(localName = "commands") // Wrapper element for the list
    @JacksonXmlProperty(localName = "command")
    private List<String> commands = null;

    @JacksonXmlProperty(localName = "address")
    private boolean address = false;

    @Schema(
            description = "The entity's path is its parent's: its own key is not appended", example = "false"
    )
    @JacksonXmlProperty(localName = "pathParentOnly")
    private boolean pathParentOnly = false;

    @Schema(
            description = "The entity only lists its children: none is created in its list or deleted from it", example = "false"
    )
    @JacksonXmlProperty(localName = "listOnly")
    private boolean listOnly = false;

    @Schema(
            description = "Name of the menu action that creates an entity in the list", example = "New"
    )
    @JacksonXmlProperty(localName = "newAction")
    private String newAction = "New";

    @Schema(
            description = "Name of the menu action that deletes an entity from the list", example = "Delete"
    )
    @JacksonXmlProperty(localName = "deleteAction")
    private String deleteAction = "Delete";

    //xxx: an element common does not know (a domain's own) names the kind's biz family: one per kind at most, and
    // never with org or usr, and declared first (the kinds file lists them above the kinds). The declared ones are
    // written to the JSON for every kind, false by default. A family element must be true or false: any other
    // value fails the load, and so does an undeclared name
    @JsonIgnore
    private String bizFamily = null;

    private static final Set<String> bizFamilies = ConcurrentHashMap.newKeySet();

    //xxx: interned, so a declared name and bizFamily are the same object: getBizFamiliesAsFields compares by identity
    public static void declareBizFamily(String name) {
        String family = name.intern();
        if (family == EsqConstants.FAMILY_ORG || family == EsqConstants.FAMILY_USR
                || family == EsqConstants.FAMILY_BIZ) {
            throw new IllegalArgumentException("<" + name + "> is the framework's own name, not a biz family");
        }
        bizFamilies.add(family);
    }

    public static Set<String> getDeclaredBizFamilies() {
        return bizFamilies;
    }

    //xxx: identity on purpose: a caller passes a constant (EsqConstants.FAMILY_*, a domain's own), and setFamily
    // keeps the kinds file's name interned, so it is the same object as the constant
    public boolean inFamily(String name) {
        boolean ret = false;
        if (name != null) {
            if (name == EsqConstants.FAMILY_USR) {
                ret = usr;
            } else if (name == EsqConstants.FAMILY_ORG) {
                ret = org;
            } else if (name == EsqConstants.FAMILY_BIZ) {
                ret = bizFamily != null;
            } else {
                ret = name == bizFamily;
            }
        }
        return ret;
    }

    //xxx: an entity is a kind in a family (org, usr or a biz family): it lives in the tree, with an entity path
    @JsonIgnore
    public boolean isEntity() {
        return org || usr || bizFamily != null;
    }

    @JsonIgnore
    public String getFamily() {
        String ret = bizFamily;
        if (org) {
            ret = EsqConstants.FAMILY_ORG;
        } else if (usr) {
            ret = EsqConstants.FAMILY_USR;
        }
        return ret;
    }

    @JsonAnySetter
    public void setFamily(String name, Object value) {
        String text = String.valueOf(value).trim();
        if ("true".equalsIgnoreCase(text)) {
            //xxx: interned, so it is the same object as the domain's constant (a string literal is interned too) and
            // inFamily can compare by identity
            String family = name.intern();
            if (family == EsqConstants.FAMILY_ORG || family == EsqConstants.FAMILY_USR) {
                throw new IllegalArgumentException("kind " + id + ": <" + name + "> is the framework's own family,"
                        + " not a biz family");
            }
            if (!bizFamilies.contains(family)) {
                throw new IllegalArgumentException("kind " + id + ": <" + name + "> is not a declared biz family");
            }
            if (bizFamily != null) {
                throw new IllegalArgumentException("kind " + id + ": <" + name + "> is a second biz family, the"
                        + " kind already has <" + bizFamily + ">");
            }
            bizFamily = family;
        } else if (!"false".equalsIgnoreCase(text)) {
            throw new IllegalArgumentException("kind " + id + ": <" + name + "> is not a known element, and a"
                    + " family must be true or false, not '" + text + "'");
        }
    }

    @JsonAnyGetter
    public Map<String, Boolean> getBizFamiliesAsFields() {
        Map<String, Boolean> ret = new LinkedHashMap<>();
        //xxx: identity: bizFamilies holds interned names (declareBizFamily), and so does bizFamily (setFamily)
        for (String name : bizFamilies) {
            ret.put(name, name == bizFamily);
        }
        return ret;
    }

}
