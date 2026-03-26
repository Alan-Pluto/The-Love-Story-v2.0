<template>
  <section class="robot-page">
    <div class="central central-800">
      <div class="title-row">
        <h4 class="text-ce robot-title">哄对象模拟器</h4>
        <button v-if="hasSession" class="gear-btn" type="button" title="重新配置" @click="openSetupModal">⚙</button>
      </div>

      <div class="chat-panel">
        <div v-if="hasSession" class="scene-card">
          <h5 class="scene-title">本局冲突场景：{{ sceneTitle }}</h5>
          <div class="hud-row">
            <span class="scene-status" :class="statusClass">{{ endingText }}</span>
            <span class="hud-pill">对象 {{ currentGenderLabel }}</span>
            <span class="hud-pill">性格 {{ currentPersonalityLabel }}</span>
            <span class="hud-pill">回合 {{ turn }}/{{ maxTurn }}</span>
            <div class="hud-meter-wrap">
              <div class="affinity-track">
                <div class="affinity-fill" :class="[affinityClass, { 'fill-pulse': showFillPulse }]" :style="{ width: `${affinityPercent}%` }" />
              </div>
            </div>
            <div class="hud-score-box">
              <span :key="scoreAnimTick" class="hud-score">{{ affinity }}</span>
              <Transition name="delta-float">
                <span v-if="showDeltaFloat" :key="deltaAnimTick" class="hud-delta-float" :class="deltaFloatClass">
                  {{ deltaFloatText }}
                </span>
              </Transition>
            </div>
          </div>
          <p class="scene-desc">{{ sceneDescription }}</p>
        </div>

        <div ref="chatBody" class="chat-body">
          <div v-if="!hasSession" class="empty-state">
            <p>请先完成配置后开始模拟。</p>
          </div>

          <div v-for="(msg, idx) in messages" :key="idx" class="msg-row" :class="msg.role">
            <div class="avatar">
              <img class="avatar-img" :src="msg.role === 'assistant' ? assistantAvatarUrl : userAvatarUrl" :alt="msg.role === 'assistant' ? 'assistant-avatar' : 'user-avatar'" />
            </div>
            <div class="msg-content">
              <div class="bubble">
                <p class="text">{{ msg.content }}</p>
              </div>
            </div>
          </div>

          <div v-if="loading" class="msg-row assistant">
            <div class="avatar">
              <img class="avatar-img" :src="assistantAvatarUrl" alt="assistant-avatar" />
            </div>
            <div class="msg-content">
              <div class="bubble typing-bubble">
                <p class="text">对方正在输入中</p>
                <span class="typing-dots" aria-hidden="true">
                  <i></i><i></i><i></i>
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="composer-box">
          <div v-if="status === 'FINISHED'" class="finished-box">
            <p class="finished-tip">{{ endingText }}，本局已结束。</p>
            <div class="finished-actions">
              <button class="result-btn" type="button" @click="showResultModal = true">查看结局</button>
              <button class="restart-btn" type="button" :disabled="loading" @click="openSetupModal">再来一局</button>
            </div>
          </div>

          <div v-else class="input-box">
            <textarea
              ref="inputArea"
              v-model="inputText"
              class="msg-input"
              rows="1"
              :disabled="!canInput"
              placeholder="输入你要发送的话语，Enter 发送，Shift + Enter 换行"
              @input="adjustInputHeight"
              @keydown.enter.exact.prevent="sendMessage"
            />
            <button class="send-btn" type="button" :disabled="!canSend" @click="sendMessage">发送</button>
          </div>
        </div>
      </div>

      <Transition name="setup-pop">
        <div v-if="showSetupModal" class="setup-mask" @click="tryCloseSetupModal">
          <div class="setup-dialog" @click.stop>
            <div class="setup-head">
              <div class="setup-head-main">
                <p class="setup-kicker">LOVE SIMULATOR</p>
                <h5>请选择你的对象人设</h5>
              </div>
              <button v-if="canCloseModal" class="dialog-close" type="button" @click="showSetupModal = false">×</button>
            </div>

            <div class="setup-block">
              <p class="block-title">对象性别</p>
              <div class="gender-grid">
                <button
                  v-for="item in genderOptions"
                  :key="item.value"
                  type="button"
                  class="gender-card"
                  :class="{ active: selectedGender === item.value }"
                  @click="onSelectGender(item.value)"
                >
                  <img class="gender-avatar-img" :src="item.value === 'female' ? girlAvatarUrl : boyAvatarUrl" :alt="item.value === 'female' ? 'female-avatar' : 'male-avatar'" />
                  <span class="gender-text">{{ item.label }}</span>
                </button>
              </div>
            </div>

            <div class="setup-block">
              <p class="block-title">对象性格</p>
              <div class="personality-grid">
                <button
                  v-for="item in personalityOptions"
                  :key="item.value"
                  type="button"
                  class="personality-btn"
                  :class="{ active: selectedPersonality === item.value }"
                  @click="selectedPersonality = item.value"
                >
                  {{ item.label }}
                </button>
              </div>
              <div class="strategy-card">
                <p class="strategy-title">💡 攻略锦囊</p>
                <Transition name="hint-fade" mode="out-in">
                  <p :key="selectedPersonality" class="strategy-text">{{ personalityHint }}</p>
                </Transition>
              </div>
            </div>

            <div class="setup-actions">
              <p class="setup-tip">胜利目标：10轮内让对象好感度达到 100</p>
              <button class="start-btn" type="button" :disabled="loading || !canStart" @click="startSimulator">
                ⚡ {{ mode === 'setup' ? '开始模拟' : '重新开始' }}
              </button>
            </div>
        </div>
        </div>
      </Transition>

      <Transition name="result-pop">
        <div v-if="showResultModal" class="result-mask" @click="showResultModal = false">
          <div class="result-dialog" :class="resultDialogClass" @click.stop>
            <p class="result-tag">{{ resultTagline }}</p>
            <h5 class="result-title">{{ resultTitle }}</h5>
            <p class="result-desc">{{ resultDescription }}</p>
            <div class="result-affinity">
              <span>最终好感度</span>
              <strong>{{ affinity }}</strong>
            </div>
            <div class="result-actions">
              <button class="result-close-btn" type="button" @click="showResultModal = false">我知道了</button>
              <button class="result-restart-btn" type="button" :disabled="loading" @click="restartFromResult">再来一局</button>
            </div>
          </div>
        </div>
      </Transition>
    </div>
  </section>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { chatAiSimulatorTurnApi, getAiSimulatorPersonalitiesApi, getAiSimulatorSessionApi, startAiSimulatorSessionApi } from '../api/ai'
import { getSiteHomeApi } from '../api/home'

/**
 * 文件总结：
 * 哄对象模拟器页面，使用弹窗完成开局配置，开始后展示场景区和回合对话。
 */
const genderOptions = [
  { value: 'female', label: '女生' },
  { value: 'male', label: '男生' }
]

const personalityHintMap = {
  温柔敏感型: '先共情再解释，避免立刻讲道理，优先表达“我理解你为什么难受”。',
  理性慢热型: '给出清晰行动方案和时间点，比重复道歉更有效。',
  直球外放型: '回应要直接且真诚，不要绕圈，明确你的态度和改进。',
  独立要强型: '尊重边界与选择权，强调平等沟通而不是控制对方。',
  嘴硬心软型: '别和情绪硬碰硬，先稳住语气，再给出实际补偿行动。',
  回避冲突型: '减少压迫感，短句表达关心，并邀请对方慢慢说。',
  情绪外放型: '先接住情绪峰值，再逐步推进问题解决。',
  细节执着型: '复盘细节与承诺节点，给出可验证的后续安排。'
}

const SESSION_STORAGE_KEY = 'love-story:simulator:session-id'
const DEFAULT_PERSONALITY_OPTIONS = [
  { value: 1, label: '温柔敏感型', gender: 'female' },
  { value: 2, label: '理性慢热型', gender: 'female' },
  { value: 3, label: '直球外放型', gender: 'female' },
  { value: 4, label: '独立要强型', gender: 'female' },
  { value: 5, label: '嘴硬心软型', gender: 'male' },
  { value: 6, label: '回避冲突型', gender: 'male' },
  { value: 7, label: '情绪外放型', gender: 'male' },
  { value: 8, label: '细节执着型', gender: 'male' }
]

const mode = ref('setup')
const selectedGender = ref('female')
const selectedPersonality = ref(1)
const personalityProfiles = ref([...DEFAULT_PERSONALITY_OPTIONS])
const showSetupModal = ref(true)

const sessionId = ref('')
const sceneTitle = ref('')
const sceneDescription = ref('')
const turn = ref(0)
const maxTurn = ref(10)
const affinity = ref(0)
const status = ref('ONGOING')
const ending = ref('NONE')
const messages = ref([])

const inputText = ref('')
const loading = ref(false)
const chatBody = ref(null)
const inputArea = ref(null)
const scoreAnimTick = ref(0)
const deltaAnimTick = ref(0)
const showDeltaFloat = ref(false)
const deltaFloatText = ref('')
const deltaFloatClass = ref('up')
const showResultModal = ref(false)
const showFillPulse = ref(false)
const boyAvatarSource = ref('647159607')
const girlAvatarSource = ref('917640289')

let deltaFloatTimer = null
let fillPulseTimer = null

const personalityOptions = computed(() => personalityProfiles.value.filter((item) => item.gender === selectedGender.value))
const currentGenderLabel = computed(() => genderOptions.find((item) => item.value === selectedGender.value)?.label || '-')
const currentPersonality = computed(() => personalityOptions.value.find((item) => item.value === selectedPersonality.value))
const currentPersonalityLabel = computed(() => currentPersonality.value?.label || '-')
const personalityHint = computed(() => personalityHintMap[currentPersonality.value?.label] || '先表达理解，再给出具体且可执行的改进计划。')
const canStart = computed(() => Boolean(selectedGender.value && selectedPersonality.value !== null && selectedPersonality.value !== ''))
const canInput = computed(() => mode.value === 'playing' && status.value === 'ONGOING')
const canSend = computed(() => canInput.value && !loading.value && Boolean(inputText.value.trim()))
const hasSession = computed(() => Boolean(sessionId.value))
const canCloseModal = computed(() => hasSession.value)
const affinityPercent = computed(() => Math.min(100, Math.max(0, affinity.value)))
const oppositeGender = computed(() => selectedGender.value === 'female' ? 'male' : 'female')
const buildAvatarUrl = (source, fallbackQq) => {
  const raw = (source || '').trim()
  if (!raw) {
    return `https://q1.qlogo.cn/g?b=qq&nk=${fallbackQq}&s=100`
  }
  if (/^https?:\/\//i.test(raw) || raw.startsWith('/')) {
    return raw
  }
  return `https://q1.qlogo.cn/g?b=qq&nk=${raw}&s=100`
}

const boyAvatarUrl = computed(() => buildAvatarUrl(boyAvatarSource.value, '647159607'))
const girlAvatarUrl = computed(() => buildAvatarUrl(girlAvatarSource.value, '917640289'))
const assistantAvatarUrl = computed(() => selectedGender.value === 'female' ? girlAvatarUrl.value : boyAvatarUrl.value)
const userAvatarUrl = computed(() => oppositeGender.value === 'female' ? girlAvatarUrl.value : boyAvatarUrl.value)

const affinityClass = computed(() => {
  if (affinity.value >= 100) {
    return 'gold'
  }
  if (affinity.value >= 70) {
    return 'safe'
  }
  if (affinity.value >= 35) {
    return 'warn'
  }
  return 'danger'
})

const statusClass = computed(() => {
  if (ending.value === 'HAPPY') {
    return 'happy'
  }
  if (ending.value === 'BAD' || ending.value === 'TIMEOUT') {
    return 'bad'
  }
  return 'ongoing'
})

const endingText = computed(() => {
  if (ending.value === 'HAPPY') {
    return 'Happy Ending'
  }
  if (ending.value === 'BAD' || ending.value === 'TIMEOUT') {
    return 'Bad Ending'
  }
  return '进行中'
})

const isNearMissBadEnding = computed(() => ending.value !== 'HAPPY' && affinity.value >= 60)

const resultDialogClass = computed(() => {
  if (ending.value === 'HAPPY') {
    return 'is-happy'
  }
  if (isNearMissBadEnding.value) {
    return 'is-bad-near'
  }
  return 'is-bad-crash'
})

const resultTitle = computed(() => {
  if (ending.value === 'HAPPY') {
    return '恭喜你，成功哄好了 TA！'
  }
  if (isNearMissBadEnding.value) {
    return '就差一点点，心门快打开了'
  }
  return '彻底翻车，今晚先别硬聊了'
})

const resultTagline = computed(() => {
  if (ending.value === 'HAPPY') {
    return 'HE · 心动回温'
  }
  if (isNearMissBadEnding.value) {
    return 'BE · 差一点点'
  }
  return 'BE · 彻底翻车'
})

const resultDescription = computed(() => {
  if (ending.value === 'HAPPY') {
    return '你的回应让对方重新感受到被理解与被在乎，感情成功回暖。'
  }
  if (isNearMissBadEnding.value) {
    return '你已经非常接近和好线了，只差最后几句击中痛点。下一局稳住节奏，先共情再给行动承诺，极有机会冲到 100。'
  }
  return '情绪雷区被连续踩中，对方防御已拉满。建议下一局先降温，少辩解、多倾听，先把安全感补回来。'
})

const scrollToBottom = async () => {
  await nextTick()
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}

const adjustInputHeight = () => {
  if (!inputArea.value) {
    return
  }
  inputArea.value.style.height = 'auto'
  const nextHeight = Math.min(Math.max(inputArea.value.scrollHeight, 36), 132)
  inputArea.value.style.height = `${nextHeight}px`
}

const resetInputHeight = () => {
  if (!inputArea.value) {
    return
  }
  inputArea.value.style.height = '36px'
}

const onSelectGender = (value) => {
  selectedGender.value = value
  const options = personalityProfiles.value.filter((item) => item.gender === value)
  const first = options[0]
  if (!options.some((item) => item.value === selectedPersonality.value)) {
    selectedPersonality.value = first?.value ?? null
  }
}

const loadPersonalityProfiles = async () => {
  try {
    const list = await getAiSimulatorPersonalitiesApi()
    if (!Array.isArray(list) || !list.length) {
      personalityProfiles.value = [...DEFAULT_PERSONALITY_OPTIONS]
      onSelectGender(selectedGender.value)
      return
    }
    personalityProfiles.value = list
      .map((item) => ({
        value: Number(item.personalityId),
        label: item.personalityName,
        gender: item.gender
      }))
      .filter((item) => Number.isFinite(item.value) && item.value > 0)
    if (!personalityProfiles.value.length) {
      personalityProfiles.value = [...DEFAULT_PERSONALITY_OPTIONS]
    }
    onSelectGender(selectedGender.value)
  } catch {
    personalityProfiles.value = [...DEFAULT_PERSONALITY_OPTIONS]
    onSelectGender(selectedGender.value)
  }
}

const openSetupModal = () => {
  showSetupModal.value = true
}

const tryCloseSetupModal = () => {
  if (canCloseModal.value) {
    showSetupModal.value = false
  }
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

const calcTypingDelay = (text) => {
  const length = (text || '').trim().length
  const delay = 450 + length * 28
  return Math.max(450, Math.min(delay, 2600))
}

const triggerDeltaFloat = (delta) => {
  if (typeof delta !== 'number') {
    return
  }
  if (deltaFloatTimer) {
    clearTimeout(deltaFloatTimer)
  }
  showDeltaFloat.value = false
  deltaAnimTick.value += 1
  deltaFloatClass.value = delta >= 0 ? 'up' : 'down'
  deltaFloatText.value = `${delta >= 0 ? '+' : ''}${delta}`
  nextTick(() => {
    showDeltaFloat.value = true
    deltaFloatTimer = setTimeout(() => {
      showDeltaFloat.value = false
      deltaFloatTimer = null
    }, 850)
  })
}

const triggerFillPulse = () => {
  if (fillPulseTimer) {
    clearTimeout(fillPulseTimer)
  }
  showFillPulse.value = false
  nextTick(() => {
    showFillPulse.value = true
    fillPulseTimer = setTimeout(() => {
      showFillPulse.value = false
      fillPulseTimer = null
    }, 480)
  })
}

const loadAvatarConfig = async () => {
  try {
    const home = await getSiteHomeApi()
    if (home?.boyimg) {
      boyAvatarSource.value = String(home.boyimg)
    }
    if (home?.girlimg) {
      girlAvatarSource.value = String(home.girlimg)
    }
  } catch {
    // 使用默认头像兜底
  }
}

const applySession = (data) => {
  const previousAffinity = affinity.value
  sessionId.value = data.sessionId
  selectedGender.value = data.targetGender || selectedGender.value
  onSelectGender(selectedGender.value)
  const restoredPersonalityId = Number(data.targetPersonalityId)
  if (Number.isFinite(restoredPersonalityId) && restoredPersonalityId > 0) {
    selectedPersonality.value = restoredPersonalityId
  }
  sceneTitle.value = data.sceneTitle
  sceneDescription.value = data.sceneDescription
  turn.value = data.turn
  maxTurn.value = data.maxTurn || 10
  affinity.value = data.affinity
  status.value = data.status || 'ONGOING'
  ending.value = data.ending || 'NONE'
  scoreAnimTick.value += 1
  if (affinity.value > previousAffinity) {
    triggerFillPulse()
  }
  localStorage.setItem(SESSION_STORAGE_KEY, data.sessionId)
}

const toViewMessage = (item) => ({
  role: item.role,
  content: item.content
})

const tryRestoreSession = async () => {
  const cachedSessionId = localStorage.getItem(SESSION_STORAGE_KEY)
  if (!cachedSessionId) {
    return
  }

  try {
    const response = await getAiSimulatorSessionApi(cachedSessionId)
    applySession(response)
    messages.value = (response.messages || []).map(toViewMessage)
    mode.value = response.status === 'FINISHED' ? 'finished' : 'playing'
    showResultModal.value = response.status === 'FINISHED'
    showSetupModal.value = false
    await scrollToBottom()
  } catch {
    localStorage.removeItem(SESSION_STORAGE_KEY)
  }
}

const startSimulator = async () => {
  if (!canStart.value || loading.value) {
    return
  }
  loading.value = true
  try {
    const response = await startAiSimulatorSessionApi({
      targetGender: selectedGender.value,
      targetPersonalityId: selectedPersonality.value
    })
    applySession(response)
    messages.value = (response.messages || []).map(toViewMessage)
    mode.value = 'playing'
    showDeltaFloat.value = false
    showResultModal.value = false
    showSetupModal.value = false
    inputText.value = ''
    resetInputHeight()
    await scrollToBottom()
  } catch (error) {
    messages.value.push({ role: 'assistant', content: error.message || '开局失败，请稍后重试。' })
    localStorage.removeItem(SESSION_STORAGE_KEY)
    await scrollToBottom()
  } finally {
    loading.value = false
  }
}

const sendMessage = async () => {
  if (!canSend.value) {
    return
  }

  const message = inputText.value.trim()
  messages.value.push({ role: 'user', content: message })
  inputText.value = ''
  resetInputHeight()
  loading.value = true
  await scrollToBottom()

  try {
    const response = await chatAiSimulatorTurnApi({
      sessionId: sessionId.value,
      message
    })
    const replyText = response.reply || '我听到了。'
    const delayMs = calcTypingDelay(replyText)
    await sleep(delayMs)

    const previousAffinity = affinity.value
    turn.value = response.turn
    maxTurn.value = response.maxTurn || 10
    affinity.value = response.affinity
    status.value = response.status || 'ONGOING'
    ending.value = response.ending || 'NONE'
    scoreAnimTick.value += 1
    triggerDeltaFloat(response.delta)
    if (affinity.value > previousAffinity) {
      triggerFillPulse()
    }

    messages.value.push({
      role: 'assistant',
      content: replyText
    })

    if (status.value === 'FINISHED') {
      mode.value = 'finished'
      showResultModal.value = true
    }
  } catch (error) {
    messages.value.push({ role: 'assistant', content: error.message || '对话失败，请稍后再试。' })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

const restartFromResult = () => {
  showResultModal.value = false
  openSetupModal()
}

onBeforeUnmount(() => {
  if (deltaFloatTimer) {
    clearTimeout(deltaFloatTimer)
  }
  if (fillPulseTimer) {
    clearTimeout(fillPulseTimer)
  }
})

onMounted(() => {
  loadPersonalityProfiles()
  loadAvatarConfig()
  tryRestoreSession()
})
</script>

<style scoped>
.robot-page {
  padding: 8px 12px 8px;
}

.title-row {
  margin-bottom: 12px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.robot-title {
  margin-bottom: 0;
  font-size: clamp(25px, 3vw, 31px);
  font-weight: 700;
}

.gear-btn {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 1px solid #cfd9ec;
  background: #ffffff;
  color: #536686;
  font-size: 18px;
  line-height: 1;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(82, 102, 141, 0.14);
}

.chat-panel {
  position: relative;
  border-radius: 18px;
  background: linear-gradient(180deg, #ffffff 0%, #f6fbff 52%, #f2f8ff 100%);
  border: 1px solid #e2e9f4;
  padding: 14px;
  box-shadow: 0 8px 18px rgba(64, 86, 138, 0.08);
}

.scene-card {
  position: relative;
  z-index: 1;
  margin-bottom: 12px;
  border: 1px solid #d8e3f6;
  background: #fff;
  border-radius: 12px;
  padding: 10px;
  box-shadow: 0 4px 12px rgba(80, 103, 148, 0.08);
}

.scene-title {
  margin: 0 0 8px;
  font-size: 17px;
  font-weight: 700;
  color: #2e3a52;
}

.hud-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  border-radius: 10px;
  background: #f6f9ff;
  border: 1px solid #dbe6fa;
}

.scene-status {
  font-size: 13px;
  border-radius: 999px;
  padding: 3px 10px;
  white-space: nowrap;
}

.scene-status.ongoing {
  background: #eef5ff;
  color: #3767a3;
}

.scene-status.happy {
  background: #edf9f1;
  color: #1d8a48;
}

.scene-status.bad {
  background: #ffeef0;
  color: #bf2d43;
}

.scene-desc {
  margin: 8px 0;
  font-size: 15px;
  color: #4b5874;
  line-height: 1.72;
  white-space: pre-wrap;
}

.hud-pill {
  border: 1px solid #dbe5f6;
  border-radius: 999px;
  background: #f7faff;
  padding: 3px 9px;
  font-size: 13px;
  color: #556683;
  white-space: nowrap;
}

.hud-meter-wrap {
  flex: 1;
  min-width: 120px;
}

.hud-score {
  min-width: 56px;
  text-align: right;
  font-size: 14px;
  font-weight: 700;
  color: #2f4f81;
  animation: scorePulse 0.32s ease;
}

.hud-score-box {
  position: relative;
  min-width: 64px;
  display: flex;
  justify-content: flex-end;
}

.hud-delta-float {
  position: absolute;
  right: 0;
  top: -18px;
  font-size: 12px;
  font-weight: 700;
  border-radius: 999px;
  padding: 2px 8px;
  white-space: nowrap;
}

.hud-delta-float.up {
  color: #1f8c4a;
  background: #ebf9f0;
  border: 1px solid #bfe8cf;
  animation: floatUp 0.85s ease forwards;
}

.hud-delta-float.down {
  color: #c03b4f;
  background: #fff0f2;
  border: 1px solid #f1c0c7;
  animation: floatDown 0.85s ease forwards;
}

.affinity-track {
  height: 8px;
  border-radius: 999px;
  background: #e4ebf9;
  overflow: hidden;
}

.affinity-fill {
  height: 100%;
  transition: width 0.25s ease;
}

.affinity-fill.fill-pulse {
  animation: fillPulse 0.48s ease;
}

.affinity-fill.danger {
  background: linear-gradient(90deg, #d46b6b 0%, #e8896f 100%);
}

.affinity-fill.warn {
  background: linear-gradient(90deg, #e7ba6b 0%, #efc67b 100%);
}

.affinity-fill.safe {
  background: linear-gradient(90deg, #5fb3c7 0%, #6ccf9b 100%);
}

.affinity-fill.gold {
  background: linear-gradient(90deg, #f0be4f 0%, #f6d772 100%);
}

.chat-body {
  height: 468px;
  overflow-y: auto;
  padding: 12px;
  background: #edf2fb;
  border-radius: 14px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 90px;
  border: 1px dashed #cfd9eb;
  border-radius: 12px;
  background: #f6f9ff;
  color: #60708e;
  font-size: 14px;
}

.empty-state p {
  margin: 0;
}

.msg-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
}

.msg-row.user {
  justify-content: flex-end;
}

.msg-row.user .avatar {
  order: 2;
  margin-left: 8px;
  margin-right: 0;
  margin-top: 2px;
}

.msg-row.user .msg-content {
  align-items: flex-end;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  margin-right: 8px;
  flex-shrink: 0;
  margin-top: 2px;
  border: 1px solid #d8e4f7;
  overflow: hidden;
  background: #ffffff;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.msg-content {
  max-width: 78%;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.bubble {
  border-radius: 14px;
  padding: 10px 12px;
  line-height: 1.65;
  box-shadow: 0 2px 6px rgba(71, 90, 135, 0.08);
}

.msg-row.assistant .bubble {
  background: #ffffff;
  border: 1px solid #e4eaf5;
  color: #2f3542;
}

.msg-row.user .bubble {
  background: #98dd77;
  color: #1e2a1f;
}

.typing-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
}

.typing-dots {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.typing-dots i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #6c7fa4;
  animation: typingPulse 1s infinite ease-in-out;
}

.typing-dots i:nth-child(2) {
  animation-delay: 0.15s;
}

.typing-dots i:nth-child(3) {
  animation-delay: 0.3s;
}

.text {
  margin: 0;
  font-size: 15px;
  white-space: pre-wrap;
  word-break: break-word;
}

.composer-box {
  margin-top: 10px;
}

.input-box {
  display: flex;
  gap: 8px;
  align-items: flex-end;
}

.finished-box {
  border: 1px solid #d6e1f5;
  border-radius: 12px;
  background: #f7fbff;
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.finished-actions {
  display: flex;
  gap: 8px;
}

.finished-tip {
  margin: 0;
  color: #48607f;
  font-size: 14px;
}

.restart-btn {
  height: 40px;
  border-radius: 10px;
  border: 1px solid #7fa060;
  background: #8fb868;
  color: #fff;
  padding: 0 16px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 700;
}

.result-btn {
  height: 40px;
  border-radius: 10px;
  border: 1px solid #90a3c8;
  background: #ffffff;
  color: #4c6288;
  padding: 0 14px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 700;
}

.restart-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.msg-input {
  flex: 1;
  min-height: 40px;
  max-height: 132px;
  border-radius: 10px;
  border: 1px solid #d6deec;
  background: #ffffff;
  padding: 8px 12px;
  line-height: 20px;
  outline: none;
  resize: none;
  overflow-y: auto;
  font-family: inherit;
  font-size: 15px;
}

.msg-input:focus {
  border-color: #b8c8ea;
}

.msg-input:disabled {
  background: #f1f4fa;
}

.send-btn {
  height: 40px;
  border-radius: 10px;
  border: 1px solid #7fa060;
  background: #8fb868;
  color: #fff;
  padding: 0 16px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
}

.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}


@keyframes scorePulse {
  0% {
    transform: scale(0.92);
    opacity: 0.55;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes typingPulse {
  0%,
  80%,
  100% {
    opacity: 0.25;
    transform: translateY(0);
  }
  40% {
    opacity: 1;
    transform: translateY(-2px);
  }
}

@keyframes floatUp {
  0% {
    transform: translateY(8px) scale(0.9);
    opacity: 0;
  }
  20% {
    opacity: 1;
  }
  100% {
    transform: translateY(-10px) scale(1);
    opacity: 0;
  }
}

@keyframes floatDown {
  0% {
    transform: translateY(-8px) scale(0.9);
    opacity: 0;
  }
  20% {
    opacity: 1;
  }
  100% {
    transform: translateY(10px) scale(1);
    opacity: 0;
  }
}

@keyframes fillPulse {
  0% {
    filter: brightness(1);
  }
  40% {
    filter: brightness(1.22);
  }
  100% {
    filter: brightness(1);
  }
}

.result-mask {
  position: fixed;
  inset: 0;
  background: rgba(20, 30, 46, 0.5);
  z-index: 1100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
}

.result-dialog {
  width: min(520px, 94vw);
  border-radius: 18px;
  border: 1px solid #d7e3f4;
  background: #fff;
  padding: 20px;
  box-shadow: 0 18px 42px rgba(45, 64, 102, 0.26);
}

.result-dialog.is-happy {
  background: linear-gradient(165deg, #fffef4 0%, #f5ffe9 100%);
}

.result-dialog.is-bad-near {
  background: linear-gradient(165deg, #fffdf4 0%, #f3fbff 100%);
  border-color: #e5dfbc;
}

.result-dialog.is-bad-crash {
  background: linear-gradient(165deg, #fff6f6 0%, #f3f7ff 100%);
  border-color: #e8ccd2;
}

.result-tag {
  margin: 0 0 8px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.05em;
  color: #6078a3;
}

.result-title {
  margin: 0;
  font-size: 26px;
  color: #2c405f;
}

.result-desc {
  margin: 12px 0 16px;
  color: #496285;
  font-size: 14px;
  line-height: 1.7;
}

.result-affinity {
  border: 1px solid #d8e5f9;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.78);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  margin-bottom: 16px;
  color: #486083;
}

.result-affinity strong {
  font-size: 24px;
  color: #2e4a77;
}

.result-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.result-close-btn,
.result-restart-btn {
  height: 40px;
  border-radius: 10px;
  padding: 0 16px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 700;
}

.result-close-btn {
  border: 1px solid #9db1d4;
  background: #fff;
  color: #4c6288;
}

.result-restart-btn {
  border: 1px solid #719a53;
  background: #8fb868;
  color: #fff;
}

.result-restart-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.result-pop-enter-active,
.result-pop-leave-active {
  transition: opacity 0.2s ease;
}

.result-pop-enter-active .result-dialog,
.result-pop-leave-active .result-dialog {
  transition: transform 0.22s ease, opacity 0.22s ease;
}

.result-pop-enter-from,
.result-pop-leave-to {
  opacity: 0;
}

.result-pop-enter-from .result-dialog,
.result-pop-leave-to .result-dialog {
  transform: translateY(10px) scale(0.96);
  opacity: 0;
}

.setup-mask {
  position: fixed;
  inset: 0;
  background:
    radial-gradient(1200px 500px at 12% 0%, rgba(112, 169, 255, 0.28), transparent 52%),
    radial-gradient(900px 400px at 88% 100%, rgba(149, 215, 255, 0.22), transparent 54%),
    rgba(24, 33, 49, 0.42);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
}

.setup-dialog {
  width: min(760px, 94vw);
  border-radius: 20px;
  border: 1px solid rgba(188, 214, 244, 0.72);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.98) 0%, rgba(247, 252, 255, 0.97) 56%, rgba(242, 250, 255, 0.97) 100%);
  box-shadow:
    0 24px 60px rgba(73, 101, 146, 0.24),
    inset 0 0 0 1px rgba(255, 255, 255, 0.7);
  padding: 20px;
}

.setup-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 14px;
}

.setup-head-main {
  display: flex;
  flex-direction: column;
  gap: 6px;
  width: 100%;
  text-align: center;
}

.setup-kicker {
  margin: 0;
  font-size: 13px;
  letter-spacing: 0.12em;
  color: #4f6f94;
  font-weight: 700;
  font-family: "Trebuchet MS", "Segoe UI", sans-serif;
}

.setup-head h5 {
  margin: 0;
  color: #2b3a67;
  font-size: clamp(24px, 4.6vw, 32px);
  line-height: 1.2;
  font-family: "Trebuchet MS", "Segoe UI", sans-serif;
}

.dialog-close {
  width: 30px;
  height: 30px;
  border: 1px solid #cad6f6;
  border-radius: 50%;
  background: #ffffff;
  color: #3a4d75;
  cursor: pointer;
  line-height: 1;
  flex-shrink: 0;
}

.setup-block {
  margin-bottom: 12px;
  border: 1px solid #dae4fb;
  border-radius: 14px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.95) 0%, rgba(245, 251, 255, 0.9) 100%);
  padding: 12px;
}

.block-title {
  margin: 0 0 10px;
  color: #42588a;
  font-size: 14px;
  font-weight: 700;
}

.gender-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.gender-card {
  border: 2px solid #d7dfef;
  border-radius: 14px;
  min-height: 116px;
  background: #f2f4fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #8d9ab6;
  cursor: pointer;
  transition: all 0.2s ease;
}

.gender-card.active {
  border-color: #6f95bc;
  background: linear-gradient(150deg, #f2f9ff 0%, #e8f5ff 100%);
  color: #2f4f73;
  box-shadow: 0 0 0 2px rgba(111, 149, 188, 0.2);
}

.gender-avatar-img {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  border: 2px solid #d8e2f8;
  object-fit: cover;
  background: #fff;
}

.gender-text {
  font-size: 15px;
  font-weight: 700;
}

.personality-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 9px;
}

.personality-btn {
  border: 1px solid #d3def7;
  border-radius: 11px;
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
  color: #435981;
  padding: 10px 12px;
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
  transition: all 0.2s ease;
}

.personality-btn.active {
  border-color: #6e8de5;
  background: linear-gradient(180deg, #f0f7ff 0%, #e5f2ff 100%);
  color: #2f4e98;
  box-shadow: 0 0 0 2px rgba(110, 141, 229, 0.2);
}

.strategy-card {
  margin-top: 10px;
  border: 1px solid #d8e3ff;
  border-radius: 12px;
  background: linear-gradient(180deg, rgba(251, 254, 255, 0.96) 0%, rgba(240, 248, 255, 0.96) 100%);
  padding: 10px 12px;
}

.strategy-title {
  margin: 0 0 6px;
  font-size: 13px;
  font-weight: 700;
  color: #3d5b94;
}

.strategy-text {
  margin: 0;
  font-size: 13px;
  color: #49638d;
  line-height: 1.6;
}

.setup-actions {
  margin-top: 8px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
}

.setup-tip {
  margin: 0;
  text-align: center;
  font-size: 14px;
  color: #d07a2d;
  font-weight: 700;
}

.start-btn {
  width: 100%;
  height: 44px;
  border-radius: 12px;
  border: 1px solid #5f9be2;
  background: #70a9ff;
  color: #fff;
  padding: 0 18px;
  cursor: pointer;
  font-weight: 700;
  font-size: 16px;
  letter-spacing: 0.02em;
  box-shadow: 0 10px 22px rgba(98, 113, 214, 0.36);
}

.start-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.hint-fade-enter-active,
.hint-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.hint-fade-enter-from,
.hint-fade-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

.setup-pop-enter-active,
.setup-pop-leave-active {
  transition: opacity 0.2s ease;
}

.setup-pop-enter-active .setup-dialog,
.setup-pop-leave-active .setup-dialog {
  transition: transform 0.22s ease, opacity 0.22s ease;
}

.setup-pop-enter-from,
.setup-pop-leave-to {
  opacity: 0;
}

.setup-pop-enter-from .setup-dialog,
.setup-pop-leave-to .setup-dialog {
  transform: scale(0.96);
  opacity: 0;
}

@media (max-width: 768px) {
  .hud-row {
    flex-wrap: wrap;
    align-items: center;
  }

  .hud-meter-wrap {
    width: 100%;
    order: 10;
  }

  .hud-score {
    min-width: auto;
    text-align: left;
  }

  .chat-body {
    height: 402px;
  }

  .msg-content {
    max-width: 88%;
  }

  .input-box {
    align-items: center;
  }

  .finished-box {
    flex-direction: column;
    align-items: stretch;
  }

  .finished-actions {
    width: 100%;
    display: grid;
    grid-template-columns: 1fr 1fr;
  }

  .setup-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .gender-grid,
  .personality-grid {
    grid-template-columns: 1fr;
  }

  .setup-dialog {
    padding: 16px;
  }

  .setup-head h5 {
    font-size: clamp(20px, 5.6vw, 28px);
  }

  .result-actions {
    flex-direction: column;
  }
}
</style>
