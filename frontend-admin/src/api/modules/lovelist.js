import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminLovelistApi = (params) => {
  return http.get('/admin/lovelist', { params })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const createAdminLovelistApi = (payload) => {
  return http.post('/admin/lovelist', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateAdminLovelistApi = (id, payload) => {
  return http.put(`/admin/lovelist/${id}`, payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const deleteAdminLovelistApi = (id) => {
  return http.delete(`/admin/lovelist/${id}`)
}
