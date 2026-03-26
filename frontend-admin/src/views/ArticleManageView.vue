<template>
  <div>
    <div class="page-head">
      <h2>文章管理</h2>
      <div class="page-tools">
        <el-input
          v-model="query.keyword"
          class="search-input"
          placeholder="搜索标题/作者/内容，回车查询"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
        <el-button type="primary" @click="openCreate">新增文章</el-button>
      </div>
    </div>

    <div class="admin-card admin-table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="articletitle" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="articlename" label="作者" width="120" />
        <el-table-column prop="articletime" label="时间" width="160" />
        <el-table-column label="正文摘要" min-width="300" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ toExcerpt(scope.row.articletext) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="scope">
            <el-button link type="primary" @click="edit(scope.row)">编辑</el-button>
            <el-popconfirm title="确认删除该文章？" @confirm="remove(scope.row.id)">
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

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑文章' : '新增文章'"
      width="980px"
      destroy-on-close
      class="article-editor-dialog"
    >
      <el-form :model="form" label-position="top" class="article-form">
        <el-row :gutter="16">
          <el-col :md="8" :sm="24">
            <el-form-item label="标题">
              <el-input v-model="form.articletitle" placeholder="请输入标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :md="8" :sm="24">
            <el-form-item label="作者">
              <el-input v-model="form.articlename" placeholder="请输入作者" clearable />
            </el-form-item>
          </el-col>
          <el-col :md="8" :sm="24">
            <el-form-item label="时间">
              <el-input v-model="form.articletime" placeholder="如：2026-02-28" clearable />
            </el-form-item>
          </el-col>
          <el-col :md="24" :sm="24">
            <el-form-item label="卡片封面图 URL">
              <el-input v-model="form.articlebg" placeholder="建议填写 16:9 图片 URL，文章卡片将优先使用该图片" clearable />
            </el-form-item>
          </el-col>
          <el-col :md="24" :sm="24">
            <el-form-item label="正文">
              <div class="editor-wrap">
                <Toolbar class="editor-toolbar" :editor="editorRef" :default-config="toolbarConfig" mode="default" />
                <Editor
                  v-model="form.articletext"
                  class="editor-main"
                  :default-config="editorConfig"
                  mode="default"
                  @onCreated="handleEditorCreated"
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref, shallowRef, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { uploadAdminFileApi, uploadAdminImageApi } from '../api/modules/upload'
import {
  createAdminArticleApi,
  deleteAdminArticleApi,
  getAdminArticlesApi,
  updateAdminArticleApi
} from '../api/modules/articles'

const saving = ref(false)
const tableData = ref([])
const query = reactive({
  keyword: ''
})
const dialogVisible = ref(false)
const pager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})
const editorReady = ref(false)
const editorRef = shallowRef()
const dropdownObserver = ref(null)
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入正文内容...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const url = await uploadAdminImageApi(file)
        insertFn(url, file.name || '', url)
      }
    },
    uploadVideo: {
      async customUpload(file, insertFn) {
        const url = await uploadAdminFileApi(file)
        insertFn(url)
      }
    }
  }
}

const form = reactive({
  id: null,
  articletitle: '',
  articlename: '',
  articletime: '',
  articletext: '',
  articlebg: ''
})

const COVER_META_REG = /<!--\s*cover:\s*([^>]+?)\s*-->/i

/**
 * 从正文中提取封面注释元数据。
 */
const extractCoverMeta = (html) => {
  const matched = String(html || '').match(COVER_META_REG)
  return matched?.[1]?.trim() || ''
}

/**
 * 移除正文中的封面注释元数据。
 */
const stripCoverMeta = (html) => String(html || '').replace(/<!--\s*cover:[\s\S]*?-->/gi, '').trim()

/**
 * 去除HTML标签并返回纯文本。
 */
const stripHtml = (html) => stripCoverMeta(html).replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ').trim()

/**
 * 生成文章摘要文本用于列表展示。
 */
const toExcerpt = (html) => {
  const plain = stripHtml(html)
  if (!plain) {
    return '-'
  }
  return plain.length > 80 ? `${plain.slice(0, 80)}...` : plain
}

/**
 * 编辑器实例创建完成后的初始化逻辑。
 */
const handleEditorCreated = (editor) => {
  editorRef.value = editor
  editorReady.value = true
  nextTick(() => {
    setupDropdownAutoWidth()
  })
  if (form.articletext) {
    nextTick(() => {
      editorRef.value?.setHtml(form.articletext)
    })
  }
}

/**
 * 根据菜单项内容动态设置下拉面板宽度。
 */
const applyDropdownAutoWidth = (container) => {
  if (!container) {
    return
  }
  const items = Array.from(container.querySelectorAll('ul li'))
  if (!items.length) {
    return
  }
  let maxWidth = 0
  items.forEach((item) => {
    const itemWidth = item.scrollWidth
    if (itemWidth > maxWidth) {
      maxWidth = itemWidth
    }
  })
  const finalWidth = Math.max(220, Math.min(460, maxWidth + 48))
  container.style.width = `${finalWidth}px`
  container.style.minWidth = `${finalWidth}px`
}

/**
 * 监听并统一处理编辑器下拉菜单宽度。
 */
const setupDropdownAutoWidth = () => {
  if (dropdownObserver.value) {
    dropdownObserver.value.disconnect()
  }
  dropdownObserver.value = new MutationObserver(() => {
    const lists = document.querySelectorAll('.editor-wrap .w-e-select-list')
    lists.forEach((list) => {
      applyDropdownAutoWidth(list)
    })
  })
  dropdownObserver.value.observe(document.body, { childList: true, subtree: true })
  const lists = document.querySelectorAll('.editor-wrap .w-e-select-list')
  lists.forEach((list) => {
    applyDropdownAutoWidth(list)
  })
}

/**
 * 按分页与关键词加载文章列表。
 */
const loadData = async () => {
  const res = await getAdminArticlesApi({ page: pager.page, pageSize: pager.pageSize, keyword: query.keyword })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

/**
 * 执行文章检索并重置到第一页。
 */
const onSearch = () => {
  pager.page = 1
  loadData()
}

/**
 * 页码变化时刷新文章数据。
 */
const onPageChange = (page) => {
  pager.page = page
  loadData()
}

/**
 * 打开新增文章弹窗。
 */
const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

/**
 * 重置文章编辑表单与编辑器内容。
 */
const resetForm = () => {
  form.id = null
  form.articletitle = ''
  form.articlename = ''
  form.articletime = ''
  form.articletext = ''
  form.articlebg = ''
  if (editorRef.value) {
    editorRef.value.setHtml('')
  }
}

/**
 * 打开编辑弹窗并回填文章数据。
 */
const edit = (row) => {
  form.id = row.id
  form.articletitle = row.articletitle
  form.articlename = row.articlename
  form.articletime = row.articletime
  form.articlebg = String(row.articlebg || '').trim() || extractCoverMeta(row.articletext)
  form.articletext = stripCoverMeta(row.articletext || '')
  dialogVisible.value = true
  nextTick(() => {
    if (editorReady.value) {
      editorRef.value?.setHtml(form.articletext || '')
    }
  })
}

/**
 * 校验并保存文章（新增或更新）。
 */
const save = async () => {
  if (!form.articletitle.trim() || !form.articlename.trim() || !form.articletime.trim() || !stripHtml(form.articletext)) {
    ElMessage.warning('请填写完整信息')
    return
  }
  saving.value = true
  try {
    const payload = {
      articletitle: form.articletitle.trim(),
      articlename: form.articlename.trim(),
      articletime: form.articletime.trim(),
      articletext: stripCoverMeta(form.articletext).trim(),
      articlebg: String(form.articlebg || '').trim()
    }
    if (form.id) {
      await updateAdminArticleApi(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createAdminArticleApi(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    resetForm()
    await loadData()
  } finally {
    saving.value = false
  }
}

/**
 * 删除文章并在必要时回退页码。
 */
const remove = async (id) => {
  await deleteAdminArticleApi(id)
  ElMessage.success('删除成功')
  if (tableData.value.length === 1 && pager.page > 1) {
    pager.page -= 1
  }
  await loadData()
}

onMounted(loadData)

watch(dialogVisible, (visible) => {
  if (!visible) {
    resetForm()
    editorReady.value = false
  }
})

onBeforeUnmount(() => {
  if (dropdownObserver.value) {
    dropdownObserver.value.disconnect()
    dropdownObserver.value = null
  }
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})
</script>

<style scoped>
.article-form {
  padding: 0 6px;
}

.editor-wrap {
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid #e4e7ed;
}

.editor-main {
  min-height: 320px;
  max-height: 520px;
  overflow-y: auto;
}

:deep(.editor-main .w-e-text-container [data-slate-editor]) {
  min-height: 300px;
  line-height: 1.8;
}

:deep(.editor-main .w-e-text-container img) {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
}

:deep(.editor-main .w-e-text-container video) {
  max-width: 100%;
  border-radius: 8px;
}

:deep(.editor-wrap .w-e-drop-panel) {
  min-width: 220px;
}

:deep(.editor-wrap .w-e-bar-item .w-e-panel) {
  top: calc(100% + 6px) !important;
  bottom: auto !important;
}

:deep(.editor-wrap .w-e-select-list) {
  width: auto !important;
  min-width: 220px !important;
}

:deep(.editor-wrap .w-e-select-list ul) {
  max-height: 320px;
  overflow-y: auto;
}

:deep(.editor-wrap .w-e-select-list ul li) {
  white-space: nowrap;
}

:deep(.editor-wrap .w-e-panel-content .w-e-list-item) {
  white-space: nowrap;
  font-size: 13px;
  line-height: 1.7;
}

:deep(.editor-wrap .w-e-modal .w-e-modal-content) {
  max-width: 640px;
}

:deep(.article-editor-dialog .el-dialog__body) {
  padding-top: 12px;
}

:deep(.w-e-full-screen-container) {
  position: fixed !important;
  inset: 0 !important;
  width: 100vw !important;
  height: 100vh !important;
  z-index: 4000 !important;
  background: var(--el-bg-color);
}

:deep(.w-e-full-screen-container .editor-main),
:deep(.w-e-full-screen-container .w-e-text-container) {
  max-height: none !important;
  height: calc(100vh - 56px) !important;
}
</style>
