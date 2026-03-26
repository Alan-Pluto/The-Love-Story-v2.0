import http from '../http'

/**
 * 文件总结：
 * AI性格配置后台接口封装。
 */
export const getAdminAiPersonalitiesApi = (params) => {
  return http.get('/admin/ai/personalities', { params })
}

export const createAdminAiPersonalityApi = (data) => {
  return http.post('/admin/ai/personalities', data)
}

export const updateAdminAiPersonalityApi = (id, data) => {
  return http.put(`/admin/ai/personalities/${id}`, data)
}

export const deleteAdminAiPersonalityApi = (id) => {
  return http.delete(`/admin/ai/personalities/${id}`)
}
