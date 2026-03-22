# EightMall V2 第三阶段开发清单

## 1. 适用范围

本文用于把 [tasks-commercial-v2.md](/Users/ivanli/Documents/code/EightMall/docs/tasks-commercial-v2.md) 中的 `T24` 到 `T27` 继续细拆成可直接执行的开发清单。

本阶段只覆盖：

- `T24` 定制订单与履约进度
- `T25` 客户中心与“我的”页面
- `T26` 通知、日志与附件治理
- `T27` 联调、灰度与上线

本阶段默认前提：

- `T20-T23` 已完成，详见 [checklist-phase2-commercial-v2.md](/Users/ivanli/Documents/code/EightMall/docs/checklist-phase2-commercial-v2.md)

## 2. 第三阶段目标

第三阶段完成后，项目应达到以下状态：

- 定制订单可跟踪关键履约节点
- 客户可以在小程序“我的”里查看完整业务进展
- 关键业务动作有通知和日志支撑
- 附件管理和上线准备达到可商用标准

## 3. 建议执行顺序

建议按以下顺序推进：

1. 先完成 `T24` 定制订单与履约进度。
2. 在进度接口稳定后完成 `T25` 客户中心与“我的”页面。
3. `T26` 通知、日志与附件治理可与 `T24-T25` 并行穿插实现。
4. 最后执行 `T27` 联调、灰度与上线。

原因：

- 客户中心展示内容依赖履约状态与日志
- 通知和日志最好围绕稳定状态机接入，避免后期反复改
- 上线工作必须建立在真实业务流已经跑顺的前提上

## 4. 当前代码触点

第三阶段主要会改动这些目录：

- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/order`
- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules`
- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/resources`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/pages/orders`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/pages`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/app.json`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/order-list`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/order-detail`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/utils`

## 5. T24 定制订单与履约进度

## 5.1 目标

把定制业务从“支付完成”推进到“可持续跟踪的履约流程”。

## 5.2 范围边界

本任务聚焦履约进度本身，不扩展到复杂排产、库存、采购系统。

## 5.3 后端开发清单

- [ ] 扩展 `orders` 表的定制业务字段。
说明：`businessType`、`progressStatus`、`quotationId`、`customDemandId`、`depositAmount`、`balanceAmount`、`paymentStage` 等。
- [ ] 新增 `order_progress_logs` 表。
- [ ] 扩展订单模块，使标准订单和定制订单共用主订单模型但区分业务类型。
- [ ] 新增后台进度接口：
说明：`POST /api/admin/orders/{id}/progress-logs`、`PATCH /api/admin/orders/{id}/progress-status`。
- [ ] 扩展用户端订单详情接口，使其返回履约进度日志。
- [ ] 定义定制履约状态机：
说明：至少覆盖 `pending_confirm`、`pending_deposit`、`in_production`、`pending_delivery`、`pending_installation`、`completed`、`closed`。
- [ ] 限制非法状态跳转，统一由服务端校验。

## 5.4 后台开发清单

- [ ] 升级订单列表。
说明：增加 `businessType`、`progressStatus` 维度。
- [ ] 升级订单详情页。
说明：展示报价单关联、定金/尾款、履约进度日志。
- [ ] 支持后台新增履约节点。
- [ ] 支持区分“仅后台可见备注”和“客户可见进度”。

## 5.5 小程序开发清单

- [ ] 升级订单列表页。
说明：支持区分标准订单与定制订单。
- [ ] 升级订单详情页。
说明：增加进度时间线、定金/尾款信息、商家备注。
- [ ] 明确标准订单与定制订单的详情展示差异。
- [ ] 对未完成的尾款能力给出明确提示，避免误解成线上可支付尾款。

## 5.6 验收点

- [ ] 后台可以更新定制订单进度。
- [ ] 客户可以看到关键履约节点。
- [ ] 定制订单状态流转不会和标准订单状态互相干扰。

## 6. T25 客户中心与“我的”页面

## 6.1 目标

把第二阶段已经零散完成的“我的需求”“我的预约”“我的报价”等页面，整合成真正的客户中心。

## 6.2 范围边界

本任务重点是统一入口和整体体验，不新增新的核心业务对象。

## 6.3 小程序开发清单

- [ ] 在 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/app.json` 中增加“我的”页面路由。
- [ ] 新增“我的”首页。
- [ ] 聚合以下入口：
说明：我的需求单、我的预约、我的报价单、我的订单、地址管理、联系商家。
- [ ] 展示用户基础信息和最近业务状态摘要。
- [ ] 统一处理未登录跳转和登录后回跳。
- [ ] 优化不同业务列表之间的导航关系。
说明：从订单详情、报价详情、需求详情都能回到“我的”体系。

## 6.4 后端开发清单

- [ ] 如有必要，补充“我的首页摘要”接口。
说明：例如 `GET /api/app/user-center/summary`。
- [ ] 若不新增接口，则保证需求单、预约、报价单、订单接口足够支撑前端聚合展示。

## 6.5 验收点

- [ ] 用户进入“我的”后能看到所有业务入口。
- [ ] 客户不需要依赖微信聊天记录即可追踪自己的业务。
- [ ] 各列表页和详情页的跳转关系顺畅。

## 7. T26 通知、日志与附件治理

## 7.1 目标

提升系统的可运营性、可追踪性和稳定性。

## 7.2 范围边界

本任务不追求完整消息中心或对象存储平台化，只补齐商用最低要求。

## 7.3 通知清单

- [ ] 明确第一批通知场景。
说明：预约确认、报价已出、定金已确认收款、安装时间确认、订单完成。
- [ ] 设计通知能力接入方式。
说明：如订阅消息、站内提示、短信预留，至少实现一种主通道并留好失败兜底。
- [ ] 所有通知失败不应阻断主业务状态流转。

## 7.4 日志清单

- [ ] 为需求单状态变更增加操作日志。
- [ ] 为报价发送、报价确认、支付申请、确认收款、履约进度变更增加操作日志。
- [ ] 明确日志查看范围。
说明：至少保证服务端日志能定位问题，后台如无专门日志页也要能通过记录字段追踪关键操作。

## 7.5 附件治理清单

- [ ] 统一商品图、需求附件、二维码等文件目录规则。
- [ ] 限制允许上传的文件类型、大小、数量。
- [ ] 保证图片链接稳定可访问。
- [ ] 明确删除策略。
说明：已经被需求单、报价单、订单引用的附件不能随意物理删除。

## 7.6 验收点

- [ ] 至少一类关键业务通知可用。
- [ ] 关键状态流转可追踪。
- [ ] 附件不会因为覆盖或删除导致业务记录失真。

## 8. T27 联调、灰度与上线

## 8.1 目标

完成 V2 商用基础版上线前的最后一轮收口。

## 8.2 联调清单

- [ ] 小程序、后台、服务端完成一次全链路联调。
- [ ] 标准商品链路完成一次真实登录、浏览、下单、发起支付申请、确认收款、查单。
- [ ] 定制链路完成一次真实登录、提需求、预约、报价、发起定金支付、确认收款、看进度。
- [ ] 验证异常路径。
说明：重复提交“已付款”、重复确认收款、附件上传失败、权限过期、订单状态冲突。

## 8.3 灰度清单

- [ ] 准备灰度环境或最小真实环境。
- [ ] 配置真实商品和商家基础信息。
- [ ] 准备一组测试账号和测试商品。
- [ ] 至少邀请一轮内部或小范围真实试用。

## 8.4 上线准备清单

- [ ] 确认数据库备份方案。
- [ ] 确认日志留存和问题定位方式。
- [ ] 确认支付申请与确认收款流程可用。
- [ ] 确认图片和附件目录可长期使用。
- [ ] 确认默认管理员账号已替换为正式账号。
- [ ] 确认商家配置、服务区域、联系方式、定金说明已填写完整。

## 8.5 上线验收点

- [ ] 核心业务链路全部验证通过。
- [ ] 没有阻断性 bug。
- [ ] 出现问题时可通过日志快速定位。
- [ ] 商家可以用真实商品和真实流程开始试运营。

## 9. 第三阶段完成定义

满足以下条件后，可以认为 V2 商用基础版具备上线条件：

- [ ] 定制订单进度已可管理
- [ ] 小程序“我的”体系已完整
- [ ] 通知、日志、附件治理达到商用最低要求
- [ ] 标准商品和定制商品两条链路均已完成真实环境验证

## 10. 建议的提交顺序

建议至少按下面顺序分批提交：

1. `feat(order): custom order progress and timeline`
2. `feat(miniprogram): user center and my-business entry`
3. `feat(ops): notifications logs and asset governance`
4. `chore(release): gray release and launch checklist`

这样可以让“履约能力”“客户中心”“运维能力”“上线准备”分批收口。
