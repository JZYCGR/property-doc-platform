package com.property.doc.user.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 审批操作DTO
 */
@Data
public class ApprovalActionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 审批结果: approve(同意), reject(驳回), transfer(转交), defer(暂缓)
     */
    private String approvalResult;

    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 转交对象（转交时必填）
     */
    private String transferTo;

    /**
     * 转交原因（转交时必填）
     */
    private String transferReason;

    /**
     * 附件文件ID列表
     */
    private List<Long> attachmentIds;

    /**
     * 是否通知相关人员
     */
    private Boolean notifyRelated = true;

    /**
     * 签名（如需要）
     */
    private String signature;
}
