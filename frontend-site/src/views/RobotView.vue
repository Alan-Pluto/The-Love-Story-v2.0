<template>
  <section class="robot-page">
    <div class="central central-800">
      <h4 class="text-ce robot-title">与小站对话中...</h4>
      <div class="chat-panel">
        <div ref="chatBody" class="chat-body">
          <div v-for="(msg, idx) in messages" :key="idx" class="msg-row" :class="msg.role">
            <div class="avatar" :class="msg.role">{{ msg.role === 'assistant' ? 'AI' : '我' }}</div>
            <div class="msg-content">
              <div class="bubble">
                <p class="text">{{ msg.content }}</p>
              </div>
              <div v-if="msg.attachments?.length" class="attachment-cards">
                <template v-for="(file, fileIdx) in msg.attachments" :key="`${idx}-${fileIdx}`">
                  <button
                    v-if="file.fileType === 'image'"
                    class="attachment-card image-card"
                    type="button"
                    @click="openImagePreview(file.url)"
                  >
                    <div class="attachment-title">🖼️ 图片附件</div>
                    <img class="attachment-preview" :src="file.url" :alt="file.name" />
                  </button>
                  <a
                    v-else
                    class="attachment-card"
                    :href="file.url"
                    target="_blank"
                    rel="noreferrer"
                  >
                    <div class="attachment-title">📎 文件附件</div>
                    <div class="attachment-name">{{ file.name }}</div>
                  </a>
                </template>
              </div>
            </div>
          </div>
          <div v-if="loading" class="msg-row assistant">
            <div class="avatar assistant">AI</div>
            <div class="msg-content">
              <div class="bubble"><p class="text">AI 正在思考中...</p></div>
            </div>
          </div>
        </div>

        <div v-if="pendingAttachments.length" class="pending-list">
          <span v-for="(item, idx) in pendingAttachments" :key="idx" class="pending-item">
            {{ item.fileType === 'image' ? '🖼️' : '📎' }} {{ item.name }}
          </span>
        </div>

        <div class="composer-box">
          <div class="input-box">
            <button class="plus-btn" type="button" :disabled="uploading" @click="triggerUpload">+</button>
            <textarea
              ref="inputArea"
              v-model="inputText"
              class="msg-input"
              rows="1"
              placeholder="输入你想对 AI 说的话，Enter 发送，Shift + Enter 换行"
              @input="adjustInputHeight"
              @keydown.enter.exact.prevent="sendMessage"
            />
            <button class="send-btn" type="button" :disabled="loading || uploading || !canSend" @click="sendMessage">发送</button>
          </div>

          <input ref="uploadInput" class="hidden" type="file" @change="onUpload" />
        </div>
      </div>
    </div>

    <div v-if="previewVisible" class="image-preview-mask" @click="closeImagePreview">
      <div class="image-preview-dialog" @click.stop>
        <button class="preview-close" type="button" @click="closeImagePreview">×</button>
        <img class="preview-image" :src="previewImageUrl" alt="preview" />
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { chatSiteAiApi, uploadSiteAiFileApi } from '../api/ai'

const messages = ref([
  {
    role: 'assistant',
    content: '你好，我是你的 AI 助手。你可以直接和我聊天，也可以先上传图片或文件。'
  }
])
const pendingAttachments = ref([])
const inputText = ref('')
const loading = ref(false)
const uploading = ref(false)
const previewVisible = ref(false)
const previewImageUrl = ref('')

const chatBody = ref(null)
const uploadInput = ref(null)
const inputArea = ref(null)

const canSend = computed(() => Boolean(inputText.value.trim() || pendingAttachments.value.length))

/**
 * 将聊天窗口滚动到最新消息位置。
 */
const scrollToBottom = async () => {
  await nextTick()
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}

/**
 * 触发文件选择框。
 */
const triggerUpload = () => {
  uploadInput.value?.click()
}

/**
 * 根据内容动态调整输入框高度。
 */
const adjustInputHeight = () => {
  if (!inputArea.value) {
    return
  }
  inputArea.value.style.height = 'auto'
  const nextHeight = Math.min(Math.max(inputArea.value.scrollHeight, 36), 132)
  inputArea.value.style.height = `${nextHeight}px`
}

/**
 * 重置输入框高度为默认值。
 */
const resetInputHeight = () => {
  if (!inputArea.value) {
    return
  }
  inputArea.value.style.height = '36px'
}

/**
 * 打开图片预览弹层。
 */
const openImagePreview = (url) => {
  previewImageUrl.value = url
  previewVisible.value = true
}

/**
 * 关闭图片预览弹层。
 */
const closeImagePreview = () => {
  previewVisible.value = false
  previewImageUrl.value = ''
}

/**
 * 执行单文件上传并加入待发送附件列表。
 */
const handleUpload = async (event) => {
  const [file] = event.target.files || []
  event.target.value = ''
  if (!file) {
    return
  }
  uploading.value = true
  try {
    const uploaded = await uploadSiteAiFileApi(file)
    pendingAttachments.value.push(uploaded)
  } catch (error) {
    messages.value.push({ role: 'assistant', content: error.message || '上传失败，请稍后重试' })
    await scrollToBottom()
  } finally {
    uploading.value = false
  }
}

/**
 * 文件输入变更事件代理。
 */
const onUpload = async (event) => {
  await handleUpload(event)
}

/**
 * 构建最近多轮对话历史供AI上下文使用。
 */
const buildHistory = () => messages.value
  .filter((item) => item.role === 'user' || item.role === 'assistant')
  .slice(-12)
  .map((item) => ({ role: item.role, content: item.content }))

/**
 * 发送聊天消息并处理AI回复。
 */
const sendMessage = async () => {
  const text = inputText.value.trim()
  const attachments = [...pendingAttachments.value]
  if (!text && !attachments.length) {
    return
  }

  const history = buildHistory()

  const displayText = text || '我上传了一些附件，先帮我确认已收到。'
  messages.value.push({ role: 'user', content: displayText, attachments })

  const requestMessage = text || '我上传了附件（暂不解析内容），请先确认并继续和我对话。'
  inputText.value = ''
  resetInputHeight()
  pendingAttachments.value = []
  loading.value = true
  await scrollToBottom()

  try {
    const response = await chatSiteAiApi({
      message: requestMessage,
      history,
      attachmentIds: attachments.map((item) => item.fileId).filter(Boolean)
    })
    messages.value.push({ role: 'assistant', content: response.reply || '我已经收到。' })
  } catch (error) {
    messages.value.push({ role: 'assistant', content: error.message || '对话失败，请稍后再试。' })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}
</script>

<style scoped>
.robot-page {
  padding: 8px 12px 8px;
}

.robot-title {
  margin-bottom: 12px;
}

.chat-panel {
  border-radius: 18px;
  background: linear-gradient(180deg, #f7f9fd 0%, #f2f5fb 100%);
  border: 1px solid #e2e9f4;
  padding: 14px;
  box-shadow: 0 8px 18px rgba(64, 86, 138, 0.08);
}

.chat-body {
  height: 460px;
  overflow-y: auto;
  padding: 12px;
  background: #edf2fb;
  border-radius: 14px;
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
  border: none;
}

.avatar.assistant {
  background: #10a37f;
  color: #ffffff;
}

.avatar.user {
  background: #4a97d6;
  color: #ffffff;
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

.text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.attachment-cards {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.attachment-card {
  display: block;
  border: 1px solid #dde4f1;
  border-radius: 12px;
  background: #f9fbff;
  padding: 8px;
  color: #2f3542;
  text-decoration: none;
  box-shadow: 0 2px 10px rgba(75, 98, 148, 0.09);
}

.image-card {
  width: 100%;
  text-align: left;
  cursor: pointer;
}

.attachment-title {
  font-size: 12px;
  color: #6f7f9d;
}

.attachment-name {
  margin-top: 2px;
  font-size: 13px;
  color: #2f3542;
  word-break: break-word;
}

.attachment-preview {
  margin-top: 8px;
  width: 100%;
  max-height: 160px;
  object-fit: contain;
  background: #fff;
  border-radius: 10px;
  border: 1px solid #e0e6f2;
}

.hidden {
  display: none;
}

.pending-list {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pending-item {
  border-radius: 14px;
  background: #f5f8ff;
  border: 1px solid #dfe7f6;
  font-size: 12px;
  padding: 4px 10px;
  color: #566583;
}

.composer-box {
  margin-top: 10px;
}

.input-box {
  display: flex;
  gap: 8px;
  align-items: flex-end;
}

.plus-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid #d3dbeb;
  background: #ffffff;
  color: #5a6c8f;
  font-size: 20px;
  line-height: 1;
  cursor: pointer;
}

.msg-input {
  flex: 1;
  min-height: 36px;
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
  font-size: 14px;
}

.msg-input:focus {
  border-color: #b8c8ea;
}

.send-btn {
  height: 36px;
  border-radius: 10px;
  border: 1px solid #7fa060;
  background: #8fb868;
  color: #fff;
  padding: 0 16px;
  cursor: pointer;
}

.plus-btn:disabled,
.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.image-preview-mask {
  position: fixed;
  inset: 0;
  background: rgba(18, 26, 44, 0.54);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.image-preview-dialog {
  position: relative;
  max-width: min(720px, 92vw);
  max-height: 88vh;
  padding: 12px;
  border-radius: 14px;
  background: #ffffff;
  box-shadow: 0 16px 42px rgba(12, 21, 38, 0.25);
}

.preview-close {
  position: absolute;
  top: -12px;
  right: -12px;
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: #3d4a64;
  color: #fff;
  line-height: 1;
  cursor: pointer;
}

.preview-image {
  display: block;
  max-width: min(680px, 88vw);
  max-height: calc(88vh - 24px);
  border-radius: 10px;
  object-fit: contain;
}

@media (max-width: 768px) {
  .chat-body {
    height: 400px;
  }

  .msg-content {
    max-width: 88%;
  }

  .input-box {
    align-items: center;
  }

}
</style>
