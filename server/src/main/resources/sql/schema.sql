-- EightMall schema.sql
-- T03 数据模型实现
-- MySQL 8.0.x

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `cart_items`;
DROP TABLE IF EXISTS `addresses`;
DROP TABLE IF EXISTS `admin_users`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `products`;
DROP TABLE IF EXISTS `categories`;

CREATE TABLE `categories` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(64) NOT NULL COMMENT '分类名称',
  `code` VARCHAR(32) NOT NULL COMMENT '分类编码',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序值',
  `status` VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  `isFixed` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否系统固定分类',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deletedAt` DATETIME NULL DEFAULT NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_categories_code` (`code`),
  KEY `idx_categories_status_sort` (`status`, `sort`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品分类表';

CREATE TABLE `products` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `categoryId` BIGINT NOT NULL COMMENT '分类ID',
  `name` VARCHAR(120) NOT NULL COMMENT '商品名称',
  `subtitle` VARCHAR(255) NULL DEFAULT NULL COMMENT '副标题',
  `coverImage` VARCHAR(255) NOT NULL COMMENT '主图',
  `images` JSON NOT NULL COMMENT '轮播图列表',
  `summary` VARCHAR(500) NULL DEFAULT NULL COMMENT '列表摘要',
  `description` TEXT NULL COMMENT '商品简介',
  `detailHtml` LONGTEXT NULL COMMENT '详情富文本',
  `baseSpecs` JSON NULL COMMENT '基础规格数组',
  `displayPrice` INT NOT NULL COMMENT '展示价，单位分',
  `originalPrice` INT NULL DEFAULT NULL COMMENT '划线价，单位分',
  `priceMode` VARCHAR(20) NOT NULL DEFAULT 'fixed' COMMENT '价格模式：fixed/quote',
  `status` VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态：draft/published/unpublished',
  `productType` VARCHAR(20) NOT NULL DEFAULT 'standard' COMMENT '商品类型：standard/custom',
  `priceDisplayMode` VARCHAR(20) NOT NULL DEFAULT 'fixed' COMMENT '价格展示：fixed/starting_from/quote',
  `measureRequired` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要量尺',
  `installRequired` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要安装',
  `consultationEnabled` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否展示咨询入口',
  `customFormConfig` JSON NULL COMMENT '定制表单配置',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序值',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '预留库存字段，MVP阶段不启用库存逻辑',
  `supportsCustom` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否支持定制扩展',
  `customMode` VARCHAR(20) NOT NULL DEFAULT 'none' COMMENT '定制模式：none/optional/required',
  `customConfig` JSON NULL COMMENT '定制配置',
  `needManualConfirm` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要人工确认',
  `purchaseNotes` JSON NULL COMMENT '购买说明数组',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deletedAt` DATETIME NULL DEFAULT NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_products_category_status_sort` (`categoryId`, `status`, `sort`),
  KEY `idx_products_name` (`name`),
  CONSTRAINT `fk_products_categoryId` FOREIGN KEY (`categoryId`) REFERENCES `categories` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品表';

CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openId` VARCHAR(64) NOT NULL COMMENT '微信openId',
  `unionId` VARCHAR(64) NULL DEFAULT NULL COMMENT '微信unionId',
  `nickname` VARCHAR(100) NULL DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) NULL DEFAULT NULL COMMENT '头像',
  `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号',
  `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active/disabled',
  `lastLoginAt` DATETIME NULL DEFAULT NULL COMMENT '最近登录时间',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_openId` (`openId`),
  KEY `idx_users_status_createdAt` (`status`, `createdAt`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '小程序用户表';

CREATE TABLE `addresses` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userId` BIGINT NOT NULL COMMENT '用户ID',
  `receiverName` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NOT NULL COMMENT '省',
  `city` VARCHAR(50) NOT NULL COMMENT '市',
  `district` VARCHAR(50) NOT NULL COMMENT '区',
  `detail` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `postalCode` VARCHAR(20) NULL DEFAULT NULL COMMENT '邮编',
  `isDefault` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认地址',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deletedAt` DATETIME NULL DEFAULT NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_addresses_userId_isDefault` (`userId`, `isDefault`),
  CONSTRAINT `fk_addresses_userId` FOREIGN KEY (`userId`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户收货地址表';

CREATE TABLE `cart_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userId` BIGINT NOT NULL COMMENT '用户ID',
  `productId` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '购买数量',
  `selected` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否选中结算',
  `productSnapshot` JSON NOT NULL COMMENT '商品快照',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cart_items_userId_productId` (`userId`, `productId`),
  KEY `idx_cart_items_userId_selected` (`userId`, `selected`),
  CONSTRAINT `fk_cart_items_userId` FOREIGN KEY (`userId`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_cart_items_productId` FOREIGN KEY (`productId`) REFERENCES `products` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '购物车项表';

CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `orderNo` VARCHAR(50) NOT NULL COMMENT '订单号',
  `userId` BIGINT NOT NULL COMMENT '用户ID',
  `status` VARCHAR(30) NOT NULL DEFAULT 'pending_payment' COMMENT '订单状态',
  `source` VARCHAR(20) NOT NULL COMMENT '订单来源：cart/buy_now',
  `itemCount` INT NOT NULL DEFAULT 0 COMMENT '商品件数',
  `displayAmount` INT NOT NULL DEFAULT 0 COMMENT '展示金额，单位分',
  `totalAmount` INT NOT NULL DEFAULT 0 COMMENT '订单总金额，单位分',
  `freightAmount` INT NOT NULL DEFAULT 0 COMMENT '运费，单位分',
  `finalAmount` INT NOT NULL DEFAULT 0 COMMENT '最终确认金额，单位分',
  `payAmount` INT NOT NULL DEFAULT 0 COMMENT '实付金额，单位分',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '订单备注',
  `customFormData` JSON NULL COMMENT '定制参数快照',
  `needManualConfirm` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要人工确认',
  `addressSnapshot` JSON NOT NULL COMMENT '地址快照',
  `itemsSnapshot` JSON NOT NULL COMMENT '订单商品简要快照',
  `contactSnapshot` JSON NULL COMMENT '联系商家信息快照',
  `paidAt` DATETIME NULL DEFAULT NULL COMMENT '支付时间',
  `shippedAt` DATETIME NULL DEFAULT NULL COMMENT '发货时间',
  `completedAt` DATETIME NULL DEFAULT NULL COMMENT '完成时间',
  `cancelledAt` DATETIME NULL DEFAULT NULL COMMENT '取消时间',
  `cancelReason` VARCHAR(255) NULL DEFAULT NULL COMMENT '取消原因',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_orders_orderNo` (`orderNo`),
  KEY `idx_orders_userId_status_createdAt` (`userId`, `status`, `createdAt`),
  KEY `idx_orders_status_createdAt` (`status`, `createdAt`),
  CONSTRAINT `fk_orders_userId` FOREIGN KEY (`userId`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单主表';

CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `orderId` BIGINT NOT NULL COMMENT '订单ID',
  `productId` BIGINT NOT NULL COMMENT '商品ID',
  `productName` VARCHAR(120) NOT NULL COMMENT '商品名称快照',
  `productImage` VARCHAR(255) NOT NULL COMMENT '商品图片快照',
  `productPrice` INT NOT NULL COMMENT '成交单价，单位分',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `subtotal` INT NOT NULL DEFAULT 0 COMMENT '小计，单位分',
  `productSnapshot` JSON NULL COMMENT '商品详情快照',
  `customInfoSnapshot` JSON NULL COMMENT '定制信息快照',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_items_orderId` (`orderId`),
  KEY `idx_order_items_productId` (`productId`),
  CONSTRAINT `fk_order_items_orderId` FOREIGN KEY (`orderId`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_order_items_productId` FOREIGN KEY (`productId`) REFERENCES `products` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单明细表';

CREATE TABLE `admin_users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(50) NOT NULL COMMENT '管理员名称',
  `account` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `passwordHash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
  `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号',
  `loginType` VARCHAR(20) NOT NULL DEFAULT 'password' COMMENT '登录方式',
  `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active/disabled',
  `lastLoginAt` DATETIME NULL DEFAULT NULL COMMENT '最近登录时间',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_users_account` (`account`),
  KEY `idx_admin_users_status_createdAt` (`status`, `createdAt`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '后台管理员表';

INSERT INTO `categories` (`name`, `code`, `sort`, `status`, `isFixed`)
VALUES
  ('柜类', 'cabinet', 10, 'enabled', 1),
  ('架类', 'shelf', 20, 'enabled', 1),
  ('定制收纳类', 'custom-storage', 30, 'enabled', 1);

SET FOREIGN_KEY_CHECKS = 1;

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_configs` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `configKey` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
  `configValue` TEXT NULL COMMENT '配置值（JSON格式）',
  `description` VARCHAR(255) NULL COMMENT '配置描述',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化系统配置
INSERT INTO system_configs (configKey, configValue, description) VALUES
('merchant_contact', '{"phone":"","wechat":"","address":""}', '商家联系信息'),
('service_regions', '[]', '服务区域列表'),
('deposit_default_rule', '{"rate":30,"minAmount":0}', '默认定金比例'),
('measure_time_slots', '["09:00-12:00","14:00-18:00"]', '预约量尺时间段'),
('merchant_store_info', '{"name":"","address":"","businessHours":""}', '门店信息')
ON DUPLICATE KEY UPDATE configKey=configKey;

-- T19: 商品双模式扩展字段已合并到 CREATE TABLE products 中
