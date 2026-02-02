package com.property.doc.user.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 通知公告操作DTO
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Data
public class AnnouncementActionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 公告ID
     */
    private Long announcementId;

    /**
     * 公告ID列表（批量操作）
     */
    private List<Long> announcementIds;

    /**
     * 操作类型
     */
    private ActionType actionType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 操作类型枚举
     */
    public enum ActionType {
        /**
         * 标记已读
         */
        MARK_READ,

        /**
         * 标记未读
         */
        MARK_UNREAD,

        /**
         * 收藏
         */
        FAVORITE,

        /**
         * 取消收藏
         */
        UNFAVORITE,

        /**
         * 发布
         */
        PUBLISH,

        /**
         * 下线
         */
        OFFLINE,

        /**
         * 删除
         */
        DELETE,

        /**
         * 置顶
         */
        TOP,

        /**
         * 取消置顶
         */
        UNTOP,

        /**
         * 批量标记已读
         */
        BATCH_MARK_READ,

        /**
         * 批量删除
         */
        BATCH_DELETE,

        /**
         * 全部标记已读
         */
        MARK_ALL_READ
    }
}
