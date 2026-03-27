# EightMall V2 数据表变更清单

## 1. 文档目标

本文基于当前 [schema.sql](/Users/ivanli/Documents/code/EightMall/server/src/main/resources/sql/schema.sql) 和 [db-schema-draft.md](/Users/ivanli/Documents/code/EightMall/docs/v1/db-schema-draft.md)，整理 V2 商用基础版所需的数据表变更。

目标是：

- 保留当前标准商品商城能力
- 扩展定制需求、预约量尺、报价、定金支付、履约进度
- 尽量避免推翻现有表结构

## 2. 建模原则

- 保留当前表名：`categories`、`products`、`users`、`addresses`、`cart_items`、`orders`、`order_items`、`admin_users`
- 金额统一使用“分”
- 状态字段优先用字符串枚举
- 快照信息允许使用 JSON，但高频查询字段仍单独落列
- 定制业务以新增表为主，避免把所有信息硬塞进 `orders`

## 3. 现有表变更

## 3.1 `products`

用途：

- 从“商品基础信息”升级为“标准商品 + 定制商品”统一商品中心

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| productType | varchar(20) | 商品类型：`standard` / `custom` |
| priceDisplayMode | varchar(20) | 价格展示模式：`fixed` / `starting_from` / `quote` |
| measureRequired | tinyint(1) | 是否需要量尺 |
| installRequired | tinyint(1) | 是否需要安装 |
| consultationEnabled | tinyint(1) | 是否展示咨询入口 |
| customFormConfig | json nullable | 定制表单配置 |
| serviceTags | json nullable | 服务标签，如上门量尺、包安装 |
| leadTimeDays | int nullable | 参考交期天数 |
| caseImages | json nullable | 案例图或场景图 |

说明：

- 当前已有 `priceMode`、`supportsCustom`、`customMode`、`needManualConfirm`
- V2 可以保留这些字段，逐步平滑迁移到新的业务字段组合
- 如果需要减少字段重叠，建议以 `productType + priceDisplayMode + measureRequired + installRequired` 作为主展示口径

索引建议：

- `idx_products_type_status_sort (productType, status, sort)`

## 3.2 `users`

用途：

- 支撑客户中心与后台客户视图

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| realName | varchar(50) nullable | 真实姓名 |
| phoneVerifiedAt | datetime nullable | 手机认证时间 |
| latestDemandAt | datetime nullable | 最近提交需求时间 |
| latestOrderAt | datetime nullable | 最近下单时间 |
| lastActiveAt | datetime nullable | 最近活跃时间 |
| customerLevel | varchar(20) nullable | 客户等级：`normal` / `vip` 等，先预留 |

说明：

- 客户管理可以先基于 `users` 聚合，不必单独拆 `customers` 表

## 3.3 `addresses`

用途：

- 继续用于收货地址，同时兼容量尺地址与上门安装地址

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| communityName | varchar(100) nullable | 小区/项目名称 |
| houseNumber | varchar(100) nullable | 楼栋门牌 |
| longitude | decimal(10,6) nullable | 经度，预留 |
| latitude | decimal(10,6) nullable | 纬度，预留 |
| addressTag | varchar(30) nullable | 地址标签，如家庭/工地/门店 |

说明：

- 当前表已经能支撑基础地址场景，V2 主要补充量尺和安装场景常用字段

## 3.4 `orders`

用途：

- 在保留标准订单能力的同时，支持定制订单成交和履约

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| businessType | varchar(20) | 业务类型：`standard` / `custom` |
| progressStatus | varchar(30) nullable | 履约状态 |
| quotationId | bigint nullable | 关联报价单 |
| customDemandId | bigint nullable | 关联需求单 |
| measureAppointmentId | bigint nullable | 关联量尺预约 |
| depositRate | int nullable | 定金比例，百分比整数 |
| depositAmount | int nullable | 定金金额 |
| balanceAmount | int nullable | 尾款金额 |
| depositPaidAt | datetime nullable | 定金支付时间 |
| balancePaidAt | datetime nullable | 尾款支付时间 |
| latestProgressRemark | varchar(500) nullable | 最近一次进度备注 |
| paymentStage | varchar(20) nullable | `unpaid` / `deposit_paid` / `fully_paid` |
| closedReason | varchar(255) nullable | 关闭原因 |

说明：

- 标准商品订单仍可沿用当前 `status`
- 定制商品订单建议新增 `progressStatus` 作为主要展示状态
- `status` 仍保留给支付/关闭等主订单状态

索引建议：

- `idx_orders_business_progress_created (businessType, progressStatus, createdAt)`
- `idx_orders_customDemandId (customDemandId)`
- `idx_orders_quotationId (quotationId)`

## 3.5 `order_items`

用途：

- 兼容报价转订单后的明细快照

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| quotationItemId | bigint nullable | 来源报价项 ID |
| itemType | varchar(20) nullable | 明细类型：`product` / `service` / `fee` |
| specification | varchar(255) nullable | 规格说明 |
| unit | varchar(20) nullable | 单位 |

说明：

- 对定制订单来说，订单明细不一定完全等同于商品，因此要允许承接服务项和费用项

## 3.6 `admin_users`

建议新增字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| roleCode | varchar(30) nullable | 角色编码，先预留 |

说明：

- 如果 V2 仍是单商家单账号为主，可以先只保留一个默认角色

## 4. 新增表

## 4.1 `custom_demands`

用途：

- 定制需求单主表

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| demandNo | varchar(50) | 需求单号 |
| userId | bigint | 用户 ID |
| productId | bigint nullable | 来源商品 ID |
| status | varchar(30) | `new` / `contacted` / `measuring_scheduled` / `measuring_done` / `quoted` / `converted` / `closed` |
| demandType | varchar(30) | 如 `door` / `window` / `cabinet` / `furniture` |
| contactName | varchar(50) | 联系人 |
| contactPhone | varchar(20) | 联系电话 |
| province | varchar(50) | 省 |
| city | varchar(50) | 市 |
| district | varchar(50) | 区 |
| communityName | varchar(100) nullable | 小区/项目 |
| detailAddress | varchar(255) nullable | 详细地址 |
| preferredMeasureDate | date nullable | 客户提交需求单时填写的期望上门日期，仅表示初始意向 |
| measureTimeSlot | varchar(30) nullable | 客户提交需求单时填写的期望时间段，仅表示初始意向 |
| sizeText | text nullable | 尺寸描述 |
| stylePreference | varchar(100) nullable | 风格偏好 |
| materialPreference | varchar(100) nullable | 材质偏好 |
| colorPreference | varchar(100) nullable | 颜色偏好 |
| budgetMin | int nullable | 预算下限，分 |
| budgetMax | int nullable | 预算上限，分 |
| installRequired | tinyint(1) | 是否需要安装 |
| remark | text nullable | 补充说明 |
| latestFollowRecord | varchar(500) nullable | 最近跟进摘要 |
| convertedQuotationId | bigint nullable | 转化报价单 ID |
| convertedOrderId | bigint nullable | 转化订单 ID |
| closedReason | varchar(255) nullable | 关闭原因 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `uk_custom_demands_demandNo`
- `idx_custom_demands_user_status_created (userId, status, createdAt)`
- `idx_custom_demands_status_created (status, createdAt)`

## 4.2 `custom_demand_files`

用途：

- 需求单附件

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| demandId | bigint | 需求单 ID |
| fileUrl | varchar(255) | 文件地址 |
| fileType | varchar(20) | `image` / `floor_plan` / `video` |
| sort | int | 排序 |
| createdAt | datetime | 创建时间 |

索引建议：

- `idx_custom_demand_files_demandId (demandId)`

## 4.3 `measure_appointments`

用途：

- 量尺预约主表

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| appointmentNo | varchar(50) | 预约单号 |
| demandId | bigint | 需求单 ID |
| userId | bigint | 用户 ID |
| orderId | bigint nullable | 关联订单 ID |
| status | varchar(30) | `pending` / `confirmed` / `visited` / `completed` / `cancelled` |
| contactName | varchar(50) | 联系人 |
| contactPhone | varchar(20) | 联系电话 |
| province | varchar(50) | 省 |
| city | varchar(50) | 市 |
| district | varchar(50) | 区 |
| communityName | varchar(100) nullable | 小区/项目 |
| detailAddress | varchar(255) | 详细地址 |
| scheduledDate | date | 正式预约日期，自动创建时从 preferredMeasureDate 拷贝 |
| timeSlot | varchar(30) | 正式预约时间段，自动创建时从 measureTimeSlot 拷贝 |
| customerRemark | varchar(500) nullable | 客户备注 |
| measureStaffName | varchar(50) nullable | 量尺人员 |
| measureResult | text nullable | 量尺结果 |
| merchantRemark | varchar(500) nullable | 商家备注 |
| confirmedAt | datetime nullable | 确认时间 |
| completedAt | datetime nullable | 完成时间 |
| cancelledAt | datetime nullable | 取消时间 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `uk_measure_appointments_appointmentNo`
- `idx_measure_appointments_demand_status (demandId, status)`
- `idx_measure_appointments_user_created (userId, createdAt)`

关系约束建议：

- 当需求单提交时填写 `preferredMeasureDate` 和 `measureTimeSlot`，系统自动创建一条 `pending` 预约，但需求单状态仍保持 `new`
- 当预约从 `pending` 进入 `confirmed` 时，需求单状态自动推进到 `measuring_scheduled`
- 当预约进入 `completed` 时，需求单状态自动推进到 `measuring_done`
- 当一个已 `confirmed` 的预约被取消，且该需求单下不存在新的有效预约（`pending` / `confirmed` / `visited`）时，需求单状态自动回退到 `contacted`
- 同一 `demandId` 下，状态为 `pending` / `confirmed` / `visited` 的预约最多只能存在一条

## 4.4 `quotations`

用途：

- 报价单主表

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| quotationNo | varchar(50) | 报价单号 |
| demandId | bigint | 需求单 ID |
| userId | bigint | 用户 ID |
| productId | bigint nullable | 来源商品 ID |
| orderId | bigint nullable | 关联订单 ID |
| status | varchar(30) | `draft` / `sent` / `confirmed` / `rejected` / `expired` |
| versionNo | int | 版本号 |
| goodsAmount | int | 商品项金额 |
| serviceAmount | int | 服务项金额 |
| freightAmount | int | 运费 |
| discountAmount | int | 优惠金额 |
| totalAmount | int | 报价总额 |
| depositRate | int | 定金比例 |
| depositAmount | int | 定金金额 |
| balanceAmount | int | 尾款金额 |
| validUntil | datetime nullable | 有效期截止时间 |
| customerRemark | varchar(500) nullable | 客户备注 |
| merchantRemark | varchar(500) nullable | 商家备注 |
| sentAt | datetime nullable | 发送时间 |
| confirmedAt | datetime nullable | 确认时间 |
| rejectedAt | datetime nullable | 拒绝时间 |
| expiredAt | datetime nullable | 失效时间 |
| createdBy | bigint nullable | 创建人管理员 ID |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `uk_quotations_quotationNo`
- `idx_quotations_demand_status_version (demandId, status, versionNo)`
- `idx_quotations_user_created (userId, createdAt)`

## 4.5 `quotation_items`

用途：

- 报价明细

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| quotationId | bigint | 报价单 ID |
| sort | int | 排序 |
| itemType | varchar(20) | `product` / `service` / `fee` |
| itemName | varchar(120) | 项目名称 |
| specification | varchar(255) nullable | 规格 |
| material | varchar(100) nullable | 材质 |
| color | varchar(100) nullable | 颜色 |
| sizeText | varchar(255) nullable | 尺寸描述 |
| quantity | decimal(10,2) | 数量 |
| unit | varchar(20) | 单位 |
| unitPrice | int | 单价，分 |
| lineAmount | int | 小计，分 |
| remark | varchar(255) nullable | 备注 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `idx_quotation_items_quotation_sort (quotationId, sort)`

## 4.6 `payment_records`

用途：

- 支付流水

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| paymentNo | varchar(50) | 支付流水号 |
| orderId | bigint | 订单 ID |
| quotationId | bigint nullable | 报价单 ID |
| userId | bigint | 用户 ID |
| paymentScene | varchar(20) | `standard_full` / `custom_deposit` / `custom_balance` |
| payChannel | varchar(20) | `manual` / `wechat` |
| status | varchar(20) | `pending` / `submitted` / `paid` / `failed` / `closed` / `refunded` |
| requestAmount | int | 请求金额 |
| paidAmount | int nullable | 实付金额 |
| submittedAt | datetime nullable | 用户点击“已付款”的时间 |
| submittedRemark | varchar(255) nullable | 用户付款备注 |
| prepayId | varchar(100) nullable | 预支付单号，后续微信支付预留 |
| thirdPartyTradeNo | varchar(100) nullable | 三方交易号，后续微信支付预留 |
| callbackPayload | json nullable | 支付回调原文，后续微信支付预留 |
| confirmedBy | bigint nullable | 后台确认人 |
| confirmedAt | datetime nullable | 后台确认时间 |
| paidAt | datetime nullable | 支付时间 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `uk_payment_records_paymentNo`
- `idx_payment_records_order_status (orderId, status)`
- `idx_payment_records_user_created (userId, createdAt)`

## 4.7 `order_progress_logs`

用途：

- 履约进度日志

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| orderId | bigint | 订单 ID |
| progressStatus | varchar(30) | 当前节点 |
| progressTitle | varchar(100) | 节点标题 |
| content | varchar(500) | 节点说明 |
| visibleToCustomer | tinyint(1) | 是否对客户可见 |
| operatorId | bigint nullable | 操作人管理员 ID |
| operatorName | varchar(50) nullable | 操作人名称 |
| createdAt | datetime | 创建时间 |

索引建议：

- `idx_order_progress_logs_order_created (orderId, createdAt)`

## 4.8 `customer_follow_records`

用途：

- 客户跟进记录

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| userId | bigint | 用户 ID |
| demandId | bigint nullable | 需求单 ID |
| quotationId | bigint nullable | 报价单 ID |
| orderId | bigint nullable | 订单 ID |
| followType | varchar(30) | `phone` / `wechat` / `onsite` / `other` |
| content | varchar(1000) | 跟进内容 |
| nextFollowAt | datetime nullable | 下次跟进时间 |
| operatorId | bigint nullable | 操作人管理员 ID |
| operatorName | varchar(50) nullable | 操作人名称 |
| createdAt | datetime | 创建时间 |

索引建议：

- `idx_customer_follow_records_user_created (userId, createdAt)`
- `idx_customer_follow_records_demand_created (demandId, createdAt)`

## 4.9 `system_configs`

用途：

- 商家侧系统配置

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| configKey | varchar(50) | 配置键 |
| configValue | json | 配置值 |
| description | varchar(255) nullable | 说明 |
| updatedBy | bigint nullable | 更新人管理员 ID |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

约束建议：

- `configKey` 唯一索引

建议首批配置：

- `merchant_contact`
- `service_regions`
- `deposit_default_rule`
- `measure_time_slots`
- `merchant_store_info`

## 5. 推荐状态口径

### 5.1 需求单状态

- `new`：待跟进，客户已提交需求，商家尚未完成首次跟进
- `contacted`
- `measuring_scheduled`：已安排量尺，仅在商家正式确认量尺安排后进入
- `measuring_done`
- `quoted`
- `converted`
- `closed`

### 5.2 报价单状态

- `draft`
- `sent`
- `confirmed`
- `rejected`
- `expired`

### 5.3 量尺预约状态

- `pending`：已创建预约，待商家确认
- `confirmed`：商家已确认量尺安排，并联动推进需求单到 `measuring_scheduled`
- `visited`
- `completed`：量尺结果已回填，并联动推进需求单到 `measuring_done`
- `cancelled`

### 5.4 定制订单履约状态

- `pending_confirm`
- `pending_deposit`
- `in_production`
- `pending_delivery`
- `pending_installation`
- `completed`
- `closed`

## 6. 迁移顺序建议

为了降低改造风险，建议按下面顺序落库：

1. 先完成现有核心表持久化：`products`、`users`、`addresses`、`orders`、`order_items`
2. 再扩展 `products`、`orders`
3. 再新增 `custom_demands`、`measure_appointments`、`quotations`
4. 最后新增 `payment_records`、`order_progress_logs`、`customer_follow_records`、`system_configs`

## 7. 说明

如果后续需要把“案例展示”做成独立内容中心，建议在 P1 阶段单独新增：

- `case_showcases`
- `case_showcase_images`

V2 首发阶段可以先由 `products.caseImages` 承接，避免初期建模过重。
