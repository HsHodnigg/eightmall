# T20-T21 需求单与量尺联动状态重设计

## 背景

当前 T20 与 T21 的状态设计已经出现了三类混淆：

1. 需求单主状态与预约子状态边界不清。
2. 文档、后端、前端对 `measuring_scheduled` 的语义不一致。
3. 自动创建预约、人工跟进、正式安排量尺这三个动作没有形成稳定的单一规则。

本次重设计的目标，不是删除量尺环节，而是重新定义：

- 需求单主状态表达什么。
- 预约状态表达什么。
- 两者在什么时机自动联动。
- 哪些动作允许后台手动触发，哪些动作必须由系统联动补齐。

## 设计目标

本次设计以“商家运营漏斗清晰、后台不容易漏操作、客户侧进度不误导”为目标。

需要同时满足：

- 客户提交需求时就填写上门日期和时间段。
- 系统仍保留独立预约记录，用于承载正式预约时间、确认、完成、取消和量尺结果。
- 需求单主状态保留 `new`、`contacted`、`measuring_scheduled`、`measuring_done`。
- `measuring_scheduled` 只表示“商家已正式安排量尺”，不表示“客户提交了意向时间”。
- 后台人员在需求单页和预约页任一入口操作时，系统都能自动补齐另一侧状态，避免遗漏。

## 核心结论

### 1. 需求单与预约继续分层建模

保留两条状态线：

- 需求单主状态：表达整笔定制业务推进到哪一步。
- 预约状态：表达量尺子流程本身推进到哪一步。

它们属于同一条业务链，但不共用同一个状态字段。

原因：

- `new/contacted` 属于需求单运营主线。
- `pending/confirmed/visited/completed/cancelled` 属于预约子流程。
- 同一时刻两者可能处于不同状态，例如“已联系，但预约仍待确认”，单一状态字段无法准确表达。

### 2. 需求单主状态定义

需求单状态保持如下口径：

- `new`：待跟进
- `contacted`：已联系
- `measuring_scheduled`：已安排量尺
- `measuring_done`：量尺完成
- `quoted`：已报价
- `converted`：已转化
- `closed`：已关闭

其中：

- `new` 表示客户已提交需求，但商家尚未完成人工跟进。
- `contacted` 表示商家已与客户取得联系，但量尺尚未正式安排完成。
- `measuring_scheduled` 只表示量尺人员和上门安排已经正式落实。

### 3. 预约状态定义

预约状态保持如下口径：

- `pending`：待确认
- `confirmed`：已确认
- `visited`：已上门
- `completed`：已完成
- `cancelled`：已取消

其中：

- `pending` 表示客户已提交期望时间，系统已生成预约记录，但商家尚未正式确认。
- `confirmed` 表示商家已经确认本次预约安排。
- `completed` 表示量尺结果已经记录完成。

## 数据模型语义

### 1. 需求单字段

需求单继续保留以下字段：

- `custom_demands.status`
- `custom_demands.preferredMeasureDate`
- `custom_demands.measureTimeSlot`

字段语义：

- `preferredMeasureDate`
- `measureTimeSlot`

仅表示客户在提交需求时填写的意向上门时间，不代表商家已经确认。

### 2. 预约字段

预约继续保留以下字段：

- `measure_appointments.status`
- `measure_appointments.scheduledDate`
- `measure_appointments.timeSlot`
- `measure_appointments.measureStaffName`
- `measure_appointments.measureResult`
- `measure_appointments.confirmedAt`
- `measure_appointments.completedAt`
- `measure_appointments.cancelledAt`

字段语义：

- `scheduledDate`
- `timeSlot`

表示当前正式预约时间。

### 3. 自动创建预约

客户提交需求单时，仍然要求填写预约上门日期和时间段。

此时系统自动创建一条预约：

- `appointment.status = pending`

但需求单状态保持：

- `demand.status = new`

也就是说，自动创建预约不再直接把需求单推进到 `measuring_scheduled`。

## 状态联动规则

### 1. 提交需求

触发条件：

- 客户提交需求单
- 同时填写上门日期和时间段

结果：

- 自动创建预约，状态为 `pending`
- 需求单状态设为 `new`

业务含义：

- 客户已表达量尺意向
- 商家尚未跟进与确认

### 2. 后台标记已联系

触发条件：

- 商家在后台完成首次联系

结果：

- 需求单 `new -> contacted`
- 预约状态不变，通常仍是 `pending`

业务含义：

- 商家已接住线索
- 量尺安排尚未正式落地

### 3. 预约确认时自动推进需求单

触发条件：

- 后台在预约页将预约 `pending -> confirmed`

结果：

- 预约变为 `confirmed`
- 需求单自动从 `new/contacted -> measuring_scheduled`

业务含义：

- 一旦预约正式确认，需求单即视为“已安排量尺”

### 4. 需求单页允许手动点“已安排量尺”

为了避免后台需求单页的状态操作形同虚设，需求单页仍允许从 `contacted` 进入 `measuring_scheduled`，但该动作不能只是裸改需求单。

系统处理规则如下：

- 若当前有效预约为 `pending`
  - 自动把预约同步改为 `confirmed`
  - 再把需求单改为 `measuring_scheduled`
- 若当前有效预约已为 `confirmed`
  - 直接把需求单补齐为 `measuring_scheduled`
- 若当前没有有效预约
  - 不允许进入 `measuring_scheduled`
  - 提示后台先处理预约

这样形成“双入口、同结果”：

- 从预约页确认预约
- 从需求单页点击“已安排量尺”

无论从哪个入口进入，最终都必须满足：

- `appointment.status = confirmed`
- `demand.status = measuring_scheduled`

### 5. 量尺完成时自动推进需求单

触发条件：

- 后台将预约状态改为 `completed`

结果：

- 预约状态变为 `completed`
- 需求单自动推进到 `measuring_done`

### 6. 取消预约时自动回退需求单

当前客户侧没有取消预约能力，取消只能由后台执行。

回退规则如下：

- 如果取消的是 `pending` 预约
  - 需求单保持原状态
  - 通常仍是 `new` 或 `contacted`
- 如果取消的是 `confirmed` 预约
  - 且当前没有新的有效预约
  - 则需求单自动回退到 `contacted`

这样可保证：

- `measuring_scheduled` 只表示“当前确实存在一条已确认的量尺安排”
- 一旦确认安排被取消，需求单不再保留“已安排量尺”的错误表象

## 页面与文案规则

### 1. 小程序需求进度

小程序需求详情页的主进度只看需求单主状态。

因此：

- `new` 显示为 `待跟进`
- `contacted` 显示为 `已联系`
- `measuring_scheduled` 显示为 `已安排量尺`

不能再显示：

- `量尺安排中`

因为该文案会让用户误以为系统正在处理，而不是已经确认安排。

### 2. 小程序预约状态

预约卡片和预约详情继续显示预约自身状态：

- `pending`：待确认
- `confirmed`：已确认
- `visited`：已上门
- `completed`：已完成
- `cancelled`：已取消

### 3. 页面分工

- 需求单页面展示主业务进度。
- 预约卡片和预约详情展示量尺子流程详情。

用户视角上是同一条业务链，但页面仍区分：

- 主进度
- 子流程详情

## 后台操作规则

后台应支持以下操作：

- 在需求单页将 `new -> contacted`
- 在需求单页将 `contacted -> measuring_scheduled`
- 在预约页将 `pending -> confirmed`
- 在预约页将 `confirmed -> completed`
- 在预约页取消预约

但其中涉及量尺安排的动作都必须由系统做联动校验，不能只改单侧字段。

后台不应允许出现以下不一致状态：

- 需求单已是 `measuring_scheduled`，但预约仍为 `pending`
- 需求单已是 `measuring_done`，但预约尚未 `completed`
- 预约已 `confirmed`，需求单仍停留在 `new`

## 对 T22-T27 的影响

### T22 报价单

报价单仍然与量尺有关。

影响：

- 报价入口仍从需求单进入。
- 需要进一步明确：报价是否允许在 `contacted` 阶段先建草稿，还是必须 `measuring_done` 后再正式出报价。
- 需求单和预约状态不再混淆后，报价前置条件更容易定义。

### T23 支付

影响较小。

- 支付继续依赖报价和订单。
- 不需要直接依赖预约状态。

### T24 定制订单与履约进度

需要重新划清边界。

- 量尺属于售前需求阶段。
- 订单履约阶段应从报价确认、支付之后开始。
- 不应再把“待量尺”混入订单履约主状态。

### T25 客户中心

继续保留“我的预约”，但主入口仍应是“我的需求”。

建议：

- 用户先从需求单查看主进度。
- 需要看量尺时间、量尺结果时，再进入预约详情。

### T26 通知与日志

需要补充联动日志。

至少记录：

- 预约确认导致需求单进入 `measuring_scheduled`
- 预约完成导致需求单进入 `measuring_done`
- 已确认预约取消导致需求单回退到 `contacted`

### T27 联调与上线

联调需覆盖以下重点场景：

- 提交需求后自动创建 `pending` 预约，但需求单保持 `new`
- 后台联系后，需求单进入 `contacted`
- 从预约页确认预约，需求单自动进入 `measuring_scheduled`
- 从需求单页点击“已安排量尺”，系统自动补齐预约 `confirmed`
- 取消已确认预约后，需求单自动回退到 `contacted`
- 预约完成后，需求单自动进入 `measuring_done`

## 需要同步修改的文档

本设计一旦通过，应同步修改以下文档：

- `docs/requirements-commercial-v2.md`
- `docs/checklist-phase2-commercial-v2.md`
- `docs/api-commercial-v2.md`
- `docs/db-schema-commercial-v2.md`
- `docs/contracts/custom-demand-status.contract.json`
- `docs/contracts/measure-appointment-status.contract.json`
- `docs/development-guardrails-commercial-v2.md`

## 最终结论

本次重设计不删除独立预约模块，而是明确其从属于需求单主流程：

- 需求单状态负责主业务阶段。
- 预约状态负责量尺子流程阶段。
- `measuring_scheduled` 的语义统一为“已安排量尺”。
- 预约确认与需求单推进自动联动。
- 已确认预约取消后，需求单自动回退到 `contacted`。

这套规则既保留了后台的可操作性，也避免了需求单与预约状态长期分叉。
