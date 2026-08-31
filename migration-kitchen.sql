-- 已有数据库升级脚本（在云 MySQL 控制台逐段执行，已存在的语句报错可跳过）
USE food_mall;

CREATE TABLE IF NOT EXISTS `kitchens` (
  `id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `invite_code` VARCHAR(8) NOT NULL,
  `owner_openid` VARCHAR(128) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kitchens_invite_code` (`invite_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `kitchen_members` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `kitchen_id` VARCHAR(64) NOT NULL,
  `openid` VARCHAR(128) NOT NULL,
  `nickname` VARCHAR(100) DEFAULT '',
  `role` VARCHAR(20) NOT NULL DEFAULT 'member',
  `balance` DECIMAL(10,2) NOT NULL DEFAULT 0,
  `joined_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kitchen_openid` (`kitchen_id`, `openid`),
  KEY `idx_kitchen_members_kitchen_id` (`kitchen_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- food_groups 增加 kitchen_id
SET @exist := (SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'food_groups' AND column_name = 'kitchen_id');
SET @sql := IF(@exist = 0,
  'ALTER TABLE `food_groups` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '''' AFTER `id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cart_items 增加 kitchen_id
SET @exist := (SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'cart_items' AND column_name = 'kitchen_id');
SET @sql := IF(@exist = 0,
  'ALTER TABLE `cart_items` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '''' AFTER `id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- orders 增加 kitchen_id
SET @exist := (SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'orders' AND column_name = 'kitchen_id');
SET @sql := IF(@exist = 0,
  'ALTER TABLE `orders` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '''' AFTER `id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cart_items 唯一键升级
SET @exist := (SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'cart_items' AND index_name = 'uk_client_food');
SET @sql := IF(@exist > 0,
  'ALTER TABLE `cart_items` DROP INDEX `uk_client_food`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'cart_items' AND index_name = 'uk_kitchen_client_food');
SET @sql := IF(@exist = 0,
  'ALTER TABLE `cart_items` ADD UNIQUE KEY `uk_kitchen_client_food` (`kitchen_id`, `client_id`, `food_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- orders 索引升级
SET @exist := (SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'orders' AND index_name = 'idx_orders_client_id');
SET @sql := IF(@exist > 0,
  'ALTER TABLE `orders` DROP INDEX `idx_orders_client_id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'orders' AND index_name = 'idx_orders_kitchen_client');
SET @sql := IF(@exist = 0,
  'ALTER TABLE `orders` ADD KEY `idx_orders_kitchen_client` (`kitchen_id`, `client_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
