<template>
  <div>
    <div class="page-head">
      <h2>安全管理</h2>
      <div class="page-tools">
        <el-button type="primary" style="width: 112px" @click="openAlertConfig">告警配置</el-button>
        <el-select v-model="query.riskLevel" style="width: 112px" placeholder="风险等级" clearable @change="onSearch">
          <el-option label="MEDIUM" value="MEDIUM" />
          <el-option label="HIGH" value="HIGH" />
          <el-option label="CRITICAL" value="CRITICAL" />
        </el-select>
        <el-input
          v-model="query.keyword"
          style="width: 420px"
          placeholder="搜索IP/留言QQ/留言内容/详情，回车查询"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
      </div>
    </div>

    <el-dialog v-model="configDialogVisible" title="安全告警配置" width="520px" destroy-on-close>
      <el-form label-width="130px">
        <el-form-item label="邮件提醒">
          <el-switch v-model="alertConfig.alertEnabled" />
        </el-form-item>
        <el-form-item label="最低阈值级别">
          <el-select v-model="alertConfig.minRiskLevel" style="width: 100%">
            <el-option label="MEDIUM（中风险及以上触发）" value="MEDIUM" />
            <el-option label="HIGH（高风险及以上触发）" value="HIGH" />
            <el-option label="CRITICAL（仅严重风险触发）" value="CRITICAL" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="configDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingConfig" @click="saveAlertConfig">保存配置</el-button>
      </template>
    </el-dialog>

    <div class="admin-card admin-table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="riskLevel" label="风险等级" width="120" align="center">
          <template #default="scope">
            <el-tag :type="riskTagType(scope.row.riskLevel)">{{ scope.row.riskLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="clientIp" label="来源IP" width="150" align="center" />
        <el-table-column prop="qq" label="留言QQ" width="130" align="center" />
        <el-table-column prop="content" label="留言内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="detail" label="事件详情" min-width="280" show-overflow-tooltip />
        <el-table-column prop="eventTime" label="触发时间" width="180" align="center" />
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
import {
  getAdminSecurityAlertConfigApi,
  getAdminSecurityEventsApi,
  updateAdminSecurityAlertConfigApi
} from '../api/modules/security'

const tableData = ref([])
const configDialogVisible = ref(false)
const savingConfig = ref(false)
const query = reactive({
  keyword: '',
  riskLevel: ''
})
const alertConfig = reactive({
  alertEnabled: false,
  minRiskLevel: 'HIGH'
})
const pager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadData = async () => {
  const res = await getAdminSecurityEventsApi({
    page: pager.page,
    pageSize: pager.pageSize,
    keyword: query.keyword,
    riskLevel: query.riskLevel
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

const onSearch = () => {
  pager.page = 1
  loadData()
}

const onPageChange = (page) => {
  pager.page = page
  loadData()
}

const openAlertConfig = async () => {
  await loadAlertConfig()
  configDialogVisible.value = true
}

const loadAlertConfig = async () => {
  const res = await getAdminSecurityAlertConfigApi()
  alertConfig.alertEnabled = !!res.alertEnabled
  alertConfig.minRiskLevel = String(res.minRiskLevel || 'HIGH').toUpperCase()
}

const saveAlertConfig = async () => {
  savingConfig.value = true
  try {
    await updateAdminSecurityAlertConfigApi({
      alertEnabled: alertConfig.alertEnabled,
      minRiskLevel: alertConfig.minRiskLevel
    })
    await loadAlertConfig()
    ElMessage.success('安全告警配置保存成功')
    configDialogVisible.value = false
  } catch (error) {
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  } finally {
    savingConfig.value = false
  }
}

const riskTagType = (riskLevel) => {
  const risk = String(riskLevel || '').toUpperCase()
  if (risk === 'CRITICAL') {
    return 'danger'
  }
  if (risk === 'HIGH') {
    return 'warning'
  }
  return 'info'
}

onMounted(async () => {
  await Promise.all([loadData(), loadAlertConfig()])
})
</script>
