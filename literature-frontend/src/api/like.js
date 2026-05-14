import request from './index'

/**
 * 点赞或取消点赞
 * @param {number} targetId - 目标ID（评论ID或作品ID）
 * @param {string} targetType - 目标类型（COMMENT-评论，LITERATURE-作品）
 */
export const toggleLike = (targetId, targetType) => {
  return request({
    url: `/like/${targetId}/${targetType}`,
    method: 'post'
  })
}

/**
 * 检查是否已点赞
 * @param {number} targetId - 目标ID
 * @param {string} targetType - 目标类型
 */
export const checkLike = (targetId, targetType) => {
  return request({
    url: `/like/check/${targetId}/${targetType}`,
    method: 'get'
  })
}

/**
 * 获取点赞数量
 * @param {number} targetId - 目标ID
 * @param {string} targetType - 目标类型
 */
export const getLikeCount = (targetId, targetType) => {
  return request({
    url: `/like/count/${targetId}/${targetType}`,
    method: 'get'
  })
}
