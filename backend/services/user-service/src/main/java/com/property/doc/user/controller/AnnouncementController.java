package com.property.doc.user.controller;

import com.property.doc.user.dto.AnnouncementActionDTO;
import com.property.doc.user.dto.AnnouncementQueryDTO;
import com.property.doc.user.dto.AnnouncementSaveDTO;
import com.property.doc.user.service.AnnouncementService;
import com.property.doc.user.vo.AnnouncementVO;
import com.property.doc.user.vo.PageResult;
import com.property.doc.user.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 通知公告控制器
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/announcements")
@RequiredArgsConstructor
@Tag(name = "通知公告管理", description = "通知公告相关接口")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    /**
     * 查询公告列表（分页）
     */
    @PostMapping("/query")
    @Operation(summary = "查询公告列表", description = "支持关键字搜索、类型筛选、优先级筛选等多维度查询")
    public Result<PageResult<AnnouncementVO>> queryAnnouncements(@RequestBody AnnouncementQueryDTO queryDTO) {
        log.info("查询公告列表 - 查询条件: {}", queryDTO);
        PageResult<AnnouncementVO> result = announcementService.queryAnnouncements(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{announcementId}")
    @Operation(summary = "获取公告详情", description = "获取指定公告的完整信息，自动标记为已读")
    public Result<AnnouncementVO> getAnnouncementDetail(@PathVariable Long announcementId) {
        log.info("获取公告详情 - 公告ID: {}", announcementId);
        AnnouncementVO announcement = announcementService.getAnnouncementDetail(announcementId);
        return Result.success(announcement);
    }

    /**
     * 新建公告
     */
    @PostMapping
    @Operation(summary = "新建公告", description = "创建新的公告")
    public Result<Long> createAnnouncement(@RequestBody AnnouncementSaveDTO saveDTO) {
        log.info("新建公告 - 标题: {}", saveDTO.getTitle());
        Long announcementId = announcementService.createAnnouncement(saveDTO);
        return Result.success(announcementId);
    }

    /**
     * 编辑公告
     */
    @PutMapping("/{announcementId}")
    @Operation(summary = "编辑公告", description = "更新公告信息")
    public Result<Void> updateAnnouncement(
            @PathVariable Long announcementId,
            @RequestBody AnnouncementSaveDTO saveDTO) {
        log.info("编辑公告 - 公告ID: {}", announcementId);
        saveDTO.setAnnouncementId(announcementId);
        announcementService.updateAnnouncement(saveDTO);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{announcementId}")
    @Operation(summary = "删除公告", description = "删除指定公告")
    public Result<Void> deleteAnnouncement(@PathVariable Long announcementId) {
        log.info("删除公告 - 公告ID: {}", announcementId);
        announcementService.deleteAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 批量删除公告
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除公告", description = "批量删除多个公告")
    public Result<Void> batchDeleteAnnouncements(@RequestBody List<Long> announcementIds) {
        log.info("批量删除公告 - 数量: {}", announcementIds.size());
        announcementService.batchDeleteAnnouncements(announcementIds);
        return Result.success();
    }

    /**
     * 标记已读
     */
    @PostMapping("/{announcementId}/read")
    @Operation(summary = "标记已读", description = "将公告标记为已读状态")
    public Result<Void> markAsRead(@PathVariable Long announcementId) {
        log.info("标记已读 - 公告ID: {}", announcementId);
        announcementService.markAsRead(announcementId);
        return Result.success();
    }

    /**
     * 标记未读
     */
    @DeleteMapping("/{announcementId}/read")
    @Operation(summary = "标记未读", description = "将公告标记为未读状态")
    public Result<Void> markAsUnread(@PathVariable Long announcementId) {
        log.info("标记未读 - 公告ID: {}", announcementId);
        announcementService.markAsUnread(announcementId);
        return Result.success();
    }

    /**
     * 批量标记已读
     */
    @PostMapping("/batch/read")
    @Operation(summary = "批量标记已读", description = "批量标记多个公告为已读")
    public Result<Void> batchMarkAsRead(@RequestBody List<Long> announcementIds) {
        log.info("批量标记已读 - 数量: {}", announcementIds.size());
        announcementService.batchMarkAsRead(announcementIds);
        return Result.success();
    }

    /**
     * 全部标记已读
     */
    @PostMapping("/read/all")
    @Operation(summary = "全部标记已读", description = "将所有公告标记为已读")
    public Result<Void> markAllAsRead() {
        log.info("全部标记已读");
        announcementService.markAllAsRead();
        return Result.success();
    }

    /**
     * 收藏公告
     */
    @PostMapping("/{announcementId}/favorite")
    @Operation(summary = "收藏公告", description = "将公告添加到收藏")
    public Result<Void> favoriteAnnouncement(@PathVariable Long announcementId) {
        log.info("收藏公告 - 公告ID: {}", announcementId);
        announcementService.favoriteAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 取消收藏公告
     */
    @DeleteMapping("/{announcementId}/favorite")
    @Operation(summary = "取消收藏公告", description = "从收藏中移除公告")
    public Result<Void> unfavoriteAnnouncement(@PathVariable Long announcementId) {
        log.info("取消收藏公告 - 公告ID: {}", announcementId);
        announcementService.unfavoriteAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 发布公告
     */
    @PostMapping("/{announcementId}/publish")
    @Operation(summary = "发布公告", description = "发布草稿状态的公告")
    public Result<Void> publishAnnouncement(@PathVariable Long announcementId) {
        log.info("发布公告 - 公告ID: {}", announcementId);
        announcementService.publishAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 下线公告
     */
    @PostMapping("/{announcementId}/offline")
    @Operation(summary = "下线公告", description = "将已发布的公告下线")
    public Result<Void> offlineAnnouncement(@PathVariable Long announcementId) {
        log.info("下线公告 - 公告ID: {}", announcementId);
        announcementService.offlineAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 置顶公告
     */
    @PostMapping("/{announcementId}/top")
    @Operation(summary = "置顶公告", description = "将公告置顶显示")
    public Result<Void> topAnnouncement(@PathVariable Long announcementId) {
        log.info("置顶公告 - 公告ID: {}", announcementId);
        announcementService.topAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 取消置顶公告
     */
    @DeleteMapping("/{announcementId}/top")
    @Operation(summary = "取消置顶公告", description = "取消公告的置顶状态")
    public Result<Void> untopAnnouncement(@PathVariable Long announcementId) {
        log.info("取消置顶公告 - 公告ID: {}", announcementId);
        announcementService.untopAnnouncement(announcementId);
        return Result.success();
    }

    /**
     * 执行公告操作
     */
    @PostMapping("/action")
    @Operation(summary = "执行公告操作", description = "执行公告的各类操作")
    public Result<Void> executeAction(@RequestBody AnnouncementActionDTO actionDTO) {
        log.info("执行公告操作 - 操作类型: {}, 公告ID: {}",
                actionDTO.getActionType(), actionDTO.getAnnouncementId());
        announcementService.executeAction(actionDTO);
        return Result.success();
    }

    /**
     * 获取公告统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取公告统计信息", description = "获取公告的各类统计数据")
    public Result<Map<String, Object>> getAnnouncementStatistics() {
        log.info("获取公告统计信息");
        Map<String, Object> statistics = announcementService.getAnnouncementStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取未读公告数量
     */
    @GetMapping("/unread/count")
    @Operation(summary = "获取未读公告数量", description = "获取当前用户的未读公告数量")
    public Result<Integer> getUnreadCount() {
        log.info("获取未读公告数量");
        Integer count = announcementService.getUnreadCount();
        return Result.success(count);
    }

    /**
     * 获取最新公告列表
     */
    @GetMapping("/latest")
    @Operation(summary = "获取最新公告", description = "获取最新发布的公告列表")
    public Result<List<AnnouncementVO>> getLatestAnnouncements(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取最新公告 - 限制数量: {}", limit);
        List<AnnouncementVO> announcements = announcementService.getLatestAnnouncements(limit);
        return Result.success(announcements);
    }

    /**
     * 获取我收藏的公告列表
     */
    @GetMapping("/favorites")
    @Operation(summary = "获取我收藏的公告", description = "获取当前用户收藏的公告列表")
    public Result<List<AnnouncementVO>> getMyFavoriteAnnouncements(
            @RequestParam(defaultValue = "20") Integer limit) {
        log.info("获取我收藏的公告 - 限制数量: {}", limit);
        List<AnnouncementVO> announcements = announcementService.getMyFavoriteAnnouncements(limit);
        return Result.success(announcements);
    }

    /**
     * 下载附件
     */
    @GetMapping("/attachments/{attachmentId}/download")
    @Operation(summary = "下载附件", description = "下载公告的附件文件")
    public Result<String> downloadAttachment(@PathVariable Long attachmentId) {
        log.info("下载附件 - 附件ID: {}", attachmentId);
        String fileUrl = announcementService.downloadAttachment(attachmentId);
        return Result.success(fileUrl);
    }
}
