-- 更新订单表，添加交易时间和地址字段
USE campus_trade;

ALTER TABLE `order`
ADD COLUMN `meeting_time` VARCHAR(50) COMMENT '交易时间' AFTER `status`,
ADD COLUMN `meeting_address` VARCHAR(200) COMMENT '交易地址' AFTER `meeting_time`;
