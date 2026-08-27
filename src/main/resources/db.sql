CREATE TABLE IF NOT EXISTS `food_groups` (
  `id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `foods` (
  `id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(200) NOT NULL,
  `group_id` VARCHAR(64) NOT NULL,
  `image` VARCHAR(255) NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `description` VARCHAR(500) DEFAULT '',
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_foods_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cart_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `client_id` VARCHAR(128) NOT NULL,
  `food_id` VARCHAR(64) NOT NULL,
  `quantity` INT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_client_food` (`client_id`, `food_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `orders` (
  `id` VARCHAR(64) NOT NULL,
  `client_id` VARCHAR(128) NOT NULL,
  `total` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_orders_client_id` (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` VARCHAR(64) NOT NULL,
  `food_id` VARCHAR(64) NOT NULL,
  `name` VARCHAR(200) NOT NULL,
  `image` VARCHAR(255) NOT NULL,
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

INSERT INTO `food_groups` (`id`, `name`, `created_at`)
SELECT 'g-hot', '热菜', UNIX_TIMESTAMP() * 1000 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `food_groups` WHERE `id` = 'g-hot');

INSERT INTO `food_groups` (`id`, `name`, `created_at`)
SELECT 'g-cold', '凉菜', UNIX_TIMESTAMP() * 1000 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `food_groups` WHERE `id` = 'g-cold');

INSERT INTO `food_groups` (`id`, `name`, `created_at`)
SELECT 'g-drink', '饮品', UNIX_TIMESTAMP() * 1000 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `food_groups` WHERE `id` = 'g-drink');
