package com.property.doc.user.service.impl;

import com.property.doc.user.context.TenantContext;
import com.property.doc.user.dto.AnnouncementActionDTO;
import com.property.doc.user.dto.AnnouncementQueryDTO;
import com.property.doc.user.dto.AnnouncementSaveDTO;
import com.property.doc.user.service.AnnouncementService;
import com.property.doc.user.vo.AnnouncementVO;
import com.property.doc.user.vo.AnnouncementVO.*;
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
 * 通知公告服务实现
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Slf4j
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    // 模拟数据存储
    private static final Map<Long, AnnouncementVO> ANNOUNCEMENT_STORE = new ConcurrentHashMap<>();
    private static final Map<String, Set<Long>> USER_READ_STATUS = new ConcurrentHashMap<>();
    private static final Map<String, Set<Long>> USER_FAVORITES = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GENERATOR = new AtomicLong(100);

    static {
        // 初始化模拟数据
        initMockData();
    }

    @Override
    @Cacheable(value = "announcementList", key = "#queryDTO.toString()", unless = "#result == null")
    public PageResult<AnnouncementVO> queryAnnouncements(AnnouncementQueryDTO queryDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("查询通知公告列表 - 租户:{}, 用户:{}, 查询条件:{}", tenantId, currentUser, queryDTO);

        List<AnnouncementVO> allAnnouncements = new ArrayList<>(ANNOUNCEMENT_STORE.values());

        // 应用过滤条件
        List<AnnouncementVO> filteredAnnouncements = applyFilters(allAnnouncements, queryDTO, currentUser);

        // 排序（置顶优先）
        filteredAnnouncements = applySorting(filteredAnnouncements, queryDTO);

        // 分页
        int total = filteredAnnouncements.size();
        int start = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        int end = Math.min(start + queryDTO.getPageSize(), total);

        List<AnnouncementVO> pagedAnnouncements = filteredAnnouncements.subList(start, end);

        return new PageResult<>(pagedAnnouncements, (long) total, queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    @Override
    @Cacheable(value = "announcementDetail", key = "#announcementId", unless = "#result == null")
    public AnnouncementVO getAnnouncementDetail(Long announcementId) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("获取公告详情 - 租户:{}, 用户:{}, 公告ID:{}", tenantId, currentUser, announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement == null) {
            throw new RuntimeException("公告不存在");
        }

        // 自动标记为已读
        markAsRead(announcementId);

        return announcement;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementStatistics"}, allEntries = true)
    public Long createAnnouncement(AnnouncementSaveDTO saveDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("创建公告 - 租户:{}, 用户:{}, 标题:{}", tenantId, currentUser, saveDTO.getTitle());

        Long announcementId = ID_GENERATOR.incrementAndGet();
        AnnouncementVO announcement = convertToVO(saveDTO);
        announcement.setAnnouncementId(announcementId);
        announcement.setPublisherId(Long.parseLong(currentUser));
        announcement.setPublisherName("当前用户");
        announcement.setPublisherDept("当前部门");
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());

        if (saveDTO.getPublishNow() != null && saveDTO.getPublishNow()) {
            announcement.setStatus(AnnouncementStatus.PUBLISHED);
            announcement.setPublishTime(LocalDateTime.now());
        } else {
            announcement.setStatus(AnnouncementStatus.DRAFT);
        }

        // 设置权限
        AnnouncementPermission permission = new AnnouncementPermission();
        permission.setCanView(true);
        permission.setCanEdit(true);
        permission.setCanDelete(true);
        permission.setCanPublish(true);
        permission.setCanDownload(true);
        announcement.setPermission(permission);

        // 初始化阅读统计
        initReadStatistics(announcement);

        ANNOUNCEMENT_STORE.put(announcementId, announcement);

        return announcementId;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean updateAnnouncement(AnnouncementSaveDTO saveDTO) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("更新公告 - 租户:{}, 公告ID:{}", tenantId, saveDTO.getAnnouncementId());

        AnnouncementVO existingAnnouncement = ANNOUNCEMENT_STORE.get(saveDTO.getAnnouncementId());
        if (existingAnnouncement == null) {
            throw new RuntimeException("公告不存在");
        }

        // 更新字段
        if (saveDTO.getTitle() != null) {
            existingAnnouncement.setTitle(saveDTO.getTitle());
        }
        if (saveDTO.getContent() != null) {
            existingAnnouncement.setContent(saveDTO.getContent());
        }
        if (saveDTO.getSummary() != null) {
            existingAnnouncement.setSummary(saveDTO.getSummary());
        }
        if (saveDTO.getType() != null) {
            existingAnnouncement.setType(saveDTO.getType());
        }
        if (saveDTO.getPriority() != null) {
            existingAnnouncement.setPriority(saveDTO.getPriority());
        }
        if (saveDTO.getIsTop() != null) {
            existingAnnouncement.setIsTop(saveDTO.getIsTop());
        }
        if (saveDTO.getTags() != null) {
            existingAnnouncement.setTags(saveDTO.getTags());
        }

        existingAnnouncement.setUpdateTime(LocalDateTime.now());

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean deleteAnnouncement(Long announcementId) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("删除公告 - 租户:{}, 公告ID:{}", tenantId, announcementId);

        ANNOUNCEMENT_STORE.remove(announcementId);

        // 清除相关的阅读和收藏记录
        USER_READ_STATUS.values().forEach(readSet -> readSet.remove(announcementId));
        USER_FAVORITES.values().forEach(favorites -> favorites.remove(announcementId));

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean batchDeleteAnnouncements(List<Long> announcementIds) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("批量删除公告 - 租户:{}, 数量:{}", tenantId, announcementIds.size());

        announcementIds.forEach(this::deleteAnnouncement);

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean markAsRead(Long announcementId) {
        String currentUser = getCurrentUserId();
        log.info("标记已读 - 用户:{}, 公告ID:{}", currentUser, announcementId);

        Set<Long> readSet = USER_READ_STATUS.computeIfAbsent(currentUser, k -> new HashSet<>());
        readSet.add(announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsRead(true);
            announcement.setReadTime(LocalDateTime.now());

            // 更新阅读统计
            if (announcement.getReadStatistics() != null) {
                announcement.getReadStatistics().setReadCount(
                    announcement.getReadStatistics().getReadCount() + 1
                );
                updateReadRate(announcement);
            }
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean markAsUnread(Long announcementId) {
        String currentUser = getCurrentUserId();
        log.info("标记未读 - 用户:{}, 公告ID:{}", currentUser, announcementId);

        Set<Long> readSet = USER_READ_STATUS.get(currentUser);
        if (readSet != null) {
            readSet.remove(announcementId);
        }

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsRead(false);
            announcement.setReadTime(null);

            // 更新阅读统计
            if (announcement.getReadStatistics() != null) {
                announcement.getReadStatistics().setReadCount(
                    Math.max(0, announcement.getReadStatistics().getReadCount() - 1)
                );
                updateReadRate(announcement);
            }
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean batchMarkAsRead(List<Long> announcementIds) {
        String currentUser = getCurrentUserId();
        log.info("批量标记已读 - 用户:{}, 数量:{}", currentUser, announcementIds.size());

        announcementIds.forEach(this::markAsRead);

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean markAllAsRead() {
        String currentUser = getCurrentUserId();
        log.info("全部标记已读 - 用户:{}", currentUser);

        List<Long> allAnnouncementIds = new ArrayList<>(ANNOUNCEMENT_STORE.keySet());
        batchMarkAsRead(allAnnouncementIds);

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail"}, allEntries = true)
    public Boolean favoriteAnnouncement(Long announcementId) {
        String currentUser = getCurrentUserId();
        log.info("收藏公告 - 用户:{}, 公告ID:{}", currentUser, announcementId);

        Set<Long> favorites = USER_FAVORITES.computeIfAbsent(currentUser, k -> new HashSet<>());
        favorites.add(announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsFavorite(true);
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail"}, allEntries = true)
    public Boolean unfavoriteAnnouncement(Long announcementId) {
        String currentUser = getCurrentUserId();
        log.info("取消收藏公告 - 用户:{}, 公告ID:{}", currentUser, announcementId);

        Set<Long> favorites = USER_FAVORITES.get(currentUser);
        if (favorites != null) {
            favorites.remove(announcementId);
        }

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsFavorite(false);
        }

        return true;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean publishAnnouncement(Long announcementId) {
        log.info("发布公告 - 公告ID:{}", announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setStatus(AnnouncementStatus.PUBLISHED);
            announcement.setPublishTime(LocalDateTime.now());
            return true;
        }
        return false;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail", "announcementStatistics"}, allEntries = true)
    public Boolean offlineAnnouncement(Long announcementId) {
        log.info("下线公告 - 公告ID:{}", announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setStatus(AnnouncementStatus.OFFLINE);
            return true;
        }
        return false;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail"}, allEntries = true)
    public Boolean topAnnouncement(Long announcementId) {
        log.info("置顶公告 - 公告ID:{}", announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsTop(true);
            return true;
        }
        return false;
    }

    @Override
    @CacheEvict(value = {"announcementList", "announcementDetail"}, allEntries = true)
    public Boolean untopAnnouncement(Long announcementId) {
        log.info("取消置顶公告 - 公告ID:{}", announcementId);

        AnnouncementVO announcement = ANNOUNCEMENT_STORE.get(announcementId);
        if (announcement != null) {
            announcement.setIsTop(false);
            return true;
        }
        return false;
    }

    @Override
    public Boolean executeAction(AnnouncementActionDTO actionDTO) {
        log.info("执行公告操作 - 操作类型:{}, 公告ID:{}", actionDTO.getActionType(), actionDTO.getAnnouncementId());

        switch (actionDTO.getActionType()) {
            case MARK_READ:
                return markAsRead(actionDTO.getAnnouncementId());
            case MARK_UNREAD:
                return markAsUnread(actionDTO.getAnnouncementId());
            case FAVORITE:
                return favoriteAnnouncement(actionDTO.getAnnouncementId());
            case UNFAVORITE:
                return unfavoriteAnnouncement(actionDTO.getAnnouncementId());
            case PUBLISH:
                return publishAnnouncement(actionDTO.getAnnouncementId());
            case OFFLINE:
                return offlineAnnouncement(actionDTO.getAnnouncementId());
            case DELETE:
                return deleteAnnouncement(actionDTO.getAnnouncementId());
            case TOP:
                return topAnnouncement(actionDTO.getAnnouncementId());
            case UNTOP:
                return untopAnnouncement(actionDTO.getAnnouncementId());
            case BATCH_MARK_READ:
                return batchMarkAsRead(actionDTO.getAnnouncementIds());
            case BATCH_DELETE:
                return batchDeleteAnnouncements(actionDTO.getAnnouncementIds());
            case MARK_ALL_READ:
                return markAllAsRead();
            default:
                log.warn("未知的操作类型: {}", actionDTO.getActionType());
                return false;
        }
    }

    @Override
    @Cacheable(value = "announcementStatistics", unless = "#result == null")
    public Map<String, Object> getAnnouncementStatistics() {
        String tenantId = TenantContext.getCurrentTenant();
        String currentUser = getCurrentUserId();
        log.info("获取公告统计信息 - 租户:{}, 用户:{}", tenantId, currentUser);

        List<AnnouncementVO> allAnnouncements = new ArrayList<>(ANNOUNCEMENT_STORE.values());
        Set<Long> userRead = USER_READ_STATUS.getOrDefault(currentUser, new HashSet<>());
        Set<Long> userFavorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());

        long totalCount = allAnnouncements.size();
        long unreadCount = allAnnouncements.stream()
                .filter(a -> !userRead.contains(a.getAnnouncementId()))
                .count();
        long readCount = totalCount - unreadCount;
        long favoriteCount = userFavorites.size();
        long myPublishedCount = allAnnouncements.stream()
                .filter(a -> a.getPublisherId().equals(Long.parseLong(currentUser)))
                .count();

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", totalCount);
        statistics.put("unreadCount", unreadCount);
        statistics.put("readCount", readCount);
        statistics.put("favoriteCount", favoriteCount);
        statistics.put("myPublishedCount", myPublishedCount);

        // 按类型统计
        Map<String, Long> typeStats = allAnnouncements.stream()
                .collect(Collectors.groupingBy(a -> a.getType().name(), Collectors.counting()));
        statistics.put("typeStatistics", typeStats);

        // 按优先级统计
        Map<String, Long> priorityStats = allAnnouncements.stream()
                .collect(Collectors.groupingBy(a -> a.getPriority().name(), Collectors.counting()));
        statistics.put("priorityStatistics", priorityStats);

        return statistics;
    }

    @Override
    public Integer getUnreadCount() {
        String currentUser = getCurrentUserId();
        Set<Long> userRead = USER_READ_STATUS.getOrDefault(currentUser, new HashSet<>());

        long unreadCount = ANNOUNCEMENT_STORE.values().stream()
                .filter(a -> !userRead.contains(a.getAnnouncementId()))
                .count();

        return (int) unreadCount;
    }

    @Override
    public List<AnnouncementVO> getLatestAnnouncements(Integer limit) {
        log.info("获取最新公告 - 限制数量:{}", limit);

        return ANNOUNCEMENT_STORE.values().stream()
                .filter(a -> a.getStatus() == AnnouncementStatus.PUBLISHED)
                .sorted(Comparator.comparing(AnnouncementVO::getPublishTime).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<AnnouncementVO> getMyFavoriteAnnouncements(Integer limit) {
        String currentUser = getCurrentUserId();
        log.info("获取我收藏的公告 - 用户:{}, 限制数量:{}", currentUser, limit);

        Set<Long> favorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());

        return favorites.stream()
                .map(ANNOUNCEMENT_STORE::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(AnnouncementVO::getPublishTime).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public String downloadAttachment(Long attachmentId) {
        log.info("下载附件 - 附件ID:{}", attachmentId);

        // 模拟返回下载URL
        return "/api/files/attachments/" + attachmentId;
    }

    // 辅助方法

    private List<AnnouncementVO> applyFilters(List<AnnouncementVO> announcements,
                                               AnnouncementQueryDTO queryDTO,
                                               String currentUser) {
        Set<Long> userRead = USER_READ_STATUS.getOrDefault(currentUser, new HashSet<>());
        Set<Long> userFavorites = USER_FAVORITES.getOrDefault(currentUser, new HashSet<>());

        return announcements.stream()
                .filter(announcement -> {
                    // 关键字过滤
                    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
                        String keyword = queryDTO.getKeyword().toLowerCase();
                        boolean matchTitle = announcement.getTitle().toLowerCase().contains(keyword);
                        boolean matchContent = announcement.getContent() != null &&
                                              announcement.getContent().toLowerCase().contains(keyword);
                        boolean matchSummary = announcement.getSummary() != null &&
                                              announcement.getSummary().toLowerCase().contains(keyword);
                        if (!matchTitle && !matchContent && !matchSummary) {
                            return false;
                        }
                    }

                    // 类型过滤
                    if (queryDTO.getTypes() != null && !queryDTO.getTypes().isEmpty()) {
                        if (!queryDTO.getTypes().contains(announcement.getType())) {
                            return false;
                        }
                    }

                    // 优先级过滤
                    if (queryDTO.getPriorities() != null && !queryDTO.getPriorities().isEmpty()) {
                        if (!queryDTO.getPriorities().contains(announcement.getPriority())) {
                            return false;
                        }
                    }

                    // 状态过滤
                    if (queryDTO.getStatuses() != null && !queryDTO.getStatuses().isEmpty()) {
                        if (!queryDTO.getStatuses().contains(announcement.getStatus())) {
                            return false;
                        }
                    }

                    // 未读过滤
                    if (queryDTO.getOnlyUnread() != null && queryDTO.getOnlyUnread()) {
                        if (userRead.contains(announcement.getAnnouncementId())) {
                            return false;
                        }
                    }

                    // 已读过滤
                    if (queryDTO.getOnlyRead() != null && queryDTO.getOnlyRead()) {
                        if (!userRead.contains(announcement.getAnnouncementId())) {
                            return false;
                        }
                    }

                    // 收藏过滤
                    if (queryDTO.getOnlyFavorite() != null && queryDTO.getOnlyFavorite()) {
                        if (!userFavorites.contains(announcement.getAnnouncementId())) {
                            return false;
                        }
                    }

                    // 置顶过滤
                    if (queryDTO.getOnlyTop() != null && queryDTO.getOnlyTop()) {
                        if (!announcement.getIsTop()) {
                            return false;
                        }
                    }

                    // 我发布的过滤
                    if (queryDTO.getOnlyMyPublished() != null && queryDTO.getOnlyMyPublished()) {
                        if (!announcement.getPublisherId().equals(Long.parseLong(currentUser))) {
                            return false;
                        }
                    }

                    // 时间范围过滤
                    if (queryDTO.getTimeRange() != null && announcement.getPublishTime() != null) {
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

                        if (filterTime != null && announcement.getPublishTime().isBefore(filterTime)) {
                            return false;
                        }
                    }

                    // 附件过滤
                    if (queryDTO.getHasAttachment() != null) {
                        boolean hasAttachment = announcement.getAttachments() != null &&
                                              !announcement.getAttachments().isEmpty();
                        if (queryDTO.getHasAttachment() != hasAttachment) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }

    private List<AnnouncementVO> applySorting(List<AnnouncementVO> announcements, AnnouncementQueryDTO queryDTO) {
        String sortField = queryDTO.getSortField();
        String sortOrder = queryDTO.getSortOrder();

        // 先按置顶排序
        Comparator<AnnouncementVO> comparator = Comparator.comparing(AnnouncementVO::getIsTop).reversed();

        // 再按指定字段排序
        Comparator<AnnouncementVO> fieldComparator = switch (sortField) {
            case "title" -> Comparator.comparing(AnnouncementVO::getTitle);
            case "createTime" -> Comparator.comparing(AnnouncementVO::getCreateTime);
            case "updateTime" -> Comparator.comparing(AnnouncementVO::getUpdateTime);
            case "priority" -> Comparator.comparing(a -> a.getPriority().getLevel());
            case "publishTime" -> Comparator.comparing(a ->
                a.getPublishTime() != null ? a.getPublishTime() : LocalDateTime.MIN);
            default -> Comparator.comparing(AnnouncementVO::getAnnouncementId);
        };

        if ("DESC".equalsIgnoreCase(sortOrder)) {
            fieldComparator = fieldComparator.reversed();
        }

        comparator = comparator.thenComparing(fieldComparator);

        return announcements.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private AnnouncementVO convertToVO(AnnouncementSaveDTO saveDTO) {
        AnnouncementVO vo = new AnnouncementVO();
        vo.setTitle(saveDTO.getTitle());
        vo.setContent(saveDTO.getContent());
        vo.setSummary(saveDTO.getSummary());
        vo.setType(saveDTO.getType());
        vo.setPriority(saveDTO.getPriority());
        vo.setStatus(saveDTO.getStatus());
        vo.setEffectiveTime(saveDTO.getEffectiveTime());
        vo.setExpireTime(saveDTO.getExpireTime());
        vo.setIsTop(saveDTO.getIsTop() != null ? saveDTO.getIsTop() : false);
        vo.setTags(saveDTO.getTags());
        vo.setIsRead(false);
        vo.setIsFavorite(false);
        return vo;
    }

    private void initReadStatistics(AnnouncementVO announcement) {
        ReadStatistics statistics = new ReadStatistics();
        statistics.setTargetCount(100); // 模拟目标受众人数
        statistics.setReadCount(0);
        statistics.setUnreadCount(100);
        statistics.setReadRate(0.0);
        statistics.setRecentReaders(new ArrayList<>());
        announcement.setReadStatistics(statistics);
    }

    private void updateReadRate(AnnouncementVO announcement) {
        if (announcement.getReadStatistics() != null) {
            ReadStatistics stats = announcement.getReadStatistics();
            stats.setUnreadCount(stats.getTargetCount() - stats.getReadCount());
            if (stats.getTargetCount() > 0) {
                stats.setReadRate((double) stats.getReadCount() / stats.getTargetCount() * 100);
            }
        }
    }

    private String getCurrentUserId() {
        // 模拟当前用户ID
        return "1001";
    }

    /**
     * 初始化模拟数据
     */
    private static void initMockData() {
        String[] titles = {
            "【重要通知】关于2024年春节放假安排的通知",
            "【系统公告】物业管理系统升级维护公告",
            "【部门通知】第一季度工作会议通知",
            "【项目公告】新小区项目启动会议安排",
            "【政策公布】员工考勤制度调整通知",
            "【活动通知】年度优秀员工表彰大会邀请函",
            "【培训通知】物业管理法律法规培训安排",
            "【人事公告】关于部门组织架构调整的通知",
            "【财务通知】月度费用报销截止时间提醒",
            "【安全通知】冬季消防安全检查通知",
            "【紧急通知】台风预警及应急措施通知",
            "【系统升级】移动端APP功能更新说明",
            "【制度公告】新版员工手册发布通知",
            "【项目进展】A区物业改造项目进度汇报",
            "【会议通知】月度管理层例会安排",
            "【招聘公告】诚聘物业管理专员若干名",
            "【活动预告】社区文化节活动方案征集",
            "【维修通知】小区电梯年度检修安排",
            "【收费通知】物业费缴纳提醒及优惠政策",
            "【投诉处理】关于近期投诉问题的处理通报",
            "【表扬通报】优秀服务案例分享",
            "【节日祝福】端午节放假及值班安排",
            "【培训总结】上季度员工培训效果评估",
            "【工作部署】下半年重点工作任务安排",
            "【质量通报】服务质量检查结果公示",
            "【合同公示】供应商合作协议公告",
            "【设备更新】监控系统升级改造通知",
            "【环境整治】小区环境卫生整治行动通知",
            "【节能减排】节约用电倡议书",
            "【客户回馈】业主满意度调查结果公布"
        };

        String[] summaries = {
            "根据国家法定节假日安排，现将2024年春节放假具体安排通知如下，请各部门做好节前工作安排。",
            "为提升系统性能和用户体验，我司将于本周末进行系统升级维护，期间部分功能可能受到影响。",
            "为总结上季度工作成果，部署下一步工作任务，定于下周召开部门工作会议，请准时参加。",
            "经公司研究决定，新小区项目正式启动，现就项目启动会议相关事宜通知如下。",
            "为规范员工考勤管理，提高工作效率，经研究决定对现行考勤制度进行部分调整。",
            "为表彰先进，树立典型，激励全体员工，公司决定召开年度优秀员工表彰大会。",
            "为提高员工法律意识和专业水平，公司组织开展物业管理法律法规专题培训。",
            "根据公司发展需要和业务调整，现对部分部门组织架构进行优化调整。",
            "本月费用报销即将截止，请各位同事务必在规定时间内提交报销单据。",
            "冬季是火灾高发期，为确保小区安全，将开展全面消防安全检查。"
        };

        AnnouncementType[] types = AnnouncementType.values();
        Priority[] priorities = Priority.values();
        AnnouncementStatus[] statuses = {
            AnnouncementStatus.PUBLISHED,
            AnnouncementStatus.PUBLISHED,
            AnnouncementStatus.PUBLISHED,
            AnnouncementStatus.DRAFT
        };

        Random random = new Random(42);

        for (int i = 0; i < 30; i++) {
            AnnouncementVO announcement = new AnnouncementVO();

            long announcementId = i + 1;
            announcement.setAnnouncementId(announcementId);
            announcement.setTitle(titles[i]);
            announcement.setSummary(summaries[i % summaries.length]);
            announcement.setContent(generateDetailContent(titles[i], summaries[i % summaries.length]));
            announcement.setType(types[random.nextInt(types.length)]);
            announcement.setPriority(priorities[random.nextInt(priorities.length)]);
            announcement.setStatus(statuses[random.nextInt(statuses.length)]);

            // 设置发布人信息
            announcement.setPublisherId((long) (1001 + random.nextInt(5)));
            announcement.setPublisherName("发布人" + (i % 5 + 1));
            announcement.setPublisherDept("部门" + (i % 3 + 1));

            // 设置时间
            LocalDateTime now = LocalDateTime.now();
            announcement.setCreateTime(now.minusDays(random.nextInt(60)));
            announcement.setPublishTime(now.minusDays(random.nextInt(30)));
            announcement.setUpdateTime(now.minusDays(random.nextInt(10)));
            announcement.setEffectiveTime(announcement.getPublishTime());
            announcement.setExpireTime(announcement.getPublishTime().plusMonths(3));

            // 设置状态
            announcement.setIsRead(random.nextBoolean());
            announcement.setIsFavorite(random.nextBoolean());
            announcement.setIsTop(i < 3); // 前3个置顶

            if (announcement.getIsRead()) {
                announcement.setReadTime(now.minusDays(random.nextInt(7)));
            }

            // 设置标签
            List<String> tags = new ArrayList<>();
            tags.add("物业管理");
            if (random.nextBoolean()) tags.add("重要");
            if (random.nextBoolean()) tags.add("通知");
            announcement.setTags(tags);

            // 设置附件（部分公告有附件）
            if (random.nextBoolean()) {
                List<Attachment> attachments = new ArrayList<>();
                for (int j = 0; j < random.nextInt(3) + 1; j++) {
                    Attachment attachment = new Attachment();
                    attachment.setAttachmentId((long) (j + 1));
                    attachment.setFileName("附件" + (j + 1) + ".pdf");
                    attachment.setFileUrl("/api/files/attachments/" + (j + 1) + ".pdf");
                    attachment.setFileSize((long) (500 + random.nextInt(5000)) * 1024);
                    attachment.setFileType("pdf");
                    attachment.setUploadTime(announcement.getCreateTime());
                    attachment.setDownloadCount(random.nextInt(50));
                    attachments.add(attachment);
                }
                announcement.setAttachments(attachments);
            }

            // 设置目标受众
            TargetAudience audience = new TargetAudience();
            audience.setScope(TargetAudience.AudienceScope.ALL);
            audience.setDepartmentNames(Arrays.asList("行政部", "人事部", "财务部"));
            announcement.setTargetAudience(audience);

            // 设置阅读统计
            ReadStatistics statistics = new ReadStatistics();
            statistics.setTargetCount(100);
            statistics.setReadCount(random.nextInt(100));
            statistics.setUnreadCount(100 - statistics.getReadCount());
            statistics.setReadRate((double) statistics.getReadCount() / 100 * 100);

            List<RecentReader> recentReaders = new ArrayList<>();
            for (int j = 0; j < Math.min(5, statistics.getReadCount()); j++) {
                RecentReader reader = new RecentReader();
                reader.setUserId((long) (2001 + j));
                reader.setUserName("用户" + (j + 1));
                reader.setUserDept("部门" + (j % 3 + 1));
                reader.setAvatar("/api/files/avatars/user_" + (j + 1) + ".png");
                reader.setReadTime(now.minusDays(j));
                recentReaders.add(reader);
            }
            statistics.setRecentReaders(recentReaders);
            announcement.setReadStatistics(statistics);

            // 设置权限
            AnnouncementPermission permission = new AnnouncementPermission();
            permission.setCanView(true);
            permission.setCanEdit(random.nextBoolean());
            permission.setCanDelete(random.nextBoolean());
            permission.setCanPublish(random.nextBoolean());
            permission.setCanDownload(true);
            announcement.setPermission(permission);

            ANNOUNCEMENT_STORE.put(announcementId, announcement);
        }

        // 初始化部分用户阅读状态
        Set<Long> user1001Read = new HashSet<>(Arrays.asList(1L, 2L, 3L, 5L, 7L));
        USER_READ_STATUS.put("1001", user1001Read);

        // 初始化部分用户收藏
        Set<Long> user1001Favorites = new HashSet<>(Arrays.asList(1L, 4L, 6L));
        USER_FAVORITES.put("1001", user1001Favorites);

        log.info("初始化了 {} 个公告数据", ANNOUNCEMENT_STORE.size());
    }

    private static String generateDetailContent(String title, String summary) {
        return summary + "\n\n" +
               "一、具体内容\n" +
               "1. " + title + "的详细说明和要求。\n" +
               "2. 请各相关部门和人员认真阅读并遵照执行。\n" +
               "3. 如有疑问，请及时与相关部门联系。\n\n" +
               "二、注意事项\n" +
               "1. 请确保在规定时间内完成相关工作。\n" +
               "2. 遇到问题及时反馈。\n" +
               "3. 保持良好的沟通协作。\n\n" +
               "特此通知！";
    }
}
