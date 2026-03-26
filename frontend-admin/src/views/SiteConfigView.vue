<template>
  <div>
    <div class="page-head">
      <h2>基本设置</h2>
      <div class="page-tools">
        <el-button :disabled="loading" @click="reset">恢复已加载配置</el-button>
        <el-button :loading="loading" @click="loadData">重新拉取</el-button>
        <el-button type="primary" :loading="loading" @click="save">保存配置</el-button>
      </div>
    </div>

    <div class="admin-card setting-hero">
      <div>
        <h3>基本设置操作说明</h3>
        <p>恢复已加载配置（回退当前修改） · 重新拉取（同步服务器最新配置） · 保存配置（提交并生效）</p>
      </div>
    </div>

    <div class="admin-card config-card">
      <el-form :model="form" label-width="110px" class="config-form" @submit.prevent>
        <section class="section-block align-strict">
          <div class="section-title">站点核心信息</div>
          <el-row :gutter="12">
            <el-col :md="12" :sm="24"><el-form-item label="站点标题"><el-input v-model="form.title" placeholder="如：The Love Story" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="Logo 文案"><el-input v-model="form.logo" placeholder="顶部站点 Logo 文案" /></el-form-item></el-col>
            <el-col :md="24" :sm="24"><el-form-item label="站点文案"><el-input v-model="form.writing" placeholder="顶部副标题文案" /></el-form-item></el-col>
            <el-col :md="24" :sm="24">
              <el-form-item label="背景图">
                <div class="image-field-wrap">
                  <el-input v-model="form.bgimg" placeholder="首页背景图 URL，或点击上传" clearable />
                  <el-upload
                    :show-file-list="false"
                    accept="image/*"
                    :disabled="loading || bgUploadLoading"
                    :http-request="handleBgUpload"
                  >
                    <el-button type="primary" :loading="bgUploadLoading">本地上传</el-button>
                  </el-upload>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
        </section>

        <section class="section-block align-strict">
          <div class="section-title">情侣资料与纪念日</div>
          <el-row :gutter="12">
            <el-col :md="12" :sm="24"><el-form-item label="男生昵称"><el-input v-model="form.boy" placeholder="页面左侧昵称" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="女生昵称"><el-input v-model="form.girl" placeholder="页面右侧昵称" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="男生QQ"><el-input v-model="form.boyimg" placeholder="用于生成头像" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="女生QQ"><el-input v-model="form.girlimg" placeholder="用于生成头像" /></el-form-item></el-col>
            <el-col :md="24" :sm="24">
              <el-form-item label="纪念日">
                <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  value-format="YYYY-MM-DDTHH:mm"
                  format="YYYY-MM-DD HH:mm"
                  placeholder="选择开始时间"
                  class="full-width"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </section>

        <section class="section-block section-span-2">
          <div class="section-title">首页宫格文案</div>
          <el-row :gutter="12">
            <el-col :md="12" :sm="24"><el-form-item label="卡片1"><el-input v-model="form.card1" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="描述1"><el-input v-model="form.deci1" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="卡片2"><el-input v-model="form.card2" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="描述2"><el-input v-model="form.deci2" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="卡片3"><el-input v-model="form.card3" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="描述3"><el-input v-model="form.deci3" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="卡片4"><el-input v-model="form.card4" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="描述4"><el-input v-model="form.deci4" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="卡片5"><el-input v-model="form.card5" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="描述5"><el-input v-model="form.deci5" /></el-form-item></el-col>
          </el-row>
        </section>

        <section class="section-block section-span-2 section-footer">
          <div class="section-title">底部版权与备案</div>
          <el-row :gutter="12">
            <el-col :md="12" :sm="24"><el-form-item label="ICP备案号"><el-input v-model="form.icp" placeholder="如：粤ICP备xxxx号" /></el-form-item></el-col>
            <el-col :md="12" :sm="24"><el-form-item label="版权声明"><el-input v-model="form.copyright" placeholder="如：Copyright © 2022 - 2026" /></el-form-item></el-col>
          </el-row>
        </section>

      </el-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSiteConfigApi, updateSiteConfigApi } from '../api/modules/siteConfig'
import { uploadAdminImageApi } from '../api/modules/upload'

const SITE_HOME_CACHE_KEY = 'love-story-site-home-cache-v1'

const loading = ref(false)
const bgUploadLoading = ref(false)
const lastLoaded = ref({})
const form = reactive({
  title: '',
  boy: '',
  girl: '',
  writing: '',
  logo: '',
  boyimg: '',
  girlimg: '',
  startTime: '',
  icp: '',
  copyright: '',
  card1: '',
  card2: '',
  card3: '',
  card4: '',
  card5: '',
  deci1: '',
  deci2: '',
  deci3: '',
  deci4: '',
  deci5: '',
  bgimg: ''
})

/**
 * 深拷贝配置对象，避免引用联动。
 */
const cloneData = (data) => JSON.parse(JSON.stringify(data || {}))

/**
 * 将服务端配置合并回表单模型。
 */
const assignForm = (data) => {
  Object.assign(form, {
    ...form,
    ...data
  })
}

/**
 * 规范化提交载荷，统一去除字符串首尾空格。
 */
const normalizePayload = () => {
  const payload = cloneData(form)
  Object.keys(payload).forEach((key) => {
    if (typeof payload[key] === 'string') {
      payload[key] = payload[key].trim()
    }
  })
  return payload
}

/**
 * 拉取后台站点配置并更新当前编辑快照。
 */
const loadData = async () => {
  try {
    loading.value = true
    const res = await getSiteConfigApi()
    assignForm(res)
    lastLoaded.value = cloneData(res)
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

/**
 * 恢复为最近一次加载的配置内容。
 */
const reset = () => {
  assignForm(lastLoaded.value)
  ElMessage.success('已恢复为最近一次加载内容')
}

/**
 * 上传首页背景图并回填URL。
 */
const handleBgUpload = async (options) => {
  const file = options.file
  if (!file) {
    ElMessage.warning('请选择图片后再上传')
    return
  }
  bgUploadLoading.value = true
  try {
    const imageUrl = await uploadAdminImageApi(file)
    form.bgimg = imageUrl
    ElMessage.success('背景图上传成功')
    if (typeof options.onSuccess === 'function') {
      options.onSuccess({ url: imageUrl }, file)
    }
  } catch (error) {
    ElMessage.error(error.message || '背景图上传失败')
    if (typeof options.onError === 'function') {
      options.onError(error)
    }
  } finally {
    bgUploadLoading.value = false
  }
}

/**
 * 保存站点配置并清理前台缓存键。
 */
const save = async () => {
  const payload = normalizePayload()
  if (!payload.title) {
    ElMessage.warning('请先填写站点标题')
    return
  }

  try {
    loading.value = true
    await updateSiteConfigApi(payload)
    assignForm(payload)
    lastLoaded.value = cloneData(payload)
    window.localStorage.removeItem(SITE_HOME_CACHE_KEY)
    ElMessage.success('保存成功，用户端缓存已刷新')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.setting-hero {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 8px;
  background: linear-gradient(135deg, var(--admin-primary-weak) 0%, var(--admin-card) 70%);
  border-color: var(--admin-border);
}

.setting-hero h3 {
  margin: 0;
  font-size: 18px;
  color: var(--admin-text);
}

.setting-hero p {
  margin: 6px 0 0;
  color: var(--admin-muted);
  line-height: 1.45;
}

.config-card {
  padding: 10px;
  background: linear-gradient(180deg, var(--admin-primary-weak) 0%, var(--admin-card) 18%);
}

.config-form {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.section-block {
  position: relative;
  overflow: hidden;
  padding: 12px 12px 6px;
  border: 1px solid var(--admin-border);
  border-radius: 12px;
  margin-bottom: 0;
  background: linear-gradient(180deg, var(--admin-card) 0%, var(--admin-primary-weak) 130%);
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.section-block::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--admin-primary), var(--admin-secondary));
}

.section-span-2 {
  grid-column: span 2;
}

.section-block:hover {
  transform: translateY(-1px);
  box-shadow: var(--admin-shadow);
}

.section-footer {
  background: linear-gradient(180deg, var(--admin-card) 0%, var(--admin-primary-weak) 160%);
}

.section-title {
  margin: 0 0 10px;
  padding-left: 8px;
  border-left: 4px solid var(--admin-primary);
  line-height: 1.2;
  color: var(--admin-text);
  font-weight: 800;
  font-size: 15px;
}

.section-block :deep(.el-form-item) {
  margin-bottom: 10px;
}

.align-strict :deep(.el-form-item__label) {
  height: 36px;
  line-height: 36px;
  padding-right: 12px;
}

.align-strict :deep(.el-input__wrapper),
.align-strict :deep(.el-textarea__inner),
.align-strict :deep(.el-date-editor .el-input__wrapper) {
  min-height: 36px;
}

.align-strict :deep(.el-date-editor.el-input),
.align-strict :deep(.el-date-editor.el-input__wrapper) {
  width: 100%;
}

.full-width {
  width: 100%;
}

.image-field-wrap {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-field-wrap :deep(.el-input) {
  flex: 1;
}

@media (max-width: 860px) {
  .setting-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .config-form {
    grid-template-columns: 1fr;
  }

  .section-span-2 {
    grid-column: auto;
  }
}
</style>
