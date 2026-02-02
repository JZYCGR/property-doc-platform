-- ========================================
-- 模板与文档管理
-- ========================================

USE `property_doc_platform`;

-- 文档模板表
CREATE TABLE `doc_template` (
  `id` BIGINT NOT NULL COMMENT '模板ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `template_code` VARCHAR(50) NOT NULL COMMENT '模板编码',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `template_type` VARCHAR(20) NOT NULL COMMENT '文档类型',
  `category` VARCHAR(50) COMMENT '分类',
  `version` VARCHAR(20) DEFAULT '1.0' COMMENT '版本号',
  `parent_template_id` BIGINT COMMENT '父模板ID (继承关系)',
  `is_group_template` TINYINT DEFAULT 0 COMMENT '是否集团模板',
  `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
  `file_path` VARCHAR(500) COMMENT '模板文件路径',
  `file_name` VARCHAR(255) COMMENT '文件名',
  `file_size` BIGINT COMMENT '文件大小(字节)',
  `file_format` VARCHAR(20) COMMENT '文件格式 (DOCX/PDF)',
  `preview_url` VARCHAR(500) COMMENT '预览地址',
  `variables` JSON COMMENT '变量定义',
  `form_schema` JSON COMMENT '表单结构定义',
  `clauses` JSON COMMENT '关联条款',
  `tags` VARCHAR(500) COMMENT '标签',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `download_count` INT DEFAULT 0 COMMENT '下载次数',
  `publish_time` DATETIME COMMENT '发布时间',
  `approver_id` BIGINT COMMENT '审批人ID',
  `approve_time` DATETIME COMMENT '审批时间',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(1000) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `template_code`),
  KEY `idx_template_type` (`template_type`),
  KEY `idx_status` (`status`),
  KEY `idx_category` (`category`),
  KEY `idx_parent` (`parent_template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档模板表';

-- 模板版本历史表
CREATE TABLE `doc_template_version` (
  `id` BIGINT NOT NULL COMMENT '版本ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `template_id` BIGINT NOT NULL COMMENT '模板ID',
  `version` VARCHAR(20) NOT NULL COMMENT '版本号',
  `file_path` VARCHAR(500) COMMENT '文件路径',
  `change_log` TEXT COMMENT '变更说明',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模板版本历史表';

-- 文档表
CREATE TABLE `doc_document` (
  `id` BIGINT NOT NULL COMMENT '文档ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `doc_no` VARCHAR(50) NOT NULL COMMENT '文档编号',
  `doc_name` VARCHAR(200) NOT NULL COMMENT '文档名称',
  `doc_type` VARCHAR(20) NOT NULL COMMENT '文档类型',
  `template_id` BIGINT COMMENT '来源模板ID',
  `template_name` VARCHAR(100) COMMENT '模板名称',
  `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态 (DRAFT:草稿 GENERATING:生成中 COMPLETED:已完成 REVIEWING:审批中 APPROVED:已审批 REJECTED:已驳回 ARCHIVED:已归档)',
  `file_path` VARCHAR(500) COMMENT '文件路径',
  `file_name` VARCHAR(255) COMMENT '文件名',
  `file_size` BIGINT COMMENT '文件大小',
  `file_format` VARCHAR(20) COMMENT '文件格式',
  `preview_url` VARCHAR(500) COMMENT '预览地址',
  `form_data` JSON COMMENT '表单数据',
  `party_a` VARCHAR(200) COMMENT '甲方',
  `party_b` VARCHAR(200) COMMENT '乙方',
  `amount` DECIMAL(15,2) COMMENT '金额',
  `sign_date` DATE COMMENT '签署日期',
  `effective_date` DATE COMMENT '生效日期',
  `expire_date` DATE COMMENT '到期日期',
  `project_id` BIGINT COMMENT '关联项目ID',
  `project_name` VARCHAR(200) COMMENT '项目名称',
  `dept_id` BIGINT COMMENT '所属部门ID',
  `dept_name` VARCHAR(100) COMMENT '部门名称',
  `tags` VARCHAR(500) COMMENT '标签',
  `watermark` VARCHAR(500) COMMENT '水印信息',
  `download_count` INT DEFAULT 0 COMMENT '下载次数',
  `view_count` INT DEFAULT 0 COMMENT '查看次数',
  `is_collaborative` TINYINT DEFAULT 0 COMMENT '是否协同编辑',
  `archive_time` DATETIME COMMENT '归档时间',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(1000) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_doc_no` (`tenant_id`, `doc_no`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_doc_type` (`doc_type`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_status` (`status`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档表';

-- 文档版本历史表
CREATE TABLE `doc_document_version` (
  `id` BIGINT NOT NULL COMMENT '版本ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `version` INT NOT NULL COMMENT '版本号',
  `file_path` VARCHAR(500) COMMENT '文件路径',
  `change_log` TEXT COMMENT '变更说明',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_document_id` (`document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档版本历史表';

-- 文档协同编辑表
CREATE TABLE `doc_collaboration` (
  `id` BIGINT NOT NULL COMMENT 'ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `user_name` VARCHAR(50) COMMENT '用户名',
  `permission` VARCHAR(20) DEFAULT 'VIEW' COMMENT '权限 (VIEW:查看 EDIT:编辑 COMMENT:评论)',
  `is_owner` TINYINT DEFAULT 0 COMMENT '是否所有者',
  `last_edit_time` DATETIME COMMENT '最后编辑时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_document_id` (`document_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档协同编辑表';

-- 标准条款库
CREATE TABLE `doc_clause` (
  `id` BIGINT NOT NULL COMMENT '条款ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `clause_code` VARCHAR(50) NOT NULL COMMENT '条款编码',
  `clause_name` VARCHAR(100) NOT NULL COMMENT '条款名称',
  `clause_type` VARCHAR(50) COMMENT '条款类型',
  `category` VARCHAR(50) COMMENT '分类',
  `content` TEXT NOT NULL COMMENT '条款内容',
  `applicable_scene` VARCHAR(500) COMMENT '适用场景',
  `legal_basis` VARCHAR(500) COMMENT '法律依据',
  `risk_level` VARCHAR(20) DEFAULT 'MEDIUM' COMMENT '风险等级 (LOW:低 MEDIUM:中 HIGH:高)',
  `is_required` TINYINT DEFAULT 0 COMMENT '是否必需',
  `tags` VARCHAR(500) COMMENT '标签',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(1000) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `clause_code`),
  KEY `idx_clause_type` (`clause_type`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标准条款库';

-- 业务参数库
CREATE TABLE `doc_parameter` (
  `id` BIGINT NOT NULL COMMENT '参数ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `param_code` VARCHAR(50) NOT NULL COMMENT '参数编码',
  `param_name` VARCHAR(100) NOT NULL COMMENT '参数名称',
  `param_type` VARCHAR(50) COMMENT '参数类型',
  `param_value` VARCHAR(500) COMMENT '参数值',
  `param_unit` VARCHAR(20) COMMENT '单位',
  `category` VARCHAR(50) COMMENT '分类',
  `description` VARCHAR(500) COMMENT '说明',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `param_code`),
  KEY `idx_param_type` (`param_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='业务参数库';
