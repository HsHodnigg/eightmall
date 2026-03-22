# EightMall 数据模型草案

## 1. 设计目标

- 支撑当前 MVP 的标准商品商城闭环
- 保持表结构简单、可快速实现
- 为后续定制商品升级预留字段，但不提前引入复杂子系统
- 核心交易对象保留快照，保证历史订单可追溯

## 2. 建模约定

- 主键统一使用自增 `bigint` 或等价 ID 方案
- 金额统一以“分”为单位，使用整数存储
- 时间字段统一包含 `createdAt`、`updatedAt`
- 删除优先采用软删除字段 `deletedAt`
- JSON 字段用于承接扩展配置或快照，不承载核心查询条件

## 3. 核心表设计

## 3.1 `categories`

用途：

- 商品分类

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(64) | 分类名称 |
| code | varchar(32) | 分类编码，建议固定：`cabinet` `shelf` `custom-storage` |
| sort | int | 排序 |
| status | varchar(20) | `enabled` / `disabled` |
| isFixed | tinyint | 是否系统固定分类 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |
| deletedAt | datetime nullable | 软删除时间 |

说明：

- 需求中三大类固定，建议预置三条数据
- 即使后台后续允许编辑，也不建议删除固定分类编码

## 3.2 `products`

用途：

- 商品主表

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| categoryId | bigint | 分类 ID |
| name | varchar(120) | 商品名称 |
| subtitle | varchar(255) nullable | 副标题 |
| coverImage | varchar(255) | 主图 |
| images | json | 轮播图数组 |
| summary | varchar(500) nullable | 列表摘要 |
| description | text nullable | 简介 |
| detailHtml | longtext nullable | 详情富文本 |
| baseSpecs | json nullable | 基础规格数组 |
| displayPrice | int | 展示价，单位分 |
| originalPrice | int nullable | 划线价，单位分 |
| priceMode | varchar(20) | `fixed` / `quote` |
| status | varchar(20) | `draft` / `published` / `unpublished` |
| sort | int | 排序 |
| supportsCustom | tinyint | 是否支持定制扩展 |
| customMode | varchar(20) | `none` / `optional` / `required` |
| customConfig | json nullable | 定制表单/说明配置 |
| needManualConfirm | tinyint | 是否需要商家确认 |
| purchaseNotes | json nullable | 购买说明数组 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |
| deletedAt | datetime nullable | 软删除时间 |

说明：

- 第一版实际仅使用固定价商品，即 `priceMode = fixed`
- `customConfig` 先不做强约束，避免过度设计
- `baseSpecs` 可用于显示尺寸、材质、颜色等基础说明
- 商品详情字段当前草案统一采用 `detailHtml`，若后续改为结构化内容，建议新增 `detailJson` 而不是直接改写原字段语义

## 3.3 `users`

用途：

- 小程序用户

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| openId | varchar(64) | 微信唯一标识 |
| unionId | varchar(64) nullable | 预留 |
| nickname | varchar(100) nullable | 昵称 |
| avatar | varchar(255) nullable | 头像 |
| phone | varchar(20) nullable | 手机号，预留 |
| status | varchar(20) | `active` / `disabled` |
| lastLoginAt | datetime nullable | 最近登录时间 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

约束建议：

- `openId` 唯一索引

## 3.4 `user_addresses`

用途：

- 用户收货地址

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| userId | bigint | 用户 ID |
| receiverName | varchar(50) | 收货人 |
| phone | varchar(20) | 联系电话 |
| province | varchar(50) | 省 |
| city | varchar(50) | 市 |
| district | varchar(50) | 区 |
| detail | varchar(255) | 详细地址 |
| postalCode | varchar(20) nullable | 邮编，预留 |
| isDefault | tinyint | 是否默认地址 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |
| deletedAt | datetime nullable | 软删除时间 |

索引建议：

- `idx_user_default (userId, isDefault)`

## 3.5 `cart_items`

用途：

- 购物车项

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| userId | bigint | 用户 ID |
| productId | bigint | 商品 ID |
| quantity | int | 数量 |
| selected | tinyint | 是否选中 |
| productSnapshot | json | 商品基础快照 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

约束建议：

- 可建立唯一索引 `uniq_user_product (userId, productId)`，使相同商品合并数量

说明：

- 第一版不做 SKU，因此一个用户对同一商品只保留一条购物车记录即可
- 如果未来升级规格或定制参数，再把唯一键扩展为 `userId + productId + skuKey/customKey`

## 3.6 `orders`

用途：

- 订单主表

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| orderNo | varchar(50) | 订单号 |
| userId | bigint | 用户 ID |
| status | varchar(30) | `pending_payment` / `paid` / `shipped` / `completed` / `cancelled` |
| source | varchar(20) | `cart` / `buy_now` |
| itemCount | int | 商品总件数 |
| displayAmount | int | 展示金额 |
| totalAmount | int | 订单总金额 |
| freightAmount | int | 运费，第一版固定 0 |
| finalAmount | int | 最终确认金额，第一版等于总金额 |
| payAmount | int | 实付金额 |
| remark | varchar(500) nullable | 用户备注 |
| customFormData | json nullable | 预留定制参数快照 |
| needManualConfirm | tinyint | 是否需要人工确认 |
| addressSnapshot | json | 收货地址快照 |
| itemsSnapshot | json | 订单商品简要快照 |
| contactSnapshot | json nullable | 联系商家信息快照 |
| paidAt | datetime nullable | 支付时间 |
| shippedAt | datetime nullable | 发货时间 |
| completedAt | datetime nullable | 完成时间 |
| cancelledAt | datetime nullable | 取消时间 |
| cancelReason | varchar(255) nullable | 取消原因 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

索引建议：

- `orderNo` 唯一索引
- `idx_user_status_created (userId, status, createdAt)`

说明：

- `itemsSnapshot` 用于订单列表快速展示，详细项仍以 `order_items` 为准
- `finalAmount` 为后续报价确认预留，第一版直接等于 `totalAmount`
- 订单来源字段建议统一使用 `cart` 与 `buy_now`，与接口文档保持一致

## 3.7 `order_items`

用途：

- 订单明细

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| orderId | bigint | 订单 ID |
| productId | bigint | 商品 ID |
| productName | varchar(120) | 商品名快照 |
| productImage | varchar(255) | 商品图快照 |
| productPrice | int | 下单单价 |
| quantity | int | 数量 |
| subtotal | int | 小计 |
| productSnapshot | json nullable | 商品详情快照 |
| customInfoSnapshot | json nullable | 预留定制信息快照 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

说明：

- 即使当前是标准商品，也建议保留 `productSnapshot`
- 后续如商品修改描述、下架、改分类，不影响历史订单追溯

## 3.8 `admin_users`

用途：

- 后台管理员

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(50) | 管理员名称 |
| account | varchar(50) | 登录账号 |
| passwordHash | varchar(255) | 密码哈希 |
| phone | varchar(20) nullable | 手机号，预留短信登录 |
| loginType | varchar(20) | 默认 `password` |
| status | varchar(20) | `active` / `disabled` |
| lastLoginAt | datetime nullable | 最近登录时间 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

约束建议：

- `account` 唯一索引

## 3.9 `system_configs`

用途：

- 轻量系统配置

建议字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| configKey | varchar(50) | 配置键 |
| configValue | json | 配置值 |
| description | varchar(255) nullable | 备注 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

建议配置键：

- `contact_info`
- `home_banners`
- `home_recommended_products`

## 4. 核心关系说明

- 一个 `Category` 下有多个 `Product`
- 一个 `User` 下有多个 `UserAddress`
- 一个 `User` 下有多个 `CartItem`
- 一个 `User` 下有多个 `Order`
- 一个 `Order` 下有多个 `OrderItem`

## 5. 状态流转建议

## 5.1 商品状态

- `draft` -> `published`
- `published` -> `unpublished`
- `unpublished` -> `published`

## 5.2 订单状态

- `pending_payment` -> `paid`
- `paid` -> `shipped`
- `shipped` -> `completed`
- `pending_payment` -> `cancelled`
- `paid` -> `cancelled`：建议仅后台可操作，且需记录原因

说明：

- 第一版不接退款闭环，因此 `paid -> cancelled` 只是业务标记，不代表退款完成
- 若后续接真实支付，建议拆分出退款状态而不是复用 `cancelled`

## 6. 为定制商品升级预留的最小空间

不建议第一版直接新增以下复杂表：

- SKU 表
- 报价单表
- 定制模板表
- 生产工单表

建议先通过以下字段预留：

- `products.supportsCustom`
- `products.customMode`
- `products.customConfig`
- `products.priceMode`
- `products.needManualConfirm`
- `orders.customFormData`
- `orders.finalAmount`
- `order_items.customInfoSnapshot`

这套方案足以支撑从“标准商品”平滑演进到“带定制信息的商品下单”，而不需要重做现有主表。

## 7. 待确认问题

1. 商品详情是否确定使用 `detailHtml`，若否可改为结构化 `detailJson`
2. 分类是否固定不可新增，若固定可在 schema 中加入更强约束
3. 已支付订单取消是否需要单独退款状态，为第二阶段支付接入做准备
4. 联系商家信息是否需要下单时做快照，如果后续联系人可能变更，建议保留
