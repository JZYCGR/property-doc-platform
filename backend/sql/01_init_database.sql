-- ========================================
-- 物业集团标准文档智能制作平台
-- 数据库初始化脚本
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `property_doc_platform`
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE `property_doc_platform`;

-- ========================================
-- 租户与组织架构
-- ========================================

-- 租户表
CREATE TABLE `sys_tenant` (
  `id` BIGINT NOT NULL COMMENT '租户ID',
  `tenant_code` VARCHAR(50) NOT NULL COMMENT '租户编码',
  `tenant_name` VARCHAR(100) NOT NULL COMMENT '租户名称',
  `parent_id` BIGINT DEFAULT NULL COMMENT '上级租户ID (集团-区域-城市公司)',
  `level` INT DEFAULT 1 COMMENT '租户层级 (1:集团 2:区域 3:城市公司)',
  `contact_name` VARCHAR(50) COMMENT '联系人',
  `contact_phone` VARCHAR(20) COMMENT '联系电话',
  `contact_email` VARCHAR(100) COMMENT '联系邮箱',
  `status` TINYINT DEFAULT 1 COMMENT '状态 (0:禁用 1:启用)',
  `expire_time` DATETIME COMMENT '过期时间',
  `max_users` INT DEFAULT 100 COMMENT '最大用户数',
  `max_storage` BIGINT DEFAULT 10737418240 COMMENT '最大存储空间(字节) 默认10GB',
  `ai_quota` INT DEFAULT 1000 COMMENT 'AI调用配额/月',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

-- 部门表
CREATE TABLE `sys_department` (
  `id` BIGINT NOT NULL COMMENT '部门ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '上级部门ID',
  `ancestors` VARCHAR(500) DEFAULT '' COMMENT '祖级列表',
  `dept_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `dept_code` VARCHAR(50) COMMENT '部门编码',
  `order_num` INT DEFAULT 0 COMMENT '显示顺序',
  `leader_id` BIGINT COMMENT '部门负责人ID',
  `leader_name` VARCHAR(50) COMMENT '部门负责人姓名',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `email` VARCHAR(100) COMMENT '邮箱',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- ========================================
-- 用户与权限
-- ========================================

-- 用户表
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL COMMENT '用户ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `avatar` VARCHAR(255) COMMENT '头像地址',
  `gender` TINYINT DEFAULT 0 COMMENT '性别 (0:未知 1:男 2:女)',
  `dept_id` BIGINT COMMENT '部门ID',
  `post` VARCHAR(50) COMMENT '岗位',
  `employee_no` VARCHAR(50) COMMENT '工号',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `is_super_admin` TINYINT DEFAULT 0 COMMENT '是否超级管理员',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_username` (`tenant_id`, `username`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL COMMENT '角色ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_type` VARCHAR(20) DEFAULT 'CUSTOM' COMMENT '角色类型 (SYSTEM:系统 CUSTOM:自定义)',
  `data_scope` VARCHAR(20) DEFAULT 'SELF' COMMENT '数据范围 (ALL:全部 DEPT:本部门 DEPT_CHILD:本部门及子部门 SELF:仅本人)',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `role_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE `sys_user_role` (
  `id` BIGINT NOT NULL COMMENT 'ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 菜单表
CREATE TABLE `sys_menu` (
  `id` BIGINT NOT NULL COMMENT '菜单ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `menu_type` VARCHAR(20) NOT NULL COMMENT '菜单类型 (CATALOG:目录 MENU:菜单 BUTTON:按钮)',
  `menu_code` VARCHAR(50) COMMENT '菜单编码',
  `path` VARCHAR(200) COMMENT '路由路径',
  `component` VARCHAR(255) COMMENT '组件路径',
  `icon` VARCHAR(100) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `visible` TINYINT DEFAULT 1 COMMENT '是否可见',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `perms` VARCHAR(100) COMMENT '权限标识',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单表';

-- 角色菜单关联表
CREATE TABLE `sys_role_menu` (
  `id` BIGINT NOT NULL COMMENT 'ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- ========================================
-- 插入初始数据
-- ========================================

-- 插入集团租户
INSERT INTO `sys_tenant` (`id`, `tenant_code`, `tenant_name`, `parent_id`, `level`, `status`, `max_users`, `max_storage`, `ai_quota`)
VALUES (1, 'GROUP_HQ', '世纪金源物业服务集团', NULL, 1, 1, 1000, 107374182400, 10000);

-- 插入超级管理员用户 (密码: admin123)
INSERT INTO `sys_user` (`id`, `tenant_id`, `username`, `password`, `real_name`, `status`, `is_super_admin`)
VALUES (1, 'GROUP_HQ', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 1, 1);

-- 插入超级管理员角色
INSERT INTO `sys_role` (`id`, `tenant_id`, `role_code`, `role_name`, `role_type`, `data_scope`, `status`)
VALUES (1, 'GROUP_HQ', 'SUPER_ADMIN', '超级管理员', 'SYSTEM', 'ALL', 1);

-- 关联用户和角色
INSERT INTO `sys_user_role` (`id`, `tenant_id`, `user_id`, `role_id`)
VALUES (1, 'GROUP_HQ', 1, 1);
