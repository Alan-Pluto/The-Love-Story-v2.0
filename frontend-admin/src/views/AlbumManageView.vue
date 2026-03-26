<template>
  <div>
    <div class="page-head">
      <h2>相册管理</h2>
      <div class="page-tools">
        <el-input
          v-model="query.keyword"
          class="search-input"
          placeholder="搜索描述，回车查询"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
        <el-button type="primary" @click="openCreate">新增图片</el-button>
      </div>
    </div>

    <div class="admin-card admin-table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="imgDatd" label="日期" width="160" />
        <el-table-column prop="imgText" label="描述" min-width="220" />
        <el-table-column label="预览" width="120">
          <template #default="scope">
            <img :src="scope.row.imgUrl" alt="preview" class="preview" />
          </template>
        </el-table-column>
        <el-table-column prop="imgUrl" label="图片链接" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button link type="primary" @click="edit(scope.row)">编辑</el-button>
            <el-popconfirm title="确认删除该图片？" @confirm="remove(scope.row.id)">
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

    <CrudFormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑图片' : '新增图片'"
      width="660px"
      label-width="78px"
      :loading="saving"
      :form-model="form"
      :fields="dialogFields"
      @submit="save"
    />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudFormDialog from '../components/CrudFormDialog.vue'
import {
  createAdminAlbumApi,
  deleteAdminAlbumApi,
  getAdminAlbumApi,
  updateAdminAlbumApi
} from '../api/modules/album'

const saving = ref(false)
const tableData = ref([])
const query = reactive({
  keyword: ''
})
const dialogVisible = ref(false)
const pager = reactive({
  page: 1,
  pageSize: 5,
  total: 0
})
const form = reactive({
  id: null,
  imgDatd: '',
  imgText: '',
  imgUrl: ''
})

const dialogFields = [
  {
    prop: 'imgDatd',
    label: '日期',
    placeholder: '如：2026-02-28',
    col: { md: 24, sm: 24 }
  },
  {
    prop: 'imgText',
    label: '描述',
    placeholder: '请输入图片描述',
    col: { md: 24, sm: 24 }
  },
  {
    prop: 'imgUrl',
    label: '图片',
    type: 'image',
    placeholder: '请输入图片URL，或点击上传',
    col: { md: 24, sm: 24 }
  }
]

/**
 * 按分页和关键词加载相册列表。
 */
const loadData = async () => {
  const res = await getAdminAlbumApi({
    page: pager.page,
    pageSize: pager.pageSize,
    keyword: query.keyword
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

/**
 * 触发关键词查询并重置页码。
 */
const onSearch = () => {
  pager.page = 1
  loadData()
}

/**
 * 分页切换后重新拉取相册数据。
 */
const onPageChange = (page) => {
  pager.page = page
  loadData()
}

/**
 * 打开新增图片弹窗。
 */
const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

/**
 * 重置相册编辑表单。
 */
const resetForm = () => {
  form.id = null
  form.imgDatd = ''
  form.imgText = ''
  form.imgUrl = ''
}

/**
 * 打开编辑弹窗并回填当前图片信息。
 */
const edit = (row) => {
  form.id = row.id
  form.imgDatd = row.imgDatd
  form.imgText = row.imgText
  form.imgUrl = row.imgUrl
  dialogVisible.value = true
}

/**
 * 校验并保存相册记录（新增或更新）。
 */
const save = async () => {
  if (!form.imgDatd.trim() || !form.imgText.trim() || !form.imgUrl.trim()) {
    ElMessage.warning('请填写完整信息')
    return
  }
  saving.value = true
  try {
    const payload = {
      imgDatd: form.imgDatd.trim(),
      imgText: form.imgText.trim(),
      imgUrl: form.imgUrl.trim()
    }
    if (form.id) {
      await updateAdminAlbumApi(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createAdminAlbumApi(payload)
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
 * 删除相册记录并在必要时回退页码。
 */
const remove = async (id) => {
  await deleteAdminAlbumApi(id)
  ElMessage.success('删除成功')
  if (tableData.value.length === 1 && pager.page > 1) {
    pager.page -= 1
  }
  await loadData()
}

onMounted(loadData)
</script>
