import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminMessagesApi = (params) => {
  return http.get('/admin/messages', { params })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const deleteAdminMessageApi = (id) => {
  return http.delete(`/admin/messages/${id}`)
}
