package com.property.doc.user.controller;

import com.property.doc.common.model.PageResult;
import com.property.doc.common.model.Result;
import com.property.doc.user.dto.DocumentActionDTO;
import com.property.doc.user.dto.RecentDocumentQueryDTO;
import com.property.doc.user.service.RecentDocumentService;
import com.property.doc.user.vo.RecentDocumentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 近期文档控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/recent-documents")
@RequiredArgsConstructor
@Tag(name = "近期文档", description = "工作中心近期文档管理API")
public class RecentDocumentController {

    private final RecentDocumentService recentDocumentService;

    /**
     * 分页查询近期文档
     */
    @PostMapping("/query")
    @Operation(summary = "查询近期文档", description = "支持多维度筛选和排序的近期文档查询")
    public Result<PageResult<RecentDocumentVO>> queryRecentDocuments(@RequestBody RecentDocumentQueryDTO queryDTO) {
        log.info("查询近期文档, queryDTO: {}", queryDTO);
        PageResult<RecentDocumentVO> result = recentDocumentService.queryRecentDocuments(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取文档详情
     */
    @GetMapping("/{documentId}")
    @Operation(summary = "获取文档详情", description = "获取指定文档的完整详情信息")
    public Result<RecentDocumentVO.DocumentDetail> getDocumentDetail(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("获取文档详情, documentId: {}", documentId);
        RecentDocumentVO.DocumentDetail detail = recentDocumentService.getDocumentDetail(documentId);
        return Result.success(detail);
    }

    /**
     * 获取文档统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取文档统计", description = "获取当前用户的文档统计信息")
    public Result<RecentDocumentVO.DocumentStatistics> getDocumentStatistics() {
        log.info("获取文档统计");
        RecentDocumentVO.DocumentStatistics statistics = recentDocumentService.getDocumentStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取文档动态
     */
    @GetMapping("/{documentId}/activities")
    @Operation(summary = "获取文档动态", description = "获取指定文档的动态更新记录")
    public Result<List<RecentDocumentVO.DocumentActivity>> getDocumentActivities(
            @Parameter(description = "文档ID") @PathVariable Long documentId,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取文档动态, documentId: {}, limit: {}", documentId, limit);
        List<RecentDocumentVO.DocumentActivity> activities = recentDocumentService.getDocumentActivities(documentId, limit);
        return Result.success(activities);
    }

    /**
     * 获取版本历史
     */
    @GetMapping("/{documentId}/versions")
    @Operation(summary = "获取版本历史", description = "获取指定文档的版本历史记录")
    public Result<List<RecentDocumentVO.VersionHistory>> getVersionHistory(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("获取版本历史, documentId: {}", documentId);
        List<RecentDocumentVO.VersionHistory> versions = recentDocumentService.getVersionHistory(documentId);
        return Result.success(versions);
    }

    /**
     * 执行文档操作
     */
    @PostMapping("/action")
    @Operation(summary = "执行文档操作", description = "执行文档操作（查看/编辑/下载/分享/归档/删除等）")
    public Result<Void> executeDocumentAction(@RequestBody DocumentActionDTO actionDTO) {
        log.info("执行文档操作, actionDTO: {}", actionDTO);
        recentDocumentService.executeDocumentAction(actionDTO);
        return Result.success("操作成功");
    }

    /**
     * 批量操作文档
     */
    @PostMapping("/batch-action")
    @Operation(summary = "批量操作文档", description = "批量执行文档操作")
    public Result<Void> batchDocumentAction(
            @Parameter(description = "文档ID列表") @RequestParam List<Long> documentIds,
            @Parameter(description = "操作类型") @RequestParam String action) {
        log.info("批量操作文档, documentIds: {}, action: {}", documentIds, action);
        recentDocumentService.batchDocumentAction(documentIds, action);
        return Result.success("批量操作成功");
    }

    /**
     * 收藏/取消收藏文档
     */
    @PutMapping("/{documentId}/favorite")
    @Operation(summary = "收藏文档", description = "收藏或取消收藏指定文档")
    public Result<Void> toggleFavorite(
            @Parameter(description = "文档ID") @PathVariable Long documentId,
            @Parameter(description = "是否收藏") @RequestParam Boolean favorite) {
        log.info("收藏文档, documentId: {}, favorite: {}", documentId, favorite);
        recentDocumentService.toggleFavorite(documentId, favorite);
        return Result.success(favorite ? "收藏成功" : "取消收藏成功");
    }

    /**
     * 归档文档
     */
    @PostMapping("/{documentId}/archive")
    @Operation(summary = "归档文档", description = "将文档归档")
    public Result<Void> archiveDocument(
            @Parameter(description = "文档ID") @PathVariable Long documentId,
            @Parameter(description = "归档原因") @RequestParam(required = false) String reason) {
        log.info("归档文档, documentId: {}, reason: {}", documentId, reason);
        recentDocumentService.archiveDocument(documentId, reason);
        return Result.success("归档成功");
    }

    /**
     * 分享文档
     */
    @PostMapping("/{documentId}/share")
    @Operation(summary = "分享文档", description = "分享文档给其他用户")
    public Result<Void> shareDocument(
            @Parameter(description = "文档ID") @PathVariable Long documentId,
            @Parameter(description = "分享对象") @RequestParam List<String> shareToUsers,
            @Parameter(description = "分享权限") @RequestParam String permission,
            @Parameter(description = "分享消息") @RequestParam(required = false) String message) {
        log.info("分享文档, documentId: {}, users: {}, permission: {}", documentId, shareToUsers, permission);
        recentDocumentService.shareDocument(documentId, shareToUsers, permission, message);
        return Result.success("分享成功");
    }

    /**
     * 下载文档
     */
    @GetMapping("/{documentId}/download")
    @Operation(summary = "下载文档", description = "获取文档下载链接")
    public Result<String> downloadDocument(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("下载文档, documentId: {}", documentId);
        String downloadUrl = recentDocumentService.downloadDocument(documentId);
        return Result.success(downloadUrl);
    }

    /**
     * 预览文档
     */
    @GetMapping("/{documentId}/preview")
    @Operation(summary = "预览文档", description = "获取文档预览链接")
    public Result<String> previewDocument(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("预览文档, documentId: {}", documentId);
        String previewUrl = recentDocumentService.previewDocument(documentId);
        return Result.success(previewUrl);
    }

    /**
     * 记录访问
     */
    @PostMapping("/{documentId}/access")
    @Operation(summary = "记录访问", description = "记录文档访问")
    public Result<Void> recordAccess(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("记录访问, documentId: {}", documentId);
        recentDocumentService.recordAccess(documentId);
        return Result.success("记录成功");
    }

    /**
     * 获取协作者列表
     */
    @GetMapping("/{documentId}/collaborators")
    @Operation(summary = "获取协作者", description = "获取文档的协作者列表")
    public Result<List<RecentDocumentVO.Collaborator>> getCollaborators(
            @Parameter(description = "文档ID") @PathVariable Long documentId) {
        log.info("获取协作者, documentId: {}", documentId);
        List<RecentDocumentVO.Collaborator> collaborators = recentDocumentService.getCollaborators(documentId);
        return Result.success(collaborators);
    }

    /**
     * 导出文档列表
     */
    @PostMapping("/export")
    @Operation(summary = "导出文档列表", description = "导出筛选后的文档列表为Excel文件")
    public Result<String> exportDocuments(@RequestBody RecentDocumentQueryDTO queryDTO) {
        log.info("导出文档列表");
        String fileUrl = recentDocumentService.exportDocuments(queryDTO);
        return Result.success(fileUrl);
    }

    /**
     * 版本对比
     */
    @GetMapping("/{documentId}/compare")
    @Operation(summary = "版本对比", description = "对比文档的两个版本")
    public Result<String> compareVersions(
            @Parameter(description = "文档ID") @PathVariable Long documentId,
            @Parameter(description = "版本1") @RequestParam Integer version1,
            @Parameter(description = "版本2") @RequestParam Integer version2) {
        log.info("版本对比, documentId: {}, v1: {}, v2: {}", documentId, version1, version2);
        String compareUrl = recentDocumentService.compareVersions(documentId, version1, version2);
        return Result.success(compareUrl);
    }
}
