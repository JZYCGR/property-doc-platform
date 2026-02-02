package com.property.doc.common.interceptor;

import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.property.doc.common.model.TenantContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

/**
 * 多租户SQL拦截器
 * 自动为SQL添加租户ID过滤条件
 */
@Slf4j
public class TenantInterceptor extends TenantLineInnerInterceptor {

    /**
     * 忽略租户隔离的表（全局表）
     */
    private static final List<String> IGNORE_TABLES = Arrays.asList(
            "sys_tenant",              // 租户表本身
            "sys_dict",                // 字典表
            "sys_region",              // 行政区划
            "sys_config",              // 系统配置（部分全局）
            "sys_log_operation",       // 操作日志（跨租户审计）
            "sys_log_login"            // 登录日志（跨租户审计）
    );

    /**
     * 获取租户ID的值
     */
    @Override
    public Expression getTenantId() {
        String tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.warn("当前线程租户ID为空，可能导致数据隔离失效");
            return new StringValue("");
        }
        return new StringValue(tenantId);
    }

    /**
     * 获取租户字段名
     */
    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    /**
     * 判断表是否忽略租户隔离
     */
    @Override
    public boolean ignoreTable(String tableName) {
        // 检查是否在忽略列表中
        boolean ignored = IGNORE_TABLES.stream()
                .anyMatch(table -> table.equalsIgnoreCase(tableName));

        if (ignored) {
            log.debug("表 {} 忽略租户隔离", tableName);
        }

        return ignored;
    }
}
