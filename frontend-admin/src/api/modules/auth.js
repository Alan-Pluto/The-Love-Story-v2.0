import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const loginApi = (payload) => {
  return http.post('/admin/auth/login', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getProfileApi = () => {
  return http.get('/admin/auth/profile')
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateProfileApi = (payload) => {
  return http.put('/admin/auth/profile', payload)
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updatePasswordApi = (payload) => {
  return http.put('/admin/auth/password', payload)
}
