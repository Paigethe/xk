import request from './index'

/**
 * 获取个性化推荐（混合推荐策略）
 * 50% 基于用户协同过滤 + 30% 基于物品协同过滤 + 20% 热门推荐
 */
export const getPersonalizedRecommendations = (params) => {
  return request({
    url: '/recommendation/personalized',
    method: 'get',
    params
  })
}

/**
 * 获取热门推荐
 * 基于浏览量、点赞量、评论量综合计算
 */
export const getHotRecommendations = (params) => {
  return request({
    url: '/recommendation/hot',
    method: 'get',
    params
  })
}

/**
 * 基于用户的协同过滤推荐
 */
export const getUserBasedRecommendations = (params) => {
  return request({
    url: '/recommendation/user-cf',
    method: 'get',
    params
  })
}

/**
 * 基于物品的协同过滤推荐
 */
export const getItemBasedRecommendations = (params) => {
  return request({
    url: '/recommendation/item-cf',
    method: 'get',
    params
  })
}

/**
 * 清除用户推荐缓存
 */
export const clearRecommendCache = () => {
  return request({
    url: '/recommendation/clear-cache',
    method: 'post'
  })
}
