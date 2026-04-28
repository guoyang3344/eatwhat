-- 创建数据库
CREATE DATABASE IF NOT EXISTS eatwhat DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE eatwhat;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码（MD5加密）',
  `role` int(11) NOT NULL DEFAULT '1' COMMENT '角色：0-管理员，1-普通用户',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态：0-注销，1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 菜品表
DROP TABLE IF EXISTS `food`;
CREATE TABLE `food` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜品ID',
  `name` varchar(100) NOT NULL COMMENT '菜品名称',
  `category` varchar(50) DEFAULT NULL COMMENT '菜品分类',
  `description` varchar(500) DEFAULT NULL COMMENT '菜品描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 选菜历史表
DROP TABLE IF EXISTS `history`;
CREATE TABLE `history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '历史记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `food_id` bigint(20) NOT NULL COMMENT '菜品ID',
  `food_name` varchar(100) NOT NULL COMMENT '菜品名称（冗余字段，用于查询）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选择时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选菜历史表';

-- 插入管理员账号（密码：admin123，MD5加密后为：0192023a7bbd73250516f069df18b500）
INSERT INTO `user` (`username`, `password`, `role`, `status`, `create_time`, `update_time`)
VALUES ('admin', '0192023a7bbd73250516f069df18b500', 0, 1, NOW(), NOW());

-- 插入初始菜品数据
INSERT INTO `food` (`name`, `category`, `description`, `create_time`, `update_time`) VALUES
('红烧肉', '中餐', '经典中式红烧肉，肥而不腻，入口即化', NOW(), NOW()),
('宫保鸡丁', '中餐', '经典川菜，鸡肉鲜嫩，花生酥脆', NOW(), NOW()),
('麻婆豆腐', '中餐', '四川名菜，麻辣鲜香，豆腐嫩滑', NOW(), NOW()),
('糖醋排骨', '中餐', '酸甜可口，外酥里嫩，老少皆宜', NOW(), NOW()),
('鱼香肉丝', '中餐', '鱼香味型，咸甜酸辣，下饭神器', NOW(), NOW()),
('水煮肉片', '中餐', '麻辣鲜香，肉片滑嫩，辣味十足', NOW(), NOW()),
('扬州炒饭', '中餐', '粒粒分明，营养丰富，色香味俱全', NOW(), NOW()),
('北京烤鸭', '中餐', '皮脆肉嫩，肥而不腻，传统名菜', NOW(), NOW()),
('汉堡包', '西餐', '美式经典，肉饼鲜嫩，搭配丰富', NOW(), NOW()),
('意大利面', '西餐', '经典意式，酱料浓郁，面条劲道', NOW(), NOW()),
('牛排', '西餐', '鲜嫩多汁，口感醇厚，西餐首选', NOW(), NOW()),
('披萨', '西餐', '芝士浓郁，馅料丰富，美味可口', NOW(), NOW()),
('炸鸡', '快餐', '外酥里嫩，金黄香脆，人气美食', NOW(), NOW()),
('麻辣烫', '火锅', '麻辣鲜香，食材丰富，四季皆宜', NOW(), NOW()),
('火锅', '火锅', '热辣鲜香，围炉而食，热闹非凡', NOW(), NOW()),
('寿司', '日料', '新鲜美味，精致小巧，清爽口感', NOW(), NOW()),
('拉面', '日料', '汤鲜味美，面条劲道，经典日式', NOW(), NOW()),
('盖浇饭', '快餐', '饭菜结合，方便快捷，经济实惠', NOW(), NOW()),
('螺蛳粉', '特色', '酸辣鲜爽，臭味相投，广西特色', NOW(), NOW()),
('沙县小吃', '特色', '品种多样，经济实惠，全国连锁', NOW(), NOW());
