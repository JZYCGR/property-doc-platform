package com.property.doc.user.controller;

import com.property.doc.common.model.PageResult;
import com.property.doc.common.model.Result;
import com.property.doc.user.dto.ApprovalActionDTO;
import com.property.doc.user.dto.TaskQueryDTO;
import com.property.doc.user.service.TaskService;
import com.property.doc.user.vo.TaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待办任务控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "待办任务", description = "工作中心待办任务管理API")
public class TaskController {

    private final TaskService taskService;

    /**
     * 分页查询待办任务
     */
    @PostMapping("/query")
    @Operation(summary = "查询待办任务", description = "支持多维度筛选和排序的任务查询")
    public Result<PageResult<TaskVO>> queryTasks(@RequestBody TaskQueryDTO queryDTO) {
        log.info("查询待办任务, queryDTO: {}", queryDTO);
        PageResult<TaskVO> result = taskService.queryTasks(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{taskId}")
    @Operation(summary = "获取任务详情", description = "获取指定任务的完整详情信息")
    public Result<TaskVO.TaskDetail> getTaskDetail(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        log.info("获取任务详情, taskId: {}", taskId);
        TaskVO.TaskDetail detail = taskService.getTaskDetail(taskId);
        return Result.success(detail);
    }

    /**
     * 获取任务统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取任务统计", description = "获取当前用户的任务统计信息")
    public Result<TaskVO.TaskStatistics> getTaskStatistics() {
        log.info("获取任务统计");
        TaskVO.TaskStatistics statistics = taskService.getTaskStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取审批历史
     */
    @GetMapping("/{taskId}/history")
    @Operation(summary = "获取审批历史", description = "获取指定任务的审批历史记录")
    public Result<List<TaskVO.ApprovalHistory>> getApprovalHistory(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        log.info("获取审批历史, taskId: {}", taskId);
        List<TaskVO.ApprovalHistory> history = taskService.getApprovalHistory(taskId);
        return Result.success(history);
    }

    /**
     * 执行审批操作
     */
    @PostMapping("/{taskId}/approve")
    @Operation(summary = "执行审批", description = "对指定任务执行审批操作（同意/驳回/转交/暂缓）")
    public Result<Void> executeApproval(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @RequestBody ApprovalActionDTO actionDTO) {
        log.info("执行审批, taskId: {}, actionDTO: {}", taskId, actionDTO);
        actionDTO.setTaskId(taskId);
        taskService.executeApproval(actionDTO);
        return Result.success("审批操作成功");
    }

    /**
     * 批量审批
     */
    @PostMapping("/batch-approve")
    @Operation(summary = "批量审批", description = "批量处理多个任务的审批")
    public Result<Void> batchApproval(
            @Parameter(description = "任务ID列表") @RequestParam List<Long> taskIds,
            @Parameter(description = "审批结果") @RequestParam String approvalResult,
            @Parameter(description = "审批意见") @RequestParam(required = false) String opinion) {
        log.info("批量审批, taskIds: {}, result: {}", taskIds, approvalResult);
        taskService.batchApproval(taskIds, approvalResult, opinion);
        return Result.success("批量审批成功");
    }

    /**
     * 收藏/取消收藏任务
     */
    @PutMapping("/{taskId}/favorite")
    @Operation(summary = "收藏任务", description = "收藏或取消收藏指定任务")
    public Result<Void> toggleFavorite(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Parameter(description = "是否收藏") @RequestParam Boolean favorite) {
        log.info("收藏任务, taskId: {}, favorite: {}", taskId, favorite);
        taskService.toggleFavorite(taskId, favorite);
        return Result.success(favorite ? "收藏成功" : "取消收藏成功");
    }

    /**
     * 标记任务为已读
     */
    @PutMapping("/{taskId}/read")
    @Operation(summary = "标记已读", description = "标记指定任务为已读状态")
    public Result<Void> markAsRead(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        log.info("标记已读, taskId: {}", taskId);
        taskService.markAsRead(taskId);
        return Result.success("标记成功");
    }

    /**
     * 批量标记为已读
     */
    @PutMapping("/batch-read")
    @Operation(summary = "批量标记已读", description = "批量标记多个任务为已读")
    public Result<Void> batchMarkAsRead(
            @Parameter(description = "任务ID列表") @RequestParam List<Long> taskIds) {
        log.info("批量标记已读, taskIds: {}", taskIds);
        taskService.batchMarkAsRead(taskIds);
        return Result.success("批量标记成功");
    }

    /**
     * 转交任务
     */
    @PostMapping("/{taskId}/transfer")
    @Operation(summary = "转交任务", description = "将任务转交给其他人处理")
    public Result<Void> transferTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Parameter(description = "转交对象") @RequestParam String transferTo,
            @Parameter(description = "转交原因") @RequestParam String reason) {
        log.info("转交任务, taskId: {}, transferTo: {}, reason: {}", taskId, transferTo, reason);
        taskService.transferTask(taskId, transferTo, reason);
        return Result.success("转交成功");
    }

    /**
     * 获取我发起的任务
     */
    @PostMapping("/my-initiated")
    @Operation(summary = "我发起的任务", description = "获取当前用户发起的任务列表")
    public Result<PageResult<TaskVO>> getMyInitiatedTasks(@RequestBody TaskQueryDTO queryDTO) {
        log.info("获取我发起的任务");
        PageResult<TaskVO> result = taskService.getMyInitiatedTasks(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取我处理过的任务
     */
    @PostMapping("/my-processed")
    @Operation(summary = "我处理过的任务", description = "获取当前用户已处理的任务列表")
    public Result<PageResult<TaskVO>> getMyProcessedTasks(@RequestBody TaskQueryDTO queryDTO) {
        log.info("获取我处理过的任务");
        PageResult<TaskVO> result = taskService.getMyProcessedTasks(queryDTO);
        return Result.success(result);
    }

    /**
     * 校验权限
     */
    @GetMapping("/{taskId}/permission")
    @Operation(summary = "校验权限", description = "校验当前用户对指定任务的操作权限")
    public Result<Boolean> checkPermission(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Parameter(description = "用户ID") @RequestParam String userId) {
        log.info("校验权限, taskId: {}, userId: {}", taskId, userId);
        Boolean hasPermission = taskService.checkPermission(taskId, userId);
        return Result.success(hasPermission);
    }

    /**
     * 导出任务列表
     */
    @PostMapping("/export")
    @Operation(summary = "导出任务列表", description = "导出筛选后的任务列表为Excel文件")
    public Result<String> exportTasks(@RequestBody TaskQueryDTO queryDTO) {
        log.info("导出任务列表");
        String fileUrl = taskService.exportTasks(queryDTO);
        return Result.success(fileUrl);
    }
}
