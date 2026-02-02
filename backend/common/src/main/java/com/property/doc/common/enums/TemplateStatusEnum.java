package com.property.doc.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 模板状态枚举
 */
@Getter
@AllArgsConstructor
public enum TemplateStatusEnum {

    DRAFT("DRAFT", "草稿", "模板编辑中"),
    PENDING_REVIEW("PENDING_REVIEW", "待审核", "已提交审核，等待审批"),
    REJECTED("REJECTED", "已驳回", "审核未通过，需修改"),
    PUBLISHED("PUBLISHED", "已发布", "审核通过，正式启用"),
    ARCHIVED("ARCHIVED", "已归档", "停用归档，不可使用"),
    DEPRECATED("DEPRECATED", "已废弃", "被新版本替代");

    private final String code;
    private final String name;
    private final String description;

    public static TemplateStatusEnum getByCode(String code) {
        for (TemplateStatusEnum statusEnum : values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum;
            }
        }
        return null;
    }
}
