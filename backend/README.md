# 后端启动说明

本目录是医院在线挂号系统的后端项目，基于 Spring Boot、MyBatis-Plus 和 MySQL 实现。

## 1. 环境要求

| 技术 | 版本要求 |
| --- | --- |
| Java | 17 |
| Maven | 3.8+ |
| MySQL | 8.0+ |

可通过以下命令检查本机环境：

```bash
java -version
mvn -v
mysql --version
```

## 2. 数据库初始化

数据库脚本位于：

```text
backend/数据库初始化脚本/
├── 01_建表结构.sql
└── 02_数据插入.sql
```

执行顺序必须是：

1. `01_建表结构.sql`
2. `02_数据插入.sql`

如果在项目根目录使用 MySQL 命令行，可以执行：

```sql
source backend/数据库初始化脚本/01_建表结构.sql;
source backend/数据库初始化脚本/02_数据插入.sql;
```

如果当前目录已经在 `backend` 下，可以执行：

```sql
source 数据库初始化脚本/01_建表结构.sql;
source 数据库初始化脚本/02_数据插入.sql;
```

也可以使用 Navicat、DataGrip、MySQL Workbench 等工具按顺序运行这两个 SQL 文件。

## 3. 修改数据库连接

数据库连接配置文件：

```text
backend/src/main/resources/application.yml
```

默认配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/healthcare?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 123456
```

如果本机 MySQL 用户名、密码或端口不同，需要按实际情况修改。

## 4. 启动后端

进入后端目录：

```bash
cd backend
```

启动项目：

```bash
mvn spring-boot:run
```

启动成功后，后端接口地址为：

```text
http://localhost:8080/api
```

后端端口和接口前缀由以下配置决定：

```yaml
server:
  port: 8080
  servlet:
    context-path: /api
```

## 5. 打包运行

如需打包：

```bash
mvn clean package
```

跳过测试打包：

```bash
mvn clean package -DskipTests
```

打包产物位于：

```text
backend/target/
```

可使用以下命令运行 jar 文件：

```bash
java -jar target/healthcare-backend-0.0.1-SNAPSHOT.jar
```

## 6. 默认测试账号

患者账号：

```text
手机号：13800000001
邮箱：demo@example.com
密码：123456
```

管理员账号：

```text
手机号：13800000003
邮箱：admin@example.com
密码：123456
```

## 7. 常见问题

### 7.1 Maven 找不到 Spring Boot 插件

如果出现：

```text
No plugin found for prefix 'spring-boot'
```

通常是因为在错误目录执行了命令。必须进入 `backend` 目录后再运行：

```bash
mvn spring-boot:run
```

### 7.2 数据库连接失败

请检查：

1. MySQL 是否已启动。
2. 是否已执行建表和数据插入脚本。
3. 数据库名是否为 `healthcare`。
4. `application.yml` 中的用户名和密码是否正确。
5. MySQL 端口是否为 `3306`。

### 7.3 中文乱码

请确认：

1. SQL 文件使用 UTF-8 编码。
2. 数据库字符集为 `utf8mb4`。
3. JDBC 连接参数包含 `useUnicode=true&characterEncoding=utf8`。
