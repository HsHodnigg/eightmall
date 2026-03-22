# EightMall 技术方案草案

## 1. 文档目标

本文用于落实 T01：在不开始业务页面实现的前提下，先明确当前 MVP 的技术方案、目录结构建议、核心设计原则与风险清单，作为后续 T02~T04 的输入。

设计原则：

- 服务于当前 MVP，不做平台化、营销化、复杂交易化设计
- 小程序端、后台端、服务端职责清晰，避免业务逻辑分散
- 商品第一版按标准商品实现，但数据库与接口为后续定制商品升级预留空间
- 核心状态流转、金额计算、权限校验尽量集中在服务端

## 2. 项目整体技术方案

## 2.1 总体架构

建议采用单仓多应用结构：

- `miniprogram/`：微信小程序用户端
- `admin-web/`：后台管理 Web 端
- `server/`：后端 API 服务
- `docs/`：设计文档、任务拆解与说明

推荐架构关系：

- 小程序端负责商品浏览、购物车、订单提交、模拟支付、地址管理
- 后台端负责管理员登录、商品管理、订单管理、轻量用户查看
- 服务端统一承载登录鉴权、商品/订单/购物车/地址数据、状态流转、金额计算
- 数据库使用关系型数据库保存核心交易数据，图片资源通过对象存储或本地上传目录承接

## 2.2 技术选型建议

本项目建议在 T01 阶段就固定基础技术栈，避免后续初始化与实现阶段反复切换。以下版本以当前 MVP 交付优先，后续如无明确必要，不建议随意漂移。

在当前需求下，建议优先选择成熟、低心智负担、适合快速交付的技术栈：

### 小程序端

- 框架：微信小程序原生开发
- 语言：TypeScript 5.6.x
- 状态管理：轻量全局 store 或页面级状态管理即可，不引入复杂状态框架
- 网络请求：统一 request 封装
- UI 方案：以自定义基础组件为主，少量使用成熟小程序 UI 组件库也可

选择理由：

- 与需求完全匹配，接入微信授权登录最直接
- MVP 页面数量有限，原生方案足够支撑
- 后续如需支持更复杂商品表单，也能逐步扩展组件层

### 后台端

- Node.js：20.19.x
- 框架：React 18.3.x + React DOM 18.3.x
- 构建工具：Vite 7.0.x
- UI：Ant Design 5.25.x
- 路由：React Router 6.28.x
- 请求层：Axios 1.8.x
- 语言：TypeScript 5.6.x

选择理由：

- 后台是标准管理场景，成熟组件库能快速完成列表、表单、详情、上传
- 对商品管理、订单管理、登录守卫支持较成熟

### 服务端

- Java：17.0.x
- 框架：Spring Boot 3.2.10
- Spring Framework：6.1.x（跟随 Spring Boot）
- ORM / 数据访问：MyBatis-Plus 3.5.15
- 构建工具：Maven 3.9.x
- 数据库驱动：MySQL Connector/J 8.4.x
- 鉴权：JWT（用户端、后台端分开设计 token 载荷与拦截链）
- 接口文档：Springdoc OpenAPI 或同类 Swagger 方案

选择理由：

- Spring Boot 适合分层清晰的中后台业务，生态成熟，便于后续持续扩展
- MyBatis-Plus 适合当前 CRUD 较多、交易逻辑明确的商城场景
- MySQL 适合电商类交易数据与后台管理场景

### 数据库

- MySQL 8.0.x，建议 8.0.45 线

### 可选基础设施

- Redis 7.2.x：可用于登录态、验证码、热点缓存、配置缓存
- Nginx 1.26.x：用于反向代理、静态资源分发、HTTPS 入口
- Docker 27.x：用于本地一致化开发环境和部署封装

## 2.3 核心模块划分

### 小程序端模块

- 登录鉴权
- 首页与分类浏览
- 商品详情
- 购物车
- 下单与支付
- 订单查询
- 地址管理
- 联系商家

### 后台端模块

- 管理员登录
- 商品分类管理
- 商品管理
- 订单管理
- 用户信息查看
- 系统基础配置（至少包含联系商家信息）

### 服务端模块

- `auth`：用户登录态、管理员登录态
- `users`：用户资料与基础信息
- `admins`：管理员账号管理
- `categories`：商品分类
- `products`：商品管理
- `cart`：购物车
- `addresses`：收货地址
- `orders`：订单创建、支付、状态流转
- `files`：图片上传
- `system`：商家微信号、二维码、banner 等基础配置

## 2.4 关键设计原则

### 价格与订单逻辑下沉到服务端

- 前端只展示价格和提交意图
- 金额计算、订单金额确认、状态变更全部由服务端处理
- 避免把固定价格、包邮、模拟支付等规则写死在页面中

### 快照优先

- 购物车保留商品基础快照
- 订单必须保存商品快照和地址快照
- 即使商品后续改价、下架、改图，历史订单仍可稳定展示

### 状态流转集中

- 订单状态只能通过服务端统一流转
- 后台修改订单状态必须校验合法转移
- 小程序端只根据接口返回状态做展示

### 扩展点前置预留，但不在 MVP 落地复杂能力

- 商品预留 `supportsCustom`、`customConfig`
- 订单预留 `remark`、`customInfoSnapshot`、`finalAmount`
- 管理后台预留“需沟通确认”开关
- 支付模块预留从模拟支付切换到微信支付的服务层抽象

## 3. 目录结构建议

## 3.1 仓库目录

```text
EightMall/
  docs/
    architecture.md
    api-draft.md
    db-schema-draft.md
    requirements.md
    tasks.md
  miniprogram/
  admin-web/
  server/
```

说明：

- 当前仓库已有 `doc/`，建议在 T02 统一迁移为 `docs/`
- 若暂不迁移，也应至少保证后续文档路径统一，避免任务文档与实际目录脱节

## 3.2 小程序端目录建议

```text
miniprogram/
  src/
    app.ts
    app.json
    app.scss
    pages/
      login/
      home/
      category/
      product-detail/
      cart/
      checkout/
      payment-result/
      order-list/
      order-detail/
      profile/
      address-list/
      address-edit/
      contact/
    components/
      product-card/
      price-display/
      empty-state/
      login-guard/
      order-status-tag/
    services/
      auth.ts
      product.ts
      cart.ts
      address.ts
      order.ts
      system.ts
    store/
      user.ts
      cart.ts
    utils/
      request.ts
      auth.ts
      money.ts
      enums.ts
    types/
      api.ts
      product.ts
      order.ts
      user.ts
    constants/
      routes.ts
      business.ts
```

建议说明：

- `services/` 只做接口访问，不写页面业务流程
- `utils/money.ts` 统一金额展示与分转元处理
- `utils/enums.ts` 统一订单状态、商品状态等枚举
- `types/` 提前抽出实体定义，便于后续扩展定制字段

## 3.3 后台端目录建议

```text
admin-web/
  src/
    main.tsx
    App.tsx
    router/
      index.tsx
      guard.tsx
    layouts/
      AdminLayout.tsx
    pages/
      login/
      dashboard/
      categories/
      products/
        list/
        create/
        edit/
      orders/
        list/
        detail/
      users/
        list/
        detail/
      settings/
    components/
      PageTable/
      SearchForm/
      ImageUpload/
      StatusTag/
      PriceInput/
    services/
      auth.ts
      category.ts
      product.ts
      order.ts
      user.ts
      system.ts
      upload.ts
    hooks/
      usePagination.ts
      useAdminAuth.ts
    utils/
      request.ts
      storage.ts
      enums.ts
    types/
      api.ts
      product.ts
      order.ts
      user.ts
```

建议说明：

- 商品新增/编辑页面使用独立表单 schema，后续可无痛增加“定制配置”表单区块
- `settings/` 可承接联系商家微信号、二维码、首页 banner 等轻量配置

## 3.4 服务端目录建议

```text
server/
  src/
    main/
      java/com/eightmall/
        EightMallApplication.java
        common/
          config/
          constants/
          enums/
          exception/
          model/
          security/
          utils/
        modules/
          auth/
            controller/
            service/
            dto/
          admin/
            controller/
            service/
            dto/
          user/
            controller/
            service/
            dto/
          category/
            controller/
            service/
            mapper/
            entity/
            dto/
          product/
            controller/
            service/
            mapper/
            entity/
            dto/
          cart/
            controller/
            service/
            mapper/
            entity/
            dto/
          address/
            controller/
            service/
            mapper/
            entity/
            dto/
          order/
            controller/
            service/
            mapper/
            entity/
            dto/
          payment/
            controller/
            service/
            dto/
          file/
            controller/
            service/
          system/
            controller/
            service/
            mapper/
            entity/
            dto/
    main/resources/
      application.yml
      application-dev.yml
      mapper/
    test/java/com/eightmall/
  pom.xml
  scripts/
```

建议说明：

- `payment/` 即使第一版只有模拟支付，也建议独立模块，避免后续接微信支付时侵入订单主流程
- `common/enums/` 统一维护订单状态、商品状态、管理员登录方式等枚举
- `mapper/ + entity/ + service/ + controller/ + dto/` 的分层更贴合 Spring Boot + MyBatis-Plus 的实现习惯
- 若后续引入 Redis，可在 `common/config/` 或独立 `infrastructure/redis/` 中管理

## 4. 核心数据模型设计建议

详细字段草案见 `docs/v1/db-schema-draft.md`，这里先说明设计原则。

## 4.1 核心实体

MVP 必备实体：

- `Category`
- `Product`
- `User`
- `UserAddress`
- `CartItem`
- `Order`
- `OrderItem`
- `AdminUser`
- `SystemConfig`

## 4.2 关键建模建议

### 商品以标准品建模，但使用“标准字段 + 扩展字段”方式

- 标准字段满足当前列表、详情、下单
- 扩展字段承接未来规格、定制表单、确认价
- 不建议第一版引入完整 SKU 表、报价单表、工单表

### 订单保留双层信息

- 结构化字段：状态、金额、用户、时间
- 快照字段：地址快照、商品快照、定制信息快照、联系信息快照

### 金额字段统一用分

- `displayPrice`, `originalPrice`, `totalAmount`, `payAmount`, `freightAmount`, `finalAmount`
- 数据库存整数，前端负责格式化展示

### 基础配置不要写死在前端

- 联系微信号、二维码、首页 banner、推荐商品等建议通过配置表或后台配置获取
- 即使第一版配置很少，也比硬编码更利于上线后调整

## 5. 后端接口清单草案

完整接口见 `docs/v1/api-draft.md`，这里给出范围总览：

### 用户端接口

- 微信登录
- 获取首页数据
- 分类列表、商品列表、商品详情
- 购物车 CRUD
- 地址 CRUD
- 提交订单、订单列表、订单详情
- 模拟支付
- 系统配置查询

### 后台端接口

- 管理员登录
- 分类 CRUD
- 商品 CRUD、上下架
- 订单列表、订单详情、状态更新
- 用户列表、用户详情
- 上传图片
- 系统配置管理

## 6. 模糊点与潜在风险

## 6.1 当前需求中的模糊点

1. 微信登录授权口径还不够明确

- 需求写的是“微信授权登录”，但未区分是仅获取 `code + openid`，还是同时获取头像昵称
- 微信侧用户信息获取策略近年有较多限制，建议 T07 前明确

2. 首页内容来源未明确

- banner、推荐商品、分类入口是否都可后台配置，目前未完全说明
- 如果不明确，前后端容易对首页接口结构理解不一致

3. 商品详情富文本方案未明确

- `detailHtml` 还是结构化 `detailJson` 未定
- 这会影响后台编辑器、前端渲染方案和图片处理策略

4. 联系商家信息的维护方式未明确

- 是固定写在配置里，还是后台可改
- 是单一微信号、二维码，还是不同商品/订单场景展示不同联系方式

5. 订单取消规则未明确

- 用户是否可主动取消待支付订单
- 后台是否可取消已支付未发货订单
- 当前任务里只提到“必要时 → 已取消”，需要补充边界

6. 地址手机号是否仅做格式校验，还是需要实名一致性校验

- MVP 可只做格式校验，但最好文档中明确

## 6.2 潜在风险

1. 任务文档与目录路径不一致

- 当前任务写的是 `docs/`，仓库现存为 `doc/`
- 若不尽早统一，后续脚本、README、开发协作会混乱

2. 模拟支付到真实微信支付的切换风险

- 若第一版直接把“支付成功”写进订单接口，后续替换成本会高
- 应先抽象 `PaymentService`，即便当前实现只是 mock success

3. 定制商品扩展容易被前端页面写死

- 如果商品详情页、下单页只围绕固定价格和固定文案开发，后续很难增加“待确认”“补充参数”“确认价”
- 需在接口层和类型层先留空位

4. 无库存控制下的运营风险

- 技术上简单，但业务上可能出现超卖或接单能力超负荷
- 建议后台至少支持商品手动下架，并可配置“需沟通确认”

5. 订单状态流转若分散在多个入口，后续容易失控

- 支付、后台发货、后台完成、取消都要走统一状态机校验

## 7. “标准商品实现，但预留定制升级”的具体设计建议

## 7.1 商品层设计

在 `Product` 中增加以下字段：

- `supportsCustom`：是否支持定制扩展
- `customMode`：`none | optional | required`
- `customConfig`：JSON，描述后续定制表单结构、字段说明、示意文案
- `priceMode`：`fixed | quote`
- `displayPrice`：当前前台展示价

第一版实际启用规则：

- 默认 `supportsCustom = false`
- 默认 `customMode = none`
- 默认 `priceMode = fixed`
- 前端只按固定价购买

这样第二阶段升级时，不需要推翻 `Product` 主体结构。

## 7.2 下单层设计

在订单创建入参和订单表中都预留：

- `buyerRemark`
- `customFormData`
- `needManualConfirm`

第一版行为：

- `customFormData` 可为空
- `needManualConfirm` 默认来自商品配置但不阻断下单
- `buyerRemark` 正常支持

第二阶段可扩展为：

- 若 `needManualConfirm = true`，订单创建后进入“待确认”或“待报价”新状态
- 管理员确认后写入 `finalAmount`

## 7.3 订单价格层设计

金额建议拆分为：

- `displayAmount`：下单时展示金额
- `totalAmount`：按当前规则汇总金额
- `finalAmount`：最终确认金额，第一版默认等于 `totalAmount`
- `payAmount`：实际支付金额

第一版可以只在接口返回里暴露 `totalAmount/payAmount`，但数据库先把 `finalAmount` 留出来。

## 7.4 接口层设计

商品详情返回中增加扩展块：

```json
{
  "id": 1,
  "name": "餐边柜 A",
  "priceMode": "fixed",
  "displayPrice": 299900,
  "supportsCustom": false,
  "customMode": "none",
  "customConfig": null,
  "purchaseNotes": []
}
```

订单创建接口入参建议允许：

```json
{
  "source": "cart",
  "addressId": 1,
  "remark": "周末送货",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ],
  "customFormData": null
}
```

这样第一版不使用该字段，后续也无需破坏接口。

## 7.5 页面层设计

即使还不实现定制页面，也建议：

- 商品详情页预留“购买说明/定制说明”区域
- 提交订单页保留“订单备注”
- 后台商品编辑页预留“是否支持定制”“需沟通确认”字段位置

这里的“预留”指接口字段、表单结构和组件插槽，不是现在就实现复杂交互。

## 8. 建议的下一步

完成 T01 后，建议下一步按以下顺序推进：

1. 统一 `doc/` 与 `docs/` 路径
2. 初始化三端目录骨架
3. 先落服务端模块和数据库 schema，再开始前端页面搭建
4. 在服务端先固化枚举、状态机、金额计算和鉴权边界
