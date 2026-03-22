# EightMall V2 第一阶段开发清单

## 1. 适用范围

本文用于把 [tasks-commercial-v2.md](/Users/ivanli/Documents/code/EightMall/docs/tasks-commercial-v2.md) 中的 `T16` 到 `T19` 继续细拆成可直接执行的开发清单。

本阶段只覆盖：

- `T16` 持久化改造与环境落地
- `T17` 真实微信登录与用户体系
- `T18` 系统配置与后台工作台
- `T19` 商品中心升级

本阶段明确不包含：

- `T20` 定制需求单
- `T21` 预约量尺
- `T22` 报价单
- `T23` 支付闭环

## 2. 第一阶段目标

第一阶段完成后，项目应达到以下状态：

- 服务端核心数据不再依赖内存，重启后不丢失
- 小程序使用真实微信登录，保留开发环境调试兜底方案
- 后台可以维护系统配置，并拥有可工作的基础版工作台
- 商品中心具备“标准商品 / 定制商品”双模式配置和展示能力

## 3. 建议执行顺序

建议严格按以下顺序推进：

1. 先完成 `T16` 的数据库接入和核心模块持久化。
2. 在持久化稳定后接 `T17` 真实微信登录。
3. 再完成 `T18` 系统配置与基础工作台。
4. 最后做 `T19` 商品中心升级。

原因：

- `T17` 依赖真实用户表
- `T18` 的工作台统计依赖真实订单和商品数据
- `T19` 的商品配置字段需要先稳定落库

## 4. 当前代码触点

第一阶段主要会改动这些目录：

- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/common`
- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules`
- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/resources`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/router`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/pages`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/login`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/product-detail`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/types`

## 5. T16 持久化改造与环境落地

## 5.1 目标

把当前以内存 Map 为主的服务端逻辑切换为 MySQL 持久化实现，并保证已有商城链路不回退。

## 5.2 后端开发清单

- [ ] 确认当前 `pom.xml` 依赖足够使用 MyBatis-Plus + MySQL，不额外引入不必要 ORM。
- [ ] 在 `/Users/ivanli/Documents/code/EightMall/server/src/main/resources/application.yml` 保留公共默认配置，在 `application-local.yml` 中补本地数据库和私有配置。
- [ ] 明确开发环境配置策略。
说明：仓库应提供 `application-local.yml.example`，真实数据库账号、JWT 密钥、管理员密码等私有配置不要写入主配置。
- [ ] 以当前 `/Users/ivanli/Documents/code/EightMall/server/src/main/resources/sql/schema.sql` 为基础，补齐能支撑第一阶段的建表 SQL。
- [ ] 为以下模块建立持久化能力：
说明：分类、商品、管理员、用户、地址、订单、订单项。
- [ ] 在各模块下新增 `mapper` 层，并统一命名风格。
说明：建议目录形态为 `modules/<module>/mapper/*Mapper.java`。
- [ ] 明确实体策略。
说明：优先沿用当前 `entity` 类并逐步加数据库映射，避免第一阶段重复造一套 persistence model。
- [ ] 将以下服务从内存实现切换为数据库实现：
说明：`CategoryService`、`ProductService`、`UserAccountService`、`AddressService`、`OrderService`、`AdminAccountService`。
- [ ] 保留原有 DTO、Controller、响应结构，避免第一阶段前端联调面过大。
- [ ] 处理固定分类初始化。
说明：三大分类建议通过 SQL 初始化，而不是继续由内存写死。
- [ ] 处理默认管理员初始化。
说明：若数据库中无管理员账号，允许通过启动初始化或 SQL 种子数据落库。
- [ ] 补充数据库异常和空数据场景处理。

## 5.3 联调清单

- [ ] 后台管理员登录仍可正常使用。
- [ ] 小程序商品列表、商品详情、购物车、地址、订单列表在接数据库后仍可打开。
- [ ] 商品上下架和编辑后，小程序端可看到最新结果。
- [ ] 服务重启后，商品、用户、订单数据仍存在。

## 5.4 验收点

- [ ] 删除所有核心模块里的“仅内存存储为主”的阻断性实现。
- [ ] 本地连接 MySQL 后可完整跑通当前 v1 标准商品链路。
- [ ] 至少完成一次“创建商品 -> 小程序浏览 -> 下单 -> 查单 -> 后台改状态”的重启后回归验证。

## 6. T17 真实微信登录与用户体系

## 6.1 目标

将当前 `mock_<code>` 登录方案替换为真实微信登录，同时保证开发环境仍可调试。

## 6.2 设计决策先确认

- [ ] 将“JWT 签名密钥”和“微信 app secret”分开配置，避免复用当前 `eightmall.auth.app-secret` 字段。
- [ ] 明确微信配置命名。
说明：建议新增 `eightmall.wechat.app-id`、`eightmall.wechat.app-secret`、`eightmall.wechat.mock-enabled`。
- [ ] 明确本地开发策略。
说明：建议仅在本地环境保留 mock 开关，测试和生产环境强制真实登录；相关私有配置优先放在 `application-local.yml` 或环境变量中。

## 6.3 后端开发清单

- [ ] 为微信登录增加配置属性类或扩展现有配置类。
- [ ] 新增微信 `code2Session` 调用客户端。
说明：可使用 Spring 自带 HTTP 客户端能力，不必额外引入重依赖。
- [ ] 将 `UserAccountService` 从 `mock_<code>` 切换为真实 `openId/unionId` 逻辑。
- [ ] 用户首次登录自动创建，非首次登录更新最近登录时间。
- [ ] 持久化 `openId`、`unionId`、昵称、头像、最近登录时间。
- [ ] 保留 `GET /api/app/auth/me` 语义不变。
- [ ] 补充真实登录失败时的错误提示和日志。

## 6.4 小程序开发清单

- [ ] 保留现有 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/login/index.ts` 登录交互主流程。
- [ ] 调整登录页文案。
说明：避免继续出现“演示登录”或容易让用户误解为 mock 的提示。
- [ ] 明确用户拒绝授权时的页面反馈。
- [ ] 登录成功后继续沿用当前 session 存储逻辑，避免扩大改动面。
- [ ] 增加 `me` 接口失败时的会话清理回归验证。

## 6.5 验收点

- [ ] 真实小程序环境可以完成一次登录。
- [ ] 同一微信用户重复登录不会重复创建账号。
- [ ] 数据库中用户数据可追踪最近登录时间。
- [ ] 本地开发在 mock 开关开启时仍可联调。

## 7. T18 系统配置与后台工作台

## 7.1 目标

建立一个可维护商家基础配置的后台模块，并把当前占位 Dashboard 升级为第一阶段可用工作台。

## 7.2 范围边界

由于 `T20-T24` 还未开始，本阶段工作台不追求完整“线索/报价/预约”视角，先做基础版：

- 商品统计
- 订单统计
- 支付状态统计
- 系统配置入口
- 后续模块卡片占位

## 7.3 后端开发清单

- [ ] 新增 `system_configs` 表。
- [ ] 新增系统配置模块。
说明：建议目录为 `modules/system` 下补 `service`、`controller`、`dto`。
- [ ] 首批配置项落库：
说明：`merchant_contact`、`merchant_payment_info`、`service_regions`、`deposit_default_rule`、`measure_time_slots`、`merchant_store_info`。
- [ ] 新增后台配置接口：
说明：`GET /api/admin/system/configs`、`PATCH /api/admin/system/configs/{key}`。
- [ ] 新增工作台汇总接口：
说明：`GET /api/admin/dashboard/summary`。
- [ ] 第一阶段工作台统计口径先按已存在数据计算：
说明：商品总数、上架商品数、订单总数、待支付/待确认收款订单数、待发货订单数、近 7 日订单金额。

## 7.4 后台开发清单

- [ ] 新增系统配置服务文件。
说明：建议新增 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/system.ts`。
- [ ] 新增 Dashboard 服务文件。
说明：建议新增 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/dashboard.ts`。
- [ ] 升级 `/Users/ivanli/Documents/code/EightMall/admin-web/src/pages/dashboard/index.tsx`。
- [ ] 将当前 T06 占位文案替换为真实工作台内容。
- [ ] Dashboard 首屏至少展示：
说明：商品数、订单数、待支付/待确认收款、待发货、近 7 日成交。
- [ ] 增加“后续能力占位卡片”。
说明：线索、预约、报价、履约可先显示“待下一阶段接入”。
- [ ] 视情况增加后台路由入口。
说明：如果系统配置独立成页面，则同步更新 `/Users/ivanli/Documents/code/EightMall/admin-web/src/router/index.tsx` 和布局导航。

## 7.5 验收点

- [ ] 后台首页不再是纯占位页。
- [ ] 商家可以编辑至少一组系统配置并成功保存。
- [ ] 工作台数据来自真实接口，不写死前端常量。

## 8. T19 商品中心升级

## 8.1 目标

在保留当前标准商品链路的前提下，把商品中心升级为“标准商品 / 定制商品”双模式。

## 8.2 范围边界

本阶段只做商品配置和展示能力，不直接实现需求单、预约量尺、报价单功能。

换句话说，本阶段要完成的是：

- 商品可配置为标准商品或定制商品
- 商品详情可根据配置切换动作按钮和说明

本阶段不要求：

- 真正提交定制需求
- 真正发起量尺预约
- 真正创建报价单

## 8.3 数据与后端清单

- [ ] 扩展 `products` 表的第一阶段字段。
说明：优先落 `productType`、`priceDisplayMode`、`measureRequired`、`installRequired`、`consultationEnabled`、`customFormConfig`。
- [ ] 扩展商品实体、DTO、响应对象、查询对象。
- [ ] 保持现有 `/api/app/products`、`/api/app/products/{id}`、`/api/admin/products/*` 路由不变。
- [ ] 扩展商品详情响应：
说明：至少返回 `productType`、`priceDisplayMode`、`measureRequired`、`installRequired`、`consultationEnabled`、`allowedActions`。
- [ ] 扩展后台商品保存接口校验逻辑。
- [ ] 确保标准商品仍满足“固定价、可直接下单”。
- [ ] 确保定制商品可以配置为“报价型商品”，但不会误入当前直接购买链路。

## 8.4 后台开发清单

- [ ] 更新 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/product.ts` 类型定义。
- [ ] 更新后台商品列表筛选项。
说明：至少增加 `productType` 维度。
- [ ] 更新商品编辑表单。
说明：增加商品类型、价格展示模式、是否需要量尺、是否需要安装、是否展示咨询入口。
- [ ] 当商品类型为 `custom` 时，动态展示定制相关配置项。
- [ ] 当商品类型为 `standard` 时，保留当前标准商品编辑体验。
- [ ] 视需要在商品列表中增加标签显示。
说明：例如“标准商品”“定制商品”“需量尺”“包安装”。

## 8.5 小程序开发清单

- [ ] 更新 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/types/catalog.ts`。
- [ ] 更新 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/services/catalog.ts` 的商品标准化逻辑。
- [ ] 更新 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/product-detail/index.ts` 和对应视图。
- [ ] 标准商品维持当前“加入购物车 / 立即购买”主路径。
- [ ] 定制商品改为“获取报价 / 联系商家 / 预约量尺”样式入口。
- [ ] 在 `T20` 开始前，定制入口允许先跳转占位页或弹出明确提示。
说明：不要错误调用现有标准下单逻辑。
- [ ] 商品列表和首页卡片建议增加轻量业务标签。

## 8.6 验收点

- [ ] 后台能新增一个标准商品和一个定制商品。
- [ ] 小程序商品详情能根据类型显示不同动作按钮。
- [ ] 定制商品不会进入当前标准支付链路。
- [ ] 标准商品已有购买链路不回退。

## 9. 并行建议

如果由 2 人协作推进，建议按下面方式并行：

### 开发 A

- 负责 `T16`、`T17` 服务端主线
- 负责 `T18` 配置和工作台接口
- 负责 `T19` 商品接口和数据模型扩展

### 开发 B

- 在 `T16` 数据库模型稳定后，先做后台工作台和配置页面
- 跟进 `T19` 后台商品编辑页和小程序商品详情升级

## 10. 第一阶段完成定义

满足以下条件后，可以认为第一阶段完成，可以进入 `T20`：

- [ ] 核心商城链路已基于数据库运行
- [ ] 真实微信登录已打通
- [ ] 后台系统配置已可用
- [ ] 后台首页已从占位页升级为基础工作台
- [ ] 商品中心已支持标准商品和定制商品双模式
- [ ] 标准商品现有链路未出现功能回退

## 11. 建议的提交顺序

为了降低回滚成本，建议至少按下面顺序分批提交：

1. `feat(server): mysql persistence for v1 core modules`
2. `feat(server): real wechat login with local mock fallback`
3. `feat(admin): dashboard summary and system configs`
4. `feat(product): dual-mode product center for standard and custom goods`

这样即使中途暂停，也能保持每个阶段都处在可验证状态。
