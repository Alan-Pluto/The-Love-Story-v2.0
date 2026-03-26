<template>
  <section class="message-page">
    <div class="MessageButtonCard" @click="scrollToForm">
      <svg class="Message-Icon icon" viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
        <path d="M512 96C229.2 96 0 282.3 0 512c0 92.1 36.8 177.1 99.1 246 4 4.5 5.3 10.9 3.1 16.5-5.7 14.7-12 29.2-19 43.3-12.9 26.3-28.2 51.7-45.3 75.5-6.2 8.6-7.7 19.7-4.1 29.6 3.6 10 11.9 17.5 22.2 20.1 9.4 2.4 25.2 5.4 44.8 5.4 26 0 58.7-5.4 91.5-25 21.4-12.8 37.5-28.6 49.3-44 4.5-5.9 12.5-7.9 19.3-4.8 74.2 34 159.8 53.4 251 53.4 282.8 0 512-186.3 512-416S794.8 96 512 96z m192 464c-30.9 0-56-25.1-56-56s25.1-56 56-56 56 25.1 56 56-25.1 56-56 56z m-440-56c0-30.9 25.1-56 56-56s56 25.1 56 56-25.1 56-56 56-56-25.1-56-56z m192 0c0-30.9 25.1-56 56-56s56 25.1 56 56-25.1 56-56 56-56-25.1-56-56z" />
      </svg>
    </div>
    <div class="central central-800 bg">
      <div class="title mt-2rem">
        <h1>{{ titleText }}</h1>
      </div>
      <h3>已收到 <b>{{ total }}</b> 条祝福留言<i class="jiequ">（显示最新 {{ pageSize }}条）</i></h3>

      <div class="row">
        <div class="card col-lg-12 col-md-12 col-sm-12 col-sm-x-12">
          <div v-for="item in displayRecords" :key="item.id" class="leavform">
            <div class="textinfo">
              <div class="MsgTopInfo">
                <i class="time">{{ item.displayTime }}<b class="yuan"></b>{{ item.city || '未知' }}</i>
              </div>
              <div class="user_info">
                <img :src="avatar(item.qq)" alt="avatar" class="avatar" />
                <span class="name">{{ item.name }}</span>
              </div>
              <div class="text">{{ item.text }}</div>
            </div>
          </div>

          <form @submit.prevent="submit">
            <div class="inputbox" id="MessageArea">
              <img :src="displayAvatar" alt="avatar" class="avatar" />
              <input
                id="QQ"
                v-model="form.qq"
                type="text"
                placeholder="请输入QQ号码（自动获取昵称）"
                class="qq-input"
                @blur="handleQQBlur"
                @input="handleQQInput"
              />
              <input id="nickname" v-model="form.name" type="text" placeholder="请输入昵称（可自动填充）" class="nickname-inline-input" />
            </div>

            <p v-if="nicknameHint" class="qq-hint">{{ nicknameHint }}</p>
            <textarea v-model="form.text" id="wenben" rows="8" placeholder="请输入您的留言内容..." />
            <div class="input-sub">
              <button id="leavingPost" class="tijiao" type="submit" :disabled="loading">{{ loading ? '留言提交中...' : '提交留言' }}</button>
            </div>
          </form>

        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { createSiteMessageApi, getSiteMessagesApi } from '../api/messages'

const props = defineProps({
  home: {
    type: Object,
    default: () => ({})
  }
})

const loading = ref(false)
const pageSize = 10
const total = ref(0)
const records = ref([])
const titleText = ref('留言板')
const nicknameHint = ref('')

const displayRecords = computed(() => records.value.map((item) => ({
  ...item,
  displayTime: formatDisplayTime(item.time)
})))

const form = reactive({
  name: '',
  qq: '',
  text: ''
})

const displayAvatar = computed(() => avatar(form.qq))

/**
 * 加载留言板最新留言数据。
 */
const loadData = async () => {
  const res = await getSiteMessagesApi({ page: 1, pageSize })
  total.value = res.total || 0
  records.value = res.records || []
}

/**
 * 根据QQ号生成头像地址。
 */
const avatar = (qq) => `https://q1.qlogo.cn/g?b=qq&nk=${qq || '1234567'}&s=100`

/**
 * 对数字补零到两位。
 */
const pad = (num) => String(num).padStart(2, '0')

/**
 * 格式化日期对象为可读时间字符串。
 */
const formatDate = (date) => {
  if (!(date instanceof Date) || Number.isNaN(date.getTime())) {
    return '未知时间'
  }
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

/**
 * 兼容多种时间字段格式并输出展示用时间。
 */
const formatDisplayTime = (raw) => {
  if (raw === null || raw === undefined) {
    return '未知时间'
  }

  const value = String(raw).trim()
  if (!value) {
    return '未知时间'
  }

  if (/^\d{10,13}$/.test(value)) {
    const num = Number(value)
    const timestamp = value.length === 10 ? num * 1000 : num
    return formatDate(new Date(timestamp))
  }

  const normalized = value.replace('T', ' ').replace(/\//g, '-')
  const parsed = new Date(normalized.replace(/-/g, '/'))
  if (!Number.isNaN(parsed.getTime())) {
    return formatDate(parsed)
  }

  return value
}

/**
 * 解析QQ昵称接口返回的JSONP数据结构。
 */
const parsePortraitPayload = (payload, qq) => {
  const key = String(qq)
  const user = Array.isArray(payload?.[key]) ? payload[key] : null
  if (!user) {
    return null
  }

  const nickname = user[6] ? String(user[6]).trim() : ''
  return {
    nickname
  }
}

/**
 * 通过JSONP请求QQ昵称信息。
 */
const requestPortraitByJsonp = (qq) => new Promise((resolve, reject) => {
  const timeout = 8000
  const src = `https://users.qzone.qq.com/fcg-bin/cgi_get_portrait.fcg?uins=${qq}&_t=${Date.now()}`
  const prevCallback = window.portraitCallBack
  let finished = false

  const script = document.createElement('script')
  script.src = src
  script.async = true

  /**
    * 清理JSONP脚本节点与全局回调，避免内存泄漏。
   */
  const cleanup = () => {
    if (script.parentNode) {
      script.parentNode.removeChild(script)
    }
    if (typeof prevCallback === 'function') {
      window.portraitCallBack = prevCallback
    } else {
      delete window.portraitCallBack
    }
  }

  const timer = window.setTimeout(() => {
    if (finished) {
      return
    }
    finished = true
    cleanup()
    reject(new Error('QQ昵称接口超时'))
  }, timeout)

  window.portraitCallBack = (payload) => {
    if (finished) {
      return
    }
    finished = true
    window.clearTimeout(timer)
    cleanup()
    resolve(payload)
  }

  script.onerror = () => {
    if (finished) {
      return
    }
    finished = true
    window.clearTimeout(timer)
    cleanup()
    reject(new Error('QQ昵称接口请求失败'))
  }

  document.body.appendChild(script)
})

/**
 * 尝试根据QQ号自动补全昵称并更新提示语。
 */
const tryResolveNickname = async () => {
  const qq = form.qq.trim()
  form.name = form.name.trim()
  nicknameHint.value = ''

  if (!/^[0-9]{6,10}$/.test(qq)) {
    nicknameHint.value = '请输入正确的QQ号码（6~10位数字）'
    return false
  }

  try {
    const payload = await requestPortraitByJsonp(qq)
    const parsed = parsePortraitPayload(payload, qq)
    const nickname = parsed?.nickname || ''
    if (nickname) {
      if (!form.name) {
        form.name = nickname
      }
      nicknameHint.value = `已自动获取昵称：${nickname}`
      return true
    }
  } catch {
    // ignore
  }

  nicknameHint.value = '暂时无法自动获取昵称，请手动输入昵称'
  return false
}

/**
 * QQ输入框失焦时触发昵称自动识别。
 */
const handleQQBlur = async () => {
  if (!form.qq.trim()) {
    return
  }
  await tryResolveNickname()
}

/**
 * QQ输入变化时清空旧提示。
 */
const handleQQInput = () => {
  nicknameHint.value = ''
}

/**
 * 滚动页面到留言输入区域。
 */
const scrollToForm = () => {
  const target = document.getElementById('MessageArea')
  if (target) {
    target.scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

/**
 * 提交留言并在成功后刷新列表。
 */
const submit = async () => {
  const qq = form.qq.trim()
  if (!/^[0-9]{6,10}$/.test(qq)) {
    window.alert('请输入正确的QQ号码')
    return
  }

  if (!form.name.trim()) {
    await tryResolveNickname()
  }

  if (!form.name.trim()) {
    window.alert('暂时无法自动获取昵称，请手动输入昵称')
    return
  }

  if (!form.text.trim() || form.text.trim().length < 2) {
    window.alert('请填写留言内容（至少2个字）')
    return
  }

  loading.value = true
  try {
    await createSiteMessageApi({
      name: form.name.trim(),
      qq,
      text: form.text.trim()
    })
    form.name = ''
    form.qq = ''
    form.text = ''
    nicknameHint.value = ''
    await loadData()
    window.alert('留言成功')
  } catch (error) {
    window.alert(error.message)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

watch(
  () => [props.home?.deci2, props.home?.card2],
  () => {
    titleText.value = props.home?.deci2 || props.home?.card2 || '留言板'
  },
  { immediate: true }
)
</script>
