package com.property.doc.user.service;

import com.property.doc.user.dto.AnnouncementActionDTO;
import com.property.doc.user.dto.AnnouncementQueryDTO;
import com.property.doc.user.dto.AnnouncementSaveDTO;
import com.property.doc.user.vo.AnnouncementVO;
import com.property.doc.user.vo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 通知公告服务接口
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
public interface AnnouncementService {

    /**
     * 查询通知公告列表（分页）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<AnnouncementVO> queryAnnouncements(AnnouncementQueryDTO queryDTO);

    /**
     * 获取公告详情
     *
     * @param announcementId 公告ID
     * @return 公告详情
     */
    AnnouncementVO getAnnouncementDetail(Long announcementId);

    /**
     * 新建公告
     *
     * @param saveDTO 保存数据
     * @return 公告ID
     */
    Long createAnnouncement(AnnouncementSaveDTO saveDTO);

    /**
     * 编辑公告
     *
     * @param saveDTO 保存数据
     * @return 是否成功
     */
    Boolean updateAnnouncement(AnnouncementSaveDTO saveDTO);

    /**
     * 删除公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean deleteAnnouncement(Long announcementId);

    /**
     * 批量删除公告
     *
     * @param announcementIds 公告ID列表
     * @return 是否成功
     */
    Boolean batchDeleteAnnouncements(List<Long> announcementIds);

    /**
     * 标记已读
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean markAsRead(Long announcementId);

    /**
     * 标记未读
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean markAsUnread(Long announcementId);

    /**
     * 批量标记已读
     *
     * @param announcementIds 公告ID列表
     * @return 是否成功
     */
    Boolean batchMarkAsRead(List<Long> announcementIds);

    /**
     * 全部标记已读
     *
     * @return 是否成功
     */
    Boolean markAllAsRead();

    /**
     * 收藏公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean favoriteAnnouncement(Long announcementId);

    /**
     * 取消收藏公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean unfavoriteAnnouncement(Long announcementId);

    /**
     * 发布公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean publishAnnouncement(Long announcementId);

    /**
     * 下线公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean offlineAnnouncement(Long announcementId);

    /**
     * 置顶公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean topAnnouncement(Long announcementId);

    /**
     * 取消置顶公告
     *
     * @param announcementId 公告ID
     * @return 是否成功
     */
    Boolean untopAnnouncement(Long announcementId);

    /**
     * 执行公告操作
     *
     * @param actionDTO 操作数据
     * @return 是否成功
     */
    Boolean executeAction(AnnouncementActionDTO actionDTO);

    /**
     * 获取公告统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getAnnouncementStatistics();

    /**
     * 获取未读公告数量
     *
     * @return 未读数量
     */
    Integer getUnreadCount();

    /**
     * 获取最新公告列表
     *
     * @param limit 数量限制
     * @return 公告列表
     */
    List<AnnouncementVO> getLatestAnnouncements(Integer limit);

    /**
     * 获取我收藏的公告列表
     *
     * @param limit 数量限制
     * @return 公告列表
     */
    List<AnnouncementVO> getMyFavoriteAnnouncements(Integer limit);

    /**
     * 下载附件
     *
     * @param attachmentId 附件ID
     * @return 文件URL
     */
    String downloadAttachment(Long attachmentId);
}
