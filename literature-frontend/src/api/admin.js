import request from './index'

// ========== 用户管理 ==========
export const adminListUsers = (params) =>
  request({ url: '/admin/users', method: 'get', params })

export const adminUpdateUserStatus = (id, status) =>
  request({ url: `/admin/users/${id}/status`, method: 'put', data: { status } })

export const adminUpdateUserRole = (id, role) =>
  request({ url: `/admin/users/${id}/role`, method: 'put', data: { role } })

export const adminResetPassword = (id) =>
  request({ url: `/admin/users/${id}/reset-password`, method: 'post' })

export const adminDeleteUser = (id) =>
  request({ url: `/admin/users/${id}`, method: 'delete' })

// ========== 作品管理 ==========
export const adminListLiteratures = (params) =>
  request({ url: '/admin/literatures', method: 'get', params })

export const adminAuditLiterature = (id, data) =>
  request({ url: `/admin/literatures/${id}/audit`, method: 'post', data })

export const adminDeleteLiterature = (id) =>
  request({ url: `/admin/literatures/${id}`, method: 'delete' })

// ========== 评论管理 ==========
export const adminListComments = (params) =>
  request({ url: '/admin/comments', method: 'get', params })

export const adminDeleteComment = (id) =>
  request({ url: `/admin/comments/${id}`, method: 'delete' })

// ========== 数据统计 ==========
export const adminOverview = () =>
  request({ url: '/admin/stats/overview', method: 'get' })

export const adminTrend = (dimension, days = 7) =>
  request({ url: '/admin/stats/trend', method: 'get', params: { dimension, days } })

export const adminTopLiteratures = (limit = 10) =>
  request({ url: '/admin/stats/top-literatures', method: 'get', params: { limit } })

// ========== 系统公告 ==========
export const adminPublishAnnouncement = (data) =>
  request({ url: '/admin/announcements', method: 'post', data })
