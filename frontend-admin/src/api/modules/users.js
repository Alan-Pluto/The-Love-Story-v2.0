import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminUsersApi = (params) => {
  return http.get('/admin/users', { params })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const createAdminUserApi = (payload) => {
  return http.post('/admin/users', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateAdminUserApi = (id, payload) => {
  return http.put(`/admin/users/${id}`, payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const deleteAdminUserApi = (id) => {
  return http.delete(`/admin/users/${id}`)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getAdminUserStatsApi = () => {
  return http.get('/admin/users/stats')
}

/**
 * 发送新建情侣账号所需的邮箱验证码。
 */
export const sendAdminUserEmailCodeApi = (payload) => {
  return http.post('/admin/users/email-code/send', payload, { timeout: 30000 })
}

/**
 * 获取管理员SMTP配置。
 */
export const getAdminSmtpConfigApi = () => {
  return http.get('/admin/users/smtp-config')
}

/**
 * 更新管理员SMTP配置。
 */
export const updateAdminSmtpConfigApi = (payload) => {
  return http.put('/admin/users/smtp-config', payload)
}
