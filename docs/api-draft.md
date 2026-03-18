# EightMall 后端接口草案

## 1. 设计原则

- 仅覆盖当前 MVP 范围
- 用户端与后台端接口分组清晰
- 金额计算、状态变更由服务端负责
- 为定制商品升级预留字段，但第一版不引入复杂流程

接口返回建议统一结构：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

分页返回建议：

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

## 2. 鉴权约定

- 用户端 token：`Authorization: Bearer <userToken>`
- 后台端 token：`Authorization: Bearer <adminToken>`
- 用户端与后台端 token 不混用，服务端通过不同鉴权拦截链区分

## 3. 用户端接口

## 3.1 认证

### `POST /api/app/auth/wechat-login`

说明：

- 使用微信登录 `code` 换取用户身份
- 首次登录自动创建用户

请求体：

```json
{
  "code": "wx-login-code",
  "nickname": "可选",
  "avatar": "可选"
}
```

响应：

```json
{
  "token": "jwt",
  "user": {
    "id": 1,
    "nickname": "张三",
    "avatar": "",
    "phone": null
  }
}
```

### `GET /api/app/auth/me`

说明：

- 获取当前登录用户信息

## 3.2 首页与系统配置

### `GET /api/app/home`

说明：

- 返回首页 banner、分类入口、推荐商品、联系商家信息摘要

响应建议：

```json
{
  "banners": [],
  "categories": [],
  "recommendedProducts": [],
  "contact": {
    "wechatId": "",
    "wechatQrImage": ""
  }
}
```

### `GET /api/app/system/contact`

说明：

- 获取联系商家信息

## 3.3 分类与商品

### `GET /api/app/categories`

说明：

- 获取已启用分类列表

### `GET /api/app/products`

查询参数：

- `categoryId`
- `keyword`
- `page`
- `pageSize`

说明：

- 获取商品列表，仅返回上架商品

### `GET /api/app/products/:id`

说明：

- 获取商品详情
- 返回基础规格展示信息与未来定制扩展字段

响应建议：

```json
{
  "id": 1,
  "name": "电视壁龛",
  "categoryId": 1,
  "priceMode": "fixed",
  "displayPrice": 199900,
  "originalPrice": 239900,
  "coverImage": "",
  "images": [],
  "summary": "",
  "description": "",
  "detailHtml": "",
  "baseSpecs": [],
  "supportsCustom": false,
  "customMode": "none",
  "customConfig": null,
  "needManualConfirm": false,
  "purchaseNotes": []
}
```

## 3.4 购物车

### `GET /api/app/cart`

说明：

- 获取当前用户购物车

### `POST /api/app/cart/items`

请求体：

```json
{
  "productId": 1,
  "quantity": 1
}
```

说明：

- 加入购物车
- 如果已存在同商品条目，可直接累加数量

### `PATCH /api/app/cart/items/:id`

请求体：

```json
{
  "quantity": 2,
  "selected": true
}
```

说明：

- 修改数量或勾选状态

### `DELETE /api/app/cart/items/:id`

说明：

- 删除购物车项

### `POST /api/app/cart/preview`

说明：

- 根据选中购物车项返回结算预览
- 统一由服务端计算金额

请求体：

```json
{
  "cartItemIds": [1, 2]
}
```

## 3.5 地址管理

### `GET /api/app/addresses`

说明：

- 获取当前用户地址列表

### `POST /api/app/addresses`

请求体：

```json
{
  "receiverName": "张三",
  "phone": "13800000000",
  "province": "上海市",
  "city": "上海市",
  "district": "浦东新区",
  "detail": "xx路xx号",
  "isDefault": true
}
```

### `PATCH /api/app/addresses/:id`

说明：

- 编辑地址

### `DELETE /api/app/addresses/:id`

说明：

- 删除地址

### `POST /api/app/addresses/:id/set-default`

说明：

- 设置默认地址

## 3.6 订单

### `POST /api/app/orders/preview`

说明：

- 下单前预览金额与商品信息
- 支持购物车下单和立即购买两种来源

请求体建议：

```json
{
  "source": "cart",
  "addressId": 1,
  "cartItemIds": [1, 2],
  "items": [],
  "remark": "周末送货",
  "customFormData": null
}
```

`source=buy_now` 时：

```json
{
  "source": "buy_now",
  "addressId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ],
  "remark": "",
  "customFormData": null
}
```

### `POST /api/app/orders`

说明：

- 创建订单

请求体与预览一致。

响应建议：

```json
{
  "orderId": 1001,
  "orderNo": "EM202603180001",
  "status": "pending_payment",
  "totalAmount": 199900,
  "freightAmount": 0,
  "payAmount": 199900
}
```

### `GET /api/app/orders`

查询参数：

- `status`
- `page`
- `pageSize`

说明：

- 获取当前用户订单列表

### `GET /api/app/orders/:id`

说明：

- 获取订单详情

### `POST /api/app/orders/:id/mock-pay`

说明：

- 模拟支付成功
- 仅允许待支付订单调用

响应建议：

```json
{
  "orderId": 1001,
  "status": "paid",
  "paidAt": "2026-03-18T12:00:00.000Z"
}
```

### `POST /api/app/orders/:id/cancel`

说明：

- 建议预留取消接口
- MVP 可仅允许取消待支付订单

## 4. 后台端接口

## 4.1 管理员认证

### `POST /api/admin/auth/login`

请求体：

```json
{
  "account": "admin",
  "password": "123456"
}
```

响应：

```json
{
  "token": "jwt",
  "admin": {
    "id": 1,
    "name": "系统管理员",
    "account": "admin"
  }
}
```

### `GET /api/admin/auth/me`

说明：

- 获取当前管理员信息

## 4.2 分类管理

### `GET /api/admin/categories`

说明：

- 获取分类列表

### `POST /api/admin/categories`

### `PATCH /api/admin/categories/:id`

### `DELETE /api/admin/categories/:id`

说明：

- 当前需求中分类固定为三大类，MVP 也可以采用“仅允许编辑排序/状态，不允许自由新增分类”的弱 CRUD 方案
- 若按固定三类执行，建议文档先明确，避免后台做成可无限新增

## 4.3 商品管理

### `GET /api/admin/products`

查询参数：

- `keyword`
- `categoryId`
- `status`
- `page`
- `pageSize`

### `GET /api/admin/products/:id`

### `POST /api/admin/products`

请求体建议：

```json
{
  "name": "餐边柜 A",
  "categoryId": 1,
  "coverImage": "",
  "images": [],
  "displayPrice": 299900,
  "originalPrice": 329900,
  "summary": "",
  "description": "",
  "detailHtml": "",
  "baseSpecs": [],
  "status": "draft",
  "sort": 0,
  "supportsCustom": false,
  "customMode": "none",
  "customConfig": null,
  "needManualConfirm": false,
  "priceMode": "fixed"
}
```

### `PATCH /api/admin/products/:id`

### `POST /api/admin/products/:id/publish`

说明：

- 上架商品

### `POST /api/admin/products/:id/unpublish`

说明：

- 下架商品

### `DELETE /api/admin/products/:id`

说明：

- 逻辑删除优先于物理删除

## 4.4 订单管理

### `GET /api/admin/orders`

查询参数：

- `orderNo`
- `status`
- `userKeyword`
- `page`
- `pageSize`

### `GET /api/admin/orders/:id`

### `POST /api/admin/orders/:id/ship`

说明：

- `paid -> shipped`

请求体可选：

```json
{
  "shippingCompany": "顺丰",
  "shippingNo": "SF123456"
}
```

### `POST /api/admin/orders/:id/complete`

说明：

- `shipped -> completed`

### `POST /api/admin/orders/:id/cancel`

说明：

- 建议仅允许待支付或已支付未发货订单取消
- 已支付订单取消后暂不处理退款闭环，只做后台状态标记需要谨慎，建议加备注字段

请求体建议：

```json
{
  "reason": "用户沟通后取消"
}
```

## 4.5 用户查看

### `GET /api/admin/users`

查询参数：

- `keyword`
- `page`
- `pageSize`

### `GET /api/admin/users/:id`

说明：

- 返回基础用户信息、默认地址、最近订单摘要

## 4.6 上传与系统配置

### `POST /api/admin/upload/image`

说明：

- 图片上传接口

### `GET /api/admin/system/contact`

### `PUT /api/admin/system/contact`

说明：

- 管理联系商家微信号、二维码

### `GET /api/admin/system/home-config`

### `PUT /api/admin/system/home-config`

说明：

- 管理首页 banner、推荐商品配置

## 5. 枚举建议

## 5.1 商品状态

- `draft`
- `published`
- `unpublished`

## 5.2 订单状态

- `pending_payment`
- `paid`
- `shipped`
- `completed`
- `cancelled`

为后续定制商品升级预留候选状态，但第一版先不落库使用：

- `pending_confirm`
- `quoted`

## 5.3 定制相关枚举

- `priceMode`: `fixed | quote`
- `customMode`: `none | optional | required`

## 6. 当前建议暂不开放的接口

以下能力当前需求未要求，建议第一版不做：

- 优惠券、营销活动、会员积分
- 库存扣减与锁库存
- 退款申请与退款单
- 在线客服会话
- 订单拆单
- 多地址配送

## 7. 待确认事项

1. 分类是否真的固定为三类且不可新增，如果是，后台接口应降级为“固定分类维护”
2. 商品详情是否采用富文本 HTML，如果采用，需要确定小程序端渲染方案
3. 用户取消订单是否开放给小程序端，如果开放，边界需先定清楚
4. 已支付订单取消是否允许直接改状态为 `cancelled`，还是后续引入“退款中/已退款”状态
5. 订单来源字段当前统一建议使用 `cart | buy_now`，前后端实现时不建议再混入 `buyNow`
