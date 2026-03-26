<template>
  <div>
    <div class="page-head">
      <h2>用户管理</h2>
      <div class="page-tools">
        <el-button @click="openSmtpConfig">管理员邮箱配置</el-button>
        <el-button type="primary" @click="openCreate">新增情侣账号</el-button>
      </div>
    </div>

    <div v-if="authStore.needBindAdminEmail" class="admin-card force-bind-card">
      <h3>请先完成管理员邮箱配置</h3>
      <p>当前管理员邮箱未配置，系统将限制其他管理页面访问。请先完成管理员邮箱与SMTP参数配置。</p>
      <el-button type="warning" @click="openSmtpConfig">立即配置</el-button>
    </div>

    <div class="admin-card users-tip-card">
      <h3>账号提示</h3>
      <p>
        系统保留管理员账号，情侣账号最多创建 <b>{{ stats.maxCoupleUsers }}</b> 个，当前已创建
        <b>{{ stats.coupleUsers }}</b> 个。
      </p>
      <p>
        管理员邮箱状态：
        <el-tag size="small" :type="stats.adminEmailConfigured ? 'success' : 'warning'">
          {{ stats.adminEmailConfigured ? '已配置' : '未配置' }}
        </el-tag>
      </p>
    </div>

    <div class="admin-card admin-table-card">
      <div class="users-table-shell">
        <el-table :data="tableData" stripe class="users-table" table-layout="fixed">
          <el-table-column prop="id" label="ID" width="90" align="center" />
          <el-table-column prop="username" label="用户名" width="180" align="center" show-overflow-tooltip />
          <el-table-column prop="email" label="邮箱" min-width="230" align="center" show-overflow-tooltip />
          <el-table-column label="角色" width="120" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.isAdmin ? 'danger' : 'success'">{{ scope.row.isAdmin ? '管理员' : '情侣账号' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" align="center" />
          <el-table-column prop="updatedAt" label="更新时间" min-width="180" align="center" />
          <el-table-column label="操作" width="150" align="center">
            <template #default="scope">
              <el-button link type="primary" :disabled="scope.row.isAdmin" @click="edit(scope.row)">编辑</el-button>
              <el-popconfirm
                v-if="!scope.row.isAdmin"
                title="确认删除该用户？"
                @confirm="remove(scope.row.id)"
              >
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
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑用户' : '新增情侣账号'"
      width="620px"
      destroy-on-close
    >
      <el-form :model="form" label-width="98px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入登录用户名" clearable />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" clearable />
        </el-form-item>

        <el-form-item v-if="!form.id" label="邮箱验证码">
          <div class="verify-code-wrap">
            <el-input v-model="form.verifyCode" placeholder="请输入6位验证码" clearable maxlength="6" />
            <el-button :disabled="!canSendCode" :loading="sendingCode" @click="sendEmailCode">
              {{ sendCodeText }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item :label="form.id ? '新密码' : '密码'">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="form.id ? '留空表示不修改' : '请输入密码，至少6位'"
          />
        </el-form-item>

        <el-form-item label="确认密码">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入密码"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="smtpDialogVisible" title="管理员邮箱与SMTP配置" width="660px" destroy-on-close>
      <el-form :model="smtpForm" label-width="130px">
        <el-form-item label="管理员邮箱">
          <el-input v-model="smtpForm.adminEmail" placeholder="例如：admin@example.com" clearable />
        </el-form-item>

        <el-form-item label="SMTP Host">
          <el-input v-model="smtpForm.smtpHost" placeholder="例如：smtp.qq.com" clearable />
        </el-form-item>

        <el-form-item label="SMTP Port">
          <el-input-number v-model="smtpForm.smtpPort" :min="1" :max="65535" controls-position="right" />
        </el-form-item>

        <el-form-item label="SMTP 用户名">
          <el-input v-model="smtpForm.smtpUsername" placeholder="请填写发件邮箱地址，例如：admin@example.com" clearable />
        </el-form-item>

        <el-form-item label="SMTP 密码/令牌">
          <el-input v-model="smtpForm.smtpPassword" type="password" show-password placeholder="邮箱授权码或密码" />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="smtpForm.smtpSslEnable">启用 SSL</el-checkbox>
          <el-checkbox v-model="smtpForm.smtpStarttlsEnable" style="margin-left: 18px;">启用 STARTTLS</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="onSmtpDialogCancel">取消</el-button>
        <el-button type="primary" :loading="savingSmtp" @click="saveSmtpConfig">保存配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import {
  createAdminUserApi,
  deleteAdminUserApi,
  getAdminSmtpConfigApi,
  getAdminUserStatsApi,
  getAdminUsersApi,
  sendAdminUserEmailCodeApi,
  updateAdminSmtpConfigApi,
  updateAdminUserApi
} from '../api/modules/users'

const route = useRoute()
const authStore = useAuthStore()

const saving = ref(false)
const sendingCode = ref(false)
const sendingCodeCountdown = ref(0)
const smtpDialogVisible = ref(false)
const savingSmtp = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)

const pager = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const stats = reactive({
  totalUsers: 0,
  coupleUsers: 0,
  maxCoupleUsers: 2,
  canCreateCoupleUsers: true,
  adminEmailConfigured: false
})

const form = reactive({
  id: null,
  username: '',
  email: '',
  verifyCode: '',
  password: '',
  confirmPassword: ''
})

const smtpForm = reactive({
  adminEmail: '',
  smtpHost: '',
  smtpPort: 465,
  smtpUsername: '',
  smtpPassword: '',
  smtpSslEnable: true,
  smtpStarttlsEnable: false
})

let codeTimer = null

const canSendCode = computed(() => {
  return !!form.email.trim() && sendingCodeCountdown.value === 0
})

const sendCodeText = computed(() => {
  return sendingCodeCountdown.value > 0 ? `${sendingCodeCountdown.value}s后重试` : '发送验证码'
})

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const loadStats = async () => {
  const res = await getAdminUserStatsApi()
  stats.totalUsers = res.totalUsers || 0
  stats.coupleUsers = res.coupleUsers || 0
  stats.maxCoupleUsers = res.maxCoupleUsers || 2
  stats.canCreateCoupleUsers = !!res.canCreateCoupleUsers
  stats.adminEmailConfigured = !!res.adminEmailConfigured
  if (stats.adminEmailConfigured) {
    authStore.setNeedBindAdminEmail(false)
  }
}

const loadData = async () => {
  const res = await getAdminUsersApi({
    page: pager.page,
    pageSize: pager.pageSize
  })
  tableData.value = res.records || []
  pager.total = res.total || 0
}

const onPageChange = (page) => {
  pager.page = page
  loadData()
}

const resetForm = () => {
  form.id = null
  form.username = ''
  form.email = ''
  form.verifyCode = ''
  form.password = ''
  form.confirmPassword = ''
}

const openCreate = () => {
  if (!stats.canCreateCoupleUsers) {
    ElMessage.warning('情侣账号已达到上限（2个）')
    return
  }
  resetForm()
  dialogVisible.value = true
}

const edit = (row) => {
  if (row.isAdmin) {
    ElMessage.warning('管理员账号不可在此处编辑')
    return
  }
  form.id = row.id
  form.username = row.username || ''
  form.email = row.email || ''
  form.verifyCode = ''
  form.password = ''
  form.confirmPassword = ''
  dialogVisible.value = true
}

const startCodeCountdown = () => {
  sendingCodeCountdown.value = 60
  if (codeTimer) {
    clearInterval(codeTimer)
  }
  codeTimer = setInterval(() => {
    if (sendingCodeCountdown.value <= 1) {
      clearInterval(codeTimer)
      codeTimer = null
      sendingCodeCountdown.value = 0
      return
    }
    sendingCodeCountdown.value -= 1
  }, 1000)
}

const sendEmailCode = async () => {
  const email = form.email.trim()
  if (!emailRegex.test(email)) {
    ElMessage.warning('请输入正确的邮箱格式')
    return
  }
  sendingCode.value = true
  try {
    await sendAdminUserEmailCodeApi({ email })
    ElMessage.success('验证码已发送，请注意查收')
    startCodeCountdown()
  } catch (error) {
    const message = String(error?.message || '')
    if (message.includes('timeout')) {
      ElMessage.error('验证码发送请求超时，请稍后重试')
      return
    }
    if (message.includes('SMTP用户名配置错误')) {
      ElMessage.error('SMTP用户名配置错误，请使用发件邮箱地址进行配置')
      return
    }
    ElMessage.error(message || '验证码发送失败，请检查SMTP配置')
  } finally {
    sendingCode.value = false
  }
}

const save = async () => {
  const username = form.username.trim()
  const email = form.email.trim()
  const password = form.password.trim()
  const confirmPassword = form.confirmPassword.trim()

  if (!username) {
    ElMessage.warning('请输入用户名')
    return
  }

  if (email && !emailRegex.test(email)) {
    ElMessage.warning('请输入正确的邮箱格式')
    return
  }

  if (!form.id && !email) {
    ElMessage.warning('新增用户时邮箱不能为空')
    return
  }

  if (!form.id && !form.verifyCode.trim()) {
    ElMessage.warning('新增用户时邮箱验证码不能为空')
    return
  }

  if (!form.id && !password) {
    ElMessage.warning('新增用户时密码不能为空')
    return
  }

  if (password && !confirmPassword) {
    ElMessage.warning('请输入确认密码')
    return
  }

  if (password && password !== confirmPassword) {
    ElMessage.warning('两次输入密码不一致')
    return
  }

  if (password && password.length < 6) {
    ElMessage.warning('密码长度不能小于6位')
    return
  }

  saving.value = true
  try {
    if (form.id) {
      const payload = {
        username,
        email,
        password
      }
      await updateAdminUserApi(form.id, payload)
      ElMessage.success('用户更新成功')
    } else {
      const payload = {
        username,
        email,
        verifyCode: form.verifyCode.trim(),
        password
      }
      await createAdminUserApi(payload)
      ElMessage.success('用户创建成功')
    }

    dialogVisible.value = false
    resetForm()
    await Promise.all([loadData(), loadStats()])
  } catch (error) {
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

const remove = async (id) => {
  await deleteAdminUserApi(id)
  ElMessage.success('用户删除成功')
  if (tableData.value.length === 1 && pager.page > 1) {
    pager.page -= 1
  }
  await Promise.all([loadData(), loadStats()])
}

const openSmtpConfig = async () => {
  await loadSmtpConfig()
  smtpDialogVisible.value = true
}

const loadSmtpConfig = async () => {
  const res = await getAdminSmtpConfigApi()
  smtpForm.adminEmail = res.adminEmail || ''
  smtpForm.smtpHost = res.smtpHost || ''
  smtpForm.smtpPort = res.smtpPort || 465
  smtpForm.smtpUsername = res.smtpUsername || ''
  smtpForm.smtpPassword = res.smtpPassword || ''
  smtpForm.smtpSslEnable = !!res.smtpSslEnable
  smtpForm.smtpStarttlsEnable = !!res.smtpStarttlsEnable
}

const onSmtpDialogCancel = () => {
  if (authStore.needBindAdminEmail) {
    ElMessage.warning('请先完成管理员邮箱配置')
    return
  }
  smtpDialogVisible.value = false
}

const saveSmtpConfig = async () => {
  if (!emailRegex.test(smtpForm.adminEmail.trim())) {
    ElMessage.warning('请输入正确的管理员邮箱')
    return
  }
  if (!smtpForm.smtpHost.trim()) {
    ElMessage.warning('SMTP Host 不能为空')
    return
  }
  if (!smtpForm.smtpUsername.trim()) {
    ElMessage.warning('SMTP 用户名不能为空')
    return
  }
  if (!emailRegex.test(smtpForm.smtpUsername.trim())) {
    ElMessage.warning('SMTP用户名必须使用发件邮箱地址进行配置，例如：admin@example.com')
    return
  }
  if (!smtpForm.smtpPassword.trim()) {
    ElMessage.warning('SMTP 密码或令牌不能为空')
    return
  }

  savingSmtp.value = true
  try {
    await updateAdminSmtpConfigApi({
      adminEmail: smtpForm.adminEmail.trim(),
      smtpHost: smtpForm.smtpHost.trim(),
      smtpPort: Number(smtpForm.smtpPort),
      smtpUsername: smtpForm.smtpUsername.trim(),
      smtpPassword: smtpForm.smtpPassword.trim(),
      smtpSslEnable: !!smtpForm.smtpSslEnable,
      smtpStarttlsEnable: !!smtpForm.smtpStarttlsEnable
    })
    ElMessage.success('管理员邮箱配置已保存')
    smtpDialogVisible.value = false
    authStore.setNeedBindAdminEmail(false)
    await Promise.all([loadData(), loadStats()])
  } finally {
    savingSmtp.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadData(), loadStats()])
  if (route.query.forceBindEmail === '1' || authStore.needBindAdminEmail) {
    await openSmtpConfig()
  }
})

onBeforeUnmount(() => {
  if (codeTimer) {
    clearInterval(codeTimer)
    codeTimer = null
  }
})
</script>

<style scoped>
.force-bind-card {
  margin-bottom: 14px;
  background: linear-gradient(135deg, #fff6e9 0%, #fffdf7 70%);
  border-color: #f5d9a8;
}

.force-bind-card h3 {
  margin: 0;
  color: #b46a00;
  font-size: 18px;
}

.force-bind-card p {
  margin: 8px 0 14px;
  color: #8a5c12;
  line-height: 1.6;
}

.users-tip-card {
  margin-bottom: 14px;
  background: linear-gradient(135deg, var(--admin-primary-weak) 0%, var(--admin-card) 70%);
}

.users-tip-card h3 {
  margin: 0;
  color: var(--admin-text);
  font-size: 18px;
}

.users-tip-card p {
  margin: 8px 0 0;
  color: var(--admin-muted);
  line-height: 1.6;
}

.users-tip-card b {
  color: var(--admin-primary);
}

.users-table {
  width: 100%;
}

.users-table-shell {
  width: 100%;
}

.users-table :deep(.el-table__cell) {
  padding-top: 9px;
  padding-bottom: 9px;
}

.users-table :deep(.cell) {
  white-space: nowrap;
  text-align: center;
}

.verify-code-wrap {
  width: 100%;
  display: flex;
  gap: 10px;
}

.verify-code-wrap .el-input {
  flex: 1;
}

.admin-table-card .pager {
  margin-top: 14px;
  display: flex;
  justify-content: center;
}
</style>
