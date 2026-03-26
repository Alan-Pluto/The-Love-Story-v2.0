import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const uploadAdminImageApi = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/admin/upload/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const uploadAdminFileApi = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/admin/upload/file', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
