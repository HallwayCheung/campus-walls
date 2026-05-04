import { get, post, del } from '../utils/request'

// 用户
export const userApi = {
  register: (data) => post('/users/register', data),
  login: (data) => post('/users/login', data),
  logout: () => post('/users/logout'),
  getUser: (targetUserId) => get('/users/getUser', { targetUserId }),
  banUser: (targetUserId) => post('/users/banUser?targetUserId=' + targetUserId),
  unbanUser: (targetUserId) => post('/users/unbanUser?targetUserId=' + targetUserId),
  promoteToAdmin: (targetUserId) => post('/users/promoteToAdmin?targetUserId=' + targetUserId),
  demoteAdmin: (targetUserId) => post('/users/demoteAdmin?targetUserId=' + targetUserId),
}

// 帖子
export const postsApi = {
  addNewPost: (data) => post('/posts/addNewPost', data),
  getOnePost: (id) => get('/posts/getOnePost', { id }),
  removePost: (id) => post('/posts/removePost?id=' + id),
  updatePosts: (data) => post('/posts/updatePosts', data),
  selectPagePosts: (data) => post('/posts/selectPagePosts', data),
}

// 评论
export const commentsApi = {
  addComment: (data) => post('/comments/addComment', data),
  deleteComment: (commentId) => post('/comments/deleteComment?commentId=' + commentId),
  getComments: (postId) => get('/comments/getComments', { postId }),
}

// 点赞
export const likesApi = {
  like: (postId) => post('/likes/like?postId=' + postId),
  unlike: (postId) => post('/likes/unlike?postId=' + postId),
}

// 收藏
export const collectsApi = {
  add: (postId) => post('/collects/add?postId=' + postId),
  cancel: (postId) => post('/collects/cancel?postId=' + postId),
  myCollections: (data) => post('/collects/myCollections', data),
}

// 任务
export const tasksApi = {
  addNewTask: (data) => post('/tasks/addNewTask', data),
  getOneTask: (id) => get('/tasks/getOneTask', { id }),
  selectPageTask: (data) => post('/tasks/selectPageTask', data),
  manageApplication: (applicationId, action) => post('/tasks/manageApplication?applicationId=' + applicationId + '&action=' + action),
  markComplete: (taskId) => post('/tasks/markComplete?taskId=' + taskId),
  cancelTask: (taskId) => post('/tasks/cancelTask?taskId=' + taskId),
}

// 任务申请
export const taskAppApi = {
  apply: (data) => post('/task-applications/apply', data),
  viewApplications: (taskId) => get('/task-applications/viewApplications', { taskId }),
  deleteApplication: (applicationId) => del('/task-applications/deleteApplication', { applicationId }),
}

// 任务评分
export const taskRatingApi = {
  add: (data) => post('/task-ratings/add', data),
  getByTask: (taskId) => get('/task-ratings/task', { taskId }),
  getAverage: (userId) => get('/task-ratings/average', { userId }),
}

// 活动
export const eventsApi = {
  addEvent: (data) => post('/events/addEvent', data),
  getEvent: (eventId) => get('/events/getEvent', { eventId }),
  updateEvent: (data) => post('/events/updateEvent', data),
  deleteEvent: (eventId) => post('/events/deleteEvent?eventId=' + eventId),
  selectPageEvents: (data) => post('/events/selectPageEvents', data),
}

// 通知
export const notificationsApi = {
  list: (data) => post('/notifications/list', data),
  read: (id) => post('/notifications/read?id=' + id),
  readAll: () => post('/notifications/readAll'),
  unreadCount: () => get('/notifications/unreadCount'),
}

// 积分
export const pointsApi = {
  total: () => get('/points/total'),
  records: (data) => post('/points/records', data),
}

// 举报
export const reportsApi = {
  submit: (data) => post('/reports/submit', data),
  list: (data) => post('/reports/list', data),
  handle: (reportId, status) => post('/reports/handle?reportId=' + reportId + '&status=' + status),
}
