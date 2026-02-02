-- ========================================
-- 工作流与AI服务
-- ========================================

USE `property_doc_platform`;

-- 审批流程定义表
CREATE TABLE `wf_process_definition` (
  `id` BIGINT NOT NULL COMMENT '流程定义ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `process_code` VARCHAR(50) NOT NULL COMMENT '流程编码',
  `process_name` VARCHAR(100) NOT NULL COMMENT '流程名称',
  `process_type` VARCHAR(50) COMMENT '流程类型',
  `category` VARCHAR(50) COMMENT '分类',
  `version` INT DEFAULT 1 COMMENT '版本',
  `flow_config` JSON COMMENT '流程配置',
  `form_schema` JSON COMMENT '表单配置',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `process_code`),
  KEY `idx_process_type` (`process_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批流程定义表';

-- 审批流程实例表
CREATE TABLE `wf_process_instance` (
  `id` BIGINT NOT NULL COMMENT '流程实例ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `process_def_id` BIGINT NOT NULL COMMENT '流程定义ID',
  `process_name` VARCHAR(100) COMMENT '流程名称',
  `business_id` BIGINT COMMENT '业务ID (如文档ID)',
  `business_type` VARCHAR(50) COMMENT '业务类型',
  `business_no` VARCHAR(100) COMMENT '业务编号',
  `title` VARCHAR(200) COMMENT '标题',
  `status` VARCHAR(20) DEFAULT 'RUNNING' COMMENT '状态 (RUNNING:运行中 APPROVED:已通过 REJECTED:已驳回 CANCELLED:已取消)',
  `start_user_id` BIGINT COMMENT '发起人ID',
  `start_user_name` VARCHAR(50) COMMENT '发起人姓名',
  `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发起时间',
  `end_time` DATETIME COMMENT '结束时间',
  `duration` BIGINT COMMENT '耗时(毫秒)',
  `form_data` JSON COMMENT '表单数据',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_process_def_id` (`process_def_id`),
  KEY `idx_business` (`business_id`, `business_type`),
  KEY `idx_start_user` (`start_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批流程实例表';

-- 审批任务表
CREATE TABLE `wf_task` (
  `id` BIGINT NOT NULL COMMENT '任务ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `process_instance_id` BIGINT NOT NULL COMMENT '流程实例ID',
  `task_name` VARCHAR(100) COMMENT '任务名称',
  `task_type` VARCHAR(50) COMMENT '任务类型',
  `assignee_id` BIGINT COMMENT '审批人ID',
  `assignee_name` VARCHAR(50) COMMENT '审批人姓名',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 (PENDING:待处理 APPROVED:已通过 REJECTED:已驳回 TRANSFERRED:已转交)',
  `claim_time` DATETIME COMMENT '签收时间',
  `complete_time` DATETIME COMMENT '完成时间',
  `comment` TEXT COMMENT '审批意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_process_instance` (`process_instance_id`),
  KEY `idx_assignee` (`assignee_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批任务表';

-- AI调用记录表
CREATE TABLE `ai_call_log` (
  `id` BIGINT NOT NULL COMMENT 'ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `user_id` BIGINT COMMENT '用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `call_type` VARCHAR(50) COMMENT '调用类型 (GENERATE:生成 OPTIMIZE:优化 OCR:识别 REVIEW:审查)',
  `ai_provider` VARCHAR(50) COMMENT 'AI服务商 (WENXIN:文心 TONGYI:通义)',
  `model_name` VARCHAR(50) COMMENT '模型名称',
  `prompt` TEXT COMMENT '提示词',
  `input_tokens` INT COMMENT '输入token数',
  `output_tokens` INT COMMENT '输出token数',
  `total_tokens` INT COMMENT '总token数',
  `response_time` INT COMMENT '响应时间(毫秒)',
  `status` VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '状态 (SUCCESS:成功 FAILED:失败)',
  `error_msg` TEXT COMMENT '错误信息',
  `document_id` BIGINT COMMENT '关联文档ID',
  `cost` DECIMAL(10,4) COMMENT '费用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_call_type` (`call_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI调用记录表';

-- 项目表
CREATE TABLE `project` (
  `id` BIGINT NOT NULL COMMENT '项目ID',
  `tenant_id` VARCHAR(50) NOT NULL COMMENT '租户ID',
  `project_code` VARCHAR(50) NOT NULL COMMENT '项目编码',
  `project_name` VARCHAR(200) NOT NULL COMMENT '项目名称',
  `project_type` VARCHAR(50) COMMENT '项目类型',
  `client_name` VARCHAR(200) COMMENT '客户名称',
  `contract_amount` DECIMAL(15,2) COMMENT '合同金额',
  `start_date` DATE COMMENT '开始日期',
  `end_date` DATE COMMENT '结束日期',
  `status` VARCHAR(20) DEFAULT 'ONGOING' COMMENT '状态 (PLANNING:筹备 ONGOING:进行中 PAUSED:暂停 COMPLETED:已完成 CLOSED:已关闭)',
  `manager_id` BIGINT COMMENT '项目经理ID',
  `manager_name` VARCHAR(50) COMMENT '项目经理姓名',
  `dept_id` BIGINT COMMENT '所属部门ID',
  `dept_name` VARCHAR(100) COMMENT '部门名称',
  `create_by` BIGINT COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
  `remark` VARCHAR(1000) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`, `project_code`),
  KEY `idx_status` (`status`),
  KEY `idx_manager_id` (`manager_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 操作日志表
CREATE TABLE `sys_log_operation` (
  `id` BIGINT NOT NULL COMMENT '日志ID',
  `tenant_id` VARCHAR(50) COMMENT '租户ID',
  `user_id` BIGINT COMMENT '用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `operation` VARCHAR(50) COMMENT '操作',
  `method` VARCHAR(200) COMMENT '方法名',
  `params` TEXT COMMENT '请求参数',
  `result` TEXT COMMENT '返回结果',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `location` VARCHAR(100) COMMENT 'IP归属地',
  `browser` VARCHAR(50) COMMENT '浏览器',
  `os` VARCHAR(50) COMMENT '操作系统',
  `status` TINYINT DEFAULT 1 COMMENT '状态 (0:失败 1:成功)',
  `error_msg` TEXT COMMENT '错误信息',
  `execute_time` INT COMMENT '执行时间(毫秒)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 登录日志表
CREATE TABLE `sys_log_login` (
  `id` BIGINT NOT NULL COMMENT '日志ID',
  `tenant_id` VARCHAR(50) COMMENT '租户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `location` VARCHAR(100) COMMENT 'IP归属地',
  `browser` VARCHAR(50) COMMENT '浏览器',
  `os` VARCHAR(50) COMMENT '操作系统',
  `status` TINYINT DEFAULT 1 COMMENT '状态 (0:失败 1:成功)',
  `message` VARCHAR(500) COMMENT '提示信息',
  `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_username` (`username`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';
