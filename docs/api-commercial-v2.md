# EightMall V2 接口变更清单

## 1. 文档目标

本文基于当前 [api-draft.md](/Users/ivanli/Documents/code/EightMall/docs/v1/api-draft.md) 和服务端现有控制器，整理 V2 商用基础版需要新增或调整的接口。

目标是：

- 保留当前标准商品下单链路
- 新增定制需求、预约量尺、报价、定金支付、履约进度
- 保持用户端与后台端接口分组清晰

## 2. 设计原则

- 继续沿用 `/api/app/*` 与 `/api/admin/*` 双前缀
- 现有标准商品接口尽量保持兼容
- 新增能力以独立模块接口承接，不把所有业务都塞进订单接口
- 金额计算、状态流转、支付状态更新都由服务端负责

## 3. 兼容策略

V2 建议按以下策略升级：

1. 现有 `products`、`orders`、`addresses` 接口继续保留。
2. 商品详情、订单详情的响应对象扩展字段，但尽量不删除旧字段。
3. 当前 `POST /api/app/orders/{orderId}/pay` 的 mock 支付语义改造成“统一支付申请接口”，首发返回付款指引，后续可扩展为微信支付参数。
4. 新增需求单、预约、报价单、支付记录、系统配置等接口。

## 4. 用户端接口

## 4.1 认证

### `POST /api/app/auth/wechat-login`

变更点：

- 从 mock 登录升级为真实微信登录
- 响应对象增加用户资料完整度字段

响应建议新增字段：

```json
{
  "token": "jwt",
  "user": {
    "id": 1,
    "nickname": "张三",
    "avatar": "",
    "phone": "13800000000",
    "profileCompleted": true
  }
}
```

## 4.2 首页与系统配置

### `GET /api/app/home`

变更点：

- 返回首页 banner、推荐商品、联系信息和服务信息摘要

建议响应：

```json
{
  "banners": [],
  "categories": [],
  "recommendedProducts": [],
  "merchant": {
    "name": "八方门窗家具",
    "wechatId": "",
    "wechatQrImage": "",
    "serviceRegions": []
  }
}
```

### `GET /api/app/system/contact`

说明：

- 获取联系商家信息

### `GET /api/app/system/service-config`

说明：

- 获取服务区域、预约时间段、默认定金说明等轻量业务配置

## 4.3 商品

### `GET /api/app/products`

变更点：

- 支持按商品类型筛选

新增查询参数：

- `productType`
- `keyword`
- `categoryId`
- `page`
- `pageSize`

### `GET /api/app/products/{id}`

变更点：

- 商品详情增加定制业务展示字段

建议响应新增字段：

```json
{
  "id": 1001,
  "name": "玄关定制收纳组合",
  "productType": "custom",
  "priceMode": "quote",
  "priceDisplayMode": "starting_from",
  "displayPrice": 299900,
  "measureRequired": true,
  "installRequired": true,
  "consultationEnabled": true,
  "supportsCustom": true,
  "customMode": "required",
  "customFormConfig": {
    "fields": []
  },
  "allowedActions": [
    "submit_demand",
    "book_measure"
  ]
}
```

说明：

- `allowedActions` 用于前端决定展示"立即购买""获取报价""提交需求"等按钮
- **注意**：商品详情页不再有独立的"预约量尺"入口，预约量尺流程已合并到需求单提交流程中；用户提交需求单时填写意向日期即可自动创建预约

## 4.4 需求单

建议要求登录，便于用户在“我的”中查看自己的需求记录。

### `POST /api/app/custom-demands`

说明：

- 提交定制需求单
- 小程序侧应复用地址簿选择服务地址，`contactName/contactPhone/province/city/district/detailAddress` 直接来自所选地址
- `communityName` 不再作为小程序独立输入项；若用户需要填写小区、项目、楼栋等信息，统一并入地址簿中的 `detailAddress`
- **自动创建预约**：若请求体包含 `preferredMeasureDate` 和 `measureTimeSlot`，则自动创建关联的量尺预约（status=pending），但需求单状态仍保持 `new`
- 自动创建预约时，`preferredMeasureDate` 拷贝到预约的 `scheduledDate`，`measureTimeSlot` 拷贝到预约的 `timeSlot`
- 需求单后续仍按商家跟进主流程推进：商家联系后进入 `contacted`，预约确认后才推进到 `measuring_scheduled`

请求体建议：

```json
{
  "productId": 1001,
  "demandType": "cabinet",
  "contactName": "张三",
  "contactPhone": "13800000000",
  "province": "上海市",
  "city": "上海市",
  "district": "浦东新区",
  "communityName": null,
  "detailAddress": "xx花园 8 幢 1201",
  "preferredMeasureDate": "2026-04-03",
  "measureTimeSlot": "afternoon",
  "sizeText": "长2.4m，高2.8m",
  "stylePreference": "奶油风",
  "materialPreference": "实木复合",
  "colorPreference": "暖白",
  "budgetMin": 200000,
  "budgetMax": 500000,
  "installRequired": true,
  "remark": "入户处异形墙面",
  "files": [
    {
      "fileUrl": "/uploads/custom-demand/a.png",
      "fileType": "image"
    },
    {
      "fileUrl": "/uploads/custom-demand/b.png",
      "fileType": "floor_plan"
    }
  ]
}
```

### `GET /api/app/custom-demands`

说明：

- 获取我的需求单列表

查询参数：

- `status`
- `page`
- `pageSize`

### `GET /api/app/custom-demands/{id}`

说明：

- 获取需求单详情
- 响应中增加 `currentAppointment` 字段（类型为对象或 null），用于展示当前有效预约的摘要信息
- 需求单详情展示的主进度仍以 `custom_demands.status` 为准；`currentAppointment` 只用于展示量尺预约子流程信息

`currentAppointment` 字段结构：

```json
{
  "currentAppointment": {
    "id": 5001,
    "appointmentNo": "MA202604010001",
    "status": "pending",
    "scheduledDate": "2026-04-05",
    "timeSlot": "morning",
    "measureStaffName": null,
    "measureResult": null
  }
}
```

说明：

- 若无当前有效预约则返回 `null`
- 有效预约指状态为 `pending`、`confirmed`、`visited` 的预约

## 4.5 量尺预约

### `POST /api/app/measure-appointments`

说明：

- 发起量尺预约

请求体建议：

```json
{
  "demandId": 2001,
  "contactName": "张三",
  "contactPhone": "13800000000",
  "province": "上海市",
  "city": "上海市",
  "district": "浦东新区",
  "communityName": "xx花园",
  "detailAddress": "xx号xx室",
  "scheduledDate": "2026-04-05",
  "timeSlot": "morning",
  "customerRemark": "周末方便上门"
}
```

### `GET /api/app/measure-appointments`

说明：

- 获取我的预约列表

### `GET /api/app/measure-appointments/{id}`

说明：

- 获取预约详情

### `PATCH /api/app/measure-appointments/{id}`

说明：

- 用户端修改预约信息
- 仅允许修改自己的预约
- 仅允许修改状态为 `pending` 或 `confirmed` 的预约
- 可修改字段：`scheduledDate`、`timeSlot`、`customerRemark`

请求体建议：

```json
{
  "scheduledDate": "2026-04-06",
  "timeSlot": "afternoon",
  "customerRemark": "改到周六下午"
}
```

## 4.6 报价单

### `GET /api/app/quotations`

说明：

- 获取我的报价单列表

查询参数：

- `status`
- `page`
- `pageSize`

### `GET /api/app/quotations/{id}`

说明：

- 获取报价单详情和明细

### `POST /api/app/quotations/{id}/confirm`

说明：

- 客户确认报价

请求体建议：

```json
{
  "remark": "报价确认，可以安排下单"
}
```

### `POST /api/app/quotations/{id}/request-revision`

说明：

- 客户请求继续沟通或重新报价

请求体建议：

```json
{
  "remark": "希望把玻璃改成更高隔音配置"
}
```

## 4.7 订单

### `POST /api/app/orders/preview`

变更点：

- 标准商品继续用于购物车和立即购买
- 定制商品订单允许基于报价单创建

请求体建议新增字段：

```json
{
  "source": "buy_now",
  "businessType": "standard",
  "productId": 1001,
  "quantity": 1,
  "addressId": 1,
  "quotationId": null,
  "customDemandId": null,
  "remark": "尽快发货"
}
```

### `POST /api/app/orders`

变更点：

- 标准商品继续走原下单流程
- 定制订单支持基于报价单创建

说明：

- 当 `businessType = custom` 时，建议要求传 `quotationId`

### `GET /api/app/orders`

变更点：

- 建议增加 `businessType` 查询参数

### `GET /api/app/orders/{id}`

变更点：

- 订单详情增加履约信息与支付分段信息

建议响应新增字段：

```json
{
  "id": 3001,
  "orderNo": "EM202604010001",
  "businessType": "custom",
  "status": "paid",
  "progressStatus": "in_production",
  "quotationId": 5001,
  "customDemandId": 2001,
  "depositAmount": 200000,
  "balanceAmount": 800000,
  "paymentStage": "deposit_paid",
  "progressLogs": []
}
```

## 4.8 支付

### `POST /api/app/orders/{id}/pay`

变更点：

- 由 mock 支付改为创建支付申请
- V2 首发先返回轻量付款指引，后续再扩展为微信支付参数

请求体建议：

```json
{
  "paymentScene": "standard_full"
}
```

或：

```json
{
  "paymentScene": "custom_deposit"
}
```

响应建议：

```json
{
  "paymentRecordId": 7001,
  "paymentNo": "PM202604010001",
  "paymentScene": "custom_deposit",
  "payChannel": "manual",
  "status": "pending",
  "amount": 20000,
  "instruction": "请按商家收款说明完成付款，付款后点击“我已付款”"
}
```

说明：

- 小程序端首发阶段展示付款指引和支付状态
- 后续接入微信支付时，可保持当前接口路径不变，按 `payChannel=wechat` 扩展响应字段

### `POST /api/app/payment-records/{id}/submit`

说明：

- 用户确认自己已付款，提交给服务端进入待确认状态

## 4.9 上传

### `POST /api/app/upload/image`

说明：

- 用户上传需求单图片、户型图、现场图

响应建议：

```json
{
  "url": "/uploads/custom-demand/xxx.png",
  "fileType": "image"
}
```

## 5. 后台端接口

## 5.1 工作台

### `GET /api/admin/dashboard/summary`

说明：

- 获取工作台摘要数据

建议响应：

```json
{
  "newDemandCount": 5,
  "pendingQuoteCount": 3,
  "pendingMeasureCount": 2,
  "pendingDepositCount": 1,
  "pendingInstallationCount": 4,
  "paidAmountLast7Days": 680000
}
```

## 5.2 商品管理

### `GET /api/admin/products`

变更点：

- 新增 `productType`、`priceDisplayMode`、`measureRequired`、`installRequired` 等返回字段

### `POST /api/admin/products`

### `PATCH /api/admin/products/{id}`

变更点：

- 请求体增加定制业务字段

请求体建议新增字段：

```json
{
  "productType": "custom",
  "priceDisplayMode": "starting_from",
  "measureRequired": true,
  "installRequired": true,
  "consultationEnabled": true,
  "customFormConfig": {
    "fields": []
  }
}
```

## 5.3 客户管理

### `GET /api/admin/customers`

说明：

- 获取客户列表

查询参数建议：

- `keyword`
- `latestDemandStatus`
- `page`
- `pageSize`

### `GET /api/admin/customers/{id}`

说明：

- 获取客户详情，包括需求单、报价单、订单、跟进记录摘要

## 5.4 需求单管理

### `GET /api/admin/custom-demands`

说明：

- 获取需求单列表

查询参数建议：

- `status`
- `keyword`
- `page`
- `pageSize`

### `GET /api/admin/custom-demands/{id}`

说明：

- 获取需求单详情
- 响应中增加 `currentAppointment` 字段，结构与用户端一致

### `PATCH /api/admin/custom-demands/{id}/status`

说明：

- 更新需求单状态
- 若目标状态为 `measuring_scheduled`，系统必须同时校验当前预约：
  - 当前预约为 `pending` 时，自动一并推进到 `confirmed`
  - 当前预约已为 `confirmed` 时，允许直接推进需求单
  - 若无当前有效预约，则拒绝本次状态更新

请求体建议：

```json
{
  "status": "contacted",
  "remark": "已电话联系，等待上门"
}
```

### `POST /api/admin/custom-demands/{id}/follow-records`

说明：

- 新增跟进记录

## 5.5 量尺预约管理

### `GET /api/admin/measure-appointments`

### `GET /api/admin/measure-appointments/{id}`

### `POST /api/admin/measure-appointments`

说明：

- 商家为需求单创建预约

### `PATCH /api/admin/measure-appointments/{id}`

说明：

- 修改预约信息

### `PATCH /api/admin/measure-appointments/{id}/status`

说明：

- 修改预约状态，如确认、上门、完成、取消
- 当预约状态从 `pending -> confirmed` 时，需求单自动从 `new/contacted` 推进到 `measuring_scheduled`
- 当预约状态变为 `completed` 时，需求单自动推进到 `measuring_done`
- 当已 `confirmed` 的预约被取消，且当前需求单下没有新的有效预约时，需求单自动回退到 `contacted`

## 5.6 报价单管理

### `GET /api/admin/quotations`

### `GET /api/admin/quotations/{id}`

### `POST /api/admin/quotations`

说明：

- 创建报价单

请求体建议：

```json
{
  "demandId": 2001,
  "productId": 1001,
  "validUntil": "2026-04-10T23:59:59",
  "depositRate": 30,
  "customerRemark": "",
  "merchantRemark": "包含安装费用",
  "items": [
    {
      "itemType": "product",
      "itemName": "定制柜体",
      "specification": "长2.4m*高2.8m",
      "material": "多层板",
      "color": "暖白",
      "sizeText": "按现场量尺",
      "quantity": 1,
      "unit": "套",
      "unitPrice": 800000,
      "remark": ""
    }
  ]
}
```

### `PATCH /api/admin/quotations/{id}`

说明：

- 更新草稿报价单

### `POST /api/admin/quotations/{id}/send`

说明：

- 向客户发送报价单，状态变更为 `sent`

### `POST /api/admin/quotations/{id}/expire`

说明：

- 将报价单置为失效

## 5.7 订单管理

### `GET /api/admin/orders`

变更点：

- 增加 `businessType`、`progressStatus` 查询能力

### `GET /api/admin/orders/{id}`

变更点：

- 返回需求单、报价单、支付记录、进度日志摘要

### `POST /api/admin/orders/{id}/progress-logs`

说明：

- 新增履约进度日志

请求体建议：

```json
{
  "progressStatus": "pending_installation",
  "progressTitle": "安装时间已确认",
  "content": "计划 2026-04-12 上午安装",
  "visibleToCustomer": true
}
```

### `PATCH /api/admin/orders/{id}/progress-status`

说明：

- 更新订单履约状态

### `POST /api/admin/orders/{id}/complete`

说明：

- 保留现有能力，但对定制订单需同时校验履约状态

### `POST /api/admin/orders/{id}/payments/{paymentRecordId}/confirm`

说明：

- 后台确认收款，并回写订单支付状态或支付阶段
- 后续接入微信支付后，此接口仍可保留给人工兜底场景

## 5.8 系统配置

### `GET /api/admin/system/configs`

### `PATCH /api/admin/system/configs/{key}`

说明：

- 管理商家联系信息、服务区域、默认定金比例、预约时间段等配置

## 6. 响应结构建议

统一返回仍建议沿用：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

分页接口建议沿用：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "list": [],
    "total": 0,
    "page": 1,
    "pageSize": 10
  }
}
```

## 7. 开发顺序建议

接口实现建议按下面顺序推进：

1. 先扩展商品、订单、系统配置接口
2. 再新增需求单接口
3. 然后新增预约量尺接口
4. 再做报价单接口
5. 最后完成支付闭环，微信支付回调可在后续迭代补齐

## 8. 说明

V2 首发阶段不建议再新增太多风格化接口，例如活动、优惠券、分销等。先把定制业务主链路打通，后续再扩展更稳妥。
