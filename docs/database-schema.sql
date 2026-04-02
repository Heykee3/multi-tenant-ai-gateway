-- 多租户 AI 应用接入与计费平台数据库初始化脚本
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS `ai_gateway_saas`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `ai_gateway_saas`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `audit_log`;
DROP TABLE IF EXISTS `ingest_task`;
DROP TABLE IF EXISTS `file_object`;
DROP TABLE IF EXISTS `recharge_record`;
DROP TABLE IF EXISTS `monthly_bill`;
DROP TABLE IF EXISTS `billing_record`;
DROP TABLE IF EXISTS `account_balance`;
DROP TABLE IF EXISTS `usage_summary_day`;
DROP TABLE IF EXISTS `usage_summary_hour`;
DROP TABLE IF EXISTS `usage_event`;
DROP TABLE IF EXISTS `model_pricing`;
DROP TABLE IF EXISTS `model_definition`;
DROP TABLE IF EXISTS `model_provider`;
DROP TABLE IF EXISTS `api_key`;
DROP TABLE IF EXISTS `app_model_binding`;
DROP TABLE IF EXISTS `app_client`;
DROP TABLE IF EXISTS `tenant_user`;
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `sys_role_permission`;
DROP TABLE IF EXISTS `sys_permission`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `tenant`;

CREATE TABLE `tenant` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_code` varchar(64) NOT NULL,
  `tenant_name` varchar(128) NOT NULL,
  `contact_name` varchar(64) DEFAULT NULL,
  `contact_phone` varchar(32) DEFAULT NULL,
  `contact_email` varchar(128) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `credit_status` tinyint NOT NULL DEFAULT 1 COMMENT '1正常 2欠费冻结',
  `default_daily_quota` bigint NOT NULL DEFAULT 0,
  `remark` varchar(255) DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户表';

CREATE TABLE `sys_user` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `username` varchar(64) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nickname` varchar(64) DEFAULT NULL,
  `real_name` varchar(64) DEFAULT NULL,
  `phone` varchar(32) DEFAULT NULL,
  `email` varchar(128) DEFAULT NULL,
  `avatar_url` varchar(255) DEFAULT NULL,
  `user_type` tinyint NOT NULL DEFAULT 2 COMMENT '1平台 2租户',
  `status` tinyint NOT NULL DEFAULT 1,
  `last_login_at` datetime DEFAULT NULL,
  `last_login_ip` varchar(64) DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  KEY `idx_sys_user_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE `sys_role` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `role_code` varchar(64) NOT NULL,
  `role_name` varchar(64) NOT NULL,
  `role_scope` tinyint NOT NULL DEFAULT 2 COMMENT '1平台 2租户',
  `status` tinyint NOT NULL DEFAULT 1,
  `remark` varchar(255) DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_scope_code` (`tenant_id`,`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE `sys_permission` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `parent_id` bigint unsigned NOT NULL DEFAULT 0,
  `permission_name` varchar(64) NOT NULL,
  `permission_code` varchar(128) NOT NULL,
  `permission_type` tinyint NOT NULL COMMENT '1目录 2菜单 3按钮',
  `route_path` varchar(255) DEFAULT NULL,
  `component_path` varchar(255) DEFAULT NULL,
  `icon` varchar(64) DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT 0,
  `visible` tinyint NOT NULL DEFAULT 1,
  `status` tinyint NOT NULL DEFAULT 1,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_permission_code` (`tenant_id`,`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单与按钮权限表';

CREATE TABLE `sys_role_permission` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `role_id` bigint unsigned NOT NULL,
  `permission_id` bigint unsigned NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

CREATE TABLE `sys_user_role` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `user_id` bigint unsigned NOT NULL,
  `role_id` bigint unsigned NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE `tenant_user` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `member_status` tinyint NOT NULL DEFAULT 1,
  `joined_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_user` (`tenant_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户成员表';

CREATE TABLE `app_client` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_code` varchar(64) NOT NULL,
  `app_name` varchar(128) NOT NULL,
  `app_desc` varchar(255) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `rate_limit_qps` int NOT NULL DEFAULT 50,
  `daily_quota` bigint NOT NULL DEFAULT 0,
  `callback_url` varchar(255) DEFAULT NULL,
  `ip_whitelist` text DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_code` (`tenant_id`,`app_code`),
  KEY `idx_app_status` (`tenant_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户应用表';

CREATE TABLE `app_model_binding` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned NOT NULL,
  `model_code` varchar(128) NOT NULL,
  `provider_id` bigint unsigned NOT NULL,
  `priority` int NOT NULL DEFAULT 100,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_model_binding` (`app_id`,`model_code`,`provider_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用模型绑定表';

CREATE TABLE `api_key` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned NOT NULL,
  `key_prefix` varchar(32) NOT NULL,
  `secret_hash` varchar(255) NOT NULL,
  `key_name` varchar(64) NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `rate_limit_qps` int NOT NULL DEFAULT 50,
  `daily_quota` bigint NOT NULL DEFAULT 0,
  `expired_at` datetime DEFAULT NULL,
  `last_used_at` datetime DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_api_key_prefix` (`tenant_id`,`key_prefix`),
  KEY `idx_api_key_app_status` (`app_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用API Key表';

CREATE TABLE `model_provider` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `provider_code` varchar(64) NOT NULL,
  `provider_name` varchar(64) NOT NULL,
  `provider_type` tinyint NOT NULL DEFAULT 1 COMMENT '1OpenAI兼容 2Ollama 3自定义',
  `base_url` varchar(255) NOT NULL,
  `api_key_encrypted` varchar(512) DEFAULT NULL,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `health_status` tinyint NOT NULL DEFAULT 1,
  `timeout_ms` int NOT NULL DEFAULT 30000,
  `remark` varchar(255) DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_provider_code` (`provider_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型提供方表';

CREATE TABLE `model_definition` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `provider_id` bigint unsigned NOT NULL,
  `model_code` varchar(128) NOT NULL,
  `model_name` varchar(128) NOT NULL,
  `model_type` tinyint NOT NULL DEFAULT 1 COMMENT '1chat 2embedding 3rerank 4image',
  `context_window` int DEFAULT NULL,
  `max_output_tokens` int DEFAULT NULL,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `remark` varchar(255) DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_model_provider_code` (`provider_id`,`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型定义表';

CREATE TABLE `model_pricing` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `provider_id` bigint unsigned NOT NULL,
  `model_code` varchar(128) NOT NULL,
  `billing_type` tinyint NOT NULL DEFAULT 1 COMMENT '1按token 2按次 3按文件',
  `currency` varchar(16) NOT NULL DEFAULT 'CNY',
  `input_price_per_1k` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `output_price_per_1k` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `request_price` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `file_price` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `effective_from` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `effective_to` datetime DEFAULT NULL,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pricing_model_effective` (`provider_id`,`model_code`,`effective_from`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型价格表';

CREATE TABLE `usage_event` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned NOT NULL,
  `api_key_id` bigint unsigned NOT NULL,
  `provider_id` bigint unsigned NOT NULL,
  `model_code` varchar(128) NOT NULL,
  `request_id` varchar(64) NOT NULL,
  `trace_id` varchar(64) DEFAULT NULL,
  `client_ip` varchar(64) DEFAULT NULL,
  `endpoint` varchar(128) NOT NULL,
  `request_status` tinyint NOT NULL DEFAULT 1 COMMENT '1成功 2失败 3限流拒绝 4余额不足',
  `error_code` varchar(64) DEFAULT NULL,
  `error_message` varchar(255) DEFAULT NULL,
  `input_tokens` bigint NOT NULL DEFAULT 0,
  `output_tokens` bigint NOT NULL DEFAULT 0,
  `total_tokens` bigint NOT NULL DEFAULT 0,
  `latency_ms` int NOT NULL DEFAULT 0,
  `unit_price_input` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `unit_price_output` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `request_price` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `total_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `billing_status` tinyint NOT NULL DEFAULT 0 COMMENT '0未处理 1已记账 2失败',
  `occurred_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usage_request_id` (`request_id`),
  KEY `idx_usage_tenant_time` (`tenant_id`,`occurred_at`),
  KEY `idx_usage_app_time` (`app_id`,`occurred_at`),
  KEY `idx_usage_billing_status` (`billing_status`,`occurred_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调用事件表';

CREATE TABLE `usage_summary_hour` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned DEFAULT NULL,
  `provider_id` bigint unsigned DEFAULT NULL,
  `model_code` varchar(128) NOT NULL,
  `stat_date` date NOT NULL,
  `stat_hour` tinyint NOT NULL,
  `request_count` bigint NOT NULL DEFAULT 0,
  `success_count` bigint NOT NULL DEFAULT 0,
  `failed_count` bigint NOT NULL DEFAULT 0,
  `input_tokens` bigint NOT NULL DEFAULT 0,
  `output_tokens` bigint NOT NULL DEFAULT 0,
  `total_tokens` bigint NOT NULL DEFAULT 0,
  `total_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `avg_latency_ms` int NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usage_hour` (`tenant_id`,`app_id`,`model_code`,`stat_date`,`stat_hour`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小时汇总表';

CREATE TABLE `usage_summary_day` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned DEFAULT NULL,
  `provider_id` bigint unsigned DEFAULT NULL,
  `model_code` varchar(128) NOT NULL,
  `stat_date` date NOT NULL,
  `request_count` bigint NOT NULL DEFAULT 0,
  `success_count` bigint NOT NULL DEFAULT 0,
  `failed_count` bigint NOT NULL DEFAULT 0,
  `input_tokens` bigint NOT NULL DEFAULT 0,
  `output_tokens` bigint NOT NULL DEFAULT 0,
  `total_tokens` bigint NOT NULL DEFAULT 0,
  `total_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `avg_latency_ms` int NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usage_day` (`tenant_id`,`app_id`,`model_code`,`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='天汇总表';

CREATE TABLE `account_balance` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `currency` varchar(16) NOT NULL DEFAULT 'CNY',
  `available_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `frozen_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `total_recharged` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `total_consumed` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `warning_threshold` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1正常 2预警 3冻结',
  `version` int NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_balance_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额账户表';

CREATE TABLE `billing_record` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `bill_no` varchar(64) NOT NULL,
  `biz_type` tinyint NOT NULL COMMENT '1调用扣费 2充值 3退款 4调账',
  `biz_id` varchar(64) DEFAULT NULL,
  `change_amount` decimal(18,4) NOT NULL,
  `balance_before` decimal(18,4) NOT NULL,
  `balance_after` decimal(18,4) NOT NULL,
  `currency` varchar(16) NOT NULL DEFAULT 'CNY',
  `status` tinyint NOT NULL DEFAULT 1,
  `remark` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_billing_record_no` (`bill_no`),
  KEY `idx_billing_tenant_time` (`tenant_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账务流水表';

CREATE TABLE `monthly_bill` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `bill_month` char(7) NOT NULL COMMENT '例如 2026-03',
  `request_count` bigint NOT NULL DEFAULT 0,
  `input_tokens` bigint NOT NULL DEFAULT 0,
  `output_tokens` bigint NOT NULL DEFAULT 0,
  `total_tokens` bigint NOT NULL DEFAULT 0,
  `total_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `discount_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `payable_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `paid_amount` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1待支付 2部分支付 3已支付 4已关闭',
  `generated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `paid_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_monthly_bill` (`tenant_id`,`bill_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='月账单表';

CREATE TABLE `recharge_record` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `recharge_no` varchar(64) NOT NULL,
  `amount` decimal(18,4) NOT NULL,
  `currency` varchar(16) NOT NULL DEFAULT 'CNY',
  `channel` varchar(32) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1成功 2处理中 3失败',
  `remark` varchar(255) DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_recharge_no` (`recharge_no`),
  KEY `idx_recharge_tenant_time` (`tenant_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

CREATE TABLE `file_object` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned DEFAULT NULL,
  `bucket_name` varchar(64) NOT NULL,
  `object_key` varchar(255) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `content_type` varchar(128) DEFAULT NULL,
  `file_size` bigint NOT NULL DEFAULT 0,
  `md5` varchar(64) DEFAULT NULL,
  `upload_status` tinyint NOT NULL DEFAULT 1 COMMENT '1已上传 2解析中 3已完成 4失败',
  `storage_provider` varchar(32) NOT NULL DEFAULT 'MINIO',
  `created_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_object_key` (`bucket_name`,`object_key`),
  KEY `idx_file_tenant_time` (`tenant_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件元数据表';

CREATE TABLE `ingest_task` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned NOT NULL,
  `app_id` bigint unsigned DEFAULT NULL,
  `file_id` bigint unsigned NOT NULL,
  `task_type` tinyint NOT NULL DEFAULT 1 COMMENT '1文本解析 2向量化 3索引构建',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1待执行 2处理中 3成功 4失败 5取消',
  `retry_count` int NOT NULL DEFAULT 0,
  `max_retry_count` int NOT NULL DEFAULT 3,
  `error_message` varchar(512) DEFAULT NULL,
  `result_summary` varchar(512) DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `finished_at` datetime DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ingest_task_tenant_status` (`tenant_id`,`status`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='解析任务表';

CREATE TABLE `audit_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint unsigned DEFAULT NULL,
  `operator_user_id` bigint unsigned DEFAULT NULL,
  `operator_username` varchar(64) DEFAULT NULL,
  `module_name` varchar(64) NOT NULL,
  `action_name` varchar(64) NOT NULL,
  `target_type` varchar(64) DEFAULT NULL,
  `target_id` varchar(64) DEFAULT NULL,
  `request_method` varchar(16) DEFAULT NULL,
  `request_uri` varchar(255) DEFAULT NULL,
  `request_id` varchar(64) DEFAULT NULL,
  `trace_id` varchar(64) DEFAULT NULL,
  `client_ip` varchar(64) DEFAULT NULL,
  `operation_result` tinyint NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  `error_message` varchar(255) DEFAULT NULL,
  `request_body` text DEFAULT NULL,
  `response_body` text DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_tenant_time` (`tenant_id`,`created_at`),
  KEY `idx_audit_operator_time` (`operator_user_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

SET FOREIGN_KEY_CHECKS = 1;
