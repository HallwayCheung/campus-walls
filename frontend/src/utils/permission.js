/**
 * 权限工具 - 集中管理角色权限
 *
 * 角色值:
 *   -1 = 封禁用户
 *    0 = 普通用户
 *    1 = 管理员
 *    2 = 超级管理员
 */

export const ROLES = {
  BANNED: -1,
  USER: 0,
  ADMIN: 1,
  SUPER_ADMIN: 2,
}

export const ROLE_LABELS = {
  '-1': { text: '已封禁', type: 'danger', icon: 'CircleCloseFilled' },
  '0':  { text: '普通用户', type: 'info', icon: 'User' },
  '1':  { text: '管理员', type: 'warning', icon: 'Stamp' },
  '2':  { text: '超级管理员', type: 'success', icon: 'Stamp' },
}

/**
 * 获取角色显示信息
 */
export function getRoleInfo(role) {
  return ROLE_LABELS[String(role)] || ROLE_LABELS['0']
}

/**
 * 检查用户是否拥有至少指定角色
 */
export function hasRole(userRole, requiredRole) {
  if (userRole == null) return false
  return userRole >= requiredRole
}

/**
 * 检查用户是否被封禁
 */
export function isBanned(userRole) {
  return userRole === ROLES.BANNED
}

/**
 * 检查用户是否为管理员（一级及以上）
 */
export function isAdmin(userRole) {
  return hasRole(userRole, ROLES.ADMIN)
}

/**
 * 检查用户是否为超级管理员
 */
export function isSuperAdmin(userRole) {
  return hasRole(userRole, ROLES.SUPER_ADMIN)
}

/* ===== 帖子权限 ===== */

/**
 * 是否可以编辑帖子 — 超级管理员可编辑任何帖子，其他人只能编辑自己的
 */
export function canEditPost(userRole, postUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isSuperAdmin(userRole)) return true
  return postUserId === currentUserId
}

/**
 * 是否可以删除帖子 — 管理员及以上可删除任何帖子
 */
export function canDeletePost(userRole, postUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isAdmin(userRole)) return true
  return postUserId === currentUserId
}

/* ===== 评论权限 ===== */

/**
 * 是否可以删除评论 — 管理员及以上可删除任何评论
 */
export function canDeleteComment(userRole, commentUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isAdmin(userRole)) return true
  return commentUserId === currentUserId
}

/* ===== 用户管理权限 ===== */

/**
 * 是否可以封禁/解封用户 — 管理员及以上
 */
export function canBanUser(userRole) {
  return isAdmin(userRole)
}

/**
 * 是否可以提升/取消管理员 — 仅超级管理员
 */
export function canPromoteAdmin(userRole) {
  return isSuperAdmin(userRole)
}

/**
 * 权限检查集合 — 用于 v-if 控制 UI 元素
 */
export function usePermissions(userInfo) {
  const role = () => userInfo?.value?.role ?? -999
  const id = () => userInfo?.value?.id

  return {
    canViewPosts: () => !isBanned(role()),
    canCreatePost: () => !isBanned(role()),
    canEditPost: (post) => canEditPost(role(), post?.userId, id()),
    canDeletePost: (post) => canDeletePost(role(), post?.userId, id()),
    canCreateTask: () => !isBanned(role()),
    canApplyTask: (task) => !isBanned(role()) && task?.userId !== id(),
    canManageTask: (task) => {
      if (isBanned(role())) return false
      if (isAdmin(role())) return true
      return task?.userId === id()
    },
    canDeleteComment: (comment) => canDeleteComment(role(), comment?.userId, id()),
    canCreateEvent: () => isAdmin(role()),
    canEditEvent: (event) => isAdmin(role()) && event?.userId === id(),
    canDeleteEvent: () => isAdmin(role()),
    canManageUsers: () => isAdmin(role()),
    canViewReports: () => isAdmin(role()),
    canBanUser: () => canBanUser(role()),
    canPromoteUser: () => canPromoteAdmin(role()),
    isBanned: () => isBanned(role()),
    isAdmin: () => isAdmin(role()),
    isSuperAdmin: () => isSuperAdmin(role()),
  }
}
