# EightMall V2 第二阶段开发清单

## 1. 适用范围

本文用于把 [tasks-commercial-v2.md](/Users/ivanli/Documents/code/EightMall/docs/tasks-commercial-v2.md) 中的 `T20` 到 `T23` 继续细拆成可直接执行的开发清单。

本阶段只覆盖：

- `T20` 定制需求单
- `T21` 预约量尺
- `T22` 报价单
- `T23` 支付闭环与支付记录

本阶段默认前提：

- `T16-T19` 已完成，详见 [checklist-phase1-commercial-v2.md](/Users/ivanli/Documents/code/EightMall/docs/checklist-phase1-commercial-v2.md)

## 2. 第二阶段目标

第二阶段完成后，项目应达到以下状态：

- 定制商品可以从商品详情进入结构化需求提交流程
- 商家可以在后台处理需求单、预约量尺、创建报价单
- 客户可以查看报价并确认
- 标准商品可完成全款支付申请与确认收款
- 定制订单可完成定金支付申请与确认收款

## 3. 建议执行顺序

建议严格按以下顺序推进：

1. 先做 `T20` 定制需求单。
2. 再做 `T21` 预约量尺。
3. 在预约信息稳定后做 `T22` 报价单。
4. 报价链路稳定后接 `T23` 支付闭环与支付记录。

原因：

- 报价单必须有稳定的需求单来源
- 定金金额需要以报价结果为基础
- 支付闭环应尽量在业务状态清晰后接入，降低状态错乱风险

## 4. 当前代码触点

第二阶段主要会改动这些目录：

- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules`
- 服务端：`/Users/ivanli/Documents/code/EightMall/server/src/main/resources/sql`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/router`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/pages`
- 后台：`/Users/ivanli/Documents/code/EightMall/admin-web/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/app.json`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/product-detail`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/services`
- 小程序：`/Users/ivanli/Documents/code/EightMall/miniprogram/src/types`

## 5. T20 定制需求单

## 5.1 目标

让客户可以从定制商品详情页发起结构化需求提交，并让商家在后台看到完整线索。

## 5.2 范围边界

本任务要求完成“需求提交”和“需求管理”，但不要求在本任务内完成报价和支付。

本任务要完成：

- 提交需求单
- 上传户型图/现场图
- 后台查看和修改需求状态
- 客户查看自己的需求记录

本任务不要求：

- 量尺预约正式履约
- 报价单
- 支付

## 5.3 后端开发清单

- [ ] 新增 `custom_demands`、`custom_demand_files` 表。
- [ ] 视需要新增 `customer_follow_records` 的最小版本。
说明：如果不想一次做完整客户跟进表，至少要在需求单详情支持跟进备注。
- [ ] 新增需求单模块：
说明：建议目录为 `modules/customdemand` 或等价命名。
- [ ] 新增用户端接口：
说明：`POST /api/app/custom-demands`、`GET /api/app/custom-demands`、`GET /api/app/custom-demands/{id}`。
- [ ] 新增后台接口：
说明：`GET /api/admin/custom-demands`、`GET /api/admin/custom-demands/{id}`、`PATCH /api/admin/custom-demands/{id}/status`。
- [ ] 新增用户端上传接口：
说明：`POST /api/app/upload/image`，用于需求附件上传。
- [ ] 处理需求单状态流转：
说明：至少覆盖 `new`、`contacted`、`measuring_scheduled`、`quoted`、`closed`。
- [ ] 限制上传文件类型和大小。
- [ ] 记录需求单与 `productId`、`userId` 的关联关系。

## 5.4 小程序开发清单

- [ ] 在 `/Users/ivanli/Documents/code/EightMall/miniprogram/src/app.json` 中注册需求单相关页面。
- [ ] 新增定制需求提交页。
说明：建议页面命名为 `pages/demand-form`。
- [ ] 新增我的需求单列表页。
- [ ] 新增需求单详情页。
- [ ] 从定制商品详情页跳转到需求提交页。
- [ ] 接入图片上传和表单校验。
- [ ] 提交成功后给出清晰的下一步提示。
说明：例如“商家会先联系你，再安排量尺或报价”。

## 5.5 后台开发清单

- [ ] 新增需求单服务文件。
说明：建议新增 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/demand.ts`。
- [ ] 新增需求单列表页。
- [ ] 新增需求单详情抽屉或详情页。
- [ ] 支持按状态筛选、查看附件、更新状态、记录备注。
- [ ] 视情况在工作台加入“待跟进需求”跳转入口。

## 5.6 验收点

- [ ] 定制商品详情页可以进入需求提交页。
- [ ] 定制需求页复用地址簿选择，不再手填联系人、联系电话和地区地址。
- [ ] 定制需求提交时联系人和地址字段正确来自所选地址。
- [ ] 客户可以提交带图片的需求单。
- [ ] 后台可以看到需求单、客户信息、附件和状态。
- [ ] 客户可以查看自己已提交的需求记录。

## 6. T21 预约量尺

## 6.1 目标

把需求单进一步推进到“量尺预约可管理”的状态。

## 6.2 范围边界

本任务聚焦“预约建立与状态管理”，不要求在本任务内完成完整履约进度体系。

## 6.3 后端开发清单

- [ ] 新增 `measure_appointments` 表。
- [ ] 新增预约模块：
说明：建议目录为 `modules/appointment` 或 `modules/measure`。
- [ ] 新增用户端接口：
说明：`POST /api/app/measure-appointments`、`GET /api/app/measure-appointments`、`GET /api/app/measure-appointments/{id}`。
- [ ] 新增后台接口：
说明：`GET /api/admin/measure-appointments`、`GET /api/admin/measure-appointments/{id}`、`POST /api/admin/measure-appointments`、`PATCH /api/admin/measure-appointments/{id}`、`PATCH /api/admin/measure-appointments/{id}/status`。
- [ ] 处理预约与需求单关系。
- [ ] 处理预约状态流转：
说明：至少覆盖 `pending`、`confirmed`、`visited`、`completed`、`cancelled`。
- [ ] 记录量尺结论和商家备注。

## 6.4 小程序开发清单

- [ ] 新增预约量尺提交页。
- [ ] 新增我的预约列表页。
- [ ] 新增预约详情页。
- [ ] 允许从需求单详情或商品详情进入预约流程。
- [ ] 预约页支持带出需求单信息和地址信息。
- [ ] 预约成功后可回跳到需求详情或预约详情。

## 6.5 后台开发清单

- [ ] 新增预约服务文件。
说明：建议新增 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/appointment.ts`。
- [ ] 新增预约管理页面。
- [ ] 支持按状态筛选、查看预约信息、更新状态、记录量尺结果。
- [ ] 允许从需求单详情直接创建预约。

## 6.6 验收点

### 6.6.1 自动创建预约

- [ ] 提交需求单时填了意向日期（preferredMeasureDate）+ 时段（measureTimeSlot）→ 自动创建 pending 预约
- [ ] 自动创建预约时，scheduledDate 从 preferredMeasureDate 拷贝，timeSlot 从 measureTimeSlot 拷贝
- [ ] 自动创建预约时，需求单状态保持 new
- [ ] 未填意向日期 → 不自动创建预约，需求单状态保持 new

### 6.6.2 预约与需求单联动

- [ ] 后台把预约从 pending 更新为 confirmed → 需求单自动从 new/contacted 推进到 measuring_scheduled
- [ ] 后台把预约更新为 completed → 需求单自动推进到 measuring_done
- [ ] 后台取消一个 confirmed 预约且无新的有效预约 → 需求单自动回退到 contacted
- [ ] 后台从需求单详情直接把状态改为 measuring_scheduled 时：
  - [ ] 若当前预约为 pending，系统自动将预约一并推进到 confirmed
  - [ ] 若当前预约已为 confirmed，允许直接同步需求单状态
  - [ ] 若没有当前有效预约，则拒绝本次状态更新

### 6.6.3 需求单详情展示预约摘要

- [ ] 需求单详情接口返回 currentAppointment 摘要（id, appointmentNo, status, scheduledDate, timeSlot, measureStaffName, measureResult）
- [ ] 若无当前有效预约则 currentAppointment 返回 null
- [ ] 前端需求单详情页能正确展示预约摘要信息

### 6.6.4 唯一性约束

- [ ] 同一需求单不能重复创建当前有效预约（有效 = pending/confirmed/visited）
- [ ] 已有有效预约时，再提交需求单不会重复创建预约

### 6.6.5 用户端修改预约

- [ ] 用户可修改自己的 pending/confirmed 状态的预约
- [ ] 可修改字段：scheduledDate、timeSlot、customerRemark
- [ ] 不允许修改他人的预约
- [ ] 不允许修改 visited/completed/cancelled 状态的预约

### 6.6.6 入口调整

- [ ] 商品详情页占位“预约量尺”入口已移除，改为“提交需求”
- [ ] allowedActions 中的 book_measure 应移除或修改为 submit_demand

### 6.6.7 基础预约流程

- [ ] 商家可以基于需求单创建或调整预约
- [ ] 客户可以查看预约状态和预约时间
- [ ] 量尺完成后可记录结果并回写到业务链路中
- [ ] 小程序需求进度中的 measuring_scheduled 文案显示为“已安排量尺”，而不是“量尺安排中”

## 7. T22 报价单

## 7.1 目标

让商家可以把需求单和量尺结果转化为可确认的报价单。

## 7.2 范围边界

本任务聚焦“报价生成、查看、确认”，不要求在本任务内做完整的履约进度。

## 7.3 后端开发清单

- [ ] 新增 `quotations`、`quotation_items` 表。
- [ ] 新增报价单模块：
说明：建议目录为 `modules/quotation`。
- [ ] 新增后台接口：
说明：`GET /api/admin/quotations`、`GET /api/admin/quotations/{id}`、`POST /api/admin/quotations`、`PATCH /api/admin/quotations/{id}`、`POST /api/admin/quotations/{id}/send`、`POST /api/admin/quotations/{id}/expire`。
- [ ] 新增用户端接口：
说明：`GET /api/app/quotations`、`GET /api/app/quotations/{id}`、`POST /api/app/quotations/{id}/confirm`、`POST /api/app/quotations/{id}/request-revision`。
- [ ] 处理报价单状态流转：
说明：至少覆盖 `draft`、`sent`、`confirmed`、`rejected`、`expired`。
- [ ] 处理报价与需求单、用户、商品之间的关联关系。
- [ ] 支持版本号字段和有效期字段。

## 7.4 后台开发清单

- [ ] 新增报价服务文件。
说明：建议新增 `/Users/ivanli/Documents/code/EightMall/admin-web/src/services/quotation.ts`。
- [ ] 新增报价单列表页。
- [ ] 新增报价单编辑页或弹窗。
- [ ] 支持从需求单详情快速进入“创建报价单”。
- [ ] 报价项至少支持商品项、服务项、费用项。
- [ ] 报价发送后支持在后台查看客户确认状态。

## 7.5 小程序开发清单

- [ ] 新增我的报价单列表页。
- [ ] 新增报价单详情页。
- [ ] 报价单详情页支持查看总价、定金、尾款、有效期、明细项。
- [ ] 客户可确认报价或发起“继续沟通”。
- [ ] 在 `T25` 开始前，可先从需求详情或成功页跳转到报价列表，不要求完整“我的”汇总入口。

## 7.6 验收点

- [ ] 商家可从需求单创建报价单。
- [ ] 客户可查看报价单并确认。
- [ ] 报价状态可在前后台同步展示。

## 8. T23 支付闭环与支付记录

## 8.1 目标

打通标准商品全款支付和定制订单定金支付的首发闭环，先不强依赖微信支付正式接入。

## 8.2 范围边界

本任务重点是“支付能力打通”，不是完整财务系统。

本任务要完成：

- 标准订单全款支付申请与确认收款
- 定制订单定金支付申请与确认收款
- 支付记录

本任务不要求：

- 在线尾款支付
- 退款闭环
- 财务对账系统
- 微信支付正式接入与支付回调

## 8.3 设计决策先确认

- [ ] 明确首发阶段付款指引、收款说明、联系信息如何配置。
- [ ] 明确用户点击“已付款”和后台确认收款的状态流转。
- [ ] 明确重复提交“已付款”和重复确认收款的幂等策略。
- [ ] 明确后续微信支付如何复用本任务的支付记录和订单状态模型。
- [ ] 明确标准商品支付与定制定金支付共用哪一套订单主表模型。

## 8.4 后端开发清单

- [ ] 新增 `payment_records` 表。
- [ ] 新增支付模块：
说明：建议目录为 `modules/payment` 或等价命名。
- [ ] 将 `POST /api/app/orders/{id}/pay` 从 mock 语义改造成支付申请下发。
- [ ] 新增“用户已付款提交”接口。
- [ ] 新增后台确认收款接口。
- [ ] 支付记录落库并支持幂等处理。
- [ ] 确认收款后回写订单状态或支付阶段。
- [ ] 标准商品确认收款后，订单进入已支付状态。
- [ ] 定制订单确认收款后，订单进入定金已支付状态。
- [ ] 后台订单详情可查看支付记录摘要。

## 8.5 小程序开发清单

- [ ] 接入支付申请响应结构。
- [ ] 展示付款指引，并支持用户点击“我已付款”。
- [ ] 待确认、已确认、确认失败三种结果都要有明确反馈。
- [ ] 标准订单详情页和报价确认后的支付入口都要联通。
- [ ] 支付完成后刷新订单或报价状态。

## 8.6 后台开发清单

- [ ] 如有需要，新增支付记录服务文件。
- [ ] 在订单详情页或报价详情页展示支付状态。
- [ ] 明确“定金已收”后的后台可见状态。

## 8.7 验收点

- [ ] 标准商品可完成一次全款支付申请与确认收款。
- [ ] 定制报价可完成一次定金支付申请与确认收款。
- [ ] 重复提交“已付款”或重复确认收款不会造成重复记账或重复改状态。
- [ ] 后台能看到支付结果和支付金额。

## 9. 第二阶段完成定义

满足以下条件后，可以认为第二阶段完成，可以进入 `T24`：

- [ ] 客户可以提交定制需求单
- [ ] 商家可以管理预约量尺
- [ ] 商家可以创建和发送报价单
- [ ] 客户可以确认报价
- [ ] 标准订单已支持支付申请与确认收款
- [ ] 定制定金已支持支付申请与确认收款

## 10. 建议的提交顺序

建议至少按下面顺序分批提交：

1. `feat(demand): custom demand form and admin demand management`
2. `feat(appointment): measure appointment workflow`
3. `feat(quotation): quotation management for custom business`
4. `feat(payment): real payment and payment records`

这样可以保证每一段链路都能独立回归验证。
