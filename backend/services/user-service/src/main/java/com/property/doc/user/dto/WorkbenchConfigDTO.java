package com.property.doc.user.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 工作台配置DTO
 */
@Data
public class WorkbenchConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 模块配置
     */
    private List<ModuleConfig> modules;

    /**
     * 主题配置
     */
    private ThemeConfig theme;

    /**
     * 快捷操作配置
     */
    private List<String> quickActions;

    /**
     * 模块配置
     */
    @Data
    public static class ModuleConfig implements Serializable {
        private String moduleId;        // 模块ID
        private String moduleName;      // 模块名称
        private Boolean visible;        // 是否显示
        private Integer order;          // 排序
        private ModulePosition position; // 位置

        @Data
        public static class ModulePosition implements Serializable {
            private String area;        // 区域 LEFT/CENTER/RIGHT
            private Integer row;        // 行
            private Integer col;        // 列
        }
    }

    /**
     * 主题配置
     */
    @Data
    public static class ThemeConfig implements Serializable {
        private String primaryColor;    // 主题色
        private String fontSize;         // 字体大小 SMALL/MEDIUM/LARGE
        private String mode;             // 模式 LIGHT/DARK
        private String layout;           // 布局 TWO_COLUMN/THREE_COLUMN
    }
}
