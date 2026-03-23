-- EightMall T20 定制需求单
-- MySQL 8.0.x

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 定制需求单主表
CREATE TABLE IF NOT EXISTS `custom_demands` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `demandNo` VARCHAR(50) NOT NULL COMMENT '需求单号',
  `userId` BIGINT NOT NULL COMMENT '用户ID',
  `productId` BIGINT NULL DEFAULT NULL COMMENT '来源商品ID',
  `status` VARCHAR(30) NOT NULL DEFAULT 'new' COMMENT '状态：new/contacted/measuring_scheduled/measuring_done/quoted/converted/closed',
  `demandType` VARCHAR(30) NULL DEFAULT NULL COMMENT '需求类型：door/window/cabinet/furniture',
  `contactName` VARCHAR(50) NOT NULL COMMENT '联系人',
  `contactPhone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NULL DEFAULT NULL COMMENT '省',
  `city` VARCHAR(50) NULL DEFAULT NULL COMMENT '市',
  `district` VARCHAR(50) NULL DEFAULT NULL COMMENT '区',
  `communityName` VARCHAR(100) NULL DEFAULT NULL COMMENT '小区/项目',
  `detailAddress` VARCHAR(255) NULL DEFAULT NULL COMMENT '详细地址',
  `preferredMeasureDate` DATE NULL DEFAULT NULL COMMENT '期望量尺日期',
  `measureTimeSlot` VARCHAR(30) NULL DEFAULT NULL COMMENT '期望时间段',
  `sizeText` TEXT NULL COMMENT '尺寸描述',
  `stylePreference` VARCHAR(100) NULL DEFAULT NULL COMMENT '风格偏好',
  `materialPreference` VARCHAR(100) NULL DEFAULT NULL COMMENT '材质偏好',
  `colorPreference` VARCHAR(100) NULL DEFAULT NULL COMMENT '颜色偏好',
  `budgetMin` INT NULL DEFAULT NULL COMMENT '预算下限，分',
  `budgetMax` INT NULL DEFAULT NULL COMMENT '预算上限，分',
  `installRequired` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否需要安装',
  `remark` TEXT NULL COMMENT '补充说明',
  `latestFollowRecord` VARCHAR(500) NULL DEFAULT NULL COMMENT '最近跟进摘要',
  `convertedQuotationId` BIGINT NULL DEFAULT NULL COMMENT '转化报价单ID',
  `convertedOrderId` BIGINT NULL DEFAULT NULL COMMENT '转化订单ID',
  `closedReason` VARCHAR(255) NULL DEFAULT NULL COMMENT '关闭原因',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_custom_demands_demandNo` (`demandNo`),
  KEY `idx_custom_demands_user_status_created` (`userId`, `status`, `createdAt`),
  KEY `idx_custom_demands_status_created` (`status`, `createdAt`),
  CONSTRAINT `fk_custom_demands_userId` FOREIGN KEY (`userId`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_custom_demands_productId` FOREIGN KEY (`productId`) REFERENCES `products` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定制需求单主表';

-- 定制需求单附件表
CREATE TABLE IF NOT EXISTS `custom_demand_files` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `demandId` BIGINT NOT NULL COMMENT '需求单ID',
  `fileUrl` VARCHAR(255) NOT NULL COMMENT '文件地址',
  `fileType` VARCHAR(20) NOT NULL DEFAULT 'image' COMMENT '文件类型：image/floor_plan/video',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_custom_demand_files_demandId` (`demandId`),
  CONSTRAINT `fk_custom_demand_files_demandId` FOREIGN KEY (`demandId`) REFERENCES `custom_demands` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定制需求单附件表';

SET FOREIGN_KEY_CHECKS = 1;
