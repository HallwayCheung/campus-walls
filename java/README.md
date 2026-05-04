<p align="center">
  <h1 align="center">Campus Walls — Backend</h1>
  <p align="center">校园墙后端服务</p>
  <p align="center">
    <img src="https://img.shields.io/badge/Spring%20Boot-2.3.7-brightgreen" />
    <img src="https://img.shields.io/badge/MyBatis--Plus-3.4.2-blue" />
    <img src="https://img.shields.io/badge/MySQL-8.0-orange" />
    <img src="https://img.shields.io/badge/Redis-6.x-red" />
    <img src="https://img.shields.io/badge/JWT-0.9.1-purple" />
    <img src="https://img.shields.io/badge/Java-8-yellow" />
  </p>
</p>

---

## 概述

Campus Walls 后端是基于 Spring Boot 2.3.7 构建的 RESTful API 服务，为 Web 管理端和微信小程序端提供统一的数据接口。采用 MyBatis-Plus 作为 ORM 框架，集成 JWT 认证、Redis 缓存、RBAC 权限控制等企业级能力。

## 技术架构

```
┌─────────────────────────────────────────────────┐
│                 Controller 层                    │
│  ┌──────────┐ ┌──────────┐ ┌─────────────────┐  │
│  │  forum    │ │  users   │ │  task            │  │
│  │  帖子/评论│ │  用户管理 │ │  任务/申请        │  │
│  │  点赞/收藏│ │  认证    │ │                  │  │
│  └──────────┘ └──────────┘ └─────────────────┘  │
│  ┌──────────────────┐                           │
│  │  otherFunctions   │                           │
│  │  通知/积分/举报/活动│                          │
│  └──────────────────┘                           │
├─────────────────────────────────────────────────┤
│              Interceptor 拦截器层                 │
│  ┌───────────────┐  ┌────────────────────────┐  │
│  │  JWT 认证拦截   │  │  权限校验拦截           │  │
│  │  Token 解析     │  │  @RequireRole 注解     │  │
│  └───────────────┘  └────────────────────────┘  │
├─────────────────────────────────────────────────┤
│                 Service 层                       │
│  业务逻辑处理、事务管理                            │
├─────────────────────────────────────────────────┤
│                 Mapper 层                        │
│  MyBatis-Plus 数据访问、自动 SQL 生成              │
├─────────────────────────────────────────────────┤
│               数据存储层                          │
│  ┌──────────────┐  ┌──────────────────────┐     │
│  │   MySQL 8.0  │  │   Redis 6.x          │     │
│  │   持久化存储   │  │   Token / 缓存        │     │
│  └──────────────┘  └──────────────────────┘     │
└─────────────────────────────────────────────────┘
```

## 目录结构

```
java/
├── src/main/java/modular/prosperity/
│   ├── controller/              # REST 控制器
│   │   ├── forum/               # 论坛模块 (帖子、评论、点赞、收藏)
│   │   ├── users/               # 用户模块 (认证、管理)
│   │   ├── task/                # 任务模块 (任务、申请、评分)
│   │   └── otherFunctions/      # 其他功能 (通知、积分、举报、活动)
│   ├── service/                 # 业务逻辑层
│   │   ├── forum/
│   │   ├── users/
│   │   ├── task/
│   │   └── otherFunctions/
│   ├── mapper/                  # 数据访问层
│   │   ├── forum/
│   │   ├── users/
│   │   ├── task/
│   │   └── otherFunctions/
│   ├── entity/                  # 实体类
│   │   ├── forum/
│   │   ├── users/
│   │   ├── task/
│   │   └── otherFunctions/
│   ├── constant/                # 常量与配置
│   │   ├── config/              # 配置类 (WebMvc, Redis, Cors)
│   │   ├── annotation/          # 自定义注解 (@RequireRole)
│   │   ├── enums/               # 枚举 (角色、状态)
│   │   ├── wrapper/             # 统一响应包装 (R<T>)
│   │   └── params/              # 请求/响应参数
│   └── codegenerator/           # MyBatis-Plus 代码生成器
├── src/main/resources/
│   ├── application.properties   # 应用配置
│   └── mapper/                  # MyBatis XML 映射文件
├── pom.xml                      # Maven 依赖配置
└── mvnw / mvnw.cmd              # Maven Wrapper
```

## 核心依赖

| 依赖 | 版本 | 用途 |
|------|------|------|
| spring-boot-starter-web | 2.3.7 | Web 框架 |
| spring-boot-starter-validation | 2.3.7 | 参数校验 |
| mybatis-plus-boot-starter | 3.4.2 | ORM 框架 |
| mysql-connector-java | - | MySQL 驱动 |
| spring-boot-starter-data-redis | 2.3.7 | Redis 集成 |
| jjwt | 0.9.1 | JWT 令牌生成与验证 |
| spring-security-crypto | - | BCrypt 密码加密 |
| knife4j-spring-boot-starter | 2.0.9 | API 文档 (Swagger) |
| fastjson | 1.2.83 | JSON 处理 |
| hutool-all | 5.8.21 | Java 工具库 |
| lombok | - | 代码简化 |

## 认证机制

采用 JWT (JSON Web Token) 无状态认证：

```
┌──────────┐                    ┌──────────┐
│  客户端   │                    │  服务端   │
└────┬─────┘                    └────┬─────┘
     │  POST /users/login            │
     │  { username, password }       │
     ├──────────────────────────────►│
     │                               │ 1. 校验用户名密码
     │                               │ 2. 生成 JWT Token
     │  { token: "eyJhbG..." }       │
     │◄──────────────────────────────┤
     │                               │
     │  GET /users/getUser           │
     │  Authorization: Bearer <token>│
     ├──────────────────────────────►│
     │                               │ 1. 解析 Token
     │                               │ 2. 校验签名和有效期
     │                               │ 3. 提取 userId 和 role
     │  { user info... }             │
     │◄──────────────────────────────┤
```

- **密码加密**：BCrypt 哈希存储
- **Token 有效期**：可配置，默认 7 天
- **拦截器排除路径**：`/users/login`、`/users/register`、`/users/loginWechat`

## 权限模型

基于 RBAC (Role-Based Access Control) 的三级权限体系：

```
┌─────────────────────────────────────────────┐
│            超级管理员 (role = 2)              │
│  ┌─────────────────────────────────────────┐│
│  │          管理员 (role = 1)               ││
│  │  ┌───────────────────────────────────┐  ││
│  │  │      普通用户 (role = 0)           │  ││
│  │  │  浏览 / 发布 / 评论 / 点赞 / 收藏  │  ││
│  │  └───────────────────────────────────┘  ││
│  │  + 删除任何帖子 / 封禁解封用户           ││
│  │  + 举报管理                             ││
│  └─────────────────────────────────────────┘│
│  + 编辑任何帖子 / 提升取消管理员              │
└─────────────────────────────────────────────┘

封禁用户 (role = -1): 禁止一切操作
```

通过自定义 `@RequireRole` 注解 + 拦截器实现接口级权限控制：

```java
@RequireRole(Role.ADMIN)
@PostMapping("/banUser")
public R<String> banUser(@RequestParam Integer targetUserId) { ... }
```

## API 接口文档

后端启动后访问 Knife4j 在线文档：

```
http://localhost:8088/doc.html
```

支持在线调试、参数说明、响应示例。

### 接口模块

| 模块 | 路径前缀 | 接口数 | 说明 |
|------|---------|:------:|------|
| 用户 | `/users` | 8 | 注册、登录、登出、查询、封禁、解封、提升、降级 |
| 帖子 | `/posts` | 5 | CRUD + 分页查询 |
| 评论 | `/comments` | 3 | 添加、删除、获取 |
| 点赞 | `/likes` | 2 | 点赞、取消 |
| 收藏 | `/collects` | 3 | 收藏、取消、我的收藏 |
| 任务 | `/tasks` | 6 | CRUD + 申请管理 + 状态流转 |
| 任务申请 | `/task-applications` | 3 | 申请、查看、删除 |
| 活动 | `/events` | 5 | CRUD + 分页 |
| 通知 | `/notifications` | 4 | 列表、已读、全部已读、未读数 |
| 积分 | `/points` | 2 | 总积分、记录 |
| 举报 | `/reports` | 3 | 提交、列表、处理 |

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.x+

### 数据库配置

1. 创建数据库：

```sql
CREATE DATABASE campus_walls DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 导入表结构（参考 `文档/数据库设计.md`）

3. 修改 `src/main/resources/application.properties`：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/campus_walls?useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_password

# Redis 配置
spring.redis.host=localhost
spring.redis.port=6379

# JWT 密钥
jwt.secret=your_secret_key
```

### 启动服务

```bash
# 使用 Maven Wrapper
./mvnw spring-boot:run

# 或使用本地 Maven
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8088`

### 验证

```bash
# 测试登录接口
curl -X POST http://localhost:8088/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

## 响应格式

所有接口统一返回 `R<T>` 格式：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

| 状态码 | 说明 |
|:------:|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 (Token 无效或过期) |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 开发工具

### 代码生成器

MyBatis-Plus 代码生成器位于 `codegenerator/` 包，可快速生成 Entity、Mapper、Service、Controller 模板代码。

### API 文档

Knife4j 提供增强的 Swagger 文档体验：
- 在线接口调试
- 参数自动校验
- 响应模型展示
- Markdown 文档导出

## 扩展指南

### 新增模块

1. 在 `entity/` 下创建实体类
2. 在 `mapper/` 下创建 Mapper 接口
3. 在 `service/` 下实现业务逻辑
4. 在 `controller/` 下暴露 REST 接口
5. 如需权限控制，添加 `@RequireRole` 注解

### 新增字段

使用 MyBatis-Plus 的 `alter` 模式，添加字段后自动生成 DDL。
