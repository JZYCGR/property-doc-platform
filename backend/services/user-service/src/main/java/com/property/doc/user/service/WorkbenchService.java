package com.property.doc.user.service;

import com.property.doc.user.dto.WorkbenchConfigDTO;
import com.property.doc.user.vo.WorkbenchVO;

/**
 * 我的工作台服务接口
 */
public interface WorkbenchService {

    /**
     * 获取我的工作台数据
     *
     * @return 工作台VO
     */
    WorkbenchVO getWorkbench();

    /**
     * 获取待办任务
     *
     * @param limit 数量限制
     * @return 待办任务
     */
    WorkbenchVO.TodoTasks getTodoTasks(Integer limit);

    /**
     * 获取近期文档
     *
     * @param limit 数量限制
     * @return 近期文档
     */
    WorkbenchVO.RecentDocuments getRecentDocuments(Integer limit);

    /**
     * 获取我的项目
     *
     * @param limit 数量限制
     * @return 项目列表
     */
    java.util.List<WorkbenchVO.MyProject> getMyProjects(Integer limit);

    /**
     * 获取常用模板
     *
     * @param limit 数量限制
     * @return 模板列表
     */
    java.util.List<WorkbenchVO.FavoriteTemplate> getFavoriteTemplates(Integer limit);

    /**
     * 获取系统通知
     *
     * @param limit 数量限制
     * @return 通知列表
     */
    WorkbenchVO.SystemNotifications getSystemNotifications(Integer limit);

    /**
     * 获取快捷操作
     *
     * @return 快捷操作列表
     */
    java.util.List<WorkbenchVO.QuickAction> getQuickActions();

    /**
     * 获取工作统计
     *
     * @return 工作统计
     */
    WorkbenchVO.WorkStatistics getWorkStatistics();

    /**
     * 保存工作台配置
     *
     * @param config 配置DTO
     */
    void saveWorkbenchConfig(WorkbenchConfigDTO config);

    /**
     * 获取工作台配置
     *
     * @return 配置DTO
     */
    WorkbenchConfigDTO getWorkbenchConfig();

    /**
     * 标记通知为已读
     *
     * @param notificationId 通知ID
     */
    void markNotificationAsRead(Long notificationId);

    /**
     * 添加模板到收藏
     *
     * @param templateId 模板ID
     */
    void addTemplateFavorite(Long templateId);

    /**
     * 移除模板收藏
     *
     * @param templateId 模板ID
     */
    void removeTemplateFavorite(Long templateId);
}
