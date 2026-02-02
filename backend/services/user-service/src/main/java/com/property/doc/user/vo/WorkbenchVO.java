package com.property.doc.user.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 我的工作台视图对象
 */
@Data
public class WorkbenchVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户基本信息
     */
    private UserInfo userInfo;

    /**
     * 待办任务
     */
    private TodoTasks todoTasks;

    /**
     * 近期文档
     */
    private RecentDocuments recentDocuments;

    /**
     * 我的项目
     */
    private List<MyProject> myProjects;

    /**
     * 常用模板
     */
    private List<FavoriteTemplate> favoriteTemplates;

    /**
     * 系统通知
     */
    private SystemNotifications systemNotifications;

    /**
     * 快捷操作
     */
    private List<QuickAction> quickActions;

    /**
     * 工作统计
     */
    private WorkStatistics workStatistics;

    /**
     * 用户基本信息
     */
    @Data
    public static class UserInfo implements Serializable {
        private Long userId;
        private String username;
        private String realName;
        private String avatar;
        private String departmentName;
        private String position;
        private String email;
        private String phone;
        private String tenantName;
        private String lastLoginTime;
        private String greeting;  // 问候语（早上好/下午好/晚上好）
    }

    /**
     * 待办任务
     */
    @Data
    public static class TodoTasks implements Serializable {
        /**
         * 总数
         */
        private Integer totalCount;

        /**
         * 紧急任务数
         */
        private Integer urgentCount;

        /**
         * 即将逾期数
         */
        private Integer dueSoonCount;

        /**
         * 任务列表（TOP10）
         */
        private List<TodoItem> items;

        @Data
        public static class TodoItem implements Serializable {
            private Long id;
            private String title;
            private String type;          // 任务类型 APPROVAL/REVIEW/TASK
            private String priority;      // 优先级 HIGH/NORMAL/LOW
            private String status;        // 状态 PENDING/PROCESSING/OVERDUE
            private String description;
            private String createTime;
            private String dueTime;       // 截止时间
            private Integer remainingDays; // 剩余天数
            private String assignBy;      // 指派人
            private String link;          // 跳转链接
            private Boolean isOverdue;    // 是否逾期
        }
    }

    /**
     * 近期文档
     */
    @Data
    public static class RecentDocuments implements Serializable {
        /**
         * 总数
         */
        private Integer totalCount;

        /**
         * 草稿数
         */
        private Integer draftCount;

        /**
         * 待审核数
         */
        private Integer reviewingCount;

        /**
         * 文档列表（TOP10）
         */
        private List<DocumentItem> items;

        @Data
        public static class DocumentItem implements Serializable {
            private Long id;
            private String docName;
            private String docNo;
            private String docType;
            private String status;        // DRAFT/REVIEWING/APPROVED/ARCHIVED
            private String createTime;
            private String updateTime;
            private String templateName;
            private String projectName;
            private Integer version;
            private Boolean isCollaborative; // 是否协同文档
            private List<String> collaborators; // 协同者列表
        }
    }

    /**
     * 我的项目
     */
    @Data
    public static class MyProject implements Serializable {
        private Long projectId;
        private String projectName;
        private String projectCode;
        private String projectType;
        private String status;
        private Double progress;
        private String startDate;
        private String endDate;
        private String role;              // 项目角色 MANAGER/MEMBER/VIEWER
        private Integer documentCount;     // 关联文档数
        private Integer taskCount;         // 任务数
        private Integer completedTaskCount; // 完成任务数
        private Boolean isDelayed;
        private Integer delayedDays;
        private String nextMilestone;      // 下一个里程碑
        private String nextMilestoneDate;
    }

    /**
     * 常用模板
     */
    @Data
    public static class FavoriteTemplate implements Serializable {
        private Long templateId;
        private String templateName;
        private String templateCode;
        private String templateType;
        private String category;
        private String icon;
        private Integer usageCount;        // 个人使用次数
        private String lastUsedTime;
        private Boolean isFavorite;        // 是否收藏
        private String description;
    }

    /**
     * 系统通知
     */
    @Data
    public static class SystemNotifications implements Serializable {
        /**
         * 未读数
         */
        private Integer unreadCount;

        /**
         * 通知列表（TOP10）
         */
        private List<NotificationItem> items;

        @Data
        public static class NotificationItem implements Serializable {
            private Long id;
            private String title;
            private String content;
            private String type;           // SYSTEM/APPROVAL/DOCUMENT/ANNOUNCEMENT
            private String level;          // INFO/WARNING/ERROR
            private String publishTime;
            private Boolean isRead;
            private String link;
            private String sender;
        }
    }

    /**
     * 快捷操作
     */
    @Data
    public static class QuickAction implements Serializable {
        private String id;
        private String name;
        private String icon;
        private String color;
        private String link;
        private String description;
        private Integer order;             // 排序
        private Boolean isVisible;         // 是否显示
    }

    /**
     * 工作统计
     */
    @Data
    public static class WorkStatistics implements Serializable {
        /**
         * 今日新建文档数
         */
        private Integer todayDocuments;

        /**
         * 本周新建文档数
         */
        private Integer weekDocuments;

        /**
         * 本月新建文档数
         */
        private Integer monthDocuments;

        /**
         * 今日完成任务数
         */
        private Integer todayTasks;

        /**
         * 本周完成任务数
         */
        private Integer weekTasks;

        /**
         * 参与项目数
         */
        private Integer projectCount;

        /**
         * 待审批数
         */
        private Integer pendingApprovals;

        /**
         * 7天工作趋势
         */
        private List<DailyWork> weeklyTrend;

        @Data
        public static class DailyWork implements Serializable {
            private String date;
            private Integer documentCount;
            private Integer taskCount;
        }
    }
}
