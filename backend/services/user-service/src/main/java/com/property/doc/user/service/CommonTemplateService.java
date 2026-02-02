package com.property.doc.user.service;

import com.property.doc.user.dto.TemplateActionDTO;
import com.property.doc.user.dto.TemplateQueryDTO;
import com.property.doc.user.dto.TemplateSaveDTO;
import com.property.doc.user.vo.CommonTemplateVO;
import com.property.doc.user.vo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 常用模板服务接口
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
public interface CommonTemplateService {

    /**
     * 查询常用模板列表（分页）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<CommonTemplateVO> queryTemplates(TemplateQueryDTO queryDTO);

    /**
     * 获取模板详情
     *
     * @param templateId 模板ID
     * @return 模板详情
     */
    CommonTemplateVO getTemplateDetail(Long templateId);

    /**
     * 新建模板
     *
     * @param saveDTO 保存数据
     * @return 模板ID
     */
    Long createTemplate(TemplateSaveDTO saveDTO);

    /**
     * 编辑模板
     *
     * @param saveDTO 保存数据
     * @return 是否成功
     */
    Boolean updateTemplate(TemplateSaveDTO saveDTO);

    /**
     * 删除模板
     *
     * @param templateId 模板ID
     * @return 是否成功
     */
    Boolean deleteTemplate(Long templateId);

    /**
     * 批量删除模板
     *
     * @param templateIds 模板ID列表
     * @return 是否成功
     */
    Boolean batchDeleteTemplates(List<Long> templateIds);

    /**
     * 收藏模板
     *
     * @param templateId 模板ID
     * @return 是否成功
     */
    Boolean favoriteTemplate(Long templateId);

    /**
     * 取消收藏模板
     *
     * @param templateId 模板ID
     * @return 是否成功
     */
    Boolean unfavoriteTemplate(Long templateId);

    /**
     * 批量收藏模板
     *
     * @param templateIds 模板ID列表
     * @return 是否成功
     */
    Boolean batchFavoriteTemplates(List<Long> templateIds);

    /**
     * 执行模板操作
     *
     * @param actionDTO 操作数据
     * @return 是否成功
     */
    Boolean executeAction(TemplateActionDTO actionDTO);

    /**
     * 使用模板创建文档
     *
     * @param templateId 模板ID
     * @param params     参数
     * @return 文档ID
     */
    Long useTemplate(Long templateId, Map<String, Object> params);

    /**
     * 获取模板预览信息
     *
     * @param templateId 模板ID
     * @return 预览信息
     */
    CommonTemplateVO.TemplatePreview getTemplatePreview(Long templateId);

    /**
     * 获取模板统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getTemplateStatistics();

    /**
     * 获取热门模板列表
     *
     * @param limit 数量限制
     * @return 模板列表
     */
    List<CommonTemplateVO> getHotTemplates(Integer limit);

    /**
     * 获取我收藏的模板列表
     *
     * @param limit 数量限制
     * @return 模板列表
     */
    List<CommonTemplateVO> getMyFavoriteTemplates(Integer limit);

    /**
     * 获取可用的模板标签列表
     *
     * @return 标签列表
     */
    List<String> getAvailableTags();

    /**
     * 下载模板
     *
     * @param templateId 模板ID
     * @return 文件URL
     */
    String downloadTemplate(Long templateId);

    /**
     * 复制模板
     *
     * @param templateId 模板ID
     * @return 新模板ID
     */
    Long copyTemplate(Long templateId);

    /**
     * 分享模板
     *
     * @param templateId 模板ID
     * @param userIds    用户ID列表
     * @return 是否成功
     */
    Boolean shareTemplate(Long templateId, List<Long> userIds);
}
