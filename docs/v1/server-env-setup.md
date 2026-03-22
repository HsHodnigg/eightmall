# 服务端环境准备清单

## 1. 目标环境

服务端当前推荐环境：

- Java：17.0.x
- Maven：3.9.x
- MySQL：8.0.x

当前 T04 / T05 前的最低要求：

- 先安装 Java 17
- 再安装 Maven 3.9.x
- 能执行 `java -version`
- 能执行 `mvn -version`

## 2. 启动前检查项

在服务端目录启动前，建议先确认：

```bash
java -version
mvn -version
```

预期结果：

- `java -version` 能看到 `17.0.x`
- `mvn -version` 能看到 `Apache Maven 3.9.x`
- Maven 输出里的 Java home 指向 Java 17

## 3. 项目侧校验命令

进入服务端目录：

```bash
cd /Users/ivanli/Documents/code/EightMall/server
```

编译校验：

```bash
mvn -DskipTests compile
```

启动服务：

```bash
mvn spring-boot:run
```

## 4. 常见问题

### 4.1 `mvn: command not found`

说明：

- 本机未安装 Maven
- 或 Maven 未加入当前 shell 的 PATH

### 4.2 `Unable to locate a Java Runtime`

说明：

- 本机没有可用 JDK
- 或 shell 当前无法找到 Java 安装位置

### 4.3 Maven 使用了错误的 Java 版本

说明：

- 即使安装了多个 JDK，也需要保证 PATH / JAVA_HOME 最终指向 Java 17

建议检查：

```bash
java -version
mvn -version
echo $JAVA_HOME
```

## 5. 当前机器安装策略

当前机器没有 Homebrew，因此优先建议：

1. 使用 SDKMAN 安装 Java 17
2. 使用 SDKMAN 安装 Maven 3.9.x
3. 重新打开终端或重新加载 shell 配置
4. 再执行项目编译校验
