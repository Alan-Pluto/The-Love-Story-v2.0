import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import ArticleListView from '../views/ArticleListView.vue'
import ListView from '../views/ListView.vue'
import ArticleDetailView from '../views/ArticleDetailView.vue'
import AlbumView from '../views/AlbumView.vue'
import MessageView from '../views/MessageView.vue'
import RobotView from '../views/RobotView.vue'
import SimulatorView from '../views/SimulatorView.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: HomeView },
    { path: '/articles', component: ArticleListView },
    { path: '/articles/:id', component: ArticleDetailView },
    { path: '/list', component: ListView },
    { path: '/album', component: AlbumView },
    { path: '/message', component: MessageView },
    { path: '/robot', component: RobotView },
    { path: '/simulator', component: SimulatorView }
  ]
})
