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
 */

package pro.mir0n.esquire.backend.biz;

/** One entity of a biz module as the tree cache loads it. */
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
}
