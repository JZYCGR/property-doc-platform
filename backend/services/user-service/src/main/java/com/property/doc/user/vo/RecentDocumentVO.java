package com.property.doc.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 近期文档视图对象
 */
@Data
public class RecentDocumentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long documentId;
    private String documentNo;
    private String documentName;
    private String documentType;
    private DocumentStatus status;
    private String projectId;
    private String projectName;
    private String templateId;
    private String templateName;
    private String category;
    private Integer version;
    private Long fileSize;
    private String fileUrl;
    private String thumbnailUrl;

    private String creator;
    private String creatorName;
    private String creatorAvatar;
    private String lastEditor;
    private String lastEditorName;
    private String lastEditorAvatar;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastAccessTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastEditTime;

    private Boolean isCollaborative;
    private List<Collaborator> collaborators;
    private Boolean isArchived;
    private Boolean isFavorite;
    private Boolean isShared;
    private Boolean hasNewVersion;
    private List<String> tags;
    private String description;

    /**
     * 文档状态枚举
     */
    public enum DocumentStatus {
        DRAFT("草稿"),
        EDITING("编辑中"),
        REVIEWING("审核中"),
        APPROVED("已批准"),
        ARCHIVED("已归档"),
        DELETED("已删除");

        private final String description;

        DocumentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 协作者信息
     */
    @Data
    public static class Collaborator implements Serializable {
        private String userId;
        private String userName;
        private String avatar;
        private String role;
        private Boolean isOnline;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastActiveTime;
    }

    /**
     * 文档动态
     */
    @Data
    public static class DocumentActivity implements Serializable {
        private Long activityId;
        private ActivityType type;
        private String userId;
        private String userName;
        private String userAvatar;
        private String content;
        private String details;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime activityTime;

        public enum ActivityType {
            CREATE("创建"),
            EDIT("编辑"),
            COMMENT("评论"),
            SHARE("分享"),
            ARCHIVE("归档"),
            VERSION("版本更新");

            private final String description;

            ActivityType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }

    /**
     * 文档详情
     */
    @Data
    public static class DocumentDetail implements Serializable {
        private Long documentId;
        private String documentNo;
        private String documentName;
        private String documentType;
        private DocumentStatus status;
        private String content;
        private String summary;
        private String projectId;
        private String projectName;
        private String templateId;
        private String templateName;
        private String category;
        private Integer version;
        private Long fileSize;
        private String fileUrl;
        private String thumbnailUrl;

        private String creator;
        private String creatorName;
        private String creatorAvatar;
        private String creatorDepartment;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updateTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastAccessTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastEditTime;

        private Boolean isCollaborative;
        private List<Collaborator> collaborators;
        private Boolean isArchived;
        private Boolean isFavorite;
        private Boolean isShared;
        private Integer accessCount;
        private Integer editCount;
        private List<String> tags;
        private String description;
        private List<DocumentActivity> activities;
        private List<VersionHistory> versions;
    }

    /**
     * 版本历史
     */
    @Data
    public static class VersionHistory implements Serializable {
        private Long versionId;
        private Integer versionNumber;
        private String versionName;
        private String changeLog;
        private String userId;
        private String userName;
        private String userAvatar;
        private Long fileSize;
        private String fileUrl;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;
    }

    /**
     * 文档统计
     */
    @Data
    public static class DocumentStatistics implements Serializable {
        private Integer totalCount;
        private Integer draftCount;
        private Integer editingCount;
        private Integer reviewingCount;
        private Integer archivedCount;
        private Integer todayCount;
        private Integer weekCount;
        private Integer monthCount;
        private TypeStatistics typeStatistics;
        private CategoryStatistics categoryStatistics;
    }

    /**
     * 按类型统计
     */
    @Data
    public static class TypeStatistics implements Serializable {
        private Integer contractCount;
        private Integer reportCount;
        private Integer planCount;
        private Integer noticeCount;
        private Integer otherCount;
    }

    /**
     * 按分类统计
     */
    @Data
    public static class CategoryStatistics implements Serializable {
        private Integer legalCount;
        private Integer procurementCount;
        private Integer hrCount;
        private Integer financeCount;
        private Integer operationCount;
        private Integer otherCount;
    }
}
