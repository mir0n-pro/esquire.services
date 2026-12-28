/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: one entity of a biz module as the tree cache reads it: id, kind, name, desc,
 *                   parentId, path, status, changeNo, pathChangeNo
 * 12/27/2026 mir0n  v2.0.7 -- isShortcut(): the node is a shortcut under its parent to an entity that is in the tree
 *                   already; false by default
 */

package pro.mir0n.esquire.backend.biz;

/**
 * One entity of a biz module as the tree cache loads it, or a shortcut to an entity that is in the tree already.
 */
public interface IEsqBizNode {

    String getId();

    Integer getKind();

    String getName();

    String getDesc();

    String getParentId();

    String getPath();

    /** The status letter of the row. */
    String getStatus();

    Long getChangeNo();

    Long getPathChangeNo();

    /**
     * True for a shortcut: a node under {@link #getParentId()} that leads to the entity {@link #getId()}. The rest is
     * the entity's own: its actual kind, name, path, status and change numbers. A shortcut under a second parent is
     * one more node.
     */
    default boolean isShortcut() {
        return false;
    }
}
