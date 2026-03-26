<template>
  <div class="page">
    <div class="card">
      <div class="brand">Like_Girl Admin</div>
      <h2>欢迎回来</h2>
      <p class="tip">愿得一人心 · 白首不相离</p>

      <el-form :model="form" label-position="top" class="login-form">
        <el-form-item label="用户名">
          <el-input v-model="form.username" clearable />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password type="password" @keyup.enter="onSubmit" />
        </el-form-item>

        <el-button class="submit-btn" type="primary" :loading="loading" @click="onSubmit">登录</el-button>
      </el-form>

      <p class="foot-note">Love Story · Admin Panel</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { loginApi } from '../api/modules/auth'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: 'loveww'
})

/**
 * 提交后台登录表单，成功后写入登录态并按初始化状态跳转。
 */
const onSubmit = async () => {
  try {
    loading.value = true
    const res = await loginApi(form)

    authStore.setLogin(res)
    ElMessage.success('登录成功')

    if (res?.needBindAdminEmail && res?.username === 'admin') {
      try {
        await ElMessageBox.confirm(
          '检测到管理员邮箱尚未配置，请先完成管理员邮箱与SMTP配置后再继续其他管理操作。',
          '安全配置提醒',
          {
            confirmButtonText: '立即配置',
            cancelButtonText: '稍后处理',
            type: 'warning'
          }
        )
      } finally {
        router.push('/users?forceBindEmail=1')
      }
      return
    }

    if (res?.needInitCoupleUsers && res?.username === 'admin') {
      try {
        await ElMessageBox.confirm(
          '检测到情侣账号尚未完成初始化，请前往“用户管理”创建两个情侣账号。',
          '初始化提醒',
          {
            confirmButtonText: '立即前往',
            cancelButtonText: '稍后处理',
            type: 'warning'
          }
        )
        router.push('/users')
      } catch {
        router.push('/')
      }
      return
    }

    router.push('/')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background-image:
    linear-gradient(120deg, rgba(26, 37, 65, 0.58), rgba(39, 65, 122, 0.52)),
    url('/Style/img/Cover.webp');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.card {
  width: 440px;
  max-width: 100%;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid rgba(231, 235, 242, 0.9);
  border-radius: 18px;
  box-shadow: 0 18px 40px rgba(29, 41, 74, 0.22);
  backdrop-filter: blur(4px);
  padding: 28px 26px 22px;
  text-align: center;
}

.brand {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
  padding: 6px 12px;
  border-radius: 999px;
  color: #4f6389;
  background: #eef3ff;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.6px;
}

h2 {
  margin: 0;
  font-size: 28px;
  color: #2f3b53;
  line-height: 1.2;
}

.tip {
  margin: 8px 0 18px;
  color: #7f8da4;
  font-size: 14px;
}

.login-form {
  text-align: left;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
}

.foot-note {
  margin: 14px 0 0;
  color: #93a0b5;
  font-size: 12px;
}
</style>
