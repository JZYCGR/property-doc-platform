package com.property.doc.user.dto;

import com.property.doc.user.vo.CommonTemplateVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 模板保存DTO（新建/编辑）
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Data
public class TemplateSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模板ID（编辑时必填）
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板类型
     */
    private CommonTemplateVO.TemplateType templateType;

    /**
     * 模板标签列表
     */
    private List<String> tags;

    /**
     * 模板描述
     */
    private String description;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件格式
     */
    private String fileFormat;

    /**
     * 是否公开（团队共享）
     */
    private Boolean isPublic;

    /**
     * 模板状态
     */
    private CommonTemplateVO.TemplateStatus status;

    /**
     * 缩略图URL
     */
    private String thumbnailUrl;

    /**
     * 内容摘要
     */
    private String contentSummary;

    /**
     * 页数
     */
    private Integer pageCount;

    /**
     * 章节列表
     */
    private List<ChapterDTO> chapters;

    /**
     * 字段列表（表单模板）
     */
    private List<FieldDTO> fields;

    /**
     * 章节DTO
     */
    @Data
    public static class ChapterDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private String chapterName;
        private Integer chapterOrder;
        private String pageRange;
    }

    /**
     * 字段DTO
     */
    @Data
    public static class FieldDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private String fieldName;
        private String fieldType;
        private Boolean required;
        private String defaultValue;
    }
}
