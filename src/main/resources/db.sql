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

CREATE TABLE IF NOT EXISTS `food_groups` (
  `id` VARCHAR(64) NOT NULL,
  `kitchen_id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_food_groups_kitchen_id` (`kitchen_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `foods` (
  `id` VARCHAR(64) NOT NULL,
  `kitchen_id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(200) NOT NULL,
  `group_id` VARCHAR(64) NOT NULL,
  `image` VARCHAR(512) NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `description` VARCHAR(500) DEFAULT '',
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_foods_kitchen_id` (`kitchen_id`),
  KEY `idx_foods_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cart_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `kitchen_id` VARCHAR(64) NOT NULL,
  `client_id` VARCHAR(128) NOT NULL,
  `food_id` VARCHAR(64) NOT NULL,
  `quantity` INT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kitchen_client_food` (`kitchen_id`, `client_id`, `food_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `orders` (
  `id` VARCHAR(64) NOT NULL,
  `kitchen_id` VARCHAR(64) NOT NULL,
  `client_id` VARCHAR(128) NOT NULL,
  `total` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_orders_kitchen_client` (`kitchen_id`, `client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` VARCHAR(64) NOT NULL,
  `food_id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(200) NOT NULL,
  `image` VARCHAR(512) NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `quantity` INT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_items_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `wx_users` (
  `openid` VARCHAR(128) NOT NULL,
  `session_key` VARCHAR(128) DEFAULT '',
  `updated_at` BIGINT NOT NULL,
  PRIMARY KEY (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `files` (
  `id` VARCHAR(64) NOT NULL,
  `content_type` VARCHAR(100) NOT NULL,
  `data` MEDIUMBLOB NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `moments` (
  `id` VARCHAR(64) NOT NULL,
  `openid` VARCHAR(128) NOT NULL,
  `nickname` VARCHAR(64) NOT NULL DEFAULT '',
  `caption` VARCHAR(500) DEFAULT '',
  `image` VARCHAR(512) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_moments_created_at` (`created_at`),
  KEY `idx_moments_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
