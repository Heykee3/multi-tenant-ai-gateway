-- 演示业务数据初始化脚本
-- 说明:
-- 1. 账号、角色、权限、菜单建议由后端启动初始化器创建
-- 2. 本脚本只负责业务演示数据

USE `ai_gateway_saas`;

SET NAMES utf8mb4;

INSERT INTO `tenant`
(`id`,`tenant_code`,`tenant_name`,`contact_name`,`contact_phone`,`contact_email`,`status`,`credit_status`,`default_daily_quota`,`remark`,`deleted`,`created_at`,`updated_at`)
VALUES
(1,'demo-tenant','示例租户','张老师','13800000000','demo@example.com',1,1,500000,'默认演示租户',0,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`tenant_name`=VALUES(`tenant_name`),
`status`=VALUES(`status`),
`updated_at`=NOW();

INSERT INTO `account_balance`
(`id`,`tenant_id`,`currency`,`available_amount`,`frozen_amount`,`total_recharged`,`total_consumed`,`warning_threshold`,`status`,`version`,`created_at`,`updated_at`)
VALUES
(1,1,'CNY',2000.0000,0.0000,2000.0000,0.0000,200.0000,1,0,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`available_amount`=VALUES(`available_amount`),
`warning_threshold`=VALUES(`warning_threshold`),
`updated_at`=NOW();

INSERT INTO `model_provider`
(`id`,`provider_code`,`provider_name`,`provider_type`,`base_url`,`api_key_encrypted`,`enabled`,`health_status`,`timeout_ms`,`remark`,`deleted`,`created_at`,`updated_at`)
VALUES
(1,'openai-mock','OpenAI Mock',1,'http://127.0.0.1:18080/mock/openai',NULL,1,1,30000,'本地演示用 Mock 提供方',0,NOW(),NOW()),
(2,'ollama-local','Ollama Local',2,'http://127.0.0.1:11434',NULL,1,1,30000,'本地 Ollama 示例',0,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`provider_name`=VALUES(`provider_name`),
`base_url`=VALUES(`base_url`),
`enabled`=VALUES(`enabled`),
`health_status`=VALUES(`health_status`),
`updated_at`=NOW();

INSERT INTO `model_definition`
(`id`,`provider_id`,`model_code`,`model_name`,`model_type`,`context_window`,`max_output_tokens`,`enabled`,`remark`,`deleted`,`created_at`,`updated_at`)
VALUES
(1,1,'gpt-4.1-mini','GPT-4.1 Mini',1,128000,16000,1,'聊天模型',0,NOW(),NOW()),
(2,1,'text-embedding-3-small','Text Embedding 3 Small',2,8192,0,1,'向量模型',0,NOW(),NOW()),
(3,2,'qwen2.5:7b','Qwen 2.5 7B',1,32768,8192,1,'本地聊天模型',0,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`model_name`=VALUES(`model_name`),
`enabled`=VALUES(`enabled`),
`updated_at`=NOW();

INSERT INTO `model_pricing`
(`id`,`provider_id`,`model_code`,`billing_type`,`currency`,`input_price_per_1k`,`output_price_per_1k`,`request_price`,`file_price`,`effective_from`,`effective_to`,`enabled`,`created_at`,`updated_at`)
VALUES
(1,1,'gpt-4.1-mini',1,'CNY',0.0100,0.0300,0.0000,0.0000,NOW(),NULL,1,NOW(),NOW()),
(2,1,'text-embedding-3-small',1,'CNY',0.0020,0.0000,0.0000,0.0000,NOW(),NULL,1,NOW(),NOW()),
(3,2,'qwen2.5:7b',1,'CNY',0.0010,0.0020,0.0000,0.0000,NOW(),NULL,1,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`input_price_per_1k`=VALUES(`input_price_per_1k`),
`output_price_per_1k`=VALUES(`output_price_per_1k`),
`enabled`=VALUES(`enabled`),
`updated_at`=NOW();

INSERT INTO `app_client`
(`id`,`tenant_id`,`app_code`,`app_name`,`app_desc`,`status`,`rate_limit_qps`,`daily_quota`,`callback_url`,`ip_whitelist`,`deleted`,`created_at`,`updated_at`)
VALUES
(1,1,'demo-app','演示应用','用于前后端联调的默认应用',1,50,200000,'https://example.com/callback','127.0.0.1,10.0.0.1',0,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`app_name`=VALUES(`app_name`),
`status`=VALUES(`status`),
`updated_at`=NOW();

INSERT INTO `app_model_binding`
(`id`,`tenant_id`,`app_id`,`model_code`,`provider_id`,`priority`,`enabled`,`created_at`,`updated_at`)
VALUES
(1,1,1,'gpt-4.1-mini',1,100,1,NOW(),NOW()),
(2,1,1,'text-embedding-3-small',1,100,1,NOW(),NOW()),
(3,1,1,'qwen2.5:7b',2,200,1,NOW(),NOW())
ON DUPLICATE KEY UPDATE
`priority`=VALUES(`priority`),
`enabled`=VALUES(`enabled`),
`updated_at`=NOW();

INSERT INTO `recharge_record`
(`id`,`tenant_id`,`recharge_no`,`amount`,`currency`,`channel`,`status`,`remark`,`created_at`)
VALUES
(1,1,'RC202603250001',2000.0000,'CNY','MANUAL',1,'初始化演示充值',NOW())
ON DUPLICATE KEY UPDATE
`amount`=VALUES(`amount`),
`status`=VALUES(`status`);

INSERT INTO `billing_record`
(`id`,`tenant_id`,`bill_no`,`biz_type`,`biz_id`,`change_amount`,`balance_before`,`balance_after`,`currency`,`status`,`remark`,`created_at`)
VALUES
(1,1,'BR202603250001',2,'RC202603250001',2000.0000,0.0000,2000.0000,'CNY',1,'初始化充值流水',NOW())
ON DUPLICATE KEY UPDATE
`change_amount`=VALUES(`change_amount`),
`status`=VALUES(`status`);
