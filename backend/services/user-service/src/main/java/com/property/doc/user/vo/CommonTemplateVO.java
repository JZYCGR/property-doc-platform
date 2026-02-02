package com.property.doc.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 常用模板视图对象
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonTemplateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板类型
     */
    private TemplateType templateType;

    /**
     * 模板标签列表
     */
    private List<String> tags;

    /**
     * 模板描述
     */
    private String description;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件格式
     */
    private String fileFormat;

    /**
     * 是否收藏
     */
    private Boolean isFavorite;

    /**
     * 使用次数
     */
    private Integer usageCount;

    /**
     * 最近使用时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUsedTime;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建人姓名
     */
    private String creatorName;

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
     * 是否公开（团队共享）
     */
    private Boolean isPublic;

    /**
     * 模板状态
     */
    private TemplateStatus status;

    /**
     * 缩略图URL
     */
    private String thumbnailUrl;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 权限信息
     */
    private TemplatePermission permission;

    /**
     * 模板预览信息
     */
    private TemplatePreview preview;

    /**
     * 使用统计信息
     */
    private UsageStatistics statistics;

    /**
     * 模板类型枚举
     */
    public enum TemplateType {
        /**
         * 合同模板
         */
        CONTRACT("合同模板"),

        /**
         * 报告模板
         */
        REPORT("报告模板"),

        /**
         * 方案模板
         */
        PROPOSAL("方案模板"),

        /**
         * 通知模板
         */
        NOTICE("通知模板"),

        /**
         * 制度模板
         */
        REGULATION("制度模板"),

        /**
         * 流程模板
         */
        WORKFLOW("流程模板"),

        /**
         * 表单模板
         */
        FORM("表单模板"),

        /**
         * 其他
         */
        OTHER("其他");

        private final String displayName;

        TemplateType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 模板状态枚举
     */
    public enum TemplateStatus {
        /**
         * 草稿
         */
        DRAFT("草稿"),

        /**
         * 已发布
         */
        PUBLISHED("已发布"),

        /**
         * 已归档
         */
        ARCHIVED("已归档"),

        /**
         * 已停用
         */
        DISABLED("已停用");

        private final String displayName;

        TemplateStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 模板权限信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplatePermission implements Serializable {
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
         * 是否可下载
         */
        private Boolean canDownload;

        /**
         * 是否可复制
         */
        private Boolean canCopy;
    }

    /**
     * 模板预览信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplatePreview implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 预览图片列表
         */
        private List<String> previewImages;

        /**
         * 内容摘要
         */
        private String contentSummary;

        /**
         * 页数
         */
        private Integer pageCount;

        /**
         * 章节列表
         */
        private List<ChapterInfo> chapters;

        /**
         * 字段列表（表单模板）
         */
        private List<FieldInfo> fields;
    }

    /**
     * 章节信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChapterInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 章节名称
         */
        private String chapterName;

        /**
         * 章节序号
         */
        private Integer chapterOrder;

        /**
         * 页码范围
         */
        private String pageRange;
    }

    /**
     * 字段信息（表单模板）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 字段名称
         */
        private String fieldName;

        /**
         * 字段类型
         */
        private String fieldType;

        /**
         * 是否必填
         */
        private Boolean required;

        /**
         * 默认值
         */
        private String defaultValue;
    }

    /**
     * 使用统计信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageStatistics implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 本月使用次数
         */
        private Integer monthlyUsage;

        /**
         * 本周使用次数
         */
        private Integer weeklyUsage;

        /**
         * 总使用次数
         */
        private Integer totalUsage;

        /**
         * 收藏人数
         */
        private Integer favoriteCount;

        /**
         * 最近使用人员列表
         */
        private List<RecentUser> recentUsers;

        /**
         * 使用趋势数据（最近7天）
         */
        private List<UsageTrend> usageTrends;
    }

    /**
     * 最近使用人员
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentUser implements Serializable {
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
         * 使用时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime usedTime;

        /**
         * 使用次数
         */
        private Integer usageCount;
    }

    /**
     * 使用趋势
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageTrend implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 日期
         */
        private String date;

        /**
         * 使用次数
         */
        private Integer count;
    }
}
