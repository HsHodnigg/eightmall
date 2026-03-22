# server

Spring Boot 服务端工程骨架。

当前仅包含：

- 启动类
- 基础健康检查接口
- 统一返回结构
- 统一异常处理占位
- 用户端 / 管理端分离鉴权骨架
- 图片上传接口
- 通用分页模型
- 模块化包结构预留

当前说明：

- 用户微信登录为基础骨架实现，当前使用 `code -> mock_openId` 的方式完成最小登录闭环
- 管理员登录为基础骨架实现，当前使用内存管理员账号
- `application.yml` 仅保留可公开提交的公共配置
- 本地私有配置建议放在 `application-local.yml`
- 仓库已提供 `application-local.yml.example` 模板
- `application.yml` 会自动尝试导入 `application-local.yml`
- 当前未接入数据库，用户与管理员数据先走内存存储，便于先完成 T04 框架搭建

接口说明与默认测试方式见：

- [server-t04-guide.md](/Users/ivanli/Documents/code/EightMall/docs/v1/server-t04-guide.md)
