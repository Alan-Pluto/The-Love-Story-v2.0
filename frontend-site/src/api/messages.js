import http from './http'
import { cachedGet, clearCachedRequest } from './requestCache'

const SITE_MESSAGE_TTL_MS = 20 * 1000

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteMessagesApi = (params = {}, { force = false } = {}) => {
  const page = Number(params.page) || 1
  const pageSize = Number(params.pageSize) || 10
  return cachedGet({
    key: `site:messages:list:${page}:${pageSize}`,
    ttlMs: SITE_MESSAGE_TTL_MS,
    request: () => http.get('/site/messages', { params: { page, pageSize } }),
    force,
    persist: false
  })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const createSiteMessageApi = async (payload) => {
  const result = await http.post('/site/messages', payload)
  clearCachedRequest('site:messages:list:')
  return result
}
