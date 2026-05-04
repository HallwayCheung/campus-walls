<p align="center">
  <h1 align="center">Campus Walls — Frontend</h1>
  <p align="center">校园墙 Web 管理端</p>
  <p align="center">
    <img src="https://img.shields.io/badge/Vue-3.4-blue" />
    <img src="https://img.shields.io/badge/Element%20Plus-2.7-cyan" />
    <img src="https://img.shields.io/badge/Vite-5.4-purple" />
    <img src="https://img.shields.io/badge/Pinia-2.1-yellow" />
    <img src="https://img.shields.io/badge/Axios-1.7-green" />
  </p>
</p>

---

## 概述

Campus Walls Web 管理端是基于 Vue 3 + Element Plus 构建的后台管理系统，为管理员和超级管理员提供用户管理、内容审核、举报处理等功能。采用现代化的前端工程化方案，支持响应式布局和深色/浅色主题切换。

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.4+ | 核心框架 (Composition API) |
| Vue Router | 4.3+ | 路由管理 |
| Pinia | 2.1+ | 状态管理 |
| Element Plus | 2.7+ | UI 组件库 |
| Vite | 5.4+ | 构建工具 |
| Axios | 1.7+ | HTTP 客户端 |
| Sass | 1.77+ | CSS 预处理 |

## 目录结构

```
frontend/
├── src/
│   ├── api/                   # API 接口定义
│   │   └── index.js           # 统一导出所有接口
│   ├── views/                 # 页面组件
│   │   ├── Dashboard.vue      # 仪表盘
│   │   ├── Login.vue          # 登录页
│   │   ├── Register.vue       # 注册页
│   │   ├── forum/             # 论坛模块
│   │   │   ├── PostList.vue   # 帖子列表
│   │   │   ├── PostDetail.vue # 帖子详情
│   │   │   └── PostForm.vue   # 发布/编辑帖子
│   │   ├── task/              # 任务模块
│   │   │   ├── TaskList.vue   # 任务列表
│   │   │   ├── TaskDetail.vue # 任务详情
│   │   │   └── TaskForm.vue   # 发布任务
│   │   ├── events/            # 活动模块
│   │   │   ├── EventList.vue  # 活动列表
│   │   │   └── EventDetail.vue# 活动详情
│   │   └── profile/           # 个人中心
│   │       ├── UserProfile.vue# 用户信息
│   │       ├── Collections.vue# 我的收藏
│   │       ├── Notifications.vue# 消息通知
│   │       ├── Points.vue     # 我的积分
│   │       └── UserManage.vue # 用户管理
│   ├── router/                # 路由配置
│   │   └── index.js           # 路由定义 + 导航守卫
│   ├── stores/                # Pinia 状态
│   │   └── user.js            # 用户状态管理
│   ├── layouts/               # 布局组件
│   │   └── MainLayout.vue     # 主布局 (侧边栏 + 顶栏)
│   ├── components/            # 公共组件
│   ├── utils/                 # 工具函数
│   │   ├── request.js         # Axios 封装
│   │   ├── storage.js         # 本地存储
│   │   └── permission.js      # 权限判断工具
│   ├── assets/                # 静态资源
│   │   └── css/
│   │       └── global.css     # 全局样式 + 设计变量
│   ├── App.vue                # 根组件
│   └── main.js                # 入口文件
├── index.html                 # HTML 模板
├── vite.config.js             # Vite 配置
├── package.json               # 依赖配置
└── README.md                  # 本文件
```

## 设计系统

### 配色方案

采用深靛蓝 + 香槟金配色，兼顾专业感与高级感：

```css
:root {
  --color-primary: #4f46e5;        /* 主色 — 靛蓝 */
  --color-primary-light: #818cf8;   /* 主色浅 */
  --color-primary-dark: #4338ca;    /* 主色深 */
  --color-accent: #0d9488;          /* 强调色 — 青绿 */
  --color-bg-page: #f9fafb;         /* 页面背景 */
  --color-bg-sidebar: #0c0a1d;      /* 侧边栏深色 */
  --color-text-primary: #111827;    /* 主要文字 */
  --color-text-secondary: #6b7280;  /* 次要文字 */
}
```

### 组件风格

- **卡片**：圆角 12px，柔和阴影，悬停浮起效果
- **按钮**：渐变背景，圆角全，按压缩放反馈
- **标签**：圆角药丸形状，语义化配色
- **表格**：斑马纹，hover 高亮
- **表单**：Element Plus 默认风格 + 自定义变量覆盖

## 核心功能

### 仪表盘
- 用户信息展示（角色标签、积分、通知数）
- 数据统计概览
- 快捷操作入口
- 管理面板（管理员/超级管理员可见）

### 帖子管理
- 帖子列表（分页、搜索）
- 帖子详情（内容、评论、点赞、收藏）
- 发布/编辑帖子（JSON 标签选择）
- 权限控制：超管可编辑任何帖子，管理员可删除任何帖子

### 任务管理
- 任务列表（状态筛选、搜索）
- 任务详情（申请列表、状态流转）
- 发布任务（积分设定）

### 用户管理
- 用户搜索（按 ID 查询）
- 封禁/解封用户（管理员权限）
- 提升/取消管理员（超级管理员权限）

### 举报管理
- 举报列表（待处理/已通过/已驳回）
- 处理举报（通过/驳回）

## 权限控制

前端通过路由守卫 + 权限工具函数实现：

```js
// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!userStore.token && to.path !== '/login') {
    next('/login')
  } else if (to.meta.admin && !userStore.userIsAdmin) {
    next('/dashboard')
  } else {
    next()
  }
})

// 权限判断
import { canEditPost, canDeletePost, canBanUser } from '@/utils/permission'

const canEdit = canEditPost(userStore.role, post.userId, userStore.userId)
```

## 快速开始

### 环境要求

- Node.js 18+
- npm 9+ 或 yarn 1.22+

### 安装依赖

```bash
cd frontend
npm install
```

### 开发模式

```bash
npm run dev
```

访问 `http://localhost:5173`

### 生产构建

```bash
npm run build
```

构建产物输出到 `dist/` 目录

### 配置后端地址

编辑 `vite.config.js` 中的代理配置：

```js
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8088',
        changeOrigin: true,
      }
    }
  }
})
```

## 页面路由

| 路径 | 页面 | 权限 |
|------|------|------|
| `/login` | 登录 | 公开 |
| `/register` | 注册 | 公开 |
| `/dashboard` | 仪表盘 | 登录用户 |
| `/forum` | 帖子列表 | 登录用户 |
| `/forum/:id` | 帖子详情 | 登录用户 |
| `/forum/create` | 发布帖子 | 登录用户 |
| `/forum/:id/edit` | 编辑帖子 | 超管 / 帖子作者 |
| `/tasks` | 任务列表 | 登录用户 |
| `/tasks/:id` | 任务详情 | 登录用户 |
| `/tasks/create` | 发布任务 | 登录用户 |
| `/events` | 活动列表 | 登录用户 |
| `/events/:id` | 活动详情 | 登录用户 |
| `/profile` | 个人中心 | 登录用户 |
| `/profile/collections` | 我的收藏 | 登录用户 |
| `/profile/notifications` | 消息通知 | 登录用户 |
| `/profile/points` | 我的积分 | 登录用户 |
| `/users` | 用户管理 | 登录用户 |
| `/users/:id` | 用户详情 | 管理员+ |

## 状态管理

使用 Pinia 管理用户状态：

```js
// stores/user.js
export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userInfo: null,
  }),
  getters: {
    role: (state) => state.userInfo?.role ?? 0,
    userIsAdmin: (state) => state.userInfo?.role >= 1,
    userIsSuperAdmin: (state) => state.userInfo?.role >= 2,
    userIsBanned: (state) => state.userInfo?.role === -1,
  }
})
```

## API 封装

基于 Axios 的统一请求封装：

```js
// utils/request.js
const service = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 请求拦截器 — 注入 Token
service.interceptors.request.use(config => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 响应拦截器 — 统一错误处理
service.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      removeToken()
      router.push('/login')
    }
    return Promise.reject(error)
  }
)
```
