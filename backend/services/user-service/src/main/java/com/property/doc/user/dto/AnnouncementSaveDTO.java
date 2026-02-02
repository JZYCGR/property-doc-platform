package com.property.doc.user.dto;

import com.property.doc.user.vo.AnnouncementVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告保存DTO（新建/编辑）
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Data
public class AnnouncementSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 公告ID（编辑时必填）
     */
    private Long announcementId;

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 内容摘要
     */
    private String summary;

    /**
     * 公告类型
     */
    private AnnouncementVO.AnnouncementType type;

    /**
     * 优先级
     */
    private AnnouncementVO.Priority priority;

    /**
     * 公告状态
     */
    private AnnouncementVO.AnnouncementStatus status;

    /**
     * 生效时间
     */
    private LocalDateTime effectiveTime;

    /**
     * 失效时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 附件ID列表
     */
    private List<Long> attachmentIds;

    /**
     * 附件信息列表
     */
    private List<AttachmentDTO> attachments;

    /**
     * 目标受众
     */
    private TargetAudienceDTO targetAudience;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 是否立即发布
     */
    private Boolean publishNow;

    /**
     * 附件DTO
     */
    @Data
    public static class AttachmentDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long attachmentId;
        private String fileName;
        private String fileUrl;
        private Long fileSize;
        private String fileType;
    }

    /**
     * 目标受众DTO
     */
    @Data
    public static class TargetAudienceDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private AnnouncementVO.TargetAudience.AudienceScope scope;
        private List<Long> departmentIds;
        private List<Long> roleIds;
        private List<Long> userIds;
    }
}
