package com.property.doc.common.model;

import lombok.extern.slf4j.Slf4j;

/**
 * 租户上下文 - 线程级租户隔离
 * 使用ThreadLocal实现多租户数据隔离
 */
@Slf4j
public class TenantContext {

    private static final ThreadLocal<String> TENANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();

    /**
     * 设置租户ID
     */
    public static void setTenantId(String tenantId) {
        log.debug("Setting tenant ID: {}", tenantId);
        TENANT_ID.set(tenantId);
    }

    /**
     * 获取租户ID
     */
    public static String getTenantId() {
        String tenantId = TENANT_ID.get();
        if (tenantId == null) {
            log.warn("Tenant ID is null in current context");
        }
        return tenantId;
    }

    /**
     * 设置用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /**
     * 设置用户名
     */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    /**
     * 获取用户名
     */
    public static String getUsername() {
        return USERNAME.get();
    }

    /**
     * 清除租户上下文
     */
    public static void clear() {
        TENANT_ID.remove();
        USER_ID.remove();
        USERNAME.remove();
        log.debug("Tenant context cleared");
    }

    /**
     * 检查租户上下文是否已设置
     */
    public static boolean isSet() {
        return TENANT_ID.get() != null;
    }
}
