import http from '../http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteConfigApi = () => {
  return http.get('/admin/config/site')
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const updateSiteConfigApi = (payload) => {
  return http.put('/admin/config/site', payload)
}
