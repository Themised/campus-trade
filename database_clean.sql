-- 清理并重建校园闲置物品交易系统数据库

-- 删除旧数据库（如果存在）
DROP DATABASE IF EXISTS campus_trade;

-- 创建新数据库
CREATE DATABASE campus_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_trade;

-- 1. 用户表
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT '/uploads/default-avatar.png' COMMENT '头像',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `role` ENUM('USER', 'ADMIN') DEFAULT 'USER' COMMENT '角色',
  `status` ENUM('NORMAL', 'BANNED') DEFAULT 'NORMAL' COMMENT '状态',
  `can_publish` TINYINT(1) DEFAULT 1 COMMENT '是否允许发布',
  `intro` TEXT COMMENT '个人简介',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (`username`),
  INDEX idx_role (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 分类表
CREATE TABLE `category` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(255) COMMENT '分类图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_sort (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 3. 物品表
CREATE TABLE `product` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '发布者ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `title` VARCHAR(200) NOT NULL COMMENT '物品名称',
  `description` TEXT COMMENT '物品描述',
  `images` JSON COMMENT '图片地址集',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `bargain` TINYINT(1) DEFAULT 0 COMMENT '是否支持砍价',
  `status` ENUM('ON_SALE', 'SOLD', 'OFF_SHELF') DEFAULT 'ON_SALE' COMMENT '状态',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (`user_id`),
  INDEX idx_category_id (`category_id`),
  INDEX idx_status (`status`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品表';

-- 4. 收藏表
CREATE TABLE `favorite` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '物品ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_product (`user_id`, `product_id`),
  INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 5. 订单表
CREATE TABLE `order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `product_id` BIGINT NOT NULL COMMENT '物品ID',
  `status` ENUM('PENDING', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING' COMMENT '订单状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `complete_time` DATETIME COMMENT '完成时间',
  INDEX idx_buyer_id (`buyer_id`),
  INDEX idx_seller_id (`seller_id`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 6. 聊天消息表
CREATE TABLE `chat_message` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
  `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
  `content_type` ENUM('TEXT', 'IMAGE') DEFAULT 'TEXT' COMMENT '内容类型',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_sender_receiver (`sender_id`, `receiver_id`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 7. 会话表
CREATE TABLE `user_chat_session` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user1_id` BIGINT NOT NULL COMMENT '用户1 ID',
  `user2_id` BIGINT NOT NULL COMMENT '用户2 ID',
  `last_message` TEXT COMMENT '最后一条消息',
  `last_time` DATETIME COMMENT '最后聊天时间',
  `user1_unread` INT DEFAULT 0 COMMENT '用户1未读数',
  `user2_unread` INT DEFAULT 0 COMMENT '用户2未读数',
  UNIQUE KEY uk_users (`user1_id`, `user2_id`),
  INDEX idx_last_time (`last_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话表';

-- 8. 评价表
CREATE TABLE `evaluation` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `evaluator_id` BIGINT NOT NULL COMMENT '评价者ID',
  `evaluated_id` BIGINT NOT NULL COMMENT '被评价者ID',
  `star_rating` TINYINT NOT NULL COMMENT '星级(1-5)',
  `comment` TEXT COMMENT '评论内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_order (`order_id`),
  INDEX idx_evaluated_id (`evaluated_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 9. 公告表
CREATE TABLE `announcement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 10. 轮播图表
CREATE TABLE `carousel` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `image_url` VARCHAR(255) NOT NULL COMMENT '图片地址',
  `link_url` VARCHAR(255) COMMENT '跳转链接',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态(0禁用1启用)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_sort (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 插入初始数据
-- 管理员账号（密码: admin123）
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'ADMIN');

-- 默认分类
INSERT INTO `category` (`name`, `icon`, `sort`) VALUES
('数码产品', '📱', 1),
('图书教材', '📚', 2),
('生活用品', '🏠', 3),
('服装鞋包', '👔', 4),
('运动器材', '⚽', 5),
('其他', '📦', 6);
