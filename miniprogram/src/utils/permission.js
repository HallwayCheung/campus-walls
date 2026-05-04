export const ROLES = {
  BANNED: -1,
  USER: 0,
  ADMIN: 1,
  SUPER_ADMIN: 2,
}

export const ROLE_LABELS = {
  '-1': { text: '已封禁', type: 'danger' },
  '0':  { text: '普通用户', type: 'info' },
  '1':  { text: '管理员', type: 'warning' },
  '2':  { text: '超级管理员', type: 'success' },
}

export function getRoleInfo(role) {
  return ROLE_LABELS[String(role)] || ROLE_LABELS['0']
}

export function hasRole(userRole, requiredRole) {
  if (userRole == null) return false
  return userRole >= requiredRole
}

export function isBanned(userRole) {
  return userRole === ROLES.BANNED
}

export function isAdmin(userRole) {
  return hasRole(userRole, ROLES.ADMIN)
}

export function isSuperAdmin(userRole) {
  return hasRole(userRole, ROLES.SUPER_ADMIN)
}

export function canEditPost(userRole, postUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isSuperAdmin(userRole)) return true
  return postUserId === currentUserId
}

export function canDeletePost(userRole, postUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isAdmin(userRole)) return true
  return postUserId === currentUserId
}

export function canDeleteComment(userRole, commentUserId, currentUserId) {
  if (isBanned(userRole)) return false
  if (isAdmin(userRole)) return true
  return commentUserId === currentUserId
}

export function canBanUser(userRole) {
  return isAdmin(userRole)
}

export function canPromoteAdmin(userRole) {
  return isSuperAdmin(userRole)
}
