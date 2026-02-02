package com.property.doc.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告视图对象
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 公告ID
     */
    private Long announcementId;

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 内容摘要
     */
    private String summary;

    /**
     * 公告类型
     */
    private AnnouncementType type;

    /**
     * 紧急程度/优先级
     */
    private Priority priority;

    /**
     * 公告状态
     */
    private AnnouncementStatus status;

    /**
     * 发布人ID
     */
    private Long publisherId;

    /**
     * 发布人姓名
     */
    private String publisherName;

    /**
     * 发布人部门
     */
    private String publisherDept;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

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
     * 生效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveTime;

    /**
     * 失效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 阅读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

    /**
     * 是否收藏
     */
    private Boolean isFavorite;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 附件列表
     */
    private List<Attachment> attachments;

    /**
     * 目标受众
     */
    private TargetAudience targetAudience;

    /**
     * 阅读统计
     */
    private ReadStatistics readStatistics;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 权限信息
     */
    private AnnouncementPermission permission;

    /**
     * 公告类型枚举
     */
    public enum AnnouncementType {
        /**
         * 系统通知
         */
        SYSTEM("系统通知"),

        /**
         * 公司公告
         */
        COMPANY("公司公告"),

        /**
         * 部门通知
         */
        DEPARTMENT("部门通知"),

        /**
         * 项目通知
         */
        PROJECT("项目通知"),

        /**
         * 政策制度
         */
        POLICY("政策制度"),

        /**
         * 活动通知
         */
        ACTIVITY("活动通知"),

        /**
         * 培训通知
         */
        TRAINING("培训通知"),

        /**
         * 人事公告
         */
        HR("人事公告"),

        /**
         * 财务通知
         */
        FINANCE("财务通知"),

        /**
         * 其他
         */
        OTHER("其他");

        private final String displayName;

        AnnouncementType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 优先级枚举
     */
    public enum Priority {
        /**
         * 低
         */
        LOW("低", 1),

        /**
         * 普通
         */
        NORMAL("普通", 2),

        /**
         * 高
         */
        HIGH("高", 3),

        /**
         * 紧急
         */
        URGENT("紧急", 4);

        private final String displayName;
        private final Integer level;

        Priority(String displayName, Integer level) {
            this.displayName = displayName;
            this.level = level;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Integer getLevel() {
            return level;
        }
    }

    /**
     * 公告状态枚举
     */
    public enum AnnouncementStatus {
        /**
         * 草稿
         */
        DRAFT("草稿"),

        /**
         * 已发布
         */
        PUBLISHED("已发布"),

        /**
         * 已下线
         */
        OFFLINE("已下线"),

        /**
         * 已过期
         */
        EXPIRED("已过期");

        private final String displayName;

        AnnouncementStatus(String displayName) {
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
         * 下载次数
         */
        private Integer downloadCount;
    }

    /**
     * 目标受众
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TargetAudience implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 受众范围类型
         */
        private AudienceScope scope;

        /**
         * 目标部门ID列表
         */
        private List<Long> departmentIds;

        /**
         * 目标角色ID列表
         */
        private List<Long> roleIds;

        /**
         * 目标用户ID列表
         */
        private List<Long> userIds;

        /**
         * 部门名称列表
         */
        private List<String> departmentNames;

        /**
         * 角色名称列表
         */
        private List<String> roleNames;

        /**
         * 受众范围枚举
         */
        public enum AudienceScope {
            /**
             * 全员
             */
            ALL,

            /**
             * 指定部门
             */
            DEPARTMENT,

            /**
             * 指定角色
             */
            ROLE,

            /**
             * 指定用户
             */
            USER,

            /**
             * 自定义
             */
            CUSTOM
        }
    }

    /**
     * 阅读统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadStatistics implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 应读人数
         */
        private Integer targetCount;

        /**
         * 已读人数
         */
        private Integer readCount;

        /**
         * 未读人数
         */
        private Integer unreadCount;

        /**
         * 阅读率
         */
        private Double readRate;

        /**
         * 最近阅读人员列表
         */
        private List<RecentReader> recentReaders;
    }

    /**
     * 最近阅读人员
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentReader implements Serializable {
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
         * 用户部门
         */
        private String userDept;

        /**
         * 用户头像
         */
        private String avatar;

        /**
         * 阅读时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime readTime;
    }

    /**
     * 公告权限
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnnouncementPermission implements Serializable {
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
         * 是否可发布
         */
        private Boolean canPublish;

        /**
         * 是否可下载附件
         */
        private Boolean canDownload;
    }
}
