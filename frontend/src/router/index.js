import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import { isAdmin } from '../utils/permission'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台', icon: 'Monitor' } },
      { path: 'posts', name: 'Posts', component: () => import('../views/forum/PostList.vue'), meta: { title: '帖子管理', icon: 'ChatDotRound' } },
      { path: 'posts/create', name: 'PostCreate', component: () => import('../views/forum/PostForm.vue'), meta: { title: '发布帖子' }, hidden: true },
      { path: 'posts/:id', name: 'PostDetail', component: () => import('../views/forum/PostDetail.vue'), meta: { title: '帖子详情' }, hidden: true },
      { path: 'posts/:id/edit', name: 'PostEdit', component: () => import('../views/forum/PostForm.vue'), meta: { title: '编辑帖子' }, hidden: true },
      { path: 'tasks', name: 'Tasks', component: () => import('../views/tasks/TaskList.vue'), meta: { title: '任务大厅', icon: 'List' } },
      { path: 'tasks/create', name: 'TaskCreate', component: () => import('../views/tasks/TaskForm.vue'), meta: { title: '发布任务' }, hidden: true },
      { path: 'tasks/:id', name: 'TaskDetail', component: () => import('../views/tasks/TaskDetail.vue'), meta: { title: '任务详情' }, hidden: true },
      { path: 'events', name: 'Events', component: () => import('../views/events/EventList.vue'), meta: { title: '校园活动', icon: 'Calendar' } },
      { path: 'events/:id', name: 'EventDetail', component: () => import('../views/events/EventDetail.vue'), meta: { title: '活动详情' }, hidden: true },
      { path: 'collections', name: 'Collections', component: () => import('../views/forum/CollectionList.vue'), meta: { title: '我的收藏', icon: 'Star' } },
      { path: 'notifications', name: 'Notifications', component: () => import('../views/notifications/NotificationList.vue'), meta: { title: '消息通知', icon: 'Bell' } },
      { path: 'points', name: 'Points', component: () => import('../views/points/PointsView.vue'), meta: { title: '我的积分', icon: 'Coin' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/profile/UserProfile.vue'), meta: { title: '个人中心', icon: 'User' } },
      // 管理员路由
      { path: 'reports', name: 'Reports', component: () => import('../views/reports/ReportList.vue'), meta: { title: '举报管理', icon: 'WarningFilled', admin: true } },
      { path: 'users', name: 'Users', component: () => import('../views/profile/UserManage.vue'), meta: { title: '查找用户', icon: 'Search' } },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 公开页面直接放行
  if (to.meta.public) {
    if (userStore.token && (to.path === '/login' || to.path === '/register')) {
      next('/')
    } else {
      next()
    }
    return
  }

  // 未登录重定向到登录页
  if (!userStore.token) {
    next('/login')
    return
  }

  // 封禁用户禁止访问
  if (userStore.userIsBanned) {
    next('/login')
    return
  }

  // 管理员页面权限检查
  if (to.meta.admin && !isAdmin(userStore.role)) {
    next('/dashboard')
    return
  }

  next()
})

export default router
