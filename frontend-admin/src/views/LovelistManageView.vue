<template>
  <div>
    <div class="page-head">
      <h2>恋爱清单</h2>
      <div class="page-tools">
        <el-input
          v-model="query.keyword"
          class="search-input"
          placeholder="搜索清单内容，回车查询"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
        <el-button type="primary" @click="openCreate">新增清单</el-button>
      </div>
    </div>

    <div class="admin-card admin-table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="scope">{{ scope.row.icon === 1 ? '已完成' : '未完成' }}</template>
        </el-table-column>
        <el-table-column prop="eventname" label="点滴内容" min-width="260" />
        <el-table-column prop="imgurl" label="图片链接" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button link type="primary" @click="edit(scope.row)">编辑</el-button>
            <el-popconfirm title="确认删除该点滴？" @confirm="remove(scope.row.id)">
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
      :title="form.id ? '编辑清单' : '新增清单'"
      width="620px"
      label-width="72px"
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
  createAdminLovelistApi,
  deleteAdminLovelistApi,
  getAdminLovelistApi,
  updateAdminLovelistApi
} from '../api/modules/lovelist'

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
const form = reactive({
  id: null,
  icon: 0,
  eventname: '',
  imgurl: ''
})

const dialogFields = [
  {
    prop: 'icon',
    label: '状态',
    type: 'select',
    options: [
      { label: '未完成', value: 0 },
      { label: '已完成', value: 1 }
    ],
    style: 'width: 140px',
    col: { md: 24, sm: 24 }
  },
  {
    prop: 'eventname',
    label: '内容',
    placeholder: '请输入点滴内容',
    col: { md: 24, sm: 24 }
  },
  {
    prop: 'imgurl',
    label: '图片',
    type: 'image',
    placeholder: '请输入图片URL，或点击上传',
    col: { md: 24, sm: 24 }
  }
]

/**
 * 按分页与关键词加载恋爱清单数据。
 */
const loadData = async () => {
  const res = await getAdminLovelistApi({
    page: pager.page,
    pageSize: pager.pageSize,
    keyword: query.keyword
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

/**
 * 执行关键词搜索并回到第一页。
 */
const onSearch = () => {
  pager.page = 1
  loadData()
}

/**
 * 分页切换后刷新列表。
 */
const onPageChange = (page) => {
  pager.page = page
  loadData()
}

/**
 * 打开新增清单弹窗。
 */
const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

/**
 * 重置清单编辑表单。
 */
const resetForm = () => {
  form.id = null
  form.icon = 0
  form.eventname = ''
  form.imgurl = ''
}

/**
 * 打开编辑弹窗并回填当前行数据。
 */
const edit = (row) => {
  form.id = row.id
  form.icon = row.icon
  form.eventname = row.eventname
  form.imgurl = row.imgurl
  dialogVisible.value = true
}

/**
 * 校验并保存清单（新增或更新）。
 */
const save = async () => {
  if (!form.eventname.trim()) {
    ElMessage.warning('请填写清单内容')
    return
  }

  const isCompleted = Number(form.icon) === 1
  if (isCompleted && !form.imgurl.trim()) {
    ElMessage.warning('已完成状态请填写图片URL或上传图片')
    return
  }

  saving.value = true
  try {
    const payload = {
      icon: form.icon,
      eventname: form.eventname.trim(),
      imgurl: form.imgurl.trim()
    }
    if (form.id) {
      await updateAdminLovelistApi(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createAdminLovelistApi(payload)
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
 * 删除清单记录并在必要时回退页码。
 */
const remove = async (id) => {
  await deleteAdminLovelistApi(id)
  ElMessage.success('删除成功')
  if (tableData.value.length === 1 && pager.page > 1) {
    pager.page -= 1
  }
  await loadData()
}

onMounted(loadData)
</script>
