import request from './index'

/**
 * 获取头像列表
 */
export const getAvatarList = () => {
  return request({
    url: '/avatar/list',
    method: 'get'
  })
}

/**
 * 获取默认头像
 */
export const getDefaultAvatar = () => {
  return request({
    url: '/avatar/default',
    method: 'get'
  })
}
