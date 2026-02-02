package com.property.doc.user.dto;

import com.property.doc.user.vo.DocumentVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 文档保存DTO
 *
 * @author Claude
 * @version 1.6.0
 * @since 2024-01-31
 */
@Data
public class DocumentSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文档ID（编辑时必填）
     */
    private Long documentId;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文档内容（富文本HTML）
     */
    private String content;

    /**
     * 文档摘要
     */
    private String summary;

    /**
     * 文档类型
     */
    private DocumentVO.DocumentType documentType;

    /**
     * 是否保存为草稿
     */
    private Boolean saveAsDraft;

    /**
     * 是否发布
     */
    private Boolean publish;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 类别
     */
    private String category;

    /**
     * 负责人ID
     */
    private Long ownerId;

    /**
     * 模板ID（从模板创建时传入）
     */
    private Long templateId;

    /**
     * 附件ID列表
     */
    private List<Long> attachmentIds;

    /**
     * 协作者ID列表
     */
    private List<Long> collaboratorIds;

    /**
     * 是否启用协同编辑
     */
    private Boolean enableCollaboration;

    /**
     * 版本说明
     */
    private String changeLog;

    /**
     * 是否自动保存
     */
    private Boolean isAutoSave;
}
