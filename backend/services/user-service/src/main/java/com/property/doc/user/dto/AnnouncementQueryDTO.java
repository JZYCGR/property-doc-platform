package com.property.doc.user.dto;

import com.property.doc.user.vo.AnnouncementVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告查询DTO
 *
 * @author Claude
 * @version 1.5.0
 * @since 2024-01-31
 */
@Data
public class AnnouncementQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关键字（标题、内容）
     */
    private String keyword;

    /**
     * 公告类型列表
     */
    private List<AnnouncementVO.AnnouncementType> types;

    /**
     * 优先级列表
     */
    private List<AnnouncementVO.Priority> priorities;

    /**
     * 公告状态列表
     */
    private List<AnnouncementVO.AnnouncementStatus> statuses;

    /**
     * 是否仅显示未读
     */
    private Boolean onlyUnread;

    /**
     * 是否仅显示已读
     */
    private Boolean onlyRead;

    /**
     * 是否仅显示收藏
     */
    private Boolean onlyFavorite;

    /**
     * 是否仅显示置顶
     */
    private Boolean onlyTop;

    /**
     * 是否仅显示我发布的
     */
    private Boolean onlyMyPublished;

    /**
     * 发布人ID列表
     */
    private List<Long> publisherIds;

    /**
     * 部门ID列表
     */
    private List<Long> departmentIds;

    /**
     * 时间范围
     */
    private TimeRange timeRange;

    /**
     * 自定义开始时间
     */
    private LocalDateTime startTime;

    /**
     * 自定义结束时间
     */
    private LocalDateTime endTime;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 是否包含附件
     */
    private Boolean hasAttachment;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序方式（ASC/DESC）
     */
    private String sortOrder;

    /**
     * 页码
     */
    private Integer pageNum;

    /**
     * 每页数量
     */
    private Integer pageSize;

    /**
     * 时间范围枚举
     */
    public enum TimeRange {
        /**
         * 今天
         */
        TODAY,

        /**
         * 昨天
         */
        YESTERDAY,

        /**
         * 最近7天
         */
        LAST_7_DAYS,

        /**
         * 最近30天
         */
        LAST_30_DAYS,

        /**
         * 本月
         */
        THIS_MONTH,

        /**
         * 上月
         */
        LAST_MONTH,

        /**
         * 最近3个月
         */
        LAST_3_MONTHS,

        /**
         * 自定义
         */
        CUSTOM
    }

    /**
     * 构造函数，设置默认值
     */
    public AnnouncementQueryDTO() {
        this.pageNum = 1;
        this.pageSize = 20;
        this.sortField = "publishTime";
        this.sortOrder = "DESC";
        this.onlyUnread = false;
        this.onlyRead = false;
        this.onlyFavorite = false;
        this.onlyTop = false;
        this.onlyMyPublished = false;
        this.hasAttachment = null;
    }
}
