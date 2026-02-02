package com.property.doc.user.dto;

import com.property.doc.user.vo.CommonTemplateVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 模板查询DTO
 *
 * @author Claude
 * @version 1.4.0
 * @since 2024-01-31
 */
@Data
public class TemplateQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关键字（模板名称、描述）
     */
    private String keyword;

    /**
     * 模板类型列表
     */
    private List<CommonTemplateVO.TemplateType> templateTypes;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 模板状态列表
     */
    private List<CommonTemplateVO.TemplateStatus> statuses;

    /**
     * 是否仅显示收藏
     */
    private Boolean onlyFavorite;

    /**
     * 是否仅显示公开模板
     */
    private Boolean onlyPublic;

    /**
     * 是否仅显示我创建的
     */
    private Boolean onlyMyCreated;

    /**
     * 创建人ID列表
     */
    private List<Long> creatorIds;

    /**
     * 最近使用时间范围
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
     * 文件格式列表
     */
    private List<String> fileFormats;

    /**
     * 最小使用次数
     */
    private Integer minUsageCount;

    /**
     * 最大使用次数
     */
    private Integer maxUsageCount;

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
    public TemplateQueryDTO() {
        this.pageNum = 1;
        this.pageSize = 20;
        this.sortField = "lastUsedTime";
        this.sortOrder = "DESC";
        this.onlyFavorite = false;
        this.onlyPublic = false;
        this.onlyMyCreated = false;
    }
}
