package com.property.doc.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档视图对象
 *
 * @author Claude
 * @version 1.6.0
 * @since 2024-01-31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文档内容（富文本）
     */
    private String content;

    /**
     * 文档摘要
     */
    private String summary;

    /**
     * 文档类型
     */
    private DocumentType documentType;

    /**
     * 文档状态
     */
    private DocumentStatus status;

    /**
     * 版本号
     */
    private String version;

    /**
     * 是否为草稿
     */
    private Boolean isDraft;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建人姓名
     */
    private String creatorName;

    /**
     * 负责人ID
     */
    private Long ownerId;

    /**
     * 负责人姓名
     */
    private String ownerName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /**
     * 最后保存时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastSaveTime;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 类别
     */
    private String category;

    /**
     * 模板ID（从模板创建时记录）
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 附件列表
     */
    private List<Attachment> attachments;

    /**
     * 协作者列表
     */
    private List<Collaborator> collaborators;

    /**
     * 文档权限
     */
    private DocumentPermission permission;

    /**
     * 版本信息
     */
    private VersionInfo versionInfo;

    /**
     * 字数统计
     */
    private Integer wordCount;

    /**
     * 阅读次数
     */
    private Integer viewCount;

    /**
     * 是否启用协同编辑
     */
    private Boolean enableCollaboration;

    /**
     * 自动保存状态
     */
    private AutoSaveStatus autoSaveStatus;

    /**
     * 文档类型枚举
     */
    public enum DocumentType {
        /**
         * 报告
         */
        REPORT("报告"),

        /**
         * 计划
         */
        PLAN("计划"),

        /**
         * 总结
         */
        SUMMARY("总结"),

        /**
         * 方案
         */
        PROPOSAL("方案"),

        /**
         * 制度
         */
        REGULATION("制度"),

        /**
         * 流程
         */
        WORKFLOW("流程"),

        /**
         * 合同
         */
        CONTRACT("合同"),

        /**
         * 通知
         */
        NOTICE("通知"),

        /**
         * 会议纪要
         */
        MINUTES("会议纪要"),

        /**
         * 其他
         */
        OTHER("其他");

        private final String displayName;

        DocumentType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 文档状态枚举
     */
    public enum DocumentStatus {
        /**
         * 草稿
         */
        DRAFT("草稿"),

        /**
         * 待审核
         */
        PENDING_REVIEW("待审核"),

        /**
         * 审核中
         */
        REVIEWING("审核中"),

        /**
         * 已发布
         */
        PUBLISHED("已发布"),

        /**
         * 已归档
         */
        ARCHIVED("已归档"),

        /**
         * 已作废
         */
        OBSOLETE("已作废");

        private final String displayName;

        DocumentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 附件信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Attachment implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 附件ID
         */
        private Long attachmentId;

        /**
         * 文件名
         */
        private String fileName;

        /**
         * 文件URL
         */
        private String fileUrl;

        /**
         * 文件大小（字节）
         */
        private Long fileSize;

        /**
         * 文件类型
         */
        private String fileType;

        /**
         * 上传时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime uploadTime;

        /**
         * 上传人
         */
        private String uploaderName;
    }

    /**
     * 协作者信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Collaborator implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 用户ID
         */
        private Long userId;

        /**
         * 用户姓名
         */
        private String userName;

        /**
         * 用户头像
         */
        private String avatar;

        /**
         * 协作角色
         */
        private CollaboratorRole role;

        /**
         * 加入时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime joinTime;

        /**
         * 是否在线
         */
        private Boolean isOnline;

        /**
         * 最后活动时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastActiveTime;

        /**
         * 协作角色枚举
         */
        public enum CollaboratorRole {
            /**
             * 所有者
             */
            OWNER,

            /**
             * 编辑者
             */
            EDITOR,

            /**
             * 查看者
             */
            VIEWER,

            /**
             * 评论者
             */
            COMMENTER
        }
    }

    /**
     * 文档权限
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentPermission implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 是否可查看
         */
        private Boolean canView;

        /**
         * 是否可编辑
         */
        private Boolean canEdit;

        /**
         * 是否可删除
         */
        private Boolean canDelete;

        /**
         * 是否可分享
         */
        private Boolean canShare;

        /**
         * 是否可导出
         */
        private Boolean canExport;

        /**
         * 是否可评论
         */
        private Boolean canComment;

        /**
         * 是否可邀请协作者
         */
        private Boolean canInvite;
    }

    /**
     * 版本信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VersionInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 当前版本号
         */
        private String currentVersion;

        /**
         * 是否有历史版本
         */
        private Boolean hasHistory;

        /**
         * 历史版本数量
         */
        private Integer historyCount;

        /**
         * 最后修改人
         */
        private String lastModifier;

        /**
         * 最后修改时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastModifiedTime;

        /**
         * 版本说明
         */
        private String changeLog;
    }

    /**
     * 自动保存状态
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutoSaveStatus implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 是否启用自动保存
         */
        private Boolean enabled;

        /**
         * 最后自动保存时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastAutoSaveTime;

        /**
         * 自动保存间隔（秒）
         */
        private Integer intervalSeconds;

        /**
         * 是否有未保存的更改
         */
        private Boolean hasUnsavedChanges;
    }
}
