import request from './index'

/**
 * 获取消息列表
 */
export const getMessageList = (params) => {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

/**
 * 获取未读消息数量
 */
export const getUnreadCount = (userId) => {
  return request({
    url: '/message/unread-count',
    method: 'get',
    params: { userId }
  })
}

/**
 * 标记消息为已读
 */
export const markAsRead = (id) => {
  return request({
    url: `/message/${id}/read`,
    method: 'put'
  })
}

/**
 * 批量标记消息为已读
 */
export const markAllAsRead = (userId) => {
  return request({
    url: '/message/read-all',
    method: 'put',
    params: { userId }
  })
}

/**
 * 删除消息
 */
export const deleteMessage = (id) => {
  return request({
    url: `/message/${id}`,
    method: 'delete'
  })
}
