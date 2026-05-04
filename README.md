<p align="center">
  <h1 align="center">Campus Walls</h1>
  <p align="center">校园墙 — 智慧校园社区互动平台</p>
  <p align="center">
    <img src="https://img.shields.io/badge/Spring%20Boot-2.3.7-brightgreen" />
    <img src="https://img.shields.io/badge/Vue-3.4-blue" />
    <img src="https://img.shields.io/badge/uni--app-3.0-07c160" />
    <img src="https://img.shields.io/badge/MySQL-8.0-orange" />
    <img src="https://img.shields.io/badge/Redis-6.x-red" />
    <img src="https://img.shields.io/badge/License-MIT-yellow" />
  </p>
</p>

---

## 项目简介

Campus Walls 是一个面向高校学生的智慧校园社区平台，提供帖子发布、任务悬赏、校园活动、互动评论等核心功能。项目采用前后端分离架构，包含 Web 管理端和微信小程序端，支持多级权限管理，致力于打造高效、安全、活跃的校园信息交流空间。

## 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                      客户端层                            │
│  ┌──────────────────┐    ┌──────────────────────────┐   │
│  │   Web 管理端      │    │    微信小程序端            │   │
│  │  Vue 3 + Element  │    │  uni-app + Vue 3         │   │
│  │  Plus + Vite      │    │  墨金设计风格             │   │
│  └────────┬─────────┘    └────────────┬─────────────┘   │
│           │                           │                  │
└───────────┼───────────────────────────┼──────────────────┘
            │  Axios / uni.request      │
            ▼                           ▼
┌─────────────────────────────────────────────────────────┐
│                      服务层                              │
│  ┌──────────────────────────────────────────────────┐   │
│  │              Spring Boot 2.3.7                   │   │
│  │  ┌─────────┐ ┌──────────┐ ┌──────────────────┐  │   │
│  │  │JWT 认证  │ │RBAC 权限  │ │  RESTful API     │  │   │
│  │  │拦截器    │ │三级角色   │ │  42+ 接口         │  │   │
│  │  └─────────┘ └──────────┘ └──────────────────┘  │   │
│  │  ┌─────────────────┐  ┌──────────────────────┐  │   │
│  │  │  MyBatis-Plus    │  │  Knife4j API 文档    │  │   │
│  │  │  ORM 持久化      │  │  在线调试            │  │   │
│  │  └─────────────────┘  └──────────────────────┘  │   │
│  └──────────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────────┘
                       │
            ┌──────────┴──────────┐
            ▼                     ▼
┌───────────────────┐  ┌───────────────────┐
│   MySQL 8.0       │  │   Redis 6.x       │
│   主数据存储        │  │   缓存 / 会话      │
│   用户/帖子/任务    │  │   Token / 热点数据  │
└───────────────────┘  └───────────────────┘
```

## 项目结构

```
school_wall/
├── java/                    # 后端服务 (Spring Boot)
├── frontend/                # Web 管理端 (Vue 3)
├── miniprogram/             # 微信小程序端 (uni-app)
├── 文档/                     # 项目文档
│   ├── 数据库设计.md
│   ├── 登录鉴权分析.md
│   ├── 后端分析报告.md
│   ├── Redis 使用说明.md
│   ├── 功能分析.md
│   ├── 权限设计文档.md
│   └── 测试文档.md
└── README.md                # 本文件
```

## 核心功能

### 社区论坛
- 帖子发布、编辑、删除，支持 JSON 标签分类
- 评论互动，支持嵌套回复
- 点赞、收藏，实时计数
- 内容举报与审核机制

### 任务悬赏
- 发布悬赏任务，设定积分奖励
- 申请接单，发布者审批
- 任务状态流转：待接单 → 进行中 → 已完成
- 积分自动结算

### 校园活动
- 活动发布与展示
- 活动详情浏览
- 分页加载

### 权限管理

| 角色 | 值 | 权限说明 |
|------|:---:|---------|
| 封禁用户 | `-1` | 禁止一切操作 |
| 普通用户 | `0` | 浏览、发布、评论、点赞、收藏、搜索用户 |
| 管理员 | `1` | 普通用户权限 + 删除任何帖子 + 封禁/解封用户 + 举报管理 |
| 超级管理员 | `2` | 管理员权限 + 编辑任何帖子 + 提升/取消管理员 |

### 积分系统
- 发布任务自动扣减积分
- 完成任务获得积分奖励
- 积分记录可追溯

### 消息通知
- 系统通知推送
- 未读消息计数
- 一键全部已读

## 技术栈一览

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 2.3.7 |
| ORM | MyBatis-Plus | 3.4.2 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis | 6.x |
| 认证 | JWT (jjwt) | 0.9.1 |
| API 文档 | Knife4j | 2.0.9 |
| 前端框架 | Vue 3 | 3.4+ |
| 前端 UI | Element Plus | 2.7+ |
| 前端构建 | Vite | 5.4+ |
| 状态管理 | Pinia | 2.1+ |
| 小程序框架 | uni-app | 3.0 |
| 小程序构建 | Vite + uni plugin | 5.2+ |
| CSS 预处理 | Sass | 1.77+ |

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.x+
- Node.js 18+
- 微信开发者工具（小程序端）

### 1. 后端启动

```bash
cd java
# 修改 application.properties 中的数据库和 Redis 配置
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8088`

### 2. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，自动代理 `/api` 到后端

### 3. 小程序启动

```bash
cd miniprogram
npm install
npm run build:mp-weixin
```

使用微信开发者工具导入 `dist/build/mp-weixin/` 目录

### 4. API 文档

后端启动后访问 Knife4j 文档：`http://localhost:8088/doc.html`

## API 接口总览

| 模块 | 接口数 | 说明 |
|------|:------:|------|
| 用户 | 8 | 注册、登录、登出、查询、封禁、解封、提升、降级 |
| 帖子 | 5 | 发布、查询、更新、删除、分页 |
| 评论 | 3 | 添加、删除、获取 |
| 点赞 | 2 | 点赞、取消 |
| 收藏 | 3 | 收藏、取消、我的收藏 |
| 任务 | 6 | 发布、查询、分页、处理申请、完成、取消 |
| 任务申请 | 3 | 申请、查看、删除 |
| 活动 | 5 | 发布、查询、更新、删除、分页 |
| 通知 | 4 | 列表、已读、全部已读、未读数 |
| 积分 | 2 | 总积分、积分记录 |
| 举报 | 3 | 提交、列表、处理 |
| **合计** | **44** | |

## 数据库设计

核心数据表：

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `users` | 用户表 | id, username, password, nickname, role, points |
| `posts` | 帖子表 | id, title, content, tags(JSON), user_id, likes, collects |
| `comments` | 评论表 | id, post_id, user_id, content, parent_id |
| `likes` | 点赞表 | id, post_id, user_id |
| `collects` | 收藏表 | id, post_id, user_id |
| `tasks` | 任务表 | id, title, description, points, status, user_id |
| `task_applications` | 任务申请表 | id, task_id, user_id, status |
| `events` | 活动表 | id, title, location, time, description |
| `notifications` | 通知表 | id, user_id, content, is_read |
| `points_records` | 积分记录表 | id, user_id, amount, description |
| `reports` | 举报表 | id, post_id, user_id, reason, status |

## 项目文档

详细文档位于 `文档/` 目录：

- [数据库设计](文档/数据库设计.md) — ER 图、表结构、索引策略
- [登录鉴权分析](文档/登陆权限分析.md) — JWT 流程、Token 刷新机制
- [后端分析](文档/后端分析.md) — 架构设计、模块划分
- [Redis 使用说明](文档/redis.md) — 缓存策略、Key 设计
- [功能分析](文档/功能分析.md) — 完整功能清单
- [权限设计](文档/权限.md) — RBAC 模型、角色权限矩阵
- [测试文档](文档/测试.md) — 测试用例与结果

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建 Pull Request

## 开源协议

本项目基于 [MIT License](LICENSE) 开源。

---

<p align="center">
  Made with ❤️ for Campus Life
</p>
