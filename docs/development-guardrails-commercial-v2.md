# 商用化迭代开发护栏

这份文档用于降低 T21 及后续任务中“多端各写各的，最后状态/字段不一致”的风险。

## 1. 适用范围

以下内容都必须按“先确认契约，再拆任务，再写代码”的方式推进：

- 状态枚举
- 订单/需求/报价/预约等业务流转
- API 请求/响应字段
- 多端共享的筛选项、下拉项、流程节点

## 2. 文档优先级

当多份文档对同一类状态、字段或流转有不同粒度的描述时，优先级如下：

1. `docs/contracts/*.contract.json`
2. `docs/db-schema-commercial-v2.md`
3. SQL 建表与后端常量
4. API 文档
5. checklist / task 文档

说明：

- `checklist` 的“至少覆盖”仅代表最低验收覆盖范围，不代表完整枚举。
- `tasks` 文档描述的是任务目标和拆分，不是字段或状态的唯一真相源。

## 3. 开发流程

涉及跨端状态或字段时，统一按下面顺序处理：

1. 先更新或确认 `docs/contracts/*.contract.json`
2. 再对齐 `db-schema`、SQL、后端常量
3. 再对齐后台 Web、小程序等前端枚举和展示映射
4. 最后运行 `node scripts/validate-domain-contracts.mjs`

## 4. 多智能体协作要求

主智能体在拆任务前，必须先把契约中的关键信息抽出来，再下发给子智能体：

- 完整状态集合
- 合法流转关系
- 必填字段和可选字段
- 哪份文档是权威来源

禁止只引用 checklist 的“至少覆盖”描述来替代完整定义。

## 5. 当前已落地契约

- [custom-demand-status.contract.json](/Users/ivanli/Documents/code/EightMall/docs/contracts/custom-demand-status.contract.json)
- [measure-appointment-status.contract.json](/Users/ivanli/Documents/code/EightMall/docs/contracts/measure-appointment-status.contract.json)

## 6. 本地校验

运行：

```bash
node scripts/validate-domain-contracts.mjs
```

当前脚本会校验定制需求单、量尺预约的关键契约在以下位置是否一致：

- 契约文件
- `db-schema` 文档
- SQL 建表注释
- 后端状态常量
- 后台 Web 状态定义
- 小程序状态定义
