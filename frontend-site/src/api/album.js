import http from './http'
import { cachedGet } from './requestCache'

const SITE_ALBUM_TTL_MS = 2 * 60 * 1000

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteAlbumApi = (params = {}, { force = false } = {}) => {
  const page = Number(params.page) || 1
  const pageSize = Number(params.pageSize) || 12
  return cachedGet({
    key: `site:album:list:${page}:${pageSize}`,
    ttlMs: SITE_ALBUM_TTL_MS,
    request: () => http.get('/site/album', { params: { page, pageSize } }),
    force
  })
}
