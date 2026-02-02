package com.property.doc.user.service;

import com.property.doc.common.model.PageResult;
import com.property.doc.user.dto.DocumentActionDTO;
import com.property.doc.user.dto.RecentDocumentQueryDTO;
import com.property.doc.user.vo.RecentDocumentVO;

import java.util.List;

/**
 * 近期文档服务接口
 */
public interface RecentDocumentService {

    /**
     * 分页查询近期文档
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<RecentDocumentVO> queryRecentDocuments(RecentDocumentQueryDTO queryDTO);

    /**
     * 获取文档详情
     *
     * @param documentId 文档ID
     * @return 文档详情
     */
    RecentDocumentVO.DocumentDetail getDocumentDetail(Long documentId);

    /**
     * 获取文档统计信息
     *
     * @return 统计信息
     */
    RecentDocumentVO.DocumentStatistics getDocumentStatistics();

    /**
     * 获取文档动态
     *
     * @param documentId 文档ID
     * @param limit 限制数量
     * @return 动态列表
     */
    List<RecentDocumentVO.DocumentActivity> getDocumentActivities(Long documentId, Integer limit);

    /**
     * 获取文档版本历史
     *
     * @param documentId 文档ID
     * @return 版本历史列表
     */
    List<RecentDocumentVO.VersionHistory> getVersionHistory(Long documentId);

    /**
     * 执行文档操作
     *
     * @param actionDTO 操作信息
     */
    void executeDocumentAction(DocumentActionDTO actionDTO);

    /**
     * 批量操作文档
     *
     * @param documentIds 文档ID列表
     * @param action 操作类型
     */
    void batchDocumentAction(List<Long> documentIds, String action);

    /**
     * 收藏/取消收藏文档
     *
     * @param documentId 文档ID
     * @param favorite 是否收藏
     */
    void toggleFavorite(Long documentId, Boolean favorite);

    /**
     * 归档文档
     *
     * @param documentId 文档ID
     * @param reason 归档原因
     */
    void archiveDocument(Long documentId, String reason);

    /**
     * 分享文档
     *
     * @param documentId 文档ID
     * @param shareToUsers 分享对象
     * @param permission 分享权限
     * @param message 分享消息
     */
    void shareDocument(Long documentId, List<String> shareToUsers, String permission, String message);

    /**
     * 下载文档
     *
     * @param documentId 文档ID
     * @return 文件下载URL
     */
    String downloadDocument(Long documentId);

    /**
     * 预览文档
     *
     * @param documentId 文档ID
     * @return 预览URL
     */
    String previewDocument(Long documentId);

    /**
     * 记录文档访问
     *
     * @param documentId 文档ID
     */
    void recordAccess(Long documentId);

    /**
     * 获取协作者列表
     *
     * @param documentId 文档ID
     * @return 协作者列表
     */
    List<RecentDocumentVO.Collaborator> getCollaborators(Long documentId);

    /**
     * 导出文档列表
     *
     * @param queryDTO 查询条件
     * @return 导出文件URL
     */
    String exportDocuments(RecentDocumentQueryDTO queryDTO);

    /**
     * 版本对比
     *
     * @param documentId 文档ID
     * @param version1 版本1
     * @param version2 版本2
     * @return 对比结果
     */
    String compareVersions(Long documentId, Integer version1, Integer version2);
}
