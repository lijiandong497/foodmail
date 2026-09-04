-- 在微信云托管 MySQL 控制台执行（当前环境库名是 springboot_demo）
USE springboot_demo;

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

-- 以下列若已存在会报错，可忽略对应语句继续执行
ALTER TABLE `food_groups` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '' AFTER `id`;
ALTER TABLE `cart_items` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '' AFTER `id`;
ALTER TABLE `orders` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '' AFTER `id`;

ALTER TABLE `food_groups` ADD KEY `idx_food_groups_kitchen_id` (`kitchen_id`);

-- 购物车唯一键升级（旧索引不存在可忽略报错）
ALTER TABLE `cart_items` DROP INDEX `uk_client_food`;
ALTER TABLE `cart_items` ADD UNIQUE KEY `uk_kitchen_client_food` (`kitchen_id`, `client_id`, `food_id`);

ALTER TABLE `orders` DROP INDEX `idx_orders_client_id`;
ALTER TABLE `orders` ADD KEY `idx_orders_kitchen_client` (`kitchen_id`, `client_id`);

-- 菜品直接绑定厨房（与分组双重隔离）
ALTER TABLE `foods` ADD COLUMN `kitchen_id` VARCHAR(64) NOT NULL DEFAULT '' AFTER `id`;
ALTER TABLE `foods` ADD KEY `idx_foods_kitchen_id` (`kitchen_id`);

-- 用分组的厨房 ID 回填已有菜品
UPDATE foods f
JOIN food_groups g ON g.id = f.group_id
SET f.kitchen_id = g.kitchen_id
WHERE (f.kitchen_id IS NULL OR f.kitchen_id = '') AND g.kitchen_id IS NOT NULL AND g.kitchen_id != '';
