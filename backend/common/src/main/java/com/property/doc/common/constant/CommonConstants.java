package com.property.doc.common.constant;

/**
 * 公共常量
 */
public interface CommonConstants {

    /**
     * 系统默认租户ID (集团总部)
     */
    String DEFAULT_TENANT_ID = "GROUP_HQ";

    /**
     * JWT Token Header
     */
    String TOKEN_HEADER = "Authorization";

    /**
     * JWT Token 前缀
     */
    String TOKEN_PREFIX = "Bearer ";

    /**
     * 租户ID Header
     */
    String TENANT_HEADER = "X-Tenant-Id";

    /**
     * 用户ID Header
     */
    String USER_ID_HEADER = "X-User-Id";

    /**
     * 成功响应码
     */
    int SUCCESS = 200;

    /**
     * 失败响应码
     */
    int ERROR = 500;

    /**
     * 未授权
     */
    int UNAUTHORIZED = 401;

    /**
     * 无权限
     */
    int FORBIDDEN = 403;

    /**
     * 未找到
     */
    int NOT_FOUND = 404;

    /**
     * 默认分页大小
     */
    int DEFAULT_PAGE_SIZE = 20;

    /**
     * 最大分页大小
     */
    int MAX_PAGE_SIZE = 500;

    /**
     * 逻辑删除 - 正常
     */
    int NOT_DELETED = 0;

    /**
     * 逻辑删除 - 已删除
     */
    int DELETED = 1;

    /**
     * 状态 - 启用
     */
    int STATUS_ENABLE = 1;

    /**
     * 状态 - 禁用
     */
    int STATUS_DISABLE = 0;

    /**
     * 是
     */
    int YES = 1;

    /**
     * 否
     */
    int NO = 0;

    /**
     * 超级管理员角色编码
     */
    String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    /**
     * 租户管理员角色编码
     */
    String ROLE_TENANT_ADMIN = "TENANT_ADMIN";

    /**
     * Redis Key 前缀
     */
    String REDIS_PREFIX = "property:doc:";

    /**
     * Token Redis Key 前缀
     */
    String TOKEN_KEY_PREFIX = REDIS_PREFIX + "token:";

    /**
     * 验证码 Redis Key 前缀
     */
    String CAPTCHA_KEY_PREFIX = REDIS_PREFIX + "captcha:";

    /**
     * 文件上传路径模板
     */
    String FILE_PATH_TEMPLATE = "{tenantId}/{year}/{month}/{uuid}.{ext}";

    /**
     * 文档水印模板
     */
    String WATERMARK_TEMPLATE = "下载人: {username} | 时间: {datetime} | 租户: {tenantName}";

    /**
     * 日期格式
     */
    String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 日期时间格式
     */
    String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 时区
     */
    String TIME_ZONE = "GMT+8";
}
