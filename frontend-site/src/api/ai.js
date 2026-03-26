import http from './http'

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const chatSiteAiApi = (payload) => http.post('/site/ai/chat', payload)

/**
 * 方法说明：自动生成注释，请按业务补充具体含义。
 */
export const uploadSiteAiFileApi = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/site/ai/upload', formData)
}

/**
 * 方法说明：启动哄对象模拟器会话。
 */
export const startAiSimulatorSessionApi = (payload) => http.post('/site/ai/simulator/session/start', payload)

/**
 * 方法说明：发送模拟器单轮对话。
 */
export const chatAiSimulatorTurnApi = (payload) => http.post('/site/ai/simulator/session/turn', payload)

/**
 * 方法说明：查询模拟器会话快照。
 */
export const getAiSimulatorSessionApi = (sessionId) => http.get(`/site/ai/simulator/session/${sessionId}`)

/**
 * 方法说明：查询模拟器可选性格配置（支持按性别筛选）。
 */
export const getAiSimulatorPersonalitiesApi = (gender) => {
  const params = {}
  if (gender) {
    params.gender = gender
  }
  return http.get('/site/ai/simulator/session/personalities', { params })
}
