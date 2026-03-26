import http from '../http'

export const getAdminSecurityEventsApi = (params) => {
  return http.get('/admin/security/events', { params })
}

export const getAdminSecurityAlertConfigApi = () => {
  return http.get('/admin/security/events/config')
}

export const updateAdminSecurityAlertConfigApi = (data) => {
  return http.put('/admin/security/events/config', data)
}
