package com.property.doc.user.service.impl;

import com.property.doc.user.context.TenantContext;
import com.property.doc.user.dto.TemplateActionDTO;
import com.property.doc.user.dto.TemplateQueryDTO;
import com.property.doc.user.dto.TemplateSaveDTO;
import com.property.doc.user.service.CommonTemplateService;
import com.property.doc.user.vo.CommonTemplateVO;
import com.property.doc.user.vo.CommonTemplateVO.*;
import com.property.doc.user.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 常用模板服务实现
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Slf4j
@Service
public class CommonTemplateServiceImpl implements CommonTemplateService {

    // 模拟数据存储
    private static final Map<Long, CommonTemplateVO> TEMPLATE_STORE = new ConcurrentHashMap<>();
    private static final Map<String, Set<Long>> USER_FAVORITES = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GENERATOR = new AtomicLong(100);

    static {
        // 初始化模拟数据
        initMockData();
    }

    @Override
    @Cacheable(value = "templateList", key = "#queryDTO.toString()", unless = "#result == null")
    public PageResult<CommonTemplateVO> queryTemplates(TemplateQueryDTO queryDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("查询模板列表 - 租户:{}, 用户:{}, 查询条件:{}", tenantId, currentUser, queryDTO);

        List<CommonTemplateVO> allTemplates = new ArrayList<>(TEMPLATE_STORE.values());

        // 应用过滤条件
        List<CommonTemplateVO> filteredTemplates = applyFilters(allTemplates, queryDTO, currentUser);

        // 排序
        filteredTemplates = applySorting(filteredTemplates, queryDTO);

        // 分页
        int total = filteredTemplates.size();
        int start = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        int end = Math.min(start + queryDTO.getPageSize(), total);

        List<CommonTemplateVO> pagedTemplates = filteredTemplates.subList(start, end);

        return new PageResult<>(pagedTemplates, (long) total, queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    @Override
    @Cacheable(value = "templateDetail", key = "#templateId", unless = "#result == null")
    public CommonTemplateVO getTemplateDetail(Long templateId) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("获取模板详情 - 租户:{}, 模板ID:{}", tenantId, templateId);

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        // 增加使用次数
        template.setUsageCount(template.getUsageCount() + 1);
        template.setLastUsedTime(LocalDateTime.now());

        return template;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateStatistics"}, allEntries = true)
    public Long createTemplate(TemplateSaveDTO saveDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("创建模板 - 租户:{}, 用户:{}, 模板名称:{}", tenantId, currentUser, saveDTO.getTemplateName());

        Long templateId = ID_GENERATOR.incrementAndGet();
        CommonTemplateVO template = convertToVO(saveDTO);
        template.setTemplateId(templateId);
        template.setCreatorId(Long.parseLong(currentUser));
        template.setCreatorName("当前用户");
        template.setCreateTime(LocalDateTime.now());
        template.setUpdateTime(LocalDateTime.now());
        template.setUsageCount(0);
        template.setIsFavorite(false);

        // 设置权限
        TemplatePermission permission = new TemplatePermission();
        permission.setCanView(true);
        permission.setCanEdit(true);
        permission.setCanDelete(true);
        permission.setCanShare(true);
        permission.setCanDownload(true);
        permission.setCanCopy(true);
        template.setPermission(permission);

        TEMPLATE_STORE.put(templateId, template);

        return templateId;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail", "templateStatistics"}, allEntries = true)
    public Boolean updateTemplate(TemplateSaveDTO saveDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("更新模板 - 租户:{}, 模板ID:{}", tenantId, saveDTO.getTemplateId());

        CommonTemplateVO existingTemplate = TEMPLATE_STORE.get(saveDTO.getTemplateId());
        if (existingTemplate == null) {
            throw new RuntimeException("模板不存在");
        }

        // 更新字段
        if (saveDTO.getTemplateName() != null) {
            existingTemplate.setTemplateName(saveDTO.getTemplateName());
        }
        if (saveDTO.getTemplateType() != null) {
            existingTemplate.setTemplateType(saveDTO.getTemplateType());
        }
        if (saveDTO.getTags() != null) {
            existingTemplate.setTags(saveDTO.getTags());
        }
        if (saveDTO.getDescription() != null) {
            existingTemplate.setDescription(saveDTO.getDescription());
        }
        if (saveDTO.getIsPublic() != null) {
            existingTemplate.setIsPublic(saveDTO.getIsPublic());
        }
        if (saveDTO.getStatus() != null) {
            existingTemplate.setStatus(saveDTO.getStatus());
        }

        existingTemplate.setUpdateTime(LocalDateTime.now());

        return true;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail", "templateStatistics"}, allEntries = true)
    public Boolean deleteTemplate(Long templateId) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("删除模板 - 租户:{}, 模板ID:{}", tenantId, templateId);

        TEMPLATE_STORE.remove(templateId);

        // 移除所有用户的收藏
        USER_FAVORITES.values().forEach(favorites -> favorites.remove(templateId));

        return true;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail", "templateStatistics"}, allEntries = true)
    public Boolean batchDeleteTemplates(List<Long> templateIds) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("批量删除模板 - 租户:{}, 数量:{}", tenantId, templateIds.size());

        templateIds.forEach(this::deleteTemplate);

        return true;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail"}, allEntries = true)
    public Boolean favoriteTemplate(Long templateId) {
        String currentUser = getCurrentUserId();
        log.info("收藏模板 - 用户:{}, 模板ID:{}", currentUser, templateId);

        Set<Long> favorites = USER_FAVORITES.computeIfAbsent(currentUser, k -> new HashSet<>());
        favorites.add(templateId);

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template != null) {
            template.setIsFavorite(true);
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail"}, allEntries = true)
    public Boolean unfavoriteTemplate(Long templateId) {
        String currentUser = getCurrentUserId();
        log.info("取消收藏模板 - 用户:{}, 模板ID:{}", currentUser, templateId);

        Set<Long> favorites = USER_FAVORITES.get(currentUser);
        if (favorites != null) {
            favorites.remove(templateId);
        }

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template != null) {
            template.setIsFavorite(false);
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"templateList", "templateDetail"}, allEntries = true)
    public Boolean batchFavoriteTemplates(List<Long> templateIds) {
        String currentUser = getCurrentUserId();
        log.info("批量收藏模板 - 用户:{}, 数量:{}", currentUser, templateIds.size());

        templateIds.forEach(this::favoriteTemplate);

        return true;
    }

    @Override
    public Boolean executeAction(TemplateActionDTO actionDTO) {
        log.info("执行模板操作 - 操作类型:{}, 模板ID:{}", actionDTO.getActionType(), actionDTO.getTemplateId());

        switch (actionDTO.getActionType()) {
            case FAVORITE:
                return favoriteTemplate(actionDTO.getTemplateId());
            case UNFAVORITE:
                return unfavoriteTemplate(actionDTO.getTemplateId());
            case DELETE:
                return deleteTemplate(actionDTO.getTemplateId());
            case BATCH_FAVORITE:
                return batchFavoriteTemplates(actionDTO.getTemplateIds());
            case BATCH_DELETE:
                return batchDeleteTemplates(actionDTO.getTemplateIds());
            case USE:
                useTemplate(actionDTO.getTemplateId(), actionDTO.getParams());
                return true;
            case ARCHIVE:
                return archiveTemplate(actionDTO.getTemplateId());
            case PUBLISH:
                return publishTemplate(actionDTO.getTemplateId());
            default:
                log.warn("未知的操作类型: {}", actionDTO.getActionType());
                return false;
        }
    }

    @Override
    public Long useTemplate(Long templateId, Map<String, Object> params) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("使用模板创建文档 - 租户:{}, 用户:{}, 模板ID:{}", tenantId, currentUser, templateId);

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        // 增加使用次数
        template.setUsageCount(template.getUsageCount() + 1);
        template.setLastUsedTime(LocalDateTime.now());

        // 更新统计信息
        if (template.getStatistics() != null) {
            template.getStatistics().setTotalUsage(template.getUsageCount());
            template.getStatistics().setMonthlyUsage(template.getStatistics().getMonthlyUsage() + 1);
            template.getStatistics().setWeeklyUsage(template.getStatistics().getWeeklyUsage() + 1);
        }

        // 返回模拟的文档ID
        return System.currentTimeMillis();
    }

    @Override
    public TemplatePreview getTemplatePreview(Long templateId) {
        log.info("获取模板预览 - 模板ID:{}", templateId);

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        return template.getPreview();
    }

    @Override
    @Cacheable(value = "templateStatistics", unless = "#result == null")
    public Map<String, Object> getTemplateStatistics() {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("获取模板统计信息 - 租户:{}, 用户:{}", tenantId, currentUser);

        List<CommonTemplateVO> allTemplates = new ArrayList<>(TEMPLATE_STORE.values());
        Set<Long> userFavorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", allTemplates.size());
        statistics.put("favoriteCount", userFavorites.size());
        statistics.put("myCreatedCount", allTemplates.stream()
                .filter(t -> t.getCreatorId().equals(Long.parseLong(currentUser)))
                .count());
        statistics.put("publicCount", allTemplates.stream()
                .filter(CommonTemplateVO::getIsPublic)
                .count());

        // 按类型统计
        Map<String, Long> typeStats = allTemplates.stream()
                .collect(Collectors.groupingBy(t -> t.getTemplateType().name(), Collectors.counting()));
        statistics.put("typeStatistics", typeStats);

        // 本月使用统计
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        long monthlyUsage = allTemplates.stream()
                .filter(t -> t.getLastUsedTime() != null && t.getLastUsedTime().isAfter(monthStart))
                .mapToInt(CommonTemplateVO::getUsageCount)
                .sum();
        statistics.put("monthlyUsage", monthlyUsage);

        return statistics;
    }

    @Override
    public List<CommonTemplateVO> getHotTemplates(Integer limit) {
        log.info("获取热门模板 - 限制数量:{}", limit);

        return TEMPLATE_STORE.values().stream()
                .sorted(Comparator.comparing(CommonTemplateVO::getUsageCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommonTemplateVO> getMyFavoriteTemplates(Integer limit) {
        String currentUser = getCurrentUserId();
        log.info("获取我收藏的模板 - 用户:{}, 限制数量:{}", currentUser, limit);

        Set<Long> favorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());

        return favorites.stream()
                .map(TEMPLATE_STORE::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(CommonTemplateVO::getLastUsedTime).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAvailableTags() {
        log.info("获取可用标签列表");

        return TEMPLATE_STORE.values().stream()
                .flatMap(t -> t.getTags().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public String downloadTemplate(Long templateId) {
        log.info("下载模板 - 模板ID:{}", templateId);

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        return template.getFileUrl();
    }

    @Override
    @CacheEvict(value = {"templateList", "templateStatistics"}, allEntries = true)
    public Long copyTemplate(Long templateId) {
        String currentUser = getCurrentUserId();
        log.info("复制模板 - 用户:{}, 模板ID:{}", currentUser, templateId);

        CommonTemplateVO original = TEMPLATE_STORE.get(templateId);
        if (original == null) {
            throw new RuntimeException("模板不存在");
        }

        Long newTemplateId = ID_GENERATOR.incrementAndGet();
        CommonTemplateVO copy = new CommonTemplateVO();

        // 复制属性
        copy.setTemplateId(newTemplateId);
        copy.setTemplateName(original.getTemplateName() + " - 副本");
        copy.setTemplateType(original.getTemplateType());
        copy.setTags(new ArrayList<>(original.getTags()));
        copy.setDescription(original.getDescription());
        copy.setFileSize(original.getFileSize());
        copy.setFileFormat(original.getFileFormat());
        copy.setIsFavorite(false);
        copy.setUsageCount(0);
        copy.setCreatorId(Long.parseLong(currentUser));
        copy.setCreatorName("当前用户");
        copy.setCreateTime(LocalDateTime.now());
        copy.setUpdateTime(LocalDateTime.now());
        copy.setIsPublic(false);
        copy.setStatus(TemplateStatus.DRAFT);
        copy.setThumbnailUrl(original.getThumbnailUrl());
        copy.setFileUrl(original.getFileUrl());
        copy.setPermission(original.getPermission());
        copy.setPreview(original.getPreview());

        TEMPLATE_STORE.put(newTemplateId, copy);

        return newTemplateId;
    }

    @Override
    public Boolean shareTemplate(Long templateId, List<Long> userIds) {
        log.info("分享模板 - 模板ID:{}, 目标用户数:{}", templateId, userIds.size());

        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        // 模拟分享操作（实际应该发送通知给目标用户）
        log.info("模板分享成功 - 模板:{}, 目标用户:{}", template.getTemplateName(), userIds);

        return true;
    }

    // 辅助方法

    private Boolean archiveTemplate(Long templateId) {
        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template != null) {
            template.setStatus(TemplateStatus.ARCHIVED);
            template.setUpdateTime(LocalDateTime.now());
            return true;
        }
        return false;
    }

    private Boolean publishTemplate(Long templateId) {
        CommonTemplateVO template = TEMPLATE_STORE.get(templateId);
        if (template != null) {
            template.setStatus(TemplateStatus.PUBLISHED);
            template.setUpdateTime(LocalDateTime.now());
            return true;
        }
        return false;
    }

    private List<CommonTemplateVO> applyFilters(List<CommonTemplateVO> templates, TemplateQueryDTO queryDTO, String currentUser) {
        return templates.stream()
                .filter(template -> {
                    // 关键字过滤
                    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
                        String keyword = queryDTO.getKeyword().toLowerCase();
                        boolean matchName = template.getTemplateName().toLowerCase().contains(keyword);
                        boolean matchDesc = template.getDescription() != null &&
                                          template.getDescription().toLowerCase().contains(keyword);
                        boolean matchTags = template.getTags().stream()
                                          .anyMatch(tag -> tag.toLowerCase().contains(keyword));
                        if (!matchName && !matchDesc && !matchTags) {
                            return false;
                        }
                    }

                    // 模板类型过滤
                    if (queryDTO.getTemplateTypes() != null && !queryDTO.getTemplateTypes().isEmpty()) {
                        if (!queryDTO.getTemplateTypes().contains(template.getTemplateType())) {
                            return false;
                        }
                    }

                    // 标签过滤
                    if (queryDTO.getTags() != null && !queryDTO.getTags().isEmpty()) {
                        boolean hasMatchingTag = template.getTags().stream()
                                .anyMatch(queryDTO.getTags()::contains);
                        if (!hasMatchingTag) {
                            return false;
                        }
                    }

                    // 状态过滤
                    if (queryDTO.getStatuses() != null && !queryDTO.getStatuses().isEmpty()) {
                        if (!queryDTO.getStatuses().contains(template.getStatus())) {
                            return false;
                        }
                    }

                    // 收藏过滤
                    if (queryDTO.getOnlyFavorite() != null && queryDTO.getOnlyFavorite()) {
                        Set<Long> favorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());
                        if (!favorites.contains(template.getTemplateId())) {
                            return false;
                        }
                    }

                    // 公开模板过滤
                    if (queryDTO.getOnlyPublic() != null && queryDTO.getOnlyPublic()) {
                        if (!template.getIsPublic()) {
                            return false;
                        }
                    }

                    // 我创建的过滤
                    if (queryDTO.getOnlyMyCreated() != null && queryDTO.getOnlyMyCreated()) {
                        if (!template.getCreatorId().equals(Long.parseLong(currentUser))) {
                            return false;
                        }
                    }

                    // 时间范围过滤
                    if (queryDTO.getTimeRange() != null && template.getLastUsedTime() != null) {
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime filterTime = switch (queryDTO.getTimeRange()) {
                            case TODAY -> LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                            case YESTERDAY -> LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN);
                            case LAST_7_DAYS -> now.minusDays(7);
                            case LAST_30_DAYS -> now.minusDays(30);
                            case THIS_MONTH -> LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
                            case LAST_MONTH -> LocalDateTime.of(LocalDate.now().minusMonths(1).withDayOfMonth(1), LocalTime.MIN);
                            case LAST_3_MONTHS -> now.minusMonths(3);
                            case CUSTOM -> queryDTO.getStartTime();
                        };

                        if (filterTime != null && template.getLastUsedTime().isBefore(filterTime)) {
                            return false;
                        }
                    }

                    // 使用次数过滤
                    if (queryDTO.getMinUsageCount() != null) {
                        if (template.getUsageCount() < queryDTO.getMinUsageCount()) {
                            return false;
                        }
                    }
                    if (queryDTO.getMaxUsageCount() != null) {
                        if (template.getUsageCount() > queryDTO.getMaxUsageCount()) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }

    private List<CommonTemplateVO> applySorting(List<CommonTemplateVO> templates, TemplateQueryDTO queryDTO) {
        String sortField = queryDTO.getSortField();
        String sortOrder = queryDTO.getSortOrder();

        Comparator<CommonTemplateVO> comparator = switch (sortField) {
            case "templateName" -> Comparator.comparing(CommonTemplateVO::getTemplateName);
            case "createTime" -> Comparator.comparing(CommonTemplateVO::getCreateTime);
            case "updateTime" -> Comparator.comparing(CommonTemplateVO::getUpdateTime);
            case "usageCount" -> Comparator.comparing(CommonTemplateVO::getUsageCount);
            case "lastUsedTime" -> Comparator.comparing(t ->
                t.getLastUsedTime() != null ? t.getLastUsedTime() : LocalDateTime.MIN);
            default -> Comparator.comparing(CommonTemplateVO::getTemplateId);
        };

        if ("DESC".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }

        return templates.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private CommonTemplateVO convertToVO(TemplateSaveDTO saveDTO) {
        CommonTemplateVO vo = new CommonTemplateVO();
        vo.setTemplateName(saveDTO.getTemplateName());
        vo.setTemplateType(saveDTO.getTemplateType());
        vo.setTags(saveDTO.getTags());
        vo.setDescription(saveDTO.getDescription());
        vo.setFileUrl(saveDTO.getFileUrl());
        vo.setFileSize(saveDTO.getFileSize());
        vo.setFileFormat(saveDTO.getFileFormat());
        vo.setIsPublic(saveDTO.getIsPublic());
        vo.setStatus(saveDTO.getStatus());
        vo.setThumbnailUrl(saveDTO.getThumbnailUrl());

        // 设置预览信息
        if (saveDTO.getContentSummary() != null || saveDTO.getChapters() != null) {
            TemplatePreview preview = new TemplatePreview();
            preview.setContentSummary(saveDTO.getContentSummary());
            preview.setPageCount(saveDTO.getPageCount());
            vo.setPreview(preview);
        }

        return vo;
    }

    private String getCurrentUserId() {
        // 模拟当前用户ID
        return "1001";
    }

    /**
     * 初始化模拟数据
     */
    private static void initMockData() {
        String[] templateNames = {
            "物业服务合同标准模板", "业主委员会选举方案", "设备维护保养记录表",
            "月度财务报表模板", "突发事件应急预案", "装修管理规定",
            "停车场管理制度", "保洁服务质量检查表", "绿化养护计划书",
            "安全巡查记录表", "员工培训计划模板", "客户满意度调查表",
            "年度预算申请表", "维修工单模板", "投诉处理登记表",
            "会议纪要标准格式", "项目验收报告", "招标文件模板",
            "消防安全检查表", "能源消耗统计表", "社区活动策划方案",
            "租赁合同标准文本", "设施设备台账", "巡检路线图模板",
            "应收账款统计表", "服务质量考核表", "物资采购申请单",
            "工作交接记录表", "访客登记表", "车辆出入登记表",
            "保修承诺书", "员工考勤表", "加班申请单",
            "请假申请表", "报销单据模板", "资产盘点表",
            "库存管理表", "供应商评估表", "项目进度跟踪表",
            "风险评估报告", "整改通知书", "服务承诺书",
            "质量管理手册", "操作规程模板", "岗位职责说明书",
            "绩效考核表", "薪资结构表", "劳动合同模板",
            "保密协议", "竞业禁止协议"
        };

        String[] descriptions = {
            "适用于物业公司与业主签订的标准服务合同",
            "规范业主委员会选举流程的详细方案",
            "设备日常维护保养的标准记录表格",
            "物业公司月度财务数据统计报表",
            "应对各类突发事件的标准应急处置预案",
            "规范小区装修管理的详细规定",
            "停车场日常运营管理制度文件",
            "保洁服务质量的定期检查评分表",
            "小区绿化养护的年度计划文档",
            "安全员日常巡查的标准记录表"
        };

        String[][] tagGroups = {
            {"合同", "法务", "标准文本"},
            {"业主", "选举", "方案"},
            {"设备", "维护", "记录"},
            {"财务", "报表", "月度"},
            {"应急", "预案", "安全"},
            {"装修", "管理", "规定"},
            {"停车", "制度", "管理"},
            {"保洁", "质量", "检查"},
            {"绿化", "养护", "计划"},
            {"安全", "巡查", "记录"}
        };

        TemplateType[] types = TemplateType.values();
        TemplateStatus[] statuses = TemplateStatus.values();
        String[] fileFormats = {"docx", "xlsx", "pdf", "pptx"};

        Random random = new Random(42);

        for (int i = 0; i < 50; i++) {
            CommonTemplateVO template = new CommonTemplateVO();

            long templateId = i + 1;
            template.setTemplateId(templateId);
            template.setTemplateName(templateNames[i % templateNames.length]);
            template.setTemplateType(types[random.nextInt(types.length)]);

            // 设置标签
            int tagGroupIndex = i % tagGroups.length;
            template.setTags(Arrays.asList(tagGroups[tagGroupIndex]));

            template.setDescription(descriptions[i % descriptions.length]);
            template.setFileSize((long) (100 + random.nextInt(5000)) * 1024);
            template.setFileFormat(fileFormats[random.nextInt(fileFormats.length)]);
            template.setIsFavorite(random.nextBoolean());
            template.setUsageCount(random.nextInt(100));

            // 设置时间
            LocalDateTime now = LocalDateTime.now();
            template.setLastUsedTime(now.minusDays(random.nextInt(90)));
            template.setCreateTime(now.minusMonths(random.nextInt(12)));
            template.setUpdateTime(now.minusDays(random.nextInt(30)));

            template.setCreatorId((long) (1001 + random.nextInt(10)));
            template.setCreatorName("用户" + (i % 10 + 1));
            template.setIsPublic(random.nextBoolean());
            template.setStatus(statuses[random.nextInt(statuses.length)]);
            template.setThumbnailUrl("/api/files/thumbnails/template_" + templateId + ".png");
            template.setFileUrl("/api/files/templates/template_" + templateId + "." + template.getFileFormat());

            // 设置权限
            TemplatePermission permission = new TemplatePermission();
            permission.setCanView(true);
            permission.setCanEdit(random.nextBoolean());
            permission.setCanDelete(random.nextBoolean());
            permission.setCanShare(true);
            permission.setCanDownload(true);
            permission.setCanCopy(true);
            template.setPermission(permission);

            // 设置预览信息
            TemplatePreview preview = new TemplatePreview();
            preview.setPreviewImages(Arrays.asList(
                "/api/files/previews/template_" + templateId + "_page1.png",
                "/api/files/previews/template_" + templateId + "_page2.png"
            ));
            preview.setContentSummary("这是一份" + template.getTemplateName() + "的详细说明文档，包含了完整的格式规范和填写说明。");
            preview.setPageCount(3 + random.nextInt(10));

            // 添加章节信息
            List<ChapterInfo> chapters = new ArrayList<>();
            for (int j = 1; j <= 3 + random.nextInt(3); j++) {
                ChapterInfo chapter = new ChapterInfo();
                chapter.setChapterName("第" + j + "章 章节标题");
                chapter.setChapterOrder(j);
                chapter.setPageRange((j * 2 - 1) + "-" + (j * 2));
                chapters.add(chapter);
            }
            preview.setChapters(chapters);

            template.setPreview(preview);

            // 设置统计信息
            UsageStatistics statistics = new UsageStatistics();
            statistics.setTotalUsage(template.getUsageCount());
            statistics.setMonthlyUsage(random.nextInt(template.getUsageCount() + 1));
            statistics.setWeeklyUsage(random.nextInt(statistics.getMonthlyUsage() + 1));
            statistics.setFavoriteCount(random.nextInt(50));

            // 添加最近使用人员
            List<RecentUser> recentUsers = new ArrayList<>();
            for (int j = 0; j < Math.min(5, template.getUsageCount()); j++) {
                RecentUser user = new RecentUser();
                user.setUserId((long) (2001 + j));
                user.setUserName("用户" + (j + 1));
                user.setAvatar("/api/files/avatars/user_" + (j + 1) + ".png");
                user.setUsedTime(now.minusDays(j));
                user.setUsageCount(1 + random.nextInt(5));
                recentUsers.add(user);
            }
            statistics.setRecentUsers(recentUsers);

            // 添加使用趋势
            List<UsageTrend> trends = new ArrayList<>();
            for (int j = 6; j >= 0; j--) {
                UsageTrend trend = new UsageTrend();
                LocalDate date = LocalDate.now().minusDays(j);
                trend.setDate(date.toString());
                trend.setCount(random.nextInt(10));
                trends.add(trend);
            }
            statistics.setUsageTrends(trends);

            template.setStatistics(statistics);

            TEMPLATE_STORE.put(templateId, template);
        }

        // 初始化部分用户收藏数据
        Set<Long> user1001Favorites = new HashSet<>(Arrays.asList(1L, 3L, 5L, 7L, 9L));
        USER_FAVORITES.put("1001", user1001Favorites);

        log.info("初始化了 {} 个模板数据", TEMPLATE_STORE.size());
    }
}
