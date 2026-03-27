-- EightMall T21 量尺预约表
-- MySQL 8.0.x

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 量尺预约主表
CREATE TABLE IF NOT EXISTS `measure_appointments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `appointmentNo` VARCHAR(50) NOT NULL COMMENT '预约单号',
  `demandId` BIGINT NOT NULL COMMENT '需求单ID',
  `userId` BIGINT NOT NULL COMMENT '用户ID',
  `orderId` BIGINT NULL DEFAULT NULL COMMENT '关联订单ID',
  `status` VARCHAR(30) NOT NULL DEFAULT 'pending' COMMENT '状态：pending/confirmed/visited/completed/cancelled',
  `contactName` VARCHAR(50) NOT NULL COMMENT '联系人',
  `contactPhone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NULL DEFAULT NULL COMMENT '省',
  `city` VARCHAR(50) NULL DEFAULT NULL COMMENT '市',
  `district` VARCHAR(50) NULL DEFAULT NULL COMMENT '区',
  `communityName` VARCHAR(100) NULL DEFAULT NULL COMMENT '小区/项目',
  `detailAddress` VARCHAR(255) NULL DEFAULT NULL COMMENT '详细地址',
  `scheduledDate` DATE NOT NULL COMMENT '预约日期',
  `timeSlot` VARCHAR(30) NOT NULL COMMENT '时间段：morning/afternoon/evening',
  `customerRemark` VARCHAR(500) NULL DEFAULT NULL COMMENT '客户备注',
  `measureStaffName` VARCHAR(50) NULL DEFAULT NULL COMMENT '量尺人员',
  `measureResult` TEXT NULL COMMENT '量尺结果',
  `merchantRemark` VARCHAR(500) NULL DEFAULT NULL COMMENT '商家备注',
  `confirmedAt` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `completedAt` DATETIME NULL DEFAULT NULL COMMENT '完成时间',
  `cancelledAt` DATETIME NULL DEFAULT NULL COMMENT '取消时间',
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_appointment_no` (`appointmentNo`),
  KEY `idx_demand_status` (`demandId`, `status`),
  KEY `idx_user_created` (`userId`, `createdAt`),
  CONSTRAINT `fk_measure_appointments_demandId` FOREIGN KEY (`demandId`) REFERENCES `custom_demands` (`id`),
  CONSTRAINT `fk_measure_appointments_userId` FOREIGN KEY (`userId`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_measure_appointments_orderId` FOREIGN KEY (`orderId`) REFERENCES `orders` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '量尺预约表';

SET FOREIGN_KEY_CHECKS = 1;
