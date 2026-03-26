<template>
  <div class="ai-manage-page">
    <div class="ai-manage-scroll">
      <div class="dashboard-wrap">
        <div class="dashboard-grid">
          <button type="button" class="dashboard-card" :class="{ active: activePanel === 'scene' }" @click="switchPanel('scene')">
            <img class="dashboard-image" src="/ai-scene-card.svg" alt="冲突场景" />
            <div class="dashboard-text">
              <span class="dashboard-label">冲突场景配置</span>
              <strong class="dashboard-count">{{ pager.total }} 条</strong>
            </div>
          </button>
          <button type="button" class="dashboard-card" :class="{ active: activePanel === 'personality' }" @click="switchPanel('personality')">
            <img class="dashboard-image" src="/ai-personality-card.svg" alt="性格设定" />
            <div class="dashboard-text">
              <span class="dashboard-label">性格设定配置</span>
              <strong class="dashboard-count">{{ personalityPager.total }} 条</strong>
            </div>
          </button>
        </div>
      </div>

      <template v-if="activePanel === 'scene'">
        <div class="page-head">
          <h2>冲突场景管理</h2>
          <div class="page-tools page-tools-compact">
            <el-button class="tool-btn" type="primary" @click="openCreate">新增场景</el-button>
            <el-select v-model="query.enabled" class="tool-select" placeholder="状态" clearable @change="onSearch">
              <el-option label="已启用" :value="true" />
              <el-option label="已禁用" :value="false" />
            </el-select>
            <el-select v-model="query.gender" class="tool-select" placeholder="性别" clearable @change="onSearch">
              <el-option label="女生" value="female" />
              <el-option label="男生" value="male" />
            </el-select>
            <el-input
              v-model="query.keyword"
              class="tool-input"
              placeholder="搜索类别/标题/用户提示词/AI提示词，回车查询"
              clearable
              @keyup.enter="onSearch"
              @clear="onSearch"
            />
          </div>
        </div>

        <div class="admin-card admin-table-card">
          <el-table :data="tableData" stripe>
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="category" label="冲突类别" width="140" align="center" />
            <el-table-column prop="title" label="场景标题" width="180" show-overflow-tooltip />
            <el-table-column label="适配性别" width="140" align="center">
              <template #default="scope">
                <el-tag v-for="tag in scope.row.genders" :key="tag" style="margin: 0 4px 4px 0">{{ genderLabel(tag) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="适配性格" min-width="220" show-overflow-tooltip>
              <template #default="scope">
                <span>{{ (scope.row.personalities || []).map(personalityLabel).join('、') || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="启用" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.enabled ? 'success' : 'info'">{{ scope.row.enabled ? '是' : '否' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updatedAt" label="更新时间" width="168" align="center" />
            <el-table-column label="操作" width="140" align="center">
              <template #default="scope">
                <el-button link type="primary" @click="openEdit(scope.row)">编辑</el-button>
                <el-popconfirm title="确认删除该场景？" @confirm="remove(scope.row.id)">
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="pager.total"
              :current-page="pager.page"
              :page-size="pager.pageSize"
              @current-change="onPageChange"
            />
          </div>
        </div>
      </template>

      <template v-else>
        <div class="page-head">
          <h2>性格设定管理</h2>
          <div class="page-tools page-tools-compact">
            <el-button class="tool-btn" type="primary" @click="openPersonalityCreate">新增性格</el-button>
            <el-select v-model="personalityQuery.enabled" class="tool-select" placeholder="状态" clearable @change="onPersonalitySearch">
              <el-option label="已启用" :value="true" />
              <el-option label="已禁用" :value="false" />
            </el-select>
            <el-select v-model="personalityQuery.gender" class="tool-select" placeholder="性别" clearable @change="onPersonalitySearch">
              <el-option label="女生" value="female" />
              <el-option label="男生" value="male" />
            </el-select>
            <el-input
              v-model="personalityQuery.keyword"
              class="tool-input"
              placeholder="搜索名称/设定词，回车查询"
              clearable
              @keyup.enter="onPersonalitySearch"
              @clear="onPersonalitySearch"
            />
          </div>
        </div>

        <div class="admin-card admin-table-card">
          <el-table :data="personalityTableData" stripe>
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="personalityName" label="性格名称" width="160" align="center" />
            <el-table-column label="适配性别" width="100" align="center">
              <template #default="scope">
                <el-tag>{{ genderLabel(scope.row.gender) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="90" align="center" />
            <el-table-column prop="personalityPrompt" label="性格设定词" min-width="360" show-overflow-tooltip />
            <el-table-column label="启用" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.enabled ? 'success' : 'info'">{{ scope.row.enabled ? '是' : '否' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updatedAt" label="更新时间" width="168" align="center" />
            <el-table-column label="操作" width="140" align="center">
              <template #default="scope">
                <el-button link type="primary" @click="openPersonalityEdit(scope.row)">编辑</el-button>
                <el-popconfirm title="确认删除该性格配置？" @confirm="removePersonality(scope.row.id)">
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="personalityPager.total"
              :current-page="personalityPager.page"
              :page-size="personalityPager.pageSize"
              @current-change="onPersonalityPageChange"
            />
          </div>
        </div>
      </template>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑AI场景' : '新增AI场景'"
      width="780px"
      destroy-on-close
    >
      <el-form label-width="110px">
        <el-form-item label="冲突类别">
          <el-input v-model="form.category" placeholder="如：守时与承诺" maxlength="100" />
        </el-form-item>
        <el-form-item label="场景标题">
          <el-input v-model="form.title" placeholder="如：周五晚餐失约" maxlength="200" />
        </el-form-item>
        <el-form-item label="用户视图提示词">
          <el-input v-model="form.userViewPrompt" type="textarea" :rows="6" maxlength="8000" show-word-limit />
        </el-form-item>
        <el-form-item label="AI系统提示词">
          <el-input v-model="form.aiSystemPrompt" type="textarea" :rows="9" maxlength="12000" show-word-limit />
        </el-form-item>
        <el-form-item label="开场对白">
          <el-input v-model="form.openingLine" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="适配性别">
          <el-checkbox-group v-model="form.genders">
            <el-checkbox label="female">女生</el-checkbox>
            <el-checkbox label="male">男生</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="适配性格">
          <el-checkbox-group v-model="form.personalities">
            <el-checkbox v-for="item in personalityOptions" :key="item.value" :label="item.value">{{ item.label }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="personalityDialogVisible"
      :title="personalityForm.id ? '编辑性格设定' : '新增性格设定'"
      width="760px"
      destroy-on-close
    >
      <el-form label-width="110px">
        <el-form-item label="性格名称">
          <el-input v-model="personalityForm.personalityName" placeholder="如：温柔敏感型" maxlength="100" />
        </el-form-item>
        <el-form-item label="适配性别">
          <el-radio-group v-model="personalityForm.gender">
            <el-radio label="female">女生</el-radio>
            <el-radio label="male">男生</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="personalityForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="性格设定词">
          <el-input v-model="personalityForm.personalityPrompt" type="textarea" :rows="10" maxlength="8000" show-word-limit />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="personalityForm.enabled" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="personalityDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="personalitySaving" @click="savePersonality">保存</el-button>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createAdminAiPersonalityApi,
  deleteAdminAiPersonalityApi,
  getAdminAiPersonalitiesApi,
  updateAdminAiPersonalityApi
} from '../api/modules/aiPersonalities'
import {
  createAdminAiSceneApi,
  deleteAdminAiSceneApi,
  getAdminAiScenesApi,
  updateAdminAiSceneApi
} from '../api/modules/aiScenes'

const tableData = ref([])
const personalityTableData = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const personalityDialogVisible = ref(false)
const personalitySaving = ref(false)
const activePanel = ref('scene')

const query = reactive({
  keyword: '',
  enabled: null,
  gender: ''
})

const personalityQuery = reactive({
  keyword: '',
  enabled: null,
  gender: ''
})

const pager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const personalityPager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const fallbackPersonalityOptions = [
  { value: 1, label: '温柔敏感型' },
  { value: 2, label: '理性慢热型' },
  { value: 3, label: '直球外放型' },
  { value: 4, label: '独立要强型' },
  { value: 5, label: '嘴硬心软型' },
  { value: 6, label: '回避冲突型' },
  { value: 7, label: '情绪外放型' },
  { value: 8, label: '细节执着型' }
]
const personalityOptions = ref([...fallbackPersonalityOptions])

const form = reactive({
  id: null,
  category: '',
  title: '',
  userViewPrompt: '',
  aiSystemPrompt: '',
  openingLine: '',
  genders: ['female', 'male'],
  personalities: [],
  enabled: true
})

const personalityForm = reactive({
  id: null,
  personalityName: '',
  gender: 'female',
  personalityPrompt: '',
  sortOrder: 10,
  enabled: true
})

const genderLabel = (value) => {
  if (value === 'female') {
    return '女生'
  }
  if (value === 'male') {
    return '男生'
  }
  return value
}

const personalityLabel = (value) => personalityOptions.value.find((item) => Number(item.value) === Number(value))?.label || value

const loadPersonalityOptionsForScene = async () => {
  try {
    const res = await getAdminAiPersonalitiesApi({
      page: 1,
      pageSize: 200,
      enabled: true
    })
    const records = res.records || []
    if (!records.length) {
      personalityOptions.value = [...fallbackPersonalityOptions]
      return
    }
    personalityOptions.value = records.map((item) => ({
      value: item.id,
      label: item.personalityName
    }))
  } catch {
    personalityOptions.value = [...fallbackPersonalityOptions]
  }
}

const resetForm = () => {
  form.id = null
  form.category = ''
  form.title = ''
  form.userViewPrompt = ''
  form.aiSystemPrompt = ''
  form.openingLine = ''
  form.genders = ['female', 'male']
  form.personalities = []
  form.enabled = true
}

const loadData = async () => {
  const res = await getAdminAiScenesApi({
    page: pager.page,
    pageSize: pager.pageSize,
    keyword: query.keyword,
    enabled: query.enabled,
    gender: query.gender
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

const loadPersonalityData = async () => {
  const res = await getAdminAiPersonalitiesApi({
    page: personalityPager.page,
    pageSize: personalityPager.pageSize,
    keyword: personalityQuery.keyword,
    enabled: personalityQuery.enabled,
    gender: personalityQuery.gender
  })
  personalityTableData.value = res.records || []
  personalityPager.total = res.total || 0
}

const onSearch = () => {
  pager.page = 1
  loadData()
}

const onPageChange = (page) => {
  pager.page = page
  loadData()
}

const onPersonalitySearch = () => {
  personalityPager.page = 1
  loadPersonalityData()
}

const onPersonalityPageChange = (page) => {
  personalityPager.page = page
  loadPersonalityData()
}

const switchPanel = (panel) => {
  activePanel.value = panel
  if (panel === 'scene') {
    loadData()
    return
  }
  if (panel === 'personality') {
    loadPersonalityData()
  }
}

const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

const openEdit = (row) => {
  form.id = row.id
  form.category = row.category || ''
  form.title = row.title || ''
  form.userViewPrompt = row.userViewPrompt || ''
  form.aiSystemPrompt = row.aiSystemPrompt || ''
  form.openingLine = row.openingLine || ''
  form.genders = [...(row.genders || [])]
  form.personalities = [...(row.personalities || [])]
  form.enabled = !!row.enabled
  dialogVisible.value = true
}

const validateForm = () => {
  if (!form.category.trim() || !form.title.trim()) {
    ElMessage.warning('请填写类别与标题')
    return false
  }
  if (!form.userViewPrompt.trim() || !form.aiSystemPrompt.trim() || !form.openingLine.trim()) {
    ElMessage.warning('请填写用户提示词、AI提示词和开场对白')
    return false
  }
  if (!form.genders.length) {
    ElMessage.warning('请至少选择一个适配性别')
    return false
  }
  if (!form.personalities.length) {
    ElMessage.warning('请至少选择一个适配性格')
    return false
  }
  return true
}

const resetPersonalityForm = () => {
  personalityForm.id = null
  personalityForm.personalityName = ''
  personalityForm.gender = 'female'
  personalityForm.personalityPrompt = ''
  personalityForm.sortOrder = 10
  personalityForm.enabled = true
}

const openPersonalityCreate = () => {
  resetPersonalityForm()
  personalityDialogVisible.value = true
}

const openPersonalityEdit = (row) => {
  personalityForm.id = row.id
  personalityForm.personalityName = row.personalityName || ''
  personalityForm.gender = row.gender || 'female'
  personalityForm.personalityPrompt = row.personalityPrompt || ''
  personalityForm.sortOrder = row.sortOrder ?? 10
  personalityForm.enabled = !!row.enabled
  personalityDialogVisible.value = true
}

const validatePersonalityForm = () => {
  if (!personalityForm.personalityName.trim()) {
    ElMessage.warning('请填写性格名称')
    return false
  }
  if (!personalityForm.personalityPrompt.trim()) {
    ElMessage.warning('请填写性格设定词')
    return false
  }
  return true
}

const save = async () => {
  if (!validateForm()) {
    return
  }
  saving.value = true
  try {
    const payload = {
      category: form.category.trim(),
      title: form.title.trim(),
      userViewPrompt: form.userViewPrompt.trim(),
      aiSystemPrompt: form.aiSystemPrompt.trim(),
      openingLine: form.openingLine.trim(),
      genders: form.genders,
      personalities: form.personalities,
      enabled: form.enabled
    }

    if (form.id) {
      await updateAdminAiSceneApi(form.id, payload)
      ElMessage.success('场景更新成功')
    } else {
      await createAdminAiSceneApi(payload)
      ElMessage.success('场景新增成功')
    }

    dialogVisible.value = false
    await loadData()
  } catch (error) {
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

const remove = async (id) => {
  try {
    await deleteAdminAiSceneApi(id)
    ElMessage.success('删除成功')
    if (tableData.value.length === 1 && pager.page > 1) {
      pager.page -= 1
    }
    await loadData()
  } catch (error) {
    ElMessage.error(error?.message || '删除失败，请稍后重试')
  }
}

const savePersonality = async () => {
  if (!validatePersonalityForm()) {
    return
  }
  personalitySaving.value = true
  try {
    const payload = {
      personalityName: personalityForm.personalityName.trim(),
      gender: personalityForm.gender,
      personalityPrompt: personalityForm.personalityPrompt.trim(),
      sortOrder: personalityForm.sortOrder ?? 0,
      enabled: personalityForm.enabled
    }

    if (personalityForm.id) {
      await updateAdminAiPersonalityApi(personalityForm.id, payload)
      ElMessage.success('性格配置更新成功')
    } else {
      await createAdminAiPersonalityApi(payload)
      ElMessage.success('性格配置新增成功')
    }

    personalityDialogVisible.value = false
    await loadPersonalityData()
    await loadPersonalityOptionsForScene()
  } catch (error) {
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  } finally {
    personalitySaving.value = false
  }
}

const removePersonality = async (id) => {
  try {
    await deleteAdminAiPersonalityApi(id)
    ElMessage.success('删除成功')
    if (personalityTableData.value.length === 1 && personalityPager.page > 1) {
      personalityPager.page -= 1
    }
    await loadPersonalityData()
    await loadPersonalityOptionsForScene()
  } catch (error) {
    ElMessage.error(error?.message || '删除失败，请稍后重试')
  }
}

onMounted(() => {
  loadData()
  loadPersonalityData()
  loadPersonalityOptionsForScene()
})
</script>

<style scoped>
.ai-manage-page {
  height: calc(100vh - 116px);
  min-height: 620px;
  width: 100%;
  overflow: hidden;
}

.ai-manage-scroll {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  width: 100%;
}

.ai-manage-scroll .page-head,
.ai-manage-scroll .admin-card {
  width: 100%;
  max-width: 100%;
}

.ai-manage-scroll .admin-table-card {
  overflow: hidden;
}

.ai-manage-scroll :deep(.el-table) {
  width: 100%;
  table-layout: fixed;
}

.ai-manage-scroll :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}

.dashboard-wrap {
  width: 100%;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.dashboard-card {
  border: 1px solid #d7deed;
  background: #fff;
  border-radius: 1.5rem;
  box-shadow: 0 8px 12px rgba(228, 228, 228, 0.45);
  padding: 1.4rem 1.6rem;
  text-align: left;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: all 0.2s ease;
}

.dashboard-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 22px rgba(94, 108, 140, 0.24);
}

.dashboard-card.active {
  border-color: #9ab2e7;
  box-shadow: 0 12px 24px rgba(57, 91, 162, 0.22);
}

.dashboard-image {
  width: 64px;
  height: 64px;
  border-radius: 999px;
  background: #f4f7ff;
  flex-shrink: 0;
}

.dashboard-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.dashboard-label {
  color: #41557f;
  font-size: 1.06rem;
  font-weight: 700;
}

.dashboard-count {
  color: #1f4ea0;
  font-size: 1.5rem;
  line-height: 1;
}

.page-tools-compact {
  margin-left: auto;
  flex: 1;
  flex-wrap: nowrap;
  justify-content: flex-end;
  gap: 8px;
  min-width: 0;
}

.tool-btn,
.tool-select {
  width: 96px;
}

.tool-input {
  width: auto;
  flex: 1;
  min-width: 180px;
  max-width: 320px;
}

@media (max-width: 1200px) {
  .tool-input {
    min-width: 150px;
    max-width: 220px;
  }
}

@media (max-width: 860px) {
  .ai-manage-page {
    height: calc(100vh - 92px);
    min-height: 560px;
  }

  .page-head {
    flex-direction: column;
    align-items: stretch;
  }

  .page-tools {
    width: 100%;
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .tool-btn,
  .tool-select,
  .tool-input {
    width: 100%;
  }

  .page-tools-compact {
    flex-wrap: wrap;
  }
}
</style>
