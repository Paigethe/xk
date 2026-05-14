import request from './index'

/**
 * 获取文学作品列表
 */
export const getLiteratureList = (params) => {
  return request({
    url: '/literature/list',
    method: 'get',
    params
  })
}

/**
 * 获取作品详情
 */
export const getLiteratureDetail = (id) => {
  return request({
    url: `/literature/${id}`,
    method: 'get'
  })
}

/**
 * 保存作品
 */
export const saveLiterature = (data) => {
  return request({
    url: '/literature/save',
    method: 'post',
    data
  })
}

/**
 * 删除作品
 */
export const deleteLiterature = (id) => {
  return request({
    url: `/literature/${id}`,
    method: 'delete'
  })
}

/**
 * 获取我的作品列表
 */
export const getMyLiteratureList = (params) => {
  return request({
    url: '/literature/my',
    method: 'get',
    params
  })
}

/**
 * 点赞作品
 */
export const likeLiterature = (id) => {
  return request({
    url: `/literature/${id}/like`,
    method: 'post'
  })
}

/**
 * 取消点赞作品
 */
export const unlikeLiterature = (id) => {
  return request({
    url: `/literature/${id}/like`,
    method: 'delete'
  })
}

/**
 * 获取评论列表
 */
export const getCommentList = (params) => {
  return request({
    url: '/comment/list',
    method: 'get',
    params
  })
}

/**
 * 添加评论
 */
export const addComment = (data) => {
  return request({
    url: '/comment/add',
    method: 'post',
    data
  })
}

/**
 * 删除评论
 */
export const deleteComment = (id, userId) => {
  return request({
    url: `/comment/${id}`,
    method: 'delete',
    params: { userId }
  })
}
