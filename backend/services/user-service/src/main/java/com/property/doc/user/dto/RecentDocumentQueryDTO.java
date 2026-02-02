package com.property.doc.user.dto;

import com.property.doc.user.vo.RecentDocumentVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 近期文档查询条件DTO
 */
@Data
public class RecentDocumentQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关键词搜索
     */
    private String keyword;

    /**
     * 文档类型
     */
    private List<String> documentTypes;

    /**
     * 文档状态
     */
    private List<RecentDocumentVO.DocumentStatus> statuses;

    /**
     * 文档分类
     */
    private List<String> categories;

    /**
     * 关联项目ID列表
     */
    private List<String> projectIds;

    /**
     * 创建时间起始
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束
     */
    private LocalDateTime createTimeEnd;

    /**
     * 最后访问时间起始
     */
    private LocalDateTime accessTimeStart;

    /**
     * 最后访问时间结束
     */
    private LocalDateTime accessTimeEnd;

    /**
     * 最后编辑时间起始
     */
    private LocalDateTime editTimeStart;

    /**
     * 最后编辑时间结束
     */
    private LocalDateTime editTimeEnd;

    /**
     * 是否协作文档
     */
    private Boolean isCollaborative;

    /**
     * 是否已归档
     */
    private Boolean isArchived;

    /**
     * 是否收藏
     */
    private Boolean isFavorite;

    /**
     * 是否共享
     */
    private Boolean isShared;

    /**
     * 是否有新版本
     */
    private Boolean hasNewVersion;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 最后编辑人
     */
    private String lastEditor;

    /**
     * 标签
     */
    private List<String> tags;

    /**
     * 时间范围快捷选项
     */
    private TimeRange timeRange;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序方向 ASC/DESC
     */
    private String sortOrder;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 20;

    /**
     * 时间范围枚举
     */
    public enum TimeRange {
        TODAY("今天"),
        YESTERDAY("昨天"),
        LAST_7_DAYS("最近7天"),
        LAST_30_DAYS("最近30天"),
        THIS_MONTH("本月"),
        LAST_MONTH("上月"),
        CUSTOM("自定义");

        private final String description;

        TimeRange(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
