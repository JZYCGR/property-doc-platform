package com.property.doc.user.service.impl;

import com.property.doc.common.context.TenantContext;
import com.property.doc.common.model.PageResult;
import com.property.doc.user.dto.ApprovalActionDTO;
import com.property.doc.user.dto.TaskQueryDTO;
import com.property.doc.user.service.TaskService;
import com.property.doc.user.vo.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 待办任务服务实现
 */
@Slf4j
@Service
public class TaskServiceImpl implements TaskService {

    @Override
    @Cacheable(value = "tasks", key = "#root.target.getCacheKey() + '_query_' + #queryDTO.hashCode()")
    public PageResult<TaskVO> queryTasks(TaskQueryDTO queryDTO) {
        log.info("查询待办任务列表");

        // 模拟数据
        List<TaskVO> allTasks = generateMockTasks();

        // 应用筛选条件
        List<TaskVO> filteredTasks = applyFilters(allTasks, queryDTO);

        // 应用排序
        filteredTasks = applySort(filteredTasks, queryDTO);

        // 分页
        int page = queryDTO.getPage();
        int pageSize = queryDTO.getPageSize();
        int total = filteredTasks.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        List<TaskVO> pagedTasks = filteredTasks.subList(start, end);

        PageResult<TaskVO> pageResult = new PageResult<>();
        pageResult.setData(pagedTasks);
        pageResult.setTotal((long) total);
        pageResult.setPage(page);
        pageResult.setPageSize(pageSize);

        return pageResult;
    }

    @Override
    public TaskVO.TaskDetail getTaskDetail(Long taskId) {
        log.info("获取任务详情, taskId: {}", taskId);

        TaskVO.TaskDetail detail = new TaskVO.TaskDetail();
        detail.setTaskId(taskId);
        detail.setTitle("【紧急】物业服务合同审批");
        detail.setDescription("XX小区物业服务合同需要您审批，请及时处理");
        detail.setType(TaskVO.TaskType.CONTRACT_REVIEW);
        detail.setStatus(TaskVO.TaskStatus.PENDING);
        detail.setPriority(TaskVO.Priority.HIGH);
        detail.setContent("本合同为XX小区2024年度物业服务合同，合同金额500万元，服务期限1年。\n\n主要条款：\n1. 服务范围：保洁、安保、绿化、维修等\n2. 服务标准：按照国家一级物业服务标准执行\n3. 付款方式：按季度支付\n4. 违约责任：按合同金额的10%支付违约金");

        detail.setProjectId("PRJ2024001");
        detail.setProjectName("XX小区物业服务项目");
        detail.setDocumentId("DOC2024001234");
        detail.setDocumentName("物业服务合同");
        detail.setDocumentNo("HT-2024-001234");

        detail.setApplicant("USER001");
        detail.setApplicantName("张三");
        detail.setApplicantAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang");
        detail.setApplicantDepartment("综合管理部");

        detail.setCurrentApprover("USER002");
        detail.setCurrentNode("法务审核");

        detail.setCreateTime(LocalDateTime.now().minusDays(2));
        detail.setDueTime(LocalDateTime.now().plusDays(1));
        detail.setUpdateTime(LocalDateTime.now().minusHours(3));
        detail.setRemainingDays(1);
        detail.setIsOverdue(false);

        // 附件
        List<TaskVO.Attachment> attachments = new ArrayList<>();
        TaskVO.Attachment attachment1 = new TaskVO.Attachment();
        attachment1.setFileId(1L);
        attachment1.setFileName("物业服务合同.docx");
        attachment1.setFileType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        attachment1.setFileSize(1024000L);
        attachment1.setUrl("/files/contract_001.docx");
        attachment1.setUploadBy("张三");
        attachment1.setUploadTime(LocalDateTime.now().minusDays(2));
        attachments.add(attachment1);

        TaskVO.Attachment attachment2 = new TaskVO.Attachment();
        attachment2.setFileId(2L);
        attachment2.setFileName("物业服务标准.pdf");
        attachment2.setFileType("application/pdf");
        attachment2.setFileSize(512000L);
        attachment2.setUrl("/files/standard_001.pdf");
        attachment2.setUploadBy("张三");
        attachment2.setUploadTime(LocalDateTime.now().minusDays(2));
        attachments.add(attachment2);

        detail.setAttachments(attachments);

        // 审批历史
        detail.setHistory(getApprovalHistory(taskId));

        // 工作流信息
        TaskVO.WorkflowInfo workflow = new TaskVO.WorkflowInfo();
        workflow.setWorkflowId("WF001");
        workflow.setWorkflowName("合同审批流程");
        workflow.setCurrentNode("法务审核");
        workflow.setTotalNodes(5);
        workflow.setCompletedNodes(2);

        List<TaskVO.WorkflowNode> nodes = new ArrayList<>();

        TaskVO.WorkflowNode node1 = new TaskVO.WorkflowNode();
        node1.setNodeId("N1");
        node1.setNodeName("提交申请");
        node1.setNodeType("start");
        node1.setApprovers(Arrays.asList("张三"));
        node1.setStatus("completed");
        node1.setSequence(1);
        nodes.add(node1);

        TaskVO.WorkflowNode node2 = new TaskVO.WorkflowNode();
        node2.setNodeId("N2");
        node2.setNodeName("部门经理审核");
        node2.setNodeType("approval");
        node2.setApprovers(Arrays.asList("李四"));
        node2.setStatus("completed");
        node2.setSequence(2);
        nodes.add(node2);

        TaskVO.WorkflowNode node3 = new TaskVO.WorkflowNode();
        node3.setNodeId("N3");
        node3.setNodeName("法务审核");
        node3.setNodeType("approval");
        node3.setApprovers(Arrays.asList("王五"));
        node3.setStatus("pending");
        node3.setSequence(3);
        nodes.add(node3);

        TaskVO.WorkflowNode node4 = new TaskVO.WorkflowNode();
        node4.setNodeId("N4");
        node4.setNodeName("财务审核");
        node4.setNodeType("approval");
        node4.setApprovers(Arrays.asList("赵六"));
        node4.setStatus("waiting");
        node4.setSequence(4);
        nodes.add(node4);

        TaskVO.WorkflowNode node5 = new TaskVO.WorkflowNode();
        node5.setNodeId("N5");
        node5.setNodeName("总经理审批");
        node5.setNodeType("approval");
        node5.setApprovers(Arrays.asList("刘总"));
        node5.setStatus("waiting");
        node5.setSequence(5);
        nodes.add(node5);

        workflow.setNodes(nodes);
        detail.setWorkflow(workflow);

        return detail;
    }

    @Override
    @Cacheable(value = "tasks", key = "#root.target.getCacheKey() + '_statistics'")
    public TaskVO.TaskStatistics getTaskStatistics() {
        log.info("获取任务统计信息");

        TaskVO.TaskStatistics statistics = new TaskVO.TaskStatistics();
        statistics.setTotalCount(45);
        statistics.setPendingCount(28);
        statistics.setInProgressCount(12);
        statistics.setOverdueCount(5);
        statistics.setUrgentCount(8);
        statistics.setTodayCount(6);
        statistics.setWeekCount(23);

        // 按类型统计
        TaskVO.TypeStatistics typeStats = new TaskVO.TypeStatistics();
        typeStats.setApprovalCount(18);
        typeStats.setDocumentEditCount(10);
        typeStats.setDocumentReviewCount(7);
        typeStats.setProjectTaskCount(5);
        typeStats.setRiskHandlingCount(3);
        typeStats.setOtherCount(2);
        statistics.setTypeStatistics(typeStats);

        // 按优先级统计
        TaskVO.PriorityStatistics priorityStats = new TaskVO.PriorityStatistics();
        priorityStats.setHighCount(8);
        priorityStats.setMediumCount(22);
        priorityStats.setLowCount(15);
        statistics.setPriorityStatistics(priorityStats);

        return statistics;
    }

    @Override
    public List<TaskVO.ApprovalHistory> getApprovalHistory(Long taskId) {
        log.info("获取审批历史, taskId: {}", taskId);

        List<TaskVO.ApprovalHistory> history = new ArrayList<>();

        TaskVO.ApprovalHistory h1 = new TaskVO.ApprovalHistory();
        h1.setNodeId(1L);
        h1.setNodeName("提交申请");
        h1.setApprover("USER001");
        h1.setApproverName("张三");
        h1.setApproverAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang");
        h1.setResult(TaskVO.ApprovalHistory.ApprovalResult.APPROVED);
        h1.setOpinion("提交物业服务合同审批，请各位领导审核");
        h1.setApprovalTime(LocalDateTime.now().minusDays(2));
        h1.setAttachments(new ArrayList<>());
        history.add(h1);

        TaskVO.ApprovalHistory h2 = new TaskVO.ApprovalHistory();
        h2.setNodeId(2L);
        h2.setNodeName("部门经理审核");
        h2.setApprover("USER003");
        h2.setApproverName("李四");
        h2.setApproverAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Li");
        h2.setResult(TaskVO.ApprovalHistory.ApprovalResult.APPROVED);
        h2.setOpinion("合同内容符合部门要求，同意提交法务审核");
        h2.setApprovalTime(LocalDateTime.now().minusDays(1).minusHours(5));
        h2.setAttachments(new ArrayList<>());
        history.add(h2);

        TaskVO.ApprovalHistory h3 = new TaskVO.ApprovalHistory();
        h3.setNodeId(3L);
        h3.setNodeName("法务审核");
        h3.setApprover("USER002");
        h3.setApproverName("王五");
        h3.setApproverAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Wang");
        h3.setResult(TaskVO.ApprovalHistory.ApprovalResult.PENDING);
        h3.setOpinion("");
        h3.setApprovalTime(null);
        h3.setAttachments(new ArrayList<>());
        history.add(h3);

        return history;
    }

    @Override
    public void executeApproval(ApprovalActionDTO actionDTO) {
        log.info("执行审批操作, taskId: {}, result: {}", actionDTO.getTaskId(), actionDTO.getApprovalResult());

        // 实际实现中会：
        // 1. 验证用户权限
        // 2. 更新任务状态
        // 3. 记录审批历史
        // 4. 流转到下一节点
        // 5. 发送通知
        // 6. 清除缓存
    }

    @Override
    public void batchApproval(List<Long> taskIds, String approvalResult, String opinion) {
        log.info("批量审批, taskIds: {}, result: {}", taskIds, approvalResult);

        for (Long taskId : taskIds) {
            ApprovalActionDTO actionDTO = new ApprovalActionDTO();
            actionDTO.setTaskId(taskId);
            actionDTO.setApprovalResult(approvalResult);
            actionDTO.setOpinion(opinion);
            executeApproval(actionDTO);
        }
    }

    @Override
    public void toggleFavorite(Long taskId, Boolean favorite) {
        log.info("收藏/取消收藏任务, taskId: {}, favorite: {}", taskId, favorite);
    }

    @Override
    public void markAsRead(Long taskId) {
        log.info("标记任务为已读, taskId: {}", taskId);
    }

    @Override
    public void batchMarkAsRead(List<Long> taskIds) {
        log.info("批量标记为已读, taskIds: {}", taskIds);
    }

    @Override
    public void transferTask(Long taskId, String transferTo, String reason) {
        log.info("转交任务, taskId: {}, transferTo: {}, reason: {}", taskId, transferTo, reason);
    }

    @Override
    public PageResult<TaskVO> getMyInitiatedTasks(TaskQueryDTO queryDTO) {
        log.info("获取我发起的任务");
        return queryTasks(queryDTO);
    }

    @Override
    public PageResult<TaskVO> getMyProcessedTasks(TaskQueryDTO queryDTO) {
        log.info("获取我处理过的任务");
        return queryTasks(queryDTO);
    }

    @Override
    public Boolean checkPermission(Long taskId, String userId) {
        log.info("校验权限, taskId: {}, userId: {}", taskId, userId);
        return true;
    }

    @Override
    public String exportTasks(TaskQueryDTO queryDTO) {
        log.info("导出任务列表");
        return "/exports/tasks_" + System.currentTimeMillis() + ".xlsx";
    }

    // ============ 私有辅助方法 ============

    /**
     * 生成模拟任务数据
     */
    private List<TaskVO> generateMockTasks() {
        List<TaskVO> tasks = new ArrayList<>();

        // 任务1 - 合同审批
        TaskVO task1 = new TaskVO();
        task1.setTaskId(1L);
        task1.setTitle("【紧急】物业服务合同审批");
        task1.setDescription("XX小区物业服务合同需要您审批");
        task1.setType(TaskVO.TaskType.CONTRACT_REVIEW);
        task1.setStatus(TaskVO.TaskStatus.PENDING);
        task1.setPriority(TaskVO.Priority.HIGH);
        task1.setProjectId("PRJ001");
        task1.setProjectName("XX小区物业服务项目");
        task1.setDocumentId("DOC001");
        task1.setDocumentName("物业服务合同");
        task1.setApplicant("USER001");
        task1.setApplicantName("张三");
        task1.setApplicantAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang");
        task1.setCurrentApprover("USER002");
        task1.setCurrentApproverName("王五");
        task1.setCreateTime(LocalDateTime.now().minusDays(2));
        task1.setDueTime(LocalDateTime.now().plusDays(1));
        task1.setUpdateTime(LocalDateTime.now().minusHours(3));
        task1.setRemainingDays(1);
        task1.setIsOverdue(false);
        task1.setIsUrgent(true);
        task1.setIsFavorite(true);
        task1.setTags(Arrays.asList("合同", "紧急"));
        task1.setLink("/tasks/1");
        tasks.add(task1);

        // 任务2 - 采购审批
        TaskVO task2 = new TaskVO();
        task2.setTaskId(2L);
        task2.setTitle("办公用品采购申请审批");
        task2.setDescription("综合部办公用品采购申请");
        task2.setType(TaskVO.TaskType.PROCUREMENT_APPROVAL);
        task2.setStatus(TaskVO.TaskStatus.PENDING);
        task2.setPriority(TaskVO.Priority.MEDIUM);
        task2.setProjectId("PRJ002");
        task2.setProjectName("办公用品采购");
        task2.setDocumentId("DOC002");
        task2.setDocumentName("采购申请单");
        task2.setApplicant("USER003");
        task2.setApplicantName("李四");
        task2.setApplicantAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Li");
        task2.setCurrentApprover("USER002");
        task2.setCurrentApproverName("王五");
        task2.setCreateTime(LocalDateTime.now().minusDays(1));
        task2.setDueTime(LocalDateTime.now().plusDays(3));
        task2.setUpdateTime(LocalDateTime.now().minusHours(6));
        task2.setRemainingDays(3);
        task2.setIsOverdue(false);
        task2.setIsUrgent(false);
        task2.setIsFavorite(false);
        task2.setTags(Arrays.asList("采购"));
        task2.setLink("/tasks/2");
        tasks.add(task2);

        // 任务3 - 文档复核（超时）
        TaskVO task3 = new TaskVO();
        task3.setTaskId(3L);
        task3.setTitle("【超时】招标文件复核");
        task3.setDescription("XX项目招标文件需要复核");
        task3.setType(TaskVO.TaskType.DOCUMENT_REVIEW);
        task3.setStatus(TaskVO.TaskStatus.OVERDUE);
        task3.setPriority(TaskVO.Priority.HIGH);
        task3.setProjectId("PRJ003");
        task3.setProjectName("XX项目招标");
        task3.setDocumentId("DOC003");
        task3.setDocumentName("招标文件");
        task3.setApplicant("USER004");
        task3.setApplicantName("赵六");
        task3.setApplicantAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhao");
        task3.setCurrentApprover("USER002");
        task3.setCurrentApproverName("王五");
        task3.setCreateTime(LocalDateTime.now().minusDays(5));
        task3.setDueTime(LocalDateTime.now().minusDays(1));
        task3.setUpdateTime(LocalDateTime.now().minusDays(1));
        task3.setRemainingDays(-1);
        task3.setIsOverdue(true);
        task3.setIsUrgent(true);
        task3.setIsFavorite(false);
        task3.setTags(Arrays.asList("招标", "超时"));
        task3.setLink("/tasks/3");
        tasks.add(task3);

        // 继续添加更多模拟任务...
        for (int i = 4; i <= 50; i++) {
            TaskVO task = new TaskVO();
            task.setTaskId((long) i);
            task.setTitle("任务标题 " + i);
            task.setDescription("任务描述 " + i);
            task.setType(TaskVO.TaskType.values()[i % TaskVO.TaskType.values().length]);
            task.setStatus(TaskVO.TaskStatus.values()[i % 3]); // PENDING, IN_PROGRESS, OVERDUE
            task.setPriority(TaskVO.Priority.values()[i % 3]);
            task.setProjectId("PRJ" + String.format("%03d", i));
            task.setProjectName("项目 " + i);
            task.setDocumentId("DOC" + String.format("%03d", i));
            task.setDocumentName("文档 " + i);
            task.setApplicant("USER" + String.format("%03d", i % 10));
            task.setApplicantName("用户 " + (i % 10));
            task.setApplicantAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + i);
            task.setCurrentApprover("USER002");
            task.setCurrentApproverName("王五");
            task.setCreateTime(LocalDateTime.now().minusDays(i % 10));
            task.setDueTime(LocalDateTime.now().plusDays((i % 7) - 2));
            task.setUpdateTime(LocalDateTime.now().minusHours(i % 24));

            long remainingDays = ChronoUnit.DAYS.between(LocalDateTime.now(), task.getDueTime());
            task.setRemainingDays((int) remainingDays);
            task.setIsOverdue(remainingDays < 0);
            task.setIsUrgent(task.getPriority() == TaskVO.Priority.HIGH || remainingDays <= 1);
            task.setIsFavorite(i % 5 == 0);
            task.setTags(Arrays.asList("标签" + (i % 3)));
            task.setLink("/tasks/" + i);
            tasks.add(task);
        }

        return tasks;
    }

    /**
     * 应用筛选条件
     */
    private List<TaskVO> applyFilters(List<TaskVO> tasks, TaskQueryDTO queryDTO) {
        return tasks.stream()
                .filter(task -> {
                    // 关键词搜索
                    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
                        String keyword = queryDTO.getKeyword().toLowerCase();
                        return task.getTitle().toLowerCase().contains(keyword) ||
                               task.getDescription().toLowerCase().contains(keyword);
                    }
                    return true;
                })
                .filter(task -> {
                    // 任务类型
                    if (queryDTO.getTypes() != null && !queryDTO.getTypes().isEmpty()) {
                        return queryDTO.getTypes().contains(task.getType());
                    }
                    return true;
                })
                .filter(task -> {
                    // 任务状态
                    if (queryDTO.getStatuses() != null && !queryDTO.getStatuses().isEmpty()) {
                        return queryDTO.getStatuses().contains(task.getStatus());
                    }
                    return true;
                })
                .filter(task -> {
                    // 优先级
                    if (queryDTO.getPriorities() != null && !queryDTO.getPriorities().isEmpty()) {
                        return queryDTO.getPriorities().contains(task.getPriority());
                    }
                    return true;
                })
                .filter(task -> {
                    // 是否超时
                    if (queryDTO.getIsOverdue() != null) {
                        return task.getIsOverdue().equals(queryDTO.getIsOverdue());
                    }
                    return true;
                })
                .filter(task -> {
                    // 是否紧急
                    if (queryDTO.getIsUrgent() != null) {
                        return task.getIsUrgent().equals(queryDTO.getIsUrgent());
                    }
                    return true;
                })
                .filter(task -> {
                    // 是否收藏
                    if (queryDTO.getIsFavorite() != null) {
                        return task.getIsFavorite().equals(queryDTO.getIsFavorite());
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * 应用排序
     */
    private List<TaskVO> applySort(List<TaskVO> tasks, TaskQueryDTO queryDTO) {
        String sortField = queryDTO.getSortField();
        String sortOrder = queryDTO.getSortOrder();

        if (sortField == null || sortField.isEmpty()) {
            // 默认排序：优先级高 > 超时 > 截止时间近
            tasks.sort((t1, t2) -> {
                // 先按优先级
                int priorityCompare = t2.getPriority().compareTo(t1.getPriority());
                if (priorityCompare != 0) return priorityCompare;

                // 再按是否超时
                int overdueCompare = Boolean.compare(t2.getIsOverdue(), t1.getIsOverdue());
                if (overdueCompare != 0) return overdueCompare;

                // 最后按截止时间
                return t1.getDueTime().compareTo(t2.getDueTime());
            });
        } else {
            // 自定义排序
            boolean isAsc = "ASC".equalsIgnoreCase(sortOrder);
            tasks.sort((t1, t2) -> {
                int compare = 0;
                switch (sortField) {
                    case "createTime":
                        compare = t1.getCreateTime().compareTo(t2.getCreateTime());
                        break;
                    case "dueTime":
                        compare = t1.getDueTime().compareTo(t2.getDueTime());
                        break;
                    case "priority":
                        compare = t1.getPriority().compareTo(t2.getPriority());
                        break;
                    default:
                        break;
                }
                return isAsc ? compare : -compare;
            });
        }

        return tasks;
    }

    /**
     * 获取缓存Key
     */
    private String getCacheKey() {
        String tenantId = TenantContext.getCurrentTenantId();
        String userId = "USER002"; // 实际从SecurityContext获取
        return tenantId + ":" + userId;
    }
}
