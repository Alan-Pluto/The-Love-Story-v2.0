import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    username: localStorage.getItem('admin_username') || '',
    needBindAdminEmail: localStorage.getItem('admin_need_bind_email') === '1'
  }),
  actions: {
    setLogin(payload) {
      this.token = payload.token
      this.username = payload.username
      this.needBindAdminEmail = !!payload.needBindAdminEmail
      localStorage.setItem('admin_token', payload.token)
      localStorage.setItem('admin_username', payload.username)
      localStorage.setItem('admin_need_bind_email', this.needBindAdminEmail ? '1' : '0')
    },
    setUsername(username) {
      this.username = username
      localStorage.setItem('admin_username', username)
    },
    setNeedBindAdminEmail(needBind) {
      this.needBindAdminEmail = !!needBind
      localStorage.setItem('admin_need_bind_email', this.needBindAdminEmail ? '1' : '0')
    },
    logout() {
      this.token = ''
      this.username = ''
      this.needBindAdminEmail = false
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_username')
      localStorage.removeItem('admin_need_bind_email')
    }
  }
})
