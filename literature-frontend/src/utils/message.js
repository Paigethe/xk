import { ElMessage } from 'element-plus'

/**
 * 消息提示工具函数
 * 统一配置消息显示时长为2秒
 */
const message = {
  success(msg) {
    ElMessage({
      message: msg,
      type: 'success',
      duration: 2000
    })
  },

  error(msg) {
    ElMessage({
      message: msg,
      type: 'error',
      duration: 2000
    })
  },

  warning(msg) {
    ElMessage({
      message: msg,
      type: 'warning',
      duration: 2000
    })
  },

  info(msg) {
    ElMessage({
      message: msg,
      type: 'info',
      duration: 2000
    })
  }
}

export default message
