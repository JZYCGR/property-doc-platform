package com.property.doc.user.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 模板操作DTO
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Data
public class TemplateActionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板ID列表（批量操作）
     */
    private List<Long> templateIds;

    /**
     * 操作类型
     */
    private ActionType actionType;

    /**
     * 操作参数
     */
    private Map<String, Object> params;

    /**
     * 备注
     */
    private String remark;

    /**
     * 操作类型枚举
     */
    public enum ActionType {
        /**
         * 收藏
         */
        FAVORITE,

        /**
         * 取消收藏
         */
        UNFAVORITE,

        /**
         * 使用模板（创建文档）
         */
        USE,

        /**
         * 预览
         */
        PREVIEW,

        /**
         * 下载
         */
        DOWNLOAD,

        /**
         * 编辑
         */
        EDIT,

        /**
         * 删除
         */
        DELETE,

        /**
         * 复制
         */
        COPY,

        /**
         * 分享
         */
        SHARE,

        /**
         * 发布
         */
        PUBLISH,

        /**
         * 归档
         */
        ARCHIVE,

        /**
         * 停用
         */
        DISABLE,

        /**
         * 启用
         */
        ENABLE,

        /**
         * 批量收藏
         */
        BATCH_FAVORITE,

        /**
         * 批量删除
         */
        BATCH_DELETE,

        /**
         * 导出
         */
        EXPORT
    }
}
