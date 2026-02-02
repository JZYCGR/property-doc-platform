package com.property.doc.user.dto;

import com.property.doc.user.vo.TaskVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务查询条件DTO
 */
@Data
public class TaskQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关键词搜索
     */
    private String keyword;

    /**
     * 任务类型
     */
    private List<TaskVO.TaskType> types;

    /**
     * 任务状态
     */
    private List<TaskVO.TaskStatus> statuses;

    /**
     * 优先级
     */
    private List<TaskVO.Priority> priorities;

    /**
     * 关联项目ID列表
     */
    private List<String> projectIds;

    /**
     * 创建时间起始
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束
     */
    private LocalDateTime createTimeEnd;

    /**
     * 截止时间起始
     */
    private LocalDateTime dueTimeStart;

    /**
     * 截止时间结束
     */
    private LocalDateTime dueTimeEnd;

    /**
     * 是否超时
     */
    private Boolean isOverdue;

    /**
     * 是否紧急
     */
    private Boolean isUrgent;

    /**
     * 是否收藏
     */
    private Boolean isFavorite;

    /**
     * 申请人
     */
    private String applicant;

    /**
     * 当前审批人
     */
    private String currentApprover;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序方向 ASC/DESC
     */
    private String sortOrder;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 20;
}
