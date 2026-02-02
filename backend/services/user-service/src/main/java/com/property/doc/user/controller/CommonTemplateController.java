package com.property.doc.user.controller;

import com.property.doc.user.dto.TemplateActionDTO;
import com.property.doc.user.dto.TemplateQueryDTO;
import com.property.doc.user.dto.TemplateSaveDTO;
import com.property.doc.user.service.CommonTemplateService;
import com.property.doc.user.vo.CommonTemplateVO;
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
 * 常用模板控制器
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/common-templates")
@RequiredArgsConstructor
@Tag(name = "常用模板管理", description = "常用模板相关接口")
public class CommonTemplateController {

    private final CommonTemplateService commonTemplateService;

    /**
     * 查询模板列表（分页）
     */
    @PostMapping("/query")
    @Operation(summary = "查询模板列表", description = "支持关键字搜索、类型筛选、标签筛选等多维度查询")
    public Result<PageResult<CommonTemplateVO>> queryTemplates(@RequestBody TemplateQueryDTO queryDTO) {
        log.info("查询模板列表 - 查询条件: {}", queryDTO);
        PageResult<CommonTemplateVO> result = commonTemplateService.queryTemplates(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/{templateId}")
    @Operation(summary = "获取模板详情", description = "获取指定模板的完整信息")
    public Result<CommonTemplateVO> getTemplateDetail(@PathVariable Long templateId) {
        log.info("获取模板详情 - 模板ID: {}", templateId);
        CommonTemplateVO template = commonTemplateService.getTemplateDetail(templateId);
        return Result.success(template);
    }

    /**
     * 新建模板
     */
    @PostMapping
    @Operation(summary = "新建模板", description = "创建新的模板")
    public Result<Long> createTemplate(@RequestBody TemplateSaveDTO saveDTO) {
        log.info("新建模板 - 模板名称: {}", saveDTO.getTemplateName());
        Long templateId = commonTemplateService.createTemplate(saveDTO);
        return Result.success(templateId);
    }

    /**
     * 编辑模板
     */
    @PutMapping("/{templateId}")
    @Operation(summary = "编辑模板", description = "更新模板信息")
    public Result<Void> updateTemplate(
            @PathVariable Long templateId,
            @RequestBody TemplateSaveDTO saveDTO) {
        log.info("编辑模板 - 模板ID: {}", templateId);
        saveDTO.setTemplateId(templateId);
        commonTemplateService.updateTemplate(saveDTO);
        return Result.success();
    }

    /**
     * 删除模板
     */
    @DeleteMapping("/{templateId}")
    @Operation(summary = "删除模板", description = "删除指定模板")
    public Result<Void> deleteTemplate(@PathVariable Long templateId) {
        log.info("删除模板 - 模板ID: {}", templateId);
        commonTemplateService.deleteTemplate(templateId);
        return Result.success();
    }

    /**
     * 批量删除模板
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除模板", description = "批量删除多个模板")
    public Result<Void> batchDeleteTemplates(@RequestBody List<Long> templateIds) {
        log.info("批量删除模板 - 数量: {}", templateIds.size());
        commonTemplateService.batchDeleteTemplates(templateIds);
        return Result.success();
    }

    /**
     * 收藏模板
     */
    @PostMapping("/{templateId}/favorite")
    @Operation(summary = "收藏模板", description = "将模板添加到收藏夹")
    public Result<Void> favoriteTemplate(@PathVariable Long templateId) {
        log.info("收藏模板 - 模板ID: {}", templateId);
        commonTemplateService.favoriteTemplate(templateId);
        return Result.success();
    }

    /**
     * 取消收藏模板
     */
    @DeleteMapping("/{templateId}/favorite")
    @Operation(summary = "取消收藏模板", description = "从收藏夹移除模板")
    public Result<Void> unfavoriteTemplate(@PathVariable Long templateId) {
        log.info("取消收藏模板 - 模板ID: {}", templateId);
        commonTemplateService.unfavoriteTemplate(templateId);
        return Result.success();
    }

    /**
     * 批量收藏模板
     */
    @PostMapping("/batch/favorite")
    @Operation(summary = "批量收藏模板", description = "批量收藏多个模板")
    public Result<Void> batchFavoriteTemplates(@RequestBody List<Long> templateIds) {
        log.info("批量收藏模板 - 数量: {}", templateIds.size());
        commonTemplateService.batchFavoriteTemplates(templateIds);
        return Result.success();
    }

    /**
     * 执行模板操作
     */
    @PostMapping("/action")
    @Operation(summary = "执行模板操作", description = "执行模板的各类操作（使用、下载、分享等）")
    public Result<Void> executeAction(@RequestBody TemplateActionDTO actionDTO) {
        log.info("执行模板操作 - 操作类型: {}, 模板ID: {}",
                actionDTO.getActionType(), actionDTO.getTemplateId());
        commonTemplateService.executeAction(actionDTO);
        return Result.success();
    }

    /**
     * 使用模板创建文档
     */
    @PostMapping("/{templateId}/use")
    @Operation(summary = "使用模板创建文档", description = "基于模板创建新文档")
    public Result<Long> useTemplate(
            @PathVariable Long templateId,
            @RequestBody(required = false) Map<String, Object> params) {
        log.info("使用模板创建文档 - 模板ID: {}", templateId);
        Long documentId = commonTemplateService.useTemplate(templateId, params);
        return Result.success(documentId);
    }

    /**
     * 获取模板预览信息
     */
    @GetMapping("/{templateId}/preview")
    @Operation(summary = "获取模板预览", description = "获取模板的预览信息")
    public Result<CommonTemplateVO.TemplatePreview> getTemplatePreview(@PathVariable Long templateId) {
        log.info("获取模板预览 - 模板ID: {}", templateId);
        CommonTemplateVO.TemplatePreview preview = commonTemplateService.getTemplatePreview(templateId);
        return Result.success(preview);
    }

    /**
     * 获取模板统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取模板统计信息", description = "获取模板的各类统计数据")
    public Result<Map<String, Object>> getTemplateStatistics() {
        log.info("获取模板统计信息");
        Map<String, Object> statistics = commonTemplateService.getTemplateStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取热门模板列表
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门模板", description = "获取使用次数最多的热门模板")
    public Result<List<CommonTemplateVO>> getHotTemplates(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热门模板 - 限制数量: {}", limit);
        List<CommonTemplateVO> templates = commonTemplateService.getHotTemplates(limit);
        return Result.success(templates);
    }

    /**
     * 获取我收藏的模板列表
     */
    @GetMapping("/favorites")
    @Operation(summary = "获取我收藏的模板", description = "获取当前用户收藏的模板列表")
    public Result<List<CommonTemplateVO>> getMyFavoriteTemplates(
            @RequestParam(defaultValue = "20") Integer limit) {
        log.info("获取我收藏的模板 - 限制数量: {}", limit);
        List<CommonTemplateVO> templates = commonTemplateService.getMyFavoriteTemplates(limit);
        return Result.success(templates);
    }

    /**
     * 获取可用标签列表
     */
    @GetMapping("/tags")
    @Operation(summary = "获取可用标签", description = "获取所有可用的模板标签")
    public Result<List<String>> getAvailableTags() {
        log.info("获取可用标签列表");
        List<String> tags = commonTemplateService.getAvailableTags();
        return Result.success(tags);
    }

    /**
     * 下载模板
     */
    @GetMapping("/{templateId}/download")
    @Operation(summary = "下载模板", description = "下载模板文件")
    public Result<String> downloadTemplate(@PathVariable Long templateId) {
        log.info("下载模板 - 模板ID: {}", templateId);
        String fileUrl = commonTemplateService.downloadTemplate(templateId);
        return Result.success(fileUrl);
    }

    /**
     * 复制模板
     */
    @PostMapping("/{templateId}/copy")
    @Operation(summary = "复制模板", description = "复制现有模板创建新模板")
    public Result<Long> copyTemplate(@PathVariable Long templateId) {
        log.info("复制模板 - 模板ID: {}", templateId);
        Long newTemplateId = commonTemplateService.copyTemplate(templateId);
        return Result.success(newTemplateId);
    }

    /**
     * 分享模板
     */
    @PostMapping("/{templateId}/share")
    @Operation(summary = "分享模板", description = "分享模板给其他用户")
    public Result<Void> shareTemplate(
            @PathVariable Long templateId,
            @RequestBody List<Long> userIds) {
        log.info("分享模板 - 模板ID: {}, 目标用户数: {}", templateId, userIds.size());
        commonTemplateService.shareTemplate(templateId, userIds);
        return Result.success();
    }
}
