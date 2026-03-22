# EightMall

EightMall 是一个单商家微信小程序商城项目，当前仓库已完成 T01 设计文档与 T02 项目骨架初始化。

当前目标：

- 保持小程序端、后台端、服务端三端结构清晰
- 不实现业务逻辑，只搭建可扩展的工程骨架
- 提前统一基础开发规范，降低后续联调成本

## 项目结构

```text
EightMall/
  docs/           # 设计文档、接口草案、建模草案、开发约定
  miniprogram/    # 微信小程序原生工程骨架
  admin-web/      # React + Vite 后台管理端骨架
  server/         # Spring Boot 服务端骨架
```

说明：

- 当前商用化迭代文档保留在 `docs/` 根目录
- 上一个开发阶段的历史文档已归档到 `docs/v1/`

## 技术栈

### 小程序端

- 微信小程序原生开发
- TypeScript 5.6.x

### 后台管理端

- Node.js 20.19.x
- React 18.3.x
- React DOM 18.3.x
- Vite 7.0.x
- Ant Design 5.25.x
- TypeScript 5.6.x
- React Router 6.28.x
- Axios 1.8.x

### 服务端

- Java 17.0.x
- Spring Boot 3.2.10
- Spring Framework 6.1.x
- MyBatis-Plus 3.5.15
- Maven 3.9.x
- MySQL Connector/J 8.4.x

### 数据库与可选基础设施

- MySQL 8.0.x，建议 8.0.45
- Redis 7.2.x
- Nginx 1.26.x
- Docker 27.x

## 本地启动

当前为骨架阶段，以下命令用于启动基础工程，不包含业务功能。

### 1. 启动后台管理端

进入目录：

```bash
cd /Users/ivanli/Documents/code/EightMall/admin-web
```

安装依赖：

```bash
npm install
```

启动开发环境：

```bash
npm run dev
```

默认访问地址：

- [http://localhost:5173](http://localhost:5173)

### 2. 启动服务端

进入目录：

```bash
cd /Users/ivanli/Documents/code/EightMall/server
```

启动应用：

```bash
mvn spring-boot:run
```

默认访问地址：

- [http://localhost:8080/api/ping](http://localhost:8080/api/ping)

### 3. 启动小程序端

小程序端为微信原生工程骨架，建议使用微信开发者工具打开：

```text
/Users/ivanli/Documents/code/EightMall/miniprogram
```

当前已包含：

- `project.config.json`
- `tsconfig.json`
- `src/app.ts`
- `src/app.json`
- `src/pages/login/index.*`

说明：

- 当前仅提供最小工程入口和占位页面
- 业务页面结构目录已预留，但暂未实现页面内容

## 开发规范

统一约定见：

- [development-conventions.md](/Users/ivanli/Documents/code/EightMall/docs/v1/development-conventions.md)
- [server-t04-guide.md](/Users/ivanli/Documents/code/EightMall/docs/v1/server-t04-guide.md)

当前已先落地的基础约定：

- 服务端统一接口返回结构：`code`、`message`、`data`
- 金额字段统一使用“分”作为存储单位
- 订单状态、商品状态、价格模式等枚举后续集中维护
- 业务逻辑尽量下沉到服务端，前端只做展示与交互编排

统一返回示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "ping": "pong"
  }
}
```

## 当前状态

已完成：

- T01 文档草案
- T02 项目骨架初始化

尚未开始：

- 商品、订单、购物车、地址等业务逻辑实现
- 真实页面开发
- 数据库表与 Mapper/Repository 具体落地
