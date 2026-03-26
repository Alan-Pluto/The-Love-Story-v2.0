import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminArticlesApi = (params) => {
  return http.get('/admin/articles', { params })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const createAdminArticleApi = (payload) => {
  return http.post('/admin/articles', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateAdminArticleApi = (id, payload) => {
  return http.put(`/admin/articles/${id}`, payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const deleteAdminArticleApi = (id) => {
  return http.delete(`/admin/articles/${id}`)
}
