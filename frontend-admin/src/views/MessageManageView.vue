<template>
  <div>
    <div class="page-head">
      <h2>留言管理</h2>
      <div class="page-tools">
        <el-input
          v-model="query.keyword"
          class="search-input"
          placeholder="搜索昵称/QQ/内容，回车查询"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
      </div>
    </div>

    <div class="admin-card admin-table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="昵称" width="140" />
        <el-table-column prop="qq" label="QQ" width="140" />
        <el-table-column prop="text" label="留言内容" min-width="300" />
        <el-table-column prop="time" label="时间" width="180" />
        <el-table-column prop="city" label="城市" width="120" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-popconfirm title="确认删除这条留言？" @confirm="remove(scope.row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteAdminMessageApi, getAdminMessagesApi } from '../api/modules/messages'

const tableData = ref([])
const query = reactive({
  keyword: ''
})
const pager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

/**
 * 按分页与关键词加载留言列表。
 */
const loadData = async () => {
  const res = await getAdminMessagesApi({
    page: pager.page,
    pageSize: pager.pageSize,
    keyword: query.keyword
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

/**
 * 执行关键词检索并回到第一页。
 */
const onSearch = () => {
  pager.page = 1
  loadData()
}

/**
 * 页码切换后重新查询数据。
 */
const onPageChange = (page) => {
  pager.page = page
  loadData()
}

/**
 * 删除留言并在必要时回退页码。
 */
const remove = async (id) => {
  await deleteAdminMessageApi(id)
  ElMessage.success('删除成功')
  if (tableData.value.length === 1 && pager.page > 1) {
    pager.page -= 1
  }
  await loadData()
}

onMounted(loadData)
</script>
