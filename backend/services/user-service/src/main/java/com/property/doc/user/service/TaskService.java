package com.property.doc.user.service;

import com.property.doc.common.model.PageResult;
import com.property.doc.user.dto.ApprovalActionDTO;
import com.property.doc.user.dto.TaskQueryDTO;
import com.property.doc.user.vo.TaskVO;

import java.util.List;

/**
 * 待办任务服务接口
 */
public interface TaskService {

    /**
     * 分页查询待办任务
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<TaskVO> queryTasks(TaskQueryDTO queryDTO);

    /**
     * 获取任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    TaskVO.TaskDetail getTaskDetail(Long taskId);

    /**
     * 获取任务统计信息
     *
     * @return 统计信息
     */
    TaskVO.TaskStatistics getTaskStatistics();

    /**
     * 获取审批历史
     *
     * @param taskId 任务ID
     * @return 审批历史列表
     */
    List<TaskVO.ApprovalHistory> getApprovalHistory(Long taskId);

    /**
     * 执行审批操作
     *
     * @param actionDTO 审批操作信息
     */
    void executeApproval(ApprovalActionDTO actionDTO);

    /**
     * 批量审批
     *
     * @param taskIds 任务ID列表
     * @param approvalResult 审批结果
     * @param opinion 审批意见
     */
    void batchApproval(List<Long> taskIds, String approvalResult, String opinion);

    /**
     * 收藏/取消收藏任务
     *
     * @param taskId 任务ID
     * @param favorite 是否收藏
     */
    void toggleFavorite(Long taskId, Boolean favorite);

    /**
     * 标记任务为已读
     *
     * @param taskId 任务ID
     */
    void markAsRead(Long taskId);

    /**
     * 批量标记为已读
     *
     * @param taskIds 任务ID列表
     */
    void batchMarkAsRead(List<Long> taskIds);

    /**
     * 转交任务
     *
     * @param taskId 任务ID
     * @param transferTo 转交对象
     * @param reason 转交原因
     */
    void transferTask(Long taskId, String transferTo, String reason);

    /**
     * 获取我发起的任务
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<TaskVO> getMyInitiatedTasks(TaskQueryDTO queryDTO);

    /**
     * 获取我处理过的任务
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<TaskVO> getMyProcessedTasks(TaskQueryDTO queryDTO);

    /**
     * 校验用户对任务的操作权限
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    Boolean checkPermission(Long taskId, String userId);

    /**
     * 导出任务列表
     *
     * @param queryDTO 查询条件
     * @return 导出文件URL
     */
    String exportTasks(TaskQueryDTO queryDTO);
}
