import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminAlbumApi = (params) => {
  return http.get('/admin/album', { params })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const createAdminAlbumApi = (payload) => {
  return http.post('/admin/album', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateAdminAlbumApi = (id, payload) => {
  return http.put(`/admin/album/${id}`, payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const deleteAdminAlbumApi = (id) => {
  return http.delete(`/admin/album/${id}`)
}
