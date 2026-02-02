package com.property.doc.user.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 数据看板视图对象
 */
@Data
public class DashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 统计指标卡片
     */
    private StatisticsCards statisticsCards;

    /**
     * 流程审批趋势
     */
    private ApprovalTrend approvalTrend;

    /**
     * 文档生成统计
     */
    private DocumentStatistics documentStatistics;

    /**
     * 风险雷达数据
     */
    private RiskRadar riskRadar;

    /**
     * 项目进度数据
     */
    private List<ProjectProgress> projectProgress;

    /**
     * 近期动态
     */
    private RecentActivities recentActivities;

    /**
     * 统计指标卡片
     */
    @Data
    public static class StatisticsCards implements Serializable {
        /**
         * 待办任务数
         */
        private Integer todoCount;

        /**
         * 本周新增文档数
         */
        private Integer weekDocumentCount;

        /**
         * 当前审批中流程数
         */
        private Integer approvalInProgressCount;

        /**
         * 风险预警事项数
         */
        private Integer riskWarningCount;

        /**
         * 本月项目汇总
         */
        private ProjectSummary projectSummary;

        @Data
        public static class ProjectSummary implements Serializable {
            private Integer startedCount;    // 启动数
            private Integer completedCount;  // 完成数
            private Integer delayedCount;    // 延期数
            private Integer totalCount;      // 总数
        }
    }

    /**
     * 流程审批趋势
     */
    @Data
    public static class ApprovalTrend implements Serializable {
        /**
         * 日期列表（过去30天）
         */
        private List<String> dates;

        /**
         * 申请数列表
         */
        private List<Integer> applyCount;

        /**
         * 通过率列表
         */
        private List<Double> passRate;

        /**
         * 平均审批时长（小时）
         */
        private List<Double> avgDuration;
    }

    /**
     * 文档生成统计
     */
    @Data
    public static class DocumentStatistics implements Serializable {
        /**
         * 文档类型列表
         */
        private List<String> documentTypes;

        /**
         * 本月生成数
         */
        private List<Integer> currentMonthCount;

        /**
         * 上月生成数
         */
        private List<Integer> lastMonthCount;

        /**
         * 环比增长率
         */
        private List<Double> growthRate;

        /**
         * TOP5热门模板
         */
        private List<TopTemplate> topTemplates;

        @Data
        public static class TopTemplate implements Serializable {
            private String templateName;
            private Integer usageCount;
            private Double percentage;
        }
    }

    /**
     * 风险雷达
     */
    @Data
    public static class RiskRadar implements Serializable {
        /**
         * 雷达维度
         */
        private List<String> dimensions;

        /**
         * 风险值（0-100）
         */
        private List<Integer> riskValues;

        /**
         * 高风险项目详情
         */
        private List<RiskItem> highRiskItems;

        @Data
        public static class RiskItem implements Serializable {
            private String category;      // 风险类别
            private String title;         // 标题
            private String level;         // 风险等级 HIGH/MEDIUM/LOW
            private String description;   // 描述
            private String link;          // 跳转链接
        }
    }

    /**
     * 项目进度
     */
    @Data
    public static class ProjectProgress implements Serializable {
        private Long projectId;
        private String projectName;
        private String projectCode;
        private Double progress;          // 进度百分比
        private String status;            // 状态
        private String startDate;
        private String endDate;
        private Boolean isDelayed;        // 是否延期
        private Integer delayedDays;      // 延期天数
        private String managerName;       // 项目经理
    }

    /**
     * 近期动态
     */
    @Data
    public static class RecentActivities implements Serializable {
        /**
         * 最新文档草稿
         */
        private List<DocumentItem> recentDrafts;

        /**
         * 待审批流程
         */
        private List<ApprovalItem> pendingApprovals;

        /**
         * 重要通知
         */
        private List<NoticeItem> importantNotices;

        @Data
        public static class DocumentItem implements Serializable {
            private Long id;
            private String docName;
            private String docType;
            private String createTime;
            private String createBy;
            private String status;
        }

        @Data
        public static class ApprovalItem implements Serializable {
            private Long id;
            private String title;
            private String processType;
            private String startTime;
            private String startUser;
            private String currentNode;
            private Integer waitingDays;   // 等待天数
            private String priority;       // 优先级 HIGH/NORMAL/LOW
        }

        @Data
        public static class NoticeItem implements Serializable {
            private Long id;
            private String title;
            private String content;
            private String type;           // 通知类型
            private String publishTime;
            private Boolean isRead;
        }
    }
}
