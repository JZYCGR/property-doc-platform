package com.property.doc.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文档类型枚举
 */
@Getter
@AllArgsConstructor
public enum DocumentTypeEnum {

    CONTRACT("CONTRACT", "合同协议", "各类合同、协议文档"),
    TENDER("TENDER", "招标文件", "招标公告、招标文件、投标文件"),
    NOTICE("NOTICE", "通知公告", "内部通知、对外公告"),
    LETTER("LETTER", "函件", "函、复函、说明"),
    REPORT("REPORT", "报告", "工作报告、分析报告、总结报告"),
    PROTOCOL("PROTOCOL", "制度规范", "管理制度、操作规范、标准"),
    PLAN("PLAN", "计划方案", "工作计划、实施方案、策划方案"),
    RECORD("RECORD", "记录台账", "会议记录、巡检记录、维修台账"),
    CERTIFICATE("CERTIFICATE", "证明文件", "在职证明、收入证明、资质证明"),
    OTHER("OTHER", "其他", "其他类型文档");

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据编码获取枚举
     */
    public static DocumentTypeEnum getByCode(String code) {
        for (DocumentTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }
}
