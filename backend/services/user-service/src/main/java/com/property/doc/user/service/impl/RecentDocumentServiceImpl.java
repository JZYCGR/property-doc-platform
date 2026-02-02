package com.property.doc.user.service.impl;

import com.property.doc.common.context.TenantContext;
import com.property.doc.common.model.PageResult;
import com.property.doc.user.dto.DocumentActionDTO;
import com.property.doc.user.dto.RecentDocumentQueryDTO;
import com.property.doc.user.service.RecentDocumentService;
import com.property.doc.user.vo.RecentDocumentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 近期文档服务实现
 */
@Slf4j
@Service
public class RecentDocumentServiceImpl implements RecentDocumentService {

    @Override
    @Cacheable(value = "recent_documents", key = "#root.target.getCacheKey() + '_query_' + #queryDTO.hashCode()")
    public PageResult<RecentDocumentVO> queryRecentDocuments(RecentDocumentQueryDTO queryDTO) {
        log.info("查询近期文档列表");

        // 生成模拟数据
        List<RecentDocumentVO> allDocuments = generateMockDocuments();

        // 应用筛选条件
        List<RecentDocumentVO> filteredDocuments = applyFilters(allDocuments, queryDTO);

        // 应用排序
        filteredDocuments = applySort(filteredDocuments, queryDTO);

        // 分页
        int page = queryDTO.getPage();
        int pageSize = queryDTO.getPageSize();
        int total = filteredDocuments.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        List<RecentDocumentVO> pagedDocuments = filteredDocuments.subList(start, end);

        PageResult<RecentDocumentVO> pageResult = new PageResult<>();
        pageResult.setData(pagedDocuments);
        pageResult.setTotal((long) total);
        pageResult.setPage(page);
        pageResult.setPageSize(pageSize);

        return pageResult;
    }

    @Override
    public RecentDocumentVO.DocumentDetail getDocumentDetail(Long documentId) {
        log.info("获取文档详情, documentId: {}", documentId);

        RecentDocumentVO.DocumentDetail detail = new RecentDocumentVO.DocumentDetail();
        detail.setDocumentId(documentId);
        detail.setDocumentNo("DOC-2024-" + String.format("%06d", documentId));
        detail.setDocumentName("物业服务合同");
        detail.setDocumentType("合同");
        detail.setStatus(RecentDocumentVO.DocumentStatus.EDITING);
        detail.setContent("这是文档的详细内容...");
        detail.setSummary("本文档为XX小区物业服务合同，包含服务范围、服务标准、付款方式等条款。");

        detail.setProjectId("PRJ001");
        detail.setProjectName("XX小区物业服务项目");
        detail.setTemplateId("TPL001");
        detail.setTemplateName("物业服务合同模板");
        detail.setCategory("法务");
        detail.setVersion(3);
        detail.setFileSize(2048000L);
        detail.setFileUrl("/files/documents/doc_" + documentId + ".docx");
        detail.setThumbnailUrl("/files/thumbnails/doc_" + documentId + ".jpg");

        detail.setCreator("USER001");
        detail.setCreatorName("张三");
        detail.setCreatorAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang");
        detail.setCreatorDepartment("法务部");

        detail.setCreateTime(LocalDateTime.now().minusDays(5));
        detail.setUpdateTime(LocalDateTime.now().minusHours(2));
        detail.setLastAccessTime(LocalDateTime.now().minusMinutes(10));
        detail.setLastEditTime(LocalDateTime.now().minusHours(2));

        detail.setIsCollaborative(true);
        detail.setIsArchived(false);
        detail.setIsFavorite(true);
        detail.setIsShared(true);
        detail.setAccessCount(25);
        detail.setEditCount(8);
        detail.setTags(Arrays.asList("合同", "物业", "重要"));
        detail.setDescription("XX小区2024年度物业服务合同");

        // 协作者
        List<RecentDocumentVO.Collaborator> collaborators = new ArrayList<>();
        RecentDocumentVO.Collaborator collab1 = new RecentDocumentVO.Collaborator();
        collab1.setUserId("USER002");
        collab1.setUserName("李四");
        collab1.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Li");
        collab1.setRole("编辑者");
        collab1.setIsOnline(true);
        collab1.setLastActiveTime(LocalDateTime.now().minusMinutes(5));
        collaborators.add(collab1);

        RecentDocumentVO.Collaborator collab2 = new RecentDocumentVO.Collaborator();
        collab2.setUserId("USER003");
        collab2.setUserName("王五");
        collab2.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Wang");
        collab2.setRole("查看者");
        collab2.setIsOnline(false);
        collab2.setLastActiveTime(LocalDateTime.now().minusHours(3));
        collaborators.add(collab2);

        detail.setCollaborators(collaborators);

        // 动态
        detail.setActivities(getDocumentActivities(documentId, 10));

        // 版本历史
        detail.setVersions(getVersionHistory(documentId));

        return detail;
    }

    @Override
    @Cacheable(value = "recent_documents", key = "#root.target.getCacheKey() + '_statistics'")
    public RecentDocumentVO.DocumentStatistics getDocumentStatistics() {
        log.info("获取文档统计信息");

        RecentDocumentVO.DocumentStatistics statistics = new RecentDocumentVO.DocumentStatistics();
        statistics.setTotalCount(128);
        statistics.setDraftCount(15);
        statistics.setEditingCount(28);
        statistics.setReviewingCount(12);
        statistics.setArchivedCount(73);
        statistics.setTodayCount(8);
        statistics.setWeekCount(35);
        statistics.setMonthCount(89);

        // 按类型统计
        RecentDocumentVO.TypeStatistics typeStats = new RecentDocumentVO.TypeStatistics();
        typeStats.setContractCount(45);
        typeStats.setReportCount(32);
        typeStats.setPlanCount(18);
        typeStats.setNoticeCount(23);
        typeStats.setOtherCount(10);
        statistics.setTypeStatistics(typeStats);

        // 按分类统计
        RecentDocumentVO.CategoryStatistics categoryStats = new RecentDocumentVO.CategoryStatistics();
        categoryStats.setLegalCount(38);
        categoryStats.setProcurementCount(25);
        categoryStats.setHrCount(20);
        categoryStats.setFinanceCount(22);
        categoryStats.setOperationCount(15);
        categoryStats.setOtherCount(8);
        statistics.setCategoryStatistics(categoryStats);

        return statistics;
    }

    @Override
    public List<RecentDocumentVO.DocumentActivity> getDocumentActivities(Long documentId, Integer limit) {
        log.info("获取文档动态, documentId: {}, limit: {}", documentId, limit);

        List<RecentDocumentVO.DocumentActivity> activities = new ArrayList<>();

        String[] activityTypes = {"EDIT", "COMMENT", "SHARE", "VERSION"};
        String[] users = {"张三", "李四", "王五", "赵六"};
        String[] contents = {
            "编辑了文档内容",
            "添加了评论：请注意第三条款的表述",
            "将文档分享给了法务部",
            "创建了新版本 v3.0"
        };

        for (int i = 0; i < Math.min(limit, 10); i++) {
            RecentDocumentVO.DocumentActivity activity = new RecentDocumentVO.DocumentActivity();
            activity.setActivityId((long) (i + 1));
            activity.setType(RecentDocumentVO.DocumentActivity.ActivityType.valueOf(activityTypes[i % 4]));
            activity.setUserId("USER00" + (i % 4 + 1));
            activity.setUserName(users[i % 4]);
            activity.setUserAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + users[i % 4]);
            activity.setContent(contents[i % 4]);
            activity.setDetails("");
            activity.setActivityTime(LocalDateTime.now().minusHours(i * 2));
            activities.add(activity);
        }

        return activities;
    }

    @Override
    public List<RecentDocumentVO.VersionHistory> getVersionHistory(Long documentId) {
        log.info("获取版本历史, documentId: {}", documentId);

        List<RecentDocumentVO.VersionHistory> versions = new ArrayList<>();

        for (int i = 3; i >= 1; i--) {
            RecentDocumentVO.VersionHistory version = new RecentDocumentVO.VersionHistory();
            version.setVersionId((long) i);
            version.setVersionNumber(i);
            version.setVersionName("v" + i + ".0");
            version.setChangeLog(i == 3 ? "修改第三条款，完善付款方式" :
                                i == 2 ? "更新服务标准描述" : "初始版本");
            version.setUserId("USER001");
            version.setUserName("张三");
            version.setUserAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang");
            version.setFileSize(2048000L + i * 100000);
            version.setFileUrl("/files/versions/doc_" + documentId + "_v" + i + ".docx");
            version.setCreateTime(LocalDateTime.now().minusDays(5 - i));
            versions.add(version);
        }

        return versions;
    }

    @Override
    public void executeDocumentAction(DocumentActionDTO actionDTO) {
        log.info("执行文档操作, documentId: {}, action: {}", actionDTO.getDocumentId(), actionDTO.getAction());

        switch (actionDTO.getAction()) {
            case "view":
                recordAccess(actionDTO.getDocumentId());
                break;
            case "archive":
                archiveDocument(actionDTO.getDocumentId(), actionDTO.getArchiveReason());
                break;
            case "share":
                shareDocument(actionDTO.getDocumentId(), actionDTO.getShareToUsers(),
                        actionDTO.getSharePermission(), actionDTO.getShareMessage());
                break;
            case "favorite":
                toggleFavorite(actionDTO.getDocumentId(), true);
                break;
            default:
                log.info("执行操作: {}", actionDTO.getAction());
        }
    }

    @Override
    public void batchDocumentAction(List<Long> documentIds, String action) {
        log.info("批量操作文档, documentIds: {}, action: {}", documentIds, action);

        for (Long documentId : documentIds) {
            DocumentActionDTO actionDTO = new DocumentActionDTO();
            actionDTO.setDocumentId(documentId);
            actionDTO.setAction(action);
            executeDocumentAction(actionDTO);
        }
    }

    @Override
    public void toggleFavorite(Long documentId, Boolean favorite) {
        log.info("收藏/取消收藏文档, documentId: {}, favorite: {}", documentId, favorite);
    }

    @Override
    public void archiveDocument(Long documentId, String reason) {
        log.info("归档文档, documentId: {}, reason: {}", documentId, reason);
    }

    @Override
    public void shareDocument(Long documentId, List<String> shareToUsers, String permission, String message) {
        log.info("分享文档, documentId: {}, users: {}, permission: {}", documentId, shareToUsers, permission);
    }

    @Override
    public String downloadDocument(Long documentId) {
        log.info("下载文档, documentId: {}", documentId);
        return "/downloads/doc_" + documentId + "_" + System.currentTimeMillis() + ".docx";
    }

    @Override
    public String previewDocument(Long documentId) {
        log.info("预览文档, documentId: {}", documentId);
        return "/preview/doc_" + documentId + ".html";
    }

    @Override
    public void recordAccess(Long documentId) {
        log.info("记录文档访问, documentId: {}", documentId);
    }

    @Override
    public List<RecentDocumentVO.Collaborator> getCollaborators(Long documentId) {
        log.info("获取协作者, documentId: {}", documentId);
        RecentDocumentVO.DocumentDetail detail = getDocumentDetail(documentId);
        return detail.getCollaborators();
    }

    @Override
    public String exportDocuments(RecentDocumentQueryDTO queryDTO) {
        log.info("导出文档列表");
        return "/exports/documents_" + System.currentTimeMillis() + ".xlsx";
    }

    @Override
    public String compareVersions(Long documentId, Integer version1, Integer version2) {
        log.info("版本对比, documentId: {}, v1: {}, v2: {}", documentId, version1, version2);
        return "/compare/doc_" + documentId + "_v" + version1 + "_v" + version2 + ".html";
    }

    // ============ 私有辅助方法 ============

    /**
     * 生成模拟文档数据
     */
    private List<RecentDocumentVO> generateMockDocuments() {
        List<RecentDocumentVO> documents = new ArrayList<>();

        String[] docTypes = {"合同", "报告", "计划", "通知", "其他"};
        String[] categories = {"法务", "采购", "人事", "财务", "运营"};
        String[] projects = {"XX小区物业服务项目", "YY大厦招标项目", "ZZ园区改造项目"};
        String[] creators = {"张三", "李四", "王五", "赵六", "孙七"};

        RecentDocumentVO.DocumentStatus[] statuses = {
                RecentDocumentVO.DocumentStatus.DRAFT,
                RecentDocumentVO.DocumentStatus.EDITING,
                RecentDocumentVO.DocumentStatus.REVIEWING,
                RecentDocumentVO.DocumentStatus.APPROVED,
                RecentDocumentVO.DocumentStatus.ARCHIVED
        };

        for (int i = 1; i <= 60; i++) {
            RecentDocumentVO doc = new RecentDocumentVO();
            doc.setDocumentId((long) i);
            doc.setDocumentNo("DOC-2024-" + String.format("%06d", i));
            doc.setDocumentName(docTypes[i % 5] + " - " + projects[i % 3]);
            doc.setDocumentType(docTypes[i % 5]);
            doc.setStatus(statuses[i % 5]);
            doc.setProjectId("PRJ" + String.format("%03d", i % 3 + 1));
            doc.setProjectName(projects[i % 3]);
            doc.setTemplateId("TPL" + String.format("%03d", i % 5 + 1));
            doc.setTemplateName(docTypes[i % 5] + "模板");
            doc.setCategory(categories[i % 5]);
            doc.setVersion(1 + i % 5);
            doc.setFileSize(1024000L + i * 50000);
            doc.setFileUrl("/files/documents/doc_" + i + ".docx");
            doc.setThumbnailUrl("/files/thumbnails/doc_" + i + ".jpg");

            doc.setCreator("USER" + String.format("%03d", i % 5 + 1));
            doc.setCreatorName(creators[i % 5]);
            doc.setCreatorAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + creators[i % 5]);
            doc.setLastEditor("USER" + String.format("%03d", (i + 1) % 5 + 1));
            doc.setLastEditorName(creators[(i + 1) % 5]);
            doc.setLastEditorAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + creators[(i + 1) % 5]);

            int daysAgo = i % 30;
            doc.setCreateTime(LocalDateTime.now().minusDays(daysAgo));
            doc.setUpdateTime(LocalDateTime.now().minusHours(i % 24));
            doc.setLastAccessTime(LocalDateTime.now().minusMinutes(i % 60));
            doc.setLastEditTime(LocalDateTime.now().minusHours((i % 12) + 1));

            doc.setIsCollaborative(i % 3 == 0);
            doc.setIsArchived(i % 7 == 0);
            doc.setIsFavorite(i % 5 == 0);
            doc.setIsShared(i % 4 == 0);
            doc.setHasNewVersion(i % 6 == 0);
            doc.setTags(Arrays.asList(docTypes[i % 5], categories[i % 5]));
            doc.setDescription("这是文档 " + i + " 的描述");

            // 协作者
            if (doc.getIsCollaborative()) {
                List<RecentDocumentVO.Collaborator> collaborators = new ArrayList<>();
                for (int j = 0; j < 2; j++) {
                    RecentDocumentVO.Collaborator collab = new RecentDocumentVO.Collaborator();
                    collab.setUserId("USER" + String.format("%03d", (i + j) % 5 + 1));
                    collab.setUserName(creators[(i + j) % 5]);
                    collab.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + creators[(i + j) % 5]);
                    collab.setRole(j == 0 ? "编辑者" : "查看者");
                    collab.setIsOnline(j == 0);
                    collab.setLastActiveTime(LocalDateTime.now().minusMinutes(j * 30));
                    collaborators.add(collab);
                }
                doc.setCollaborators(collaborators);
            }

            documents.add(doc);
        }

        return documents;
    }

    /**
     * 应用筛选条件
     */
    private List<RecentDocumentVO> applyFilters(List<RecentDocumentVO> documents, RecentDocumentQueryDTO queryDTO) {
        return documents.stream()
                .filter(doc -> {
                    // 关键词搜索
                    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
                        String keyword = queryDTO.getKeyword().toLowerCase();
                        return doc.getDocumentName().toLowerCase().contains(keyword) ||
                               doc.getDocumentNo().toLowerCase().contains(keyword) ||
                               (doc.getDescription() != null && doc.getDescription().toLowerCase().contains(keyword));
                    }
                    return true;
                })
                .filter(doc -> {
                    // 文档类型
                    if (queryDTO.getDocumentTypes() != null && !queryDTO.getDocumentTypes().isEmpty()) {
                        return queryDTO.getDocumentTypes().contains(doc.getDocumentType());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 文档状态
                    if (queryDTO.getStatuses() != null && !queryDTO.getStatuses().isEmpty()) {
                        return queryDTO.getStatuses().contains(doc.getStatus());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 分类
                    if (queryDTO.getCategories() != null && !queryDTO.getCategories().isEmpty()) {
                        return queryDTO.getCategories().contains(doc.getCategory());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 是否协作
                    if (queryDTO.getIsCollaborative() != null) {
                        return doc.getIsCollaborative().equals(queryDTO.getIsCollaborative());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 是否归档
                    if (queryDTO.getIsArchived() != null) {
                        return doc.getIsArchived().equals(queryDTO.getIsArchived());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 是否收藏
                    if (queryDTO.getIsFavorite() != null) {
                        return doc.getIsFavorite().equals(queryDTO.getIsFavorite());
                    }
                    return true;
                })
                .filter(doc -> {
                    // 是否有新版本
                    if (queryDTO.getHasNewVersion() != null) {
                        return doc.getHasNewVersion().equals(queryDTO.getHasNewVersion());
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * 应用排序
     */
    private List<RecentDocumentVO> applySort(List<RecentDocumentVO> documents, RecentDocumentQueryDTO queryDTO) {
        String sortField = queryDTO.getSortField();
        String sortOrder = queryDTO.getSortOrder();

        if (sortField == null || sortField.isEmpty()) {
            // 默认按最后访问时间降序
            documents.sort((d1, d2) -> d2.getLastAccessTime().compareTo(d1.getLastAccessTime()));
        } else {
            boolean isAsc = "ASC".equalsIgnoreCase(sortOrder);
            documents.sort((d1, d2) -> {
                int compare = 0;
                switch (sortField) {
                    case "createTime":
                        compare = d1.getCreateTime().compareTo(d2.getCreateTime());
                        break;
                    case "updateTime":
                        compare = d1.getUpdateTime().compareTo(d2.getUpdateTime());
                        break;
                    case "lastAccessTime":
                        compare = d1.getLastAccessTime().compareTo(d2.getLastAccessTime());
                        break;
                    case "name":
                        compare = d1.getDocumentName().compareTo(d2.getDocumentName());
                        break;
                    default:
                        break;
                }
                return isAsc ? compare : -compare;
            });
        }

        return documents;
    }

    /**
     * 获取缓存Key
     */
    private String getCacheKey() {
        String tenantId = TenantContext.getCurrentTenantId();
        String userId = "USER001"; // 实际从SecurityContext获取
        return tenantId + ":" + userId;
    }
}
