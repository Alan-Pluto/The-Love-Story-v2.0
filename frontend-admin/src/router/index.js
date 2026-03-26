import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import AdminLayout from '../components/AdminLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import SiteConfigView from '../views/SiteConfigView.vue'
import MessageManageView from '../views/MessageManageView.vue'
import LovelistManageView from '../views/LovelistManageView.vue'
import AlbumManageView from '../views/AlbumManageView.vue'
import ArticleManageView from '../views/ArticleManageView.vue'
import UserManageView from '../views/UserManageView.vue'
import SecurityManageView from '../views/SecurityManageView.vue'
import AiManageView from '../views/AiManageView.vue'

const router = createRouter({
  history: createWebHistory('/admin/'),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: AdminLayout,
      children: [
        { path: '', component: DashboardView },
        { path: 'config/site', component: SiteConfigView },
        { path: 'messages', component: MessageManageView },
        { path: 'security', component: SecurityManageView },
        { path: 'users', component: UserManageView },
        { path: 'articles', component: ArticleManageView },
        { path: 'ai', component: AiManageView },
        { path: 'lovelist', component: LovelistManageView },
        { path: 'album', component: AlbumManageView }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const authStore = useAuthStore()
  if (to.path !== '/login' && !authStore.token) {
    return '/login'
  }
  if (authStore.token && authStore.needBindAdminEmail && to.path !== '/users') {
    return '/users?forceBindEmail=1'
  }
  if (to.path === '/login' && authStore.token) {
    if (authStore.needBindAdminEmail) {
      return '/users?forceBindEmail=1'
    }
    return '/'
  }
  return true
})

export default router
