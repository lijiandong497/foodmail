-- 晒菜动态（全员可见，不绑定厨房）
USE springboot_demo;

CREATE TABLE IF NOT EXISTS `moments` (
  `id` VARCHAR(64) NOT NULL,
  `openid` VARCHAR(128) NOT NULL,
  `nickname` VARCHAR(64) NOT NULL DEFAULT '',
  `caption` VARCHAR(500) DEFAULT '',
  `image` TEXT NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_moments_created_at` (`created_at`),
  KEY `idx_moments_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 对象存储 cloud:// fileID / 多图 JSON，扩展 image 字段
ALTER TABLE `foods` MODIFY COLUMN `image` VARCHAR(512) NOT NULL;
ALTER TABLE `order_items` MODIFY COLUMN `image` VARCHAR(512) NOT NULL;
ALTER TABLE `moments` MODIFY COLUMN `image` TEXT NOT NULL;
