package com.property.doc.user.service.impl;

import com.property.doc.common.model.TenantContext;
import com.property.doc.user.dto.WorkbenchConfigDTO;
import com.property.doc.user.service.WorkbenchService;
import com.property.doc.user.vo.WorkbenchVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 我的工作台服务实现
 */
@Slf4j
@Service
public class WorkbenchServiceImpl implements WorkbenchService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Cacheable(value = "workbench", key = "#root.target.getCacheKey()")
    public WorkbenchVO getWorkbench() {
        log.info("获取工作台数据, userId: {}, tenantId: {}",
                TenantContext.getUserId(), TenantContext.getTenantId());

        WorkbenchVO workbench = new WorkbenchVO();
        workbench.setUserInfo(getUserInfo());
        workbench.setTodoTasks(getTodoTasks(10));
        workbench.setRecentDocuments(getRecentDocuments(10));
        workbench.setMyProjects(getMyProjects(5));
        workbench.setFavoriteTemplates(getFavoriteTemplates(8));
        workbench.setSystemNotifications(getSystemNotifications(10));
        workbench.setQuickActions(getQuickActions());
        workbench.setWorkStatistics(getWorkStatistics());

        return workbench;
    }

    /**
     * 获取用户信息
     */
    private WorkbenchVO.UserInfo getUserInfo() {
        WorkbenchVO.UserInfo userInfo = new WorkbenchVO.UserInfo();
        userInfo.setUserId(TenantContext.getUserId());
        userInfo.setUsername("admin");
        userInfo.setRealName("张经理");
        userInfo.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
        userInfo.setDepartmentName("综合管理部");
        userInfo.setPosition("部门经理");
        userInfo.setEmail("zhangjl@example.com");
        userInfo.setPhone("138****8888");
        userInfo.setTenantName("世纪金源物业服务集团");
        userInfo.setLastLoginTime(LocalDateTime.now().minusHours(2).format(DATETIME_FORMATTER));

        // 根据时间生成问候语
        int hour = LocalDateTime.now().getHour();
        if (hour < 12) {
            userInfo.setGreeting("早上好");
        } else if (hour < 18) {
            userInfo.setGreeting("下午好");
        } else {
            userInfo.setGreeting("晚上好");
        }

        return userInfo;
    }

    @Override
    public WorkbenchVO.TodoTasks getTodoTasks(Integer limit) {
        WorkbenchVO.TodoTasks todoTasks = new WorkbenchVO.TodoTasks();
        todoTasks.setTotalCount(8);
        todoTasks.setUrgentCount(2);
        todoTasks.setDueSoonCount(3);

        List<WorkbenchVO.TodoTasks.TodoItem> items = new ArrayList<>();

        // 模拟待办任务数据
        String[][] taskData = {
            {"《万达广场物业服务合同》审批", "APPROVAL", "HIGH", "PENDING", "该合同金额较大，需重点审核合同条款", "2024-01-25 09:00", "2024-01-28 18:00", "法务部-李经理", "/workflow/todo?id=1001", "true"},
            {"保洁服务招标文件审核", "REVIEW", "NORMAL", "PENDING", "请审核招标文件的技术要求部分", "2024-01-26 14:20", "2024-01-30 17:00", "采购部-王专员", "/document/review?id=2001", "false"},
            {"设备维护方案评审", "TASK", "NORMAL", "PROCESSING", "评审设备维护方案的可行性", "2024-01-24 10:30", "2024-02-01 18:00", "工程部-赵主管", "/task/detail?id=3001", "false"},
            {"供应商资质审查", "REVIEW", "HIGH", "PENDING", "审查新供应商的营业执照和资质证书", "2024-01-27 11:00", "2024-01-29 17:00", "采购部-孙经理", "/supplier/review?id=4001", "false"},
            {"月度工作总结提交", "TASK", "NORMAL", "PENDING", "提交本月工作总结报告", "2024-01-20 09:00", "2024-01-31 18:00", "人力资源部-钱总监", "/report/submit?id=5001", "false"},
            {"合同条款修订意见", "APPROVAL", "NORMAL", "PENDING", "对标准合同模板的修订意见进行审批", "2024-01-26 15:30", "2024-02-05 17:00", "法务部-周律师", "/approval/detail?id=6001", "false"},
            {"项目进度汇报", "TASK", "LOW", "PENDING", "汇报CBD写字楼项目本周进度", "2024-01-25 10:00", "2024-02-03 18:00", "项目部-吴经理", "/project/report?id=7001", "false"},
            {"安全检查整改确认", "REVIEW", "NORMAL", "OVERDUE", "确认上月安全检查问题的整改情况", "2024-01-15 09:00", "2024-01-27 18:00", "安全部-郑主管", "/safety/confirm?id=8001", "true"}
        };

        for (int i = 0; i < Math.min(taskData.length, limit != null ? limit : 10); i++) {
            WorkbenchVO.TodoTasks.TodoItem item = new WorkbenchVO.TodoTasks.TodoItem();
            item.setId((long) (i + 1));
            item.setTitle(taskData[i][0]);
            item.setType(taskData[i][1]);
            item.setPriority(taskData[i][2]);
            item.setStatus(taskData[i][3]);
            item.setDescription(taskData[i][4]);
            item.setCreateTime(taskData[i][5]);
            item.setDueTime(taskData[i][6]);
            item.setAssignBy(taskData[i][7]);
            item.setLink(taskData[i][8]);
            item.setIsOverdue(Boolean.parseBoolean(taskData[i][9]));

            // 计算剩余天数
            try {
                LocalDate dueDate = LocalDate.parse(taskData[i][6].substring(0, 10), DATE_FORMATTER);
                LocalDate today = LocalDate.now();
                item.setRemainingDays((int) java.time.temporal.ChronoUnit.DAYS.between(today, dueDate));
            } catch (Exception e) {
                item.setRemainingDays(0);
            }

            items.add(item);
        }

        todoTasks.setItems(items);
        return todoTasks;
    }

    @Override
    public WorkbenchVO.RecentDocuments getRecentDocuments(Integer limit) {
        WorkbenchVO.RecentDocuments recentDocuments = new WorkbenchVO.RecentDocuments();
        recentDocuments.setTotalCount(23);
        recentDocuments.setDraftCount(5);
        recentDocuments.setReviewingCount(3);

        List<WorkbenchVO.RecentDocuments.DocumentItem> items = new ArrayList<>();

        String[][] docData = {
            {"物业服务合同-万达广场项目", "WD2024001", "合同协议", "DRAFT", "物业服务合同标准模板", "万达广场项目", "2024-01-27 14:30", "true"},
            {"保洁服务招标文件", "ZB2024005", "招标文件", "REVIEWING", "招标文件通用模板", "CBD写字楼项目", "2024-01-26 10:15", "false"},
            {"维修费用催缴函", "CJ2024012", "函件", "DRAFT", "费用催缴函模板", null, "2024-01-25 16:45", "false"},
            {"设备维护年度计划", "JH2024003", "计划方案", "APPROVED", "年度计划模板", "设备维护项目", "2024-01-24 09:20", "true"},
            {"供应商入围通知", "TZ2024008", "通知公告", "APPROVED", "通知函模板", null, "2024-01-23 11:30", "false"},
            {"项目工作总结", "ZJ2024007", "报告", "REVIEWING", "工作总结模板", "绿化养护项目", "2024-01-22 15:00", "false"},
            {"员工入职通知书", "RZ2024015", "证明文件", "APPROVED", "入职通知书模板", null, "2024-01-21 10:45", "false"},
            {"物业费收缴情况报告", "BG2024010", "报告", "ARCHIVED", "月度报告模板", null, "2024-01-20 14:20", "false"}
        };

        for (int i = 0; i < Math.min(docData.length, limit != null ? limit : 10); i++) {
            WorkbenchVO.RecentDocuments.DocumentItem item = new WorkbenchVO.RecentDocuments.DocumentItem();
            item.setId((long) (i + 1));
            item.setDocName(docData[i][0]);
            item.setDocNo(docData[i][1]);
            item.setDocType(docData[i][2]);
            item.setStatus(docData[i][3]);
            item.setTemplateName(docData[i][4]);
            item.setProjectName(docData[i][5]);
            item.setUpdateTime(docData[i][6]);
            item.setCreateTime(docData[i][6]);
            item.setVersion(1);
            item.setIsCollaborative(Boolean.parseBoolean(docData[i][7]));

            if (item.getIsCollaborative()) {
                item.setCollaborators(Arrays.asList("张三", "李四", "王五"));
            }

            items.add(item);
        }

        recentDocuments.setItems(items);
        return recentDocuments;
    }

    @Override
    public List<WorkbenchVO.MyProject> getMyProjects(Integer limit) {
        List<WorkbenchVO.MyProject> projects = new ArrayList<>();

        String[][] projectData = {
            {"万达广场物业服务项目", "WDGC2024001", "物业服务", "ONGOING", "85.5", "2024-01-01", "2024-12-31", "MANAGER", "15", "10", "7", "false", "0", "合同签署", "2024-02-15"},
            {"CBD写字楼保洁项目", "CBD2024002", "保洁服务", "ONGOING", "62.3", "2024-02-01", "2024-06-30", "MEMBER", "8", "5", "3", "false", "0", "中期验收", "2024-04-15"},
            {"绿化养护年度项目", "LHYH2024003", "绿化养护", "ONGOING", "45.8", "2024-03-01", "2024-12-31", "MEMBER", "12", "8", "4", "false", "0", "二季度检查", "2024-06-30"},
            {"设备维护改造项目", "SBWH2024004", "设备维护", "PAUSED", "30.2", "2024-01-15", "2024-05-15", "VIEWER", "6", "12", "3", "true", "15", "方案调整", "2024-02-28"},
            {"新建小区物业入驻项目", "XJXQ2024005", "物业服务", "ONGOING", "95.7", "2023-12-01", "2024-03-31", "MANAGER", "20", "15", "14", "false", "0", "项目验收", "2024-03-20"}
        };

        for (int i = 0; i < Math.min(projectData.length, limit != null ? limit : 5); i++) {
            WorkbenchVO.MyProject project = new WorkbenchVO.MyProject();
            project.setProjectId((long) (i + 1));
            project.setProjectName(projectData[i][0]);
            project.setProjectCode(projectData[i][1]);
            project.setProjectType(projectData[i][2]);
            project.setStatus(projectData[i][3]);
            project.setProgress(Double.parseDouble(projectData[i][4]));
            project.setStartDate(projectData[i][5]);
            project.setEndDate(projectData[i][6]);
            project.setRole(projectData[i][7]);
            project.setDocumentCount(Integer.parseInt(projectData[i][8]));
            project.setTaskCount(Integer.parseInt(projectData[i][9]));
            project.setCompletedTaskCount(Integer.parseInt(projectData[i][10]));
            project.setIsDelayed(Boolean.parseBoolean(projectData[i][11]));
            project.setDelayedDays(Integer.parseInt(projectData[i][12]));
            project.setNextMilestone(projectData[i][13]);
            project.setNextMilestoneDate(projectData[i][14]);

            projects.add(project);
        }

        return projects;
    }

    @Override
    public List<WorkbenchVO.FavoriteTemplate> getFavoriteTemplates(Integer limit) {
        List<WorkbenchVO.FavoriteTemplate> templates = new ArrayList<>();

        String[][] templateData = {
            {"物业服务合同标准模板", "TMPL_CONTRACT_001", "合同协议", "合同模板", "file-text", "34", "2024-01-25 10:30", "true", "适用于各类物业服务合同"},
            {"招标文件通用模板", "TMPL_TENDER_001", "招标文件", "招标模板", "file-word", "23", "2024-01-24 14:20", "true", "标准招标文件模板"},
            {"费用催缴函模板", "TMPL_LETTER_001", "函件", "函件模板", "mail", "18", "2024-01-26 09:15", "true", "物业费催缴专用"},
            {"设备维修单模板", "TMPL_REPAIR_001", "记录台账", "维修模板", "tools", "12", "2024-01-20 16:40", "false", "设备维修记录单"},
            {"入职通知书模板", "TMPL_NOTICE_001", "通知公告", "人事模板", "user-plus", "15", "2024-01-22 11:00", "true", "员工入职通知"},
            {"工作总结报告模板", "TMPL_REPORT_001", "报告", "报告模板", "file-chart", "9", "2024-01-23 15:30", "false", "月度/季度工作总结"},
            {"供应商评估表模板", "TMPL_EVAL_001", "记录台账", "评估模板", "assessment", "7", "2024-01-21 10:20", "false", "供应商评估打分表"},
            {"会议纪要模板", "TMPL_MEETING_001", "记录台账", "会议模板", "calendar", "11", "2024-01-24 13:50", "true", "会议记录标准格式"}
        };

        for (int i = 0; i < Math.min(templateData.length, limit != null ? limit : 8); i++) {
            WorkbenchVO.FavoriteTemplate template = new WorkbenchVO.FavoriteTemplate();
            template.setTemplateId((long) (i + 1));
            template.setTemplateName(templateData[i][0]);
            template.setTemplateCode(templateData[i][1]);
            template.setTemplateType(templateData[i][2]);
            template.setCategory(templateData[i][3]);
            template.setIcon(templateData[i][4]);
            template.setUsageCount(Integer.parseInt(templateData[i][5]));
            template.setLastUsedTime(templateData[i][6]);
            template.setIsFavorite(Boolean.parseBoolean(templateData[i][7]));
            template.setDescription(templateData[i][8]);

            templates.add(template);
        }

        return templates;
    }

    @Override
    public WorkbenchVO.SystemNotifications getSystemNotifications(Integer limit) {
        WorkbenchVO.SystemNotifications notifications = new WorkbenchVO.SystemNotifications();
        notifications.setUnreadCount(3);

        List<WorkbenchVO.SystemNotifications.NotificationItem> items = new ArrayList<>();

        String[][] noticeData = {
            {"系统维护通知", "系统将于本周六凌晨2:00-4:00进行维护升级，届时将暂停服务", "SYSTEM", "WARNING", "2024-01-27 10:00", "false", null, "系统管理员"},
            {"文档审批提醒", "您有3份文档待审批，请及时处理", "APPROVAL", "INFO", "2024-01-27 09:30", "false", "/workflow/todo", "工作流系统"},
            {"新功能上线", "AI智能审核功能已上线，欢迎体验", "ANNOUNCEMENT", "INFO", "2024-01-26 15:30", "false", "/ai/assistant", "产品团队"},
            {"模板库更新", "模板库已更新，新增10个行业标准模板", "SYSTEM", "INFO", "2024-01-26 09:00", "true", "/template/center", "模板管理员"},
            {"合同即将到期提醒", "您负责的《万达广场物业服务合同》将于30天后到期", "DOCUMENT", "WARNING", "2024-01-25 14:00", "false", "/document/detail?id=1001", "合同管理系统"},
            {"项目进度预警", "CBD写字楼保洁项目进度落后，请关注", "SYSTEM", "ERROR", "2024-01-25 10:00", "true", "/project/detail?id=2", "项目管理系统"},
            {"培训通知", "本周五下午2点，会议室A举行新系统培训", "ANNOUNCEMENT", "INFO", "2024-01-24 16:00", "true", null, "人力资源部"},
            {"供应商资质到期", "ABC保洁公司营业执照将于60天后到期，请及时更新", "SYSTEM", "WARNING", "2024-01-24 11:00", "true", "/supplier/detail?id=101", "采购管理系统"}
        };

        for (int i = 0; i < Math.min(noticeData.length, limit != null ? limit : 10); i++) {
            WorkbenchVO.SystemNotifications.NotificationItem item = new WorkbenchVO.SystemNotifications.NotificationItem();
            item.setId((long) (i + 1));
            item.setTitle(noticeData[i][0]);
            item.setContent(noticeData[i][1]);
            item.setType(noticeData[i][2]);
            item.setLevel(noticeData[i][3]);
            item.setPublishTime(noticeData[i][4]);
            item.setIsRead(Boolean.parseBoolean(noticeData[i][5]));
            item.setLink(noticeData[i][6]);
            item.setSender(noticeData[i][7]);

            items.add(item);
        }

        notifications.setItems(items);
        return notifications;
    }

    @Override
    public List<WorkbenchVO.QuickAction> getQuickActions() {
        List<WorkbenchVO.QuickAction> actions = new ArrayList<>();

        String[][] actionData = {
            {"new_document", "新建文档", "document-add", "#409EFF", "/document/create", "快速创建新文档", "1", "true"},
            {"browse_templates", "浏览模板", "files", "#67C23A", "/template/center", "查看所有模板", "2", "true"},
            {"my_approvals", "我的审批", "checked", "#E6A23C", "/workflow/todo", "待我审批的任务", "3", "true"},
            {"my_documents", "我的文档", "folder-opened", "#909399", "/document/list", "查看我的文档", "4", "true"},
            {"ai_assistant", "AI助手", "chat-dot-square", "#F56C6C", "/ai/assistant", "AI智能辅助", "5", "true"},
            {"project_manage", "项目管理", "briefcase", "#5470C6", "/project/list", "我的项目", "6", "true"},
            {"compliance_check", "合规检查", "warning", "#EE6666", "/compliance/scan", "文档合规扫描", "7", "false"},
            {"data_analysis", "数据分析", "data-analysis", "#91CC75", "/dashboard", "数据看板", "8", "true"}
        };

        for (String[] data : actionData) {
            WorkbenchVO.QuickAction action = new WorkbenchVO.QuickAction();
            action.setId(data[0]);
            action.setName(data[1]);
            action.setIcon(data[2]);
            action.setColor(data[3]);
            action.setLink(data[4]);
            action.setDescription(data[5]);
            action.setOrder(Integer.parseInt(data[6]));
            action.setIsVisible(Boolean.parseBoolean(data[7]));

            actions.add(action);
        }

        return actions;
    }

    @Override
    public WorkbenchVO.WorkStatistics getWorkStatistics() {
        WorkbenchVO.WorkStatistics statistics = new WorkbenchVO.WorkStatistics();

        statistics.setTodayDocuments(3);
        statistics.setWeekDocuments(12);
        statistics.setMonthDocuments(45);
        statistics.setTodayTasks(2);
        statistics.setWeekTasks(8);
        statistics.setProjectCount(5);
        statistics.setPendingApprovals(8);

        // 生成7天工作趋势
        List<WorkbenchVO.WorkStatistics.DailyWork> weeklyTrend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            WorkbenchVO.WorkStatistics.DailyWork dailyWork = new WorkbenchVO.WorkStatistics.DailyWork();
            LocalDate date = today.minusDays(i);
            dailyWork.setDate(date.format(DateTimeFormatter.ofPattern("MM-dd")));
            dailyWork.setDocumentCount(1 + (int)(Math.random() * 4));
            dailyWork.setTaskCount(1 + (int)(Math.random() * 3));
            weeklyTrend.add(dailyWork);
        }

        statistics.setWeeklyTrend(weeklyTrend);

        return statistics;
    }

    @Override
    @CacheEvict(value = "workbench", key = "#root.target.getCacheKey()")
    public void saveWorkbenchConfig(WorkbenchConfigDTO config) {
        log.info("保存工作台配置, userId: {}", TenantContext.getUserId());
        // 实际应保存到数据库
        // 这里仅清除缓存
    }

    @Override
    public WorkbenchConfigDTO getWorkbenchConfig() {
        log.info("获取工作台配置, userId: {}", TenantContext.getUserId());

        // 返回默认配置
        WorkbenchConfigDTO config = new WorkbenchConfigDTO();
        config.setUserId(TenantContext.getUserId());

        // 默认主题配置
        WorkbenchConfigDTO.ThemeConfig theme = new WorkbenchConfigDTO.ThemeConfig();
        theme.setPrimaryColor("#409EFF");
        theme.setFontSize("MEDIUM");
        theme.setMode("LIGHT");
        theme.setLayout("TWO_COLUMN");
        config.setTheme(theme);

        // 默认快捷操作
        config.setQuickActions(Arrays.asList(
            "new_document", "browse_templates", "my_approvals",
            "my_documents", "ai_assistant", "project_manage", "data_analysis"
        ));

        return config;
    }

    @Override
    public void markNotificationAsRead(Long notificationId) {
        log.info("标记通知已读, notificationId: {}", notificationId);
        // 实际应更新数据库
    }

    @Override
    public void addTemplateFavorite(Long templateId) {
        log.info("添加模板收藏, templateId: {}", templateId);
        // 实际应保存到数据库
    }

    @Override
    public void removeTemplateFavorite(Long templateId) {
        log.info("移除模板收藏, templateId: {}", templateId);
        // 实际应从数据库删除
    }

    /**
     * 获取缓存Key
     */
    public String getCacheKey() {
        return TenantContext.getTenantId() + ":" + TenantContext.getUserId();
    }
}
