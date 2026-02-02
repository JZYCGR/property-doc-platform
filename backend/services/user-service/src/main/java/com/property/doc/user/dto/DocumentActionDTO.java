package com.property.doc.user.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 文档操作DTO
 */
@Data
public class DocumentActionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 操作类型: view(查看), edit(编辑), download(下载), share(分享),
     * archive(归档), delete(删除), favorite(收藏), restore(恢复)
     */
    private String action;

    /**
     * 分享目标用户ID列表（分享时使用）
     */
    private List<String> shareToUsers;

    /**
     * 分享权限：view(查看), edit(编辑)
     */
    private String sharePermission;

    /**
     * 分享备注
     */
    private String shareMessage;

    /**
     * 归档原因
     */
    private String archiveReason;

    /**
     * 是否强制删除
     */
    private Boolean forceDelete;

    /**
     * 删除原因
     */
    private String deleteReason;
}
