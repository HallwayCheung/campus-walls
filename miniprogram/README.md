<p align="center">
  <h1 align="center">Campus Walls — Mini Program</h1>
  <p align="center">校园墙微信小程序端</p>
  <p align="center">
    <img src="https://img.shields.io/badge/uni--app-3.0-07c160" />
    <img src="https://img.shields.io/badge/Vue-3.4-blue" />
    <img src="https://img.shields.io/badge/Vite-5.2-purple" />
    <img src="https://img.shields.io/badge/Pinia-2.1-yellow" />
    <img src="https://img.shields.io/badge/Sass-1.77-pink" />
  </p>
</p>

---

## 概述

Campus Walls 微信小程序端是面向学生的移动端应用，基于 uni-app 框架开发，采用「墨金」设计风格（深墨蓝 + 香槟金），提供帖子浏览、任务发布、活动查看、个人中心等完整功能。一次开发，多端发布。

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| uni-app | 3.0.0 | 跨端框架 (DCloudio) |
| Vue 3 | 3.4+ | 核心框架 (Composition API) |
| Pinia | 2.1+ | 状态管理 |
| Vite | 5.2+ | 构建工具 |
| Sass | 1.77+ | CSS 预处理 |
| @dcloudio/uni-mp-weixin | 3.0.0 | 微信小程序适配层 |

## 目录结构

```
miniprogram/
├── src/
│   ├── pages/                     # 页面
│   │   ├── index/index.vue        # 首页 (Dashboard)
│   │   ├── login/index.vue        # 登录页
│   │   ├── register/index.vue     # 注册页
│   │   ├── posts/                 # 帖子模块
│   │   │   ├── index.vue          # 帖子列表
│   │   │   ├── detail.vue         # 帖子详情
│   │   │   └── form.vue           # 发布/编辑帖子
│   │   ├── tasks/                 # 任务模块
│   │   │   ├── index.vue          # 任务列表
│   │   │   ├── detail.vue         # 任务详情
│   │   │   └── form.vue           # 发布任务
│   │   ├── events/                # 活动模块
│   │   │   ├── index.vue          # 活动列表
│   │   │   └── detail.vue         # 活动详情
│   │   ├── collections/index.vue  # 我的收藏
│   │   ├── notifications/index.vue# 消息通知
│   │   ├── points/index.vue       # 我的积分
│   │   ├── profile/index.vue      # 个人中心
│   │   ├── users/index.vue        # 查找用户
│   │   └── reports/index.vue      # 举报管理
│   ├── components/                # 公共组件
│   │   ├── PostCard.vue           # 帖子卡片
│   │   ├── EmptyState.vue         # 空状态占位
│   │   └── RoleTag.vue            # 角色标签
│   ├── api/                       # API 接口
│   │   └── index.js               # 统一导出 (42 个接口)
│   ├── store/                     # 状态管理
│   │   └── user.js                # 用户状态 (Pinia)
│   ├── utils/                     # 工具函数
│   │   ├── request.js             # uni.request 封装
│   │   ├── storage.js             # 本地存储
│   │   └── permission.js          # 权限判断
│   ├── static/                    # 静态资源
│   │   ├── tab-home.png           # TabBar 图标
│   │   ├── tab-post.png
│   │   ├── tab-task.png
│   │   └── tab-user.png
│   ├── App.vue                    # 根组件 + 全局样式
│   ├── main.js                    # 入口文件
│   ├── pages.json                 # 路由 + TabBar 配置
│   ├── manifest.json              # 小程序配置
│   └── uni.scss                   # 设计系统变量
├── package.json                   # 依赖配置
├── vite.config.js                 # Vite 配置
├── TESTING.md                     # 测试手册
└── README.md                      # 本文件
```

## 设计系统 — 墨金风格

### 配色方案

采用「墨金」设计语言，深邃的墨蓝色搭配香槟金点缀，营造高端质感：

```scss
/* 主色 — 深墨蓝 */
$primary: #1a1a2e;
$primary-light: #16213e;
$primary-dark: #0f0f1a;

/* 强调色 — 香槟金 */
$accent: #c9a227;
$accent-light: #e8d5a3;
$accent-dark: #a68520;

/* 背景 */
$bg-page: #f5f3ef;       /* 暖灰页面背景 */
$bg-card: #ffffff;        /* 纯白卡片 */

/* 文字 */
$text-primary: #1a1a2e;   /* 标题 */
$text-regular: #3d3d4e;   /* 正文 */
$text-secondary: #7a7a8c; /* 次要 */
$text-placeholder: #b0b0ba;
```

### 设计特征

| 元素 | 风格 |
|------|------|
| 页面头部 | 深色渐变 (`#1a1a2e → #16213e → #0f3460`) + 金色装饰圆 |
| 登录/注册 | 深色全屏背景 + 玻璃态表单卡片 + 金色边框光晕 |
| 卡片 | 纯白背景 + 多层柔和阴影 + 24rpx 圆角 |
| 按钮 | 金色渐变 (`#a68520 → #c9a227 → #e8d5a3`) + 金色阴影 |
| 标签 | 圆角药丸 + 语义化配色 |
| 图标 | Emoji 统一风格 |
| 空状态 | 大图标 + 引导文案 |

### 设计变量

```scss
/* 圆角 */
$radius-sm: 16rpx;
$radius-md: 20rpx;
$radius-lg: 24rpx;
$radius-xl: 40rpx;
$radius-full: 9999rpx;

/* 阴影 */
$shadow-sm: 0 2rpx 8rpx rgba(26, 26, 46, 0.04);
$shadow-md: 0 4rpx 16rpx rgba(26, 26, 46, 0.06), 0 1rpx 4rpx rgba(26, 26, 46, 0.04);
$shadow-lg: 0 8rpx 32rpx rgba(26, 26, 46, 0.08), 0 2rpx 8rpx rgba(26, 26, 46, 0.04);
$shadow-gold: 0 4rpx 20rpx rgba(201, 162, 39, 0.15);

/* Mixins */
@mixin card-base { ... }
@mixin card-elevated { ... }
@mixin glass-card { ... }
@mixin gradient-primary { ... }
@mixin gradient-gold { ... }
@mixin gradient-dark { ... }
```

## 核心功能

### TabBar 导航

| Tab | 页面 | 图标 |
|-----|------|------|
| 首页 | Dashboard | `tab-home` |
| 帖子 | 帖子列表 | `tab-post` |
| 任务 | 任务列表 | `tab-task` |
| 我的 | 个人中心 | `tab-user` |

### 首页 (Dashboard)
- 问候语 + 用户名 + 角色标签
- 积分和未读通知数统计
- 8 项快捷操作入口 (2×4 网格)
- 数据概览卡片
- 管理面板 (管理员/超级管理员可见)

### 帖子模块
- 帖子列表：搜索 + 分页加载
- 帖子详情：内容展示 + 点赞/收藏 + 评论
- 发布/编辑：标题 + 内容 + 标签选择
- 权限控制：超管可编辑任何帖子，管理员可删除

### 任务模块
- 任务列表：搜索 + 状态标签
- 任务详情：积分展示 + 申请管理
- 发布任务：标题 + 描述 + 积分设定
- 状态流转：待接单 → 进行中 → 已完成

### 个人中心
- 用户头像 + 昵称 + 角色标签
- 菜单：收藏、通知、积分、查找用户
- 管理菜单：举报管理、用户管理 (管理员可见)
- 退出登录

### 权限模型

| 角色 | role | 可见内容 |
|------|:----:|---------|
| 封禁用户 | -1 | 禁止操作 |
| 普通用户 | 0 | 浏览、发布、互动 |
| 管理员 | 1 | + 删除帖子 + 封禁用户 + 举报管理 |
| 超级管理员 | 2 | + 编辑任何帖子 + 提升/取消管理员 |

## API 接口

小程序连接 42 个后端接口，覆盖 12 个模块：

| 模块 | 接口数 | 示例 |
|------|:------:|------|
| 用户 | 8 | 登录、注册、查询、封禁 |
| 帖子 | 5 | 发布、查询、更新、删除 |
| 评论 | 3 | 添加、删除、获取 |
| 点赞 | 2 | 点赞、取消 |
| 收藏 | 3 | 收藏、取消、我的收藏 |
| 任务 | 6 | 发布、查询、申请管理 |
| 任务申请 | 3 | 申请、查看、删除 |
| 活动 | 5 | 发布、查询、更新 |
| 通知 | 4 | 列表、已读、未读数 |
| 积分 | 2 | 总积分、记录 |
| 举报 | 3 | 提交、列表、处理 |

## 快速开始

### 环境要求

- Node.js 18+
- npm 9+
- 微信开发者工具

### 安装依赖

```bash
cd miniprogram
npm install
```

### 编译运行

```bash
# 开发模式 (监听文件变化)
npm run dev:mp-weixin

# 生产构建
npm run build:mp-weixin
```

### 微信开发者工具

1. 打开微信开发者工具
2. 导入项目，选择 `dist/build/mp-weixin/` 目录
3. 填写 AppID (或使用测试号)
4. 在「详情 → 本地设置」中勾选「不校验合法域名」

### 配置后端地址

编辑 `src/utils/request.js`：

```js
const BASE_URL = 'http://你的服务器IP:8088'
```

> 注意：小程序中不能使用 `localhost`，需要使用电脑的局域网 IP

### 准备 TabBar 图标

在 `src/static/` 目录下放置以下图标文件 (推荐 81×81px PNG)：

- `tab-home.png` / `tab-home-active.png`
- `tab-post.png` / `tab-post-active.png`
- `tab-task.png` / `tab-task-active.png`
- `tab-user.png` / `tab-user-active.png`

## 测试

详细的测试手册请参考 [TESTING.md](./TESTING.md)，包含：

- 75 项功能测试用例
- 11 个功能模块覆盖
- 4 级权限测试矩阵
- 42 个 API 接口验证
- UI 验证检查点
- 常见问题排查

## 页面预览

| 页面 | 描述 |
|------|------|
| 登录 | 深色渐变背景 + 玻璃态表单 + 金色按钮 |
| 首页 | 数据统计 + 快捷操作 + 管理面板 |
| 帖子列表 | 搜索栏 + 帖子卡片 |
| 帖子详情 | 沉浸式头部 + 互动栏 + 评论区 |
| 任务列表 | 状态标签 + 积分徽章 |
| 个人中心 | 金色头像光环 + 功能菜单 |

## 构建产物

```
dist/build/mp-weixin/
├── app.js              # 应用逻辑
├── app.json            # 应用配置
├── app.wxss            # 全局样式
├── pages/              # 页面编译产物
├── components/         # 组件编译产物
├── static/             # 静态资源
└── project.config.json # 项目配置
```

## 注意事项

1. **域名配置**：正式版需要在小程序后台配置合法域名
2. **HTTPS**：生产环境要求 HTTPS 接口
3. **AppID**：`manifest.json` 中需要填写真实 AppID
4. **图标文件**：TabBar 图标需要替换为真实 PNG 文件
5. **编译缓存**：如遇问题，尝试清除编译缓存重新构建
