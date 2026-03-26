import http from '../http'

export const getAdminAiScenesApi = (params) => {
  return http.get('/admin/ai/scenes', { params })
}

export const createAdminAiSceneApi = (data) => {
  return http.post('/admin/ai/scenes', data)
}

export const updateAdminAiSceneApi = (id, data) => {
  return http.put(`/admin/ai/scenes/${id}`, data)
}

export const deleteAdminAiSceneApi = (id) => {
  return http.delete(`/admin/ai/scenes/${id}`)
}
