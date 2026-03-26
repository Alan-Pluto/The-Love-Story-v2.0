import http from './http'

const SITE_HOME_CACHE_KEY = 'love-story-site-home-cache-v1'
const SITE_HOME_CACHE_TTL_MS = 5 * 60 * 1000

let memoryCache = null
let pendingPromise = null

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const now = () => Date.now()

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const parseCache = (raw) => {
  if (!raw) {
    return null
  }
  try {
    const parsed = JSON.parse(raw)
    if (!parsed || typeof parsed !== 'object') {
      return null
    }
    if (!parsed.expireAt || parsed.expireAt <= now()) {
      return null
    }
    return parsed
  } catch {
    return null
  }
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const readLocalCache = () => {
  if (typeof window === 'undefined') {
    return null
  }
  const cached = parseCache(window.localStorage.getItem(SITE_HOME_CACHE_KEY))
  if (!cached) {
    window.localStorage.removeItem(SITE_HOME_CACHE_KEY)
    return null
  }
  return cached
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const writeLocalCache = (data) => {
  if (typeof window === 'undefined') {
    return
  }
  const payload = {
    data,
    expireAt: now() + SITE_HOME_CACHE_TTL_MS
  }
  window.localStorage.setItem(SITE_HOME_CACHE_KEY, JSON.stringify(payload))
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const clearSiteHomeCache = () => {
  memoryCache = null
  pendingPromise = null
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(SITE_HOME_CACHE_KEY)
  }
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const getSiteHomeApi = async ({ force = false } = {}) => {
  if (!force) {
    if (memoryCache && memoryCache.expireAt > now()) {
      return memoryCache.data
    }
    const localCache = readLocalCache()
    if (localCache) {
      memoryCache = localCache
      return localCache.data
    }
  }

  if (pendingPromise) {
    return pendingPromise
  }

  pendingPromise = http.get('/site/home')
    .then((data) => {
      memoryCache = {
        data,
        expireAt: now() + SITE_HOME_CACHE_TTL_MS
      }
      writeLocalCache(data)
      return data
    })
    .finally(() => {
      pendingPromise = null
    })

  return pendingPromise
}
