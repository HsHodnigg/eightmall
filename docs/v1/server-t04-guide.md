# T04 服务端接口说明与默认测试方式

## 1. 文档范围

本文对应 T04 当前已落地的服务端基础框架，覆盖：

- 统一响应结构
- 全局异常处理
- 用户端 / 管理端分离鉴权
- 通用分页模型
- 图片上传接口
- 基础用户体系（微信登录骨架）
- 基础管理员体系（账号密码骨架）

当前说明：

- 当前实现以“框架能力可用”为目标，不包含商品、订单、购物车等业务接口
- 当前未接入数据库，用户与管理员数据使用内存存储
- 用户微信登录使用 `code -> mock_openId` 的方式模拟最小闭环

## 2. 统一响应结构

服务端默认返回结构：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

说明：

- `code = 0`：请求成功
- `code != 0`：业务失败或鉴权失败
- `message`：错误信息或结果提示
- `data`：业务数据

分页结构：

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

## 3. 当前可用接口

## 3.1 健康检查

### `GET /api/ping`

说明：

- 验证服务是否启动成功

成功响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "ping": "pong"
  }
}
```

## 3.2 用户端认证

### `POST /api/app/auth/wechat-login`

说明：

- 用户微信登录骨架接口
- 当前不调用微信真实服务
- 服务端会把 `code` 映射为 `mock_<code>` 作为 openId
- 首次登录自动创建内存用户

请求体：

```json
{
  "code": "user-001",
  "nickname": "测试用户",
  "avatar": "https://example.com/avatar.png"
}
```

成功响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "token": "xxxxx.yyyyy",
    "user": {
      "id": 1,
      "nickname": "测试用户",
      "avatar": "https://example.com/avatar.png",
      "phone": null
    }
  }
}
```

### `GET /api/app/auth/me`

说明：

- 获取当前用户信息
- 需要用户端 token

请求头：

```text
Authorization: Bearer <appToken>
```

## 3.3 管理端认证

### `POST /api/admin/auth/login`

说明：

- 管理员账号密码登录骨架接口
- 当前管理员来自配置文件内存初始化

默认账号密码：

- `account: admin`
- `password: admin123456`

请求体：

```json
{
  "account": "admin",
  "password": "admin123456"
}
```

成功响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "token": "xxxxx.yyyyy",
    "admin": {
      "id": 1,
      "name": "系统管理员",
      "account": "admin"
    }
  }
}
```

### `GET /api/admin/auth/me`

说明：

- 获取当前管理员信息
- 需要管理端 token

请求头：

```text
Authorization: Bearer <adminToken>
```

## 3.4 图片上传

### `POST /api/admin/upload/image`

说明：

- 管理端上传商品图片骨架接口
- 需要管理端 token
- 使用 `multipart/form-data`
- 文件字段名固定为 `file`

请求头：

```text
Authorization: Bearer <adminToken>
Content-Type: multipart/form-data
```

成功响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "fileName": "uuid.png",
    "url": "/uploads/uuid.png",
    "size": 12345
  }
}
```

## 4. 鉴权规则

当前鉴权拆成两套：

- 用户端：`/api/app/**`
- 管理端：`/api/admin/**`

只有标注了鉴权注解的方法才强制校验 token：

- 用户端注解：`@AppAuthRequired`
- 管理端注解：`@AdminAuthRequired`

当前开放接口：

- `GET /api/ping`
- `POST /api/app/auth/wechat-login`
- `POST /api/admin/auth/login`

当前受保护接口：

- `GET /api/app/auth/me`
- `GET /api/admin/auth/me`
- `POST /api/admin/upload/image`

## 5. 全局异常行为

常见返回：

- 未携带 token：`code = 401`
- token 非法或过期：`code = 401`
- 参数校验失败：`code = 400`
- 请求体格式错误：`code = 400`
- 未知异常：`code = 500`

错误响应示例：

```json
{
  "code": 401,
  "message": "未登录或 token 缺失",
  "data": null
}
```

## 6. 默认测试方式

## 6.1 启动服务

在本机安装好 Maven 后，进入服务端目录：

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn spring-boot:run
```

默认端口：

- `http://localhost:8080`

Swagger 地址：

- [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 6.2 使用 curl 进行默认测试

### 第一步：健康检查

```bash
curl http://localhost:8080/api/ping
```

### 第二步：用户登录

```bash
curl -X POST http://localhost:8080/api/app/auth/wechat-login \
  -H "Content-Type: application/json" \
  -d '{
    "code": "user-001",
    "nickname": "测试用户"
  }'
```

把返回的 `data.token` 记为 `APP_TOKEN`。

### 第三步：获取当前用户信息

```bash
curl http://localhost:8080/api/app/auth/me \
  -H "Authorization: Bearer APP_TOKEN"
```

### 第四步：管理员登录

```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "account": "admin",
    "password": "admin123456"
  }'
```

把返回的 `data.token` 记为 `ADMIN_TOKEN`。

### 第五步：获取当前管理员信息

```bash
curl http://localhost:8080/api/admin/auth/me \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

### 第六步：上传图片

```bash
curl -X POST http://localhost:8080/api/admin/upload/image \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -F "file=@/absolute/path/to/demo.png"
```

上传成功后，返回 `data.url`，例如：

```text
/uploads/uuid.png
```

可直接访问：

```text
http://localhost:8080/uploads/uuid.png
```

## 6.3 建议测试顺序

建议按以下顺序验证：

1. `ping` 检查服务是否已启动
2. 用户登录并验证 `/api/app/auth/me`
3. 管理员登录并验证 `/api/admin/auth/me`
4. 管理员上传图片
5. 用错误 token 或不带 token 验证鉴权失败是否正常

## 7. 当前阶段已知边界

1. 当前没有真实微信登录，只是最小框架实现
2. 当前没有数据库持久化，服务重启后内存数据会丢失
3. 当前 token 为自定义签名 token，不是正式 JWT 库实现
4. 当前只实现了基础框架接口，业务模块接口将在后续任务中补齐
