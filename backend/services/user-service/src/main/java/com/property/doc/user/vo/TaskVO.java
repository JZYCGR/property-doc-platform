package com.property.doc.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 待办任务视图对象
 */
@Data
public class TaskVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String title;
    private String description;
    private TaskType type;
    private TaskStatus status;
    private Priority priority;
    private String projectId;
    private String projectName;
    private String documentId;
    private String documentName;
    private String applicant;
    private String applicantName;
    private String applicantAvatar;
    private String currentApprover;
    private String currentApproverName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    private Integer remainingDays;
    private Boolean isOverdue;
    private Boolean isUrgent;
    private Boolean isFavorite;
    private List<String> tags;
    private String link;

    /**
     * 任务类型枚举
     */
    public enum TaskType {
        APPROVAL("流程审批"),
        DOCUMENT_EDIT("文档编辑"),
        DOCUMENT_REVIEW("文档复核"),
        PROJECT_TASK("项目任务"),
        RISK_HANDLING("风险处置"),
        CONTRACT_REVIEW("合同审核"),
        PROCUREMENT_APPROVAL("采购审批"),
        OTHER("其他");

        private final String description;

        TaskType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING("待处理"),
        IN_PROGRESS("处理中"),
        OVERDUE("已超时"),
        COMPLETED("已完成"),
        REJECTED("已驳回"),
        TRANSFERRED("已转交"),
        CANCELLED("已取消");

        private final String description;

        TaskStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 优先级枚举
     */
    public enum Priority {
        HIGH("高"),
        MEDIUM("中"),
        LOW("低");

        private final String description;

        Priority(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 任务详情
     */
    @Data
    public static class TaskDetail implements Serializable {
        private Long taskId;
        private String title;
        private String description;
        private TaskType type;
        private TaskStatus status;
        private Priority priority;
        private String content;
        private String projectId;
        private String projectName;
        private String documentId;
        private String documentName;
        private String documentNo;
        private String applicant;
        private String applicantName;
        private String applicantAvatar;
        private String applicantDepartment;
        private String currentApprover;
        private String currentNode;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime dueTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updateTime;

        private Integer remainingDays;
        private Boolean isOverdue;
        private List<Attachment> attachments;
        private List<ApprovalHistory> history;
        private WorkflowInfo workflow;
    }

    /**
     * 附件信息
     */
    @Data
    public static class Attachment implements Serializable {
        private Long fileId;
        private String fileName;
        private String fileType;
        private Long fileSize;
        private String url;
        private String uploadBy;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime uploadTime;
    }

    /**
     * 审批历史
     */
    @Data
    public static class ApprovalHistory implements Serializable {
        private Long nodeId;
        private String nodeName;
        private String approver;
        private String approverName;
        private String approverAvatar;
        private ApprovalResult result;
        private String opinion;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime approvalTime;

        private List<Attachment> attachments;

        public enum ApprovalResult {
            APPROVED("同意"),
            REJECTED("驳回"),
            TRANSFERRED("转交"),
            PENDING("待处理");

            private final String description;

            ApprovalResult(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }

    /**
     * 工作流信息
     */
    @Data
    public static class WorkflowInfo implements Serializable {
        private String workflowId;
        private String workflowName;
        private String currentNode;
        private Integer totalNodes;
        private Integer completedNodes;
        private List<WorkflowNode> nodes;
    }

    /**
     * 工作流节点
     */
    @Data
    public static class WorkflowNode implements Serializable {
        private String nodeId;
        private String nodeName;
        private String nodeType;
        private List<String> approvers;
        private String status;
        private Integer sequence;
    }

    /**
     * 任务统计
     */
    @Data
    public static class TaskStatistics implements Serializable {
        private Integer totalCount;
        private Integer pendingCount;
        private Integer inProgressCount;
        private Integer overdueCount;
        private Integer urgentCount;
        private Integer todayCount;
        private Integer weekCount;
        private TypeStatistics typeStatistics;
        private PriorityStatistics priorityStatistics;
    }

    /**
     * 按类型统计
     */
    @Data
    public static class TypeStatistics implements Serializable {
        private Integer approvalCount;
        private Integer documentEditCount;
        private Integer documentReviewCount;
        private Integer projectTaskCount;
        private Integer riskHandlingCount;
        private Integer otherCount;
    }

    /**
     * 按优先级统计
     */
    @Data
    public static class PriorityStatistics implements Serializable {
        private Integer highCount;
        private Integer mediumCount;
        private Integer lowCount;
    }

    /**
     * 批量操作请求
     */
    @Data
    public static class BatchOperationRequest implements Serializable {
        private List<Long> taskIds;
        private String operation;
        private String reason;
    }
}
