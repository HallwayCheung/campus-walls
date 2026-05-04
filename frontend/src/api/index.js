import http from './http'

// 用户
export const userApi = {
  register: (data) => http.post('/users/register', data),
  login: (data) => http.post('/users/login', data),
  logout: () => http.post('/users/logout'),
  getUser: (targetUserId) => http.get('/users/getUser', { params: { targetUserId } }),
  banUser: (targetUserId) => http.post('/users/banUser', null, { params: { targetUserId } }),
  unbanUser: (targetUserId) => http.post('/users/unbanUser', null, { params: { targetUserId } }),
  promoteToAdmin: (targetUserId) => http.post('/users/promoteToAdmin', null, { params: { targetUserId } }),
  demoteAdmin: (targetUserId) => http.post('/users/demoteAdmin', null, { params: { targetUserId } }),
}

// 帖子
export const postsApi = {
  addNewPost: (data) => http.post('/posts/addNewPost', data),
  getOnePost: (id) => http.get('/posts/getOnePost', { params: { id } }),
  removePost: (id) => http.post('/posts/removePost', null, { params: { id } }),
  updatePosts: (data) => http.post('/posts/updatePosts', data),
  selectPagePosts: (data) => http.post('/posts/selectPagePosts', data),
}

// 评论
export const commentsApi = {
  addComment: (data) => http.post('/comments/addComment', data),
  deleteComment: (commentId) => http.post('/comments/deleteComment', null, { params: { commentId } }),
  getComments: (postId) => http.get('/comments/getComments', { params: { postId } }),
}

// 点赞
export const likesApi = {
  like: (postId) => http.post('/likes/like', null, { params: { postId } }),
  unlike: (postId) => http.post('/likes/unlike', null, { params: { postId } }),
}

// 收藏
export const collectsApi = {
  add: (postId) => http.post('/collects/add', null, { params: { postId } }),
  cancel: (postId) => http.post('/collects/cancel', null, { params: { postId } }),
  myCollections: (data) => http.post('/collects/myCollections', data),
}

// 任务
export const tasksApi = {
  addNewTask: (data) => http.post('/tasks/addNewTask', data),
  getOneTask: (id) => http.get('/tasks/getOneTask', { params: { id } }),
  selectPageTask: (data) => http.post('/tasks/selectPageTask', data),
  manageApplication: (applicationId, action) => http.post('/tasks/manageApplication', null, { params: { applicationId, action } }),
  markComplete: (taskId) => http.post('/tasks/markComplete', null, { params: { taskId } }),
  cancelTask: (taskId) => http.post('/tasks/cancelTask', null, { params: { taskId } }),
}

// 任务申请
export const taskAppApi = {
  apply: (data) => http.post('/task-applications/apply', data),
  viewApplications: (taskId) => http.get('/task-applications/viewApplications', { params: { taskId } }),
  deleteApplication: (applicationId) => http.delete('/task-applications/deleteApplication', { params: { applicationId } }),
}

// 任务评分
export const taskRatingApi = {
  add: (data) => http.post('/task-ratings/add', data),
  getByTask: (taskId) => http.get('/task-ratings/task', { params: { taskId } }),
  getAverage: (userId) => http.get('/task-ratings/average', { params: { userId } }),
}

// 活动
export const eventsApi = {
  addEvent: (data) => http.post('/events/addEvent', data),
  getEvent: (eventId) => http.get('/events/getEvent', { params: { eventId } }),
  updateEvent: (data) => http.post('/events/updateEvent', data),
  deleteEvent: (eventId) => http.post('/events/deleteEvent', null, { params: { eventId } }),
  selectPageEvents: (data) => http.post('/events/selectPageEvents', data),
}

// 通知
export const notificationsApi = {
  list: (data) => http.post('/notifications/list', data),
  read: (id) => http.post('/notifications/read', null, { params: { id } }),
  readAll: () => http.post('/notifications/readAll'),
  unreadCount: () => http.get('/notifications/unreadCount'),
}

// 积分
export const pointsApi = {
  total: () => http.get('/points/total'),
  records: (data) => http.post('/points/records', data),
}

// 举报
export const reportsApi = {
  submit: (data) => http.post('/reports/submit', data),
  list: (data) => http.post('/reports/list', data),
  handle: (reportId, status) => http.post('/reports/handle', null, { params: { reportId, status } }),
}
