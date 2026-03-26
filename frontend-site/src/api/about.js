import http from './http'
import { cachedGet } from './requestCache'

const SITE_ABOUT_TTL_MS = 10 * 60 * 1000

export const getSiteAboutApi = ({ force = false } = {}) => cachedGet({
	key: 'site:about',
	ttlMs: SITE_ABOUT_TTL_MS,
	request: () => http.get('/site/about'),
	force
})
