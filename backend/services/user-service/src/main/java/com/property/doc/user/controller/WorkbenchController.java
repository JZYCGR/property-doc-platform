package com.property.doc.user.controller;

import com.property.doc.common.model.Result;
import com.property.doc.user.dto.WorkbenchConfigDTO;
import com.property.doc.user.service.WorkbenchService;
import com.property.doc.user.vo.WorkbenchVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 我的工作台控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/workbench")
@RequiredArgsConstructor
@Tag(name = "我的工作台", description = "工作中心个性化工作台API")
public class WorkbenchController {

    private final WorkbenchService workbenchService;

    /**
     * 获取完整工作台
     */
    @GetMapping
    @Operation(summary = "获取我的工作台", description = "获取用户个性化工作台（包含所有模块）")
    public Result<WorkbenchVO> getWorkbench() {
        log.info("获取我的工作台");
        WorkbenchVO workbench = workbenchService.getWorkbench();
        return Result.success(workbench);
    }

    /**
     * 获取待办任务
     */
    @GetMapping("/todo-tasks")
    @Operation(summary = "获取待办任务", description = "获取当前用户的待办任务列表")
    public Result<WorkbenchVO.TodoTasks> getTodoTasks(
            @Parameter(description = "返回记录数限制") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        log.info("获取待办任务, limit: {}", limit);
        WorkbenchVO.TodoTasks todoTasks = workbenchService.getTodoTasks(limit);
        return Result.success(todoTasks);
    }

    /**
     * 获取近期文档
     */
    @GetMapping("/recent-documents")
    @Operation(summary = "获取近期文档", description = "获取用户最近编辑的文档")
    public Result<WorkbenchVO.RecentDocuments> getRecentDocuments(
            @Parameter(description = "返回记录数限制") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        log.info("获取近期文档, limit: {}", limit);
        WorkbenchVO.RecentDocuments documents = workbenchService.getRecentDocuments(limit);
        return Result.success(documents);
    }

    /**
     * 获取我的项目
     */
    @GetMapping("/my-projects")
    @Operation(summary = "获取我的项目", description = "获取用户参与的项目列表")
    public Result<List<WorkbenchVO.MyProject>> getMyProjects(
            @Parameter(description = "返回记录数限制") @RequestParam(required = false, defaultValue = "5") Integer limit) {
        log.info("获取我的项目, limit: {}", limit);
        List<WorkbenchVO.MyProject> projects = workbenchService.getMyProjects(limit);
        return Result.success(projects);
    }

    /**
     * 获取收藏模板
     */
    @GetMapping("/favorite-templates")
    @Operation(summary = "获取收藏模板", description = "获取用户收藏的常用模板")
    public Result<List<WorkbenchVO.FavoriteTemplate>> getFavoriteTemplates(
            @Parameter(description = "返回记录数限制") @RequestParam(required = false, defaultValue = "8") Integer limit) {
        log.info("获取收藏模板, limit: {}", limit);
        List<WorkbenchVO.FavoriteTemplate> templates = workbenchService.getFavoriteTemplates(limit);
        return Result.success(templates);
    }

    /**
     * 获取系统通知
     */
    @GetMapping("/system-notifications")
    @Operation(summary = "获取系统通知", description = "获取系统通知和消息")
    public Result<WorkbenchVO.SystemNotifications> getSystemNotifications(
            @Parameter(description = "返回记录数限制") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        log.info("获取系统通知, limit: {}", limit);
        WorkbenchVO.SystemNotifications notifications = workbenchService.getSystemNotifications(limit);
        return Result.success(notifications);
    }

    /**
     * 获取快捷操作
     */
    @GetMapping("/quick-actions")
    @Operation(summary = "获取快捷操作", description = "获取用户配置的快捷操作列表")
    public Result<List<WorkbenchVO.QuickAction>> getQuickActions() {
        log.info("获取快捷操作");
        List<WorkbenchVO.QuickAction> actions = workbenchService.getQuickActions();
        return Result.success(actions);
    }

    /**
     * 获取工作统计
     */
    @GetMapping("/work-statistics")
    @Operation(summary = "获取工作统计", description = "获取用户工作数据统计")
    public Result<WorkbenchVO.WorkStatistics> getWorkStatistics() {
        log.info("获取工作统计");
        WorkbenchVO.WorkStatistics statistics = workbenchService.getWorkStatistics();
        return Result.success(statistics);
    }

    /**
     * 保存工作台配置
     */
    @PostMapping("/config")
    @Operation(summary = "保存工作台配置", description = "保存用户个性化配置（主题、模块顺序等）")
    public Result<Void> saveWorkbenchConfig(@RequestBody WorkbenchConfigDTO config) {
        log.info("保存工作台配置");
        workbenchService.saveWorkbenchConfig(config);
        return Result.success("配置保存成功");
    }

    /**
     * 获取工作台配置
     */
    @GetMapping("/config")
    @Operation(summary = "获取工作台配置", description = "获取用户个性化配置")
    public Result<WorkbenchConfigDTO> getWorkbenchConfig() {
        log.info("获取工作台配置");
        WorkbenchConfigDTO config = workbenchService.getWorkbenchConfig();
        return Result.success(config);
    }

    /**
     * 标记通知已读
     */
    @PutMapping("/notifications/{notificationId}/read")
    @Operation(summary = "标记通知已读", description = "标记指定通知为已读状态")
    public Result<Void> markNotificationAsRead(
            @Parameter(description = "通知ID") @PathVariable Long notificationId) {
        log.info("标记通知已读, notificationId: {}", notificationId);
        workbenchService.markNotificationAsRead(notificationId);
        return Result.success("标记成功");
    }

    /**
     * 添加模板收藏
     */
    @PostMapping("/templates/{templateId}/favorite")
    @Operation(summary = "添加模板收藏", description = "收藏常用模板")
    public Result<Void> addTemplateFavorite(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        log.info("添加模板收藏, templateId: {}", templateId);
        workbenchService.addTemplateFavorite(templateId);
        return Result.success("收藏成功");
    }

    /**
     * 移除模板收藏
     */
    @DeleteMapping("/templates/{templateId}/favorite")
    @Operation(summary = "移除模板收藏", description = "取消模板收藏")
    public Result<Void> removeTemplateFavorite(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        log.info("移除模板收藏, templateId: {}", templateId);
        workbenchService.removeTemplateFavorite(templateId);
        return Result.success("取消收藏成功");
    }
}
