package com.property.doc.common.exception;

/**
 * 租户相关异常
 */
public class TenantException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public TenantException(String message) {
        super(403, message);
    }

    public TenantException(String message, Throwable cause) {
        super(403, message, cause);
    }

    /**
     * 租户ID为空
     */
    public static TenantException tenantIdIsNull() {
        return new TenantException("租户ID不能为空");
    }

    /**
     * 租户不存在
     */
    public static TenantException tenantNotFound(String tenantId) {
        return new TenantException("租户不存在: " + tenantId);
    }

    /**
     * 无权访问该租户数据
     */
    public static TenantException accessDenied(String tenantId) {
        return new TenantException("无权访问该租户数据: " + tenantId);
    }

    /**
     * 跨租户操作被禁止
     */
    public static TenantException crossTenantOperation() {
        return new TenantException("禁止跨租户操作");
    }
}
