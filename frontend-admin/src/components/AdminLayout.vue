<template>
  <div class="admin-shell">
    <header class="admin-topbar">
      <div class="top-brand-wrap">
        <div class="top-brand-text">
          <div class="side-title">Love Story</div>
          <div class="side-subtitle">Admin Console</div>
        </div>
      </div>
      <div class="top-actions">
        <el-dropdown trigger="click" placement="bottom-end" popper-class="admin-user-menu" @command="handleUserCommand">
          <button class="username-pill username-trigger" type="button">
            <span>{{ authStore.username || 'admin' }}</span>
            <el-icon class="username-arrow"><ArrowDown /></el-icon>
          </button>

          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                <span>修改信息</span>
              </el-dropdown-item>
              <el-dropdown-item command="password">
                <el-icon><Lock /></el-icon>
                <span>修改密码</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <el-button class="logout-btn" text aria-label="退出" title="退出" @click="logout">
          <el-icon><LogoutDoorIcon /></el-icon>
        </el-button>
      </div>
    </header>

    <div class="admin-main">
      <aside class="admin-sidebar">
        <nav class="admin-nav">
          <router-link to="/" :class="{ active: route.path === '/' }"><span class="nav-label">后台首页</span></router-link>
          <router-link to="/config/site" :class="{ active: route.path.startsWith('/config/site') }"><span class="nav-label">基本设置</span></router-link>
          <router-link to="/users" :class="{ active: route.path.startsWith('/users') }"><span class="nav-label">用户管理</span></router-link>
          <router-link to="/security" :class="{ active: route.path.startsWith('/security') }"><span class="nav-label">安全管理</span></router-link>
          <router-link to="/ai" :class="{ active: route.path.startsWith('/ai') }"><span class="nav-label">AI管理</span></router-link>
          <router-link to="/messages" :class="{ active: route.path.startsWith('/messages') }"><span class="nav-label">留言管理</span></router-link>
          <router-link to="/articles" :class="{ active: route.path.startsWith('/articles') }"><span class="nav-label">文章管理</span></router-link>
          <router-link to="/lovelist" :class="{ active: route.path.startsWith('/lovelist') }"><span class="nav-label">恋爱清单</span></router-link>
          <router-link to="/album" :class="{ active: route.path.startsWith('/album') }"><span class="nav-label">恋爱相册</span></router-link>
        </nav>

        <div class="side-foot">「愿得一人心，白首不相离」</div>
      </aside>

      <main class="admin-content">
        <router-view />
      </main>
    </div>

    <el-dialog v-model="profileDialogVisible" title="修改信息" width="430px" class="admin-user-dialog">
      <el-form label-width="84px">
        <el-form-item label="管理员名称">
          <el-input v-model="profileForm.username" maxlength="20" placeholder="请输入管理员名称" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="profileDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="profileSubmitting" @click="submitProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="430px" class="admin-user-dialog">
      <el-form label-width="84px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSubmitting" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowDown, Lock, User } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import LogoutDoorIcon from './icons/LogoutDoorIcon.vue'
import { getProfileApi, updatePasswordApi, updateProfileApi } from '../api/modules/auth'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const profileDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const profileSubmitting = ref(false)
const passwordSubmitting = ref(false)

const profileForm = reactive({
  username: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  loadProfile()
})

/**
 * 加载当前管理员资料并同步到全局登录状态。
 */
const loadProfile = async () => {
  try {
    const profile = await getProfileApi()
    if (profile?.username) {
      authStore.setUsername(profile.username)
    }
  } catch (error) {
    console.warn(error)
  }
}

/**
 * 处理用户菜单命令并打开对应弹窗。
 */
const handleUserCommand = (command) => {
  if (command === 'profile') {
    profileForm.username = authStore.username || 'admin'
    profileDialogVisible.value = true
    return
  }

  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

/**
 * 提交管理员昵称修改。
 */
const submitProfile = async () => {
  const username = profileForm.username.trim()
  if (!username) {
    ElMessage.warning('管理员名称不能为空')
    return
  }

  try {
    profileSubmitting.value = true
    const profile = await updateProfileApi({ username })
    authStore.setUsername(profile?.username || username)
    ElMessage.success('管理员信息已更新')
    profileDialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || '更新失败')
  } finally {
    profileSubmitting.value = false
  }
}

/**
 * 校验并提交管理员密码修改。
 */
const submitPassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请完整填写密码信息')
    return
  }

  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }

  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }

  try {
    passwordSubmitting.value = true
    await updatePasswordApi({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordDialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || '密码修改失败')
  } finally {
    passwordSubmitting.value = false
  }
}

/**
 * 清理登录态并跳转到登录页。
 */
const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>
