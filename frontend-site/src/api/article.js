import http from './http'
import { cachedGet } from './requestCache'

const SITE_ARTICLE_LIST_TTL_MS = 2 * 60 * 1000
const SITE_ARTICLE_DETAIL_TTL_MS = 5 * 60 * 1000

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteArticleApi = (params = {}, { force = false } = {}) => {
  const page = Number(params.page) || 1
  const pageSize = Number(params.pageSize) || 20
  return cachedGet({
    key: `site:articles:list:${page}:${pageSize}`,
    ttlMs: SITE_ARTICLE_LIST_TTL_MS,
    request: () => http.get('/site/articles', { params: { page, pageSize } }),
    force
  })
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteArticleDetailApi = (id, { force = false } = {}) => {
  const articleId = Number(id)
  return cachedGet({
    key: `site:articles:detail:${articleId}`,
    ttlMs: SITE_ARTICLE_DETAIL_TTL_MS,
    request: () => http.get(`/site/articles/${articleId}`),
    force
  })
}
