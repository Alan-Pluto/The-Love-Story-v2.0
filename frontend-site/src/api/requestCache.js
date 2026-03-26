const CACHE_PREFIX = 'love-story-api-cache:'

const memoryStore = new Map()
const pendingStore = new Map()

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const now = () => Date.now()
/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const toStorageKey = (key) => `${CACHE_PREFIX}${key}`

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const parsePayload = (raw) => {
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
const readLocal = (key) => {
  if (typeof window === 'undefined') {
    return null
  }
  const storageKey = toStorageKey(key)
  const parsed = parsePayload(window.localStorage.getItem(storageKey))
  if (!parsed) {
    window.localStorage.removeItem(storageKey)
    return null
  }
  return parsed
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
const writeLocal = (key, payload) => {
  if (typeof window === 'undefined') {
    return
  }
  window.localStorage.setItem(toStorageKey(key), JSON.stringify(payload))
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const clearCachedRequest = (prefix = '') => {
  for (const key of memoryStore.keys()) {
    if (!prefix || key.startsWith(prefix)) {
      memoryStore.delete(key)
    }
  }

  for (const key of pendingStore.keys()) {
    if (!prefix || key.startsWith(prefix)) {
      pendingStore.delete(key)
    }
  }

  if (typeof window === 'undefined') {
    return
  }

  const keysToRemove = []
  for (let i = 0; i < window.localStorage.length; i += 1) {
    const key = window.localStorage.key(i)
    if (!key || !key.startsWith(CACHE_PREFIX)) {
      continue
    }
    const businessKey = key.slice(CACHE_PREFIX.length)
    if (!prefix || businessKey.startsWith(prefix)) {
      keysToRemove.push(key)
    }
  }
  keysToRemove.forEach((key) => window.localStorage.removeItem(key))
}

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const cachedGet = async ({ key, ttlMs, request, force = false, persist = true }) => {
  if (!key || typeof request !== 'function' || !ttlMs || ttlMs <= 0) {
    return request()
  }

  if (!force) {
    const mem = memoryStore.get(key)
    if (mem && mem.expireAt > now()) {
      return mem.data
    }

    if (persist) {
      const local = readLocal(key)
      if (local) {
        memoryStore.set(key, local)
        return local.data
      }
    }
  }

  if (pendingStore.has(key)) {
    return pendingStore.get(key)
  }

  const pending = request()
    .then((data) => {
      const payload = {
        data,
        expireAt: now() + ttlMs
      }
      memoryStore.set(key, payload)
      if (persist) {
        writeLocal(key, payload)
      }
      return data
    })
    .finally(() => {
      pendingStore.delete(key)
    })

  pendingStore.set(key, pending)
  return pending
}
