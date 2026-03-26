<template>
  <section>
    <div class="admin-card hero-card">
      <div class="hero-main">
        <h3>欢迎回来，今天也要记录甜蜜日常</h3>
        <p>当前日期：{{ todayText }} · 后台数据已实时同步 · 点击下方统计卡可快速跳转对应模块</p>
      </div>
      <div class="hero-actions">
        <el-button @click="toSecurity">安全管理</el-button>
        <el-button @click="toConfig">基本设置</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-card stat-1" @click="toMessages">
        <div>
          <div class="stat-title">留言祝福</div>
          <div class="stat-value">{{ stats.messages }}<small> 条</small></div>
        </div>
        <div class="stat-icon">💬</div>
      </div>
      <div class="stat-card stat-2" @click="toArticles">
        <div>
          <div class="stat-title">点点滴滴</div>
          <div class="stat-value">{{ stats.articles }}<small> 条</small></div>
        </div>
        <div class="stat-icon">📝</div>
      </div>
      <div class="stat-card stat-3" @click="toLovelist">
        <div>
          <div class="stat-title">恋爱清单</div>
          <div class="stat-value">{{ stats.lovelist }}<small> 条</small></div>
        </div>
        <div class="stat-icon">📌</div>
      </div>
      <div class="stat-card stat-4" @click="toAlbum">
        <div>
          <div class="stat-title">恋爱相册</div>
          <div class="stat-value">{{ stats.album }}<small> 张</small></div>
        </div>
        <div class="stat-icon">🖼️</div>
      </div>
    </div>

    <div class="admin-card admin-table-card">
      <div class="admin-toolbar">
        <div class="toolbar-left">
          <strong>最新留言</strong>
        </div>
      </div>

      <el-table :data="latestMessages" stripe>
        <el-table-column prop="text" label="评论内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="time" label="Date" width="180" />
        <el-table-column prop="name" label="Name" width="140" />
        <el-table-column prop="qq" label="QQ" width="120" />
        <el-table-column prop="city" label="IP/归属" width="140" />
      </el-table>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminMessagesApi } from '../api/modules/messages'
import { getAdminLovelistApi } from '../api/modules/lovelist'
import { getAdminAlbumApi } from '../api/modules/album'
import { getAdminArticlesApi } from '../api/modules/articles'

const router = useRouter()

/**
 * 跳转到站点配置页。
 */
const toConfig = () => router.push('/config/site')
/**
 * 跳转到文章管理页。
 */
const toArticles = () => router.push('/articles')
/**
 * 跳转到恋爱清单管理页。
 */
const toLovelist = () => router.push('/lovelist')
/**
 * 跳转到相册管理页。
 */
const toAlbum = () => router.push('/album')
/**
 * 跳转到安全管理页。
 */
const toSecurity = () => router.push('/security')

const latestMessages = ref([])
const todayText = new Intl.DateTimeFormat('zh-CN', {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit'
}).format(new Date())

const stats = reactive({
  messages: 0,
  articles: 0,
  lovelist: 0,
  album: 0
})

/**
 * 并行拉取首页统计数据与最新留言。
 */
const loadData = async () => {
  const [msgRes, articleRes, lovelistRes, albumRes] = await Promise.all([
    getAdminMessagesApi({ page: 1, pageSize: 6 }),
    getAdminArticlesApi({ page: 1, pageSize: 1 }),
    getAdminLovelistApi({ page: 1, pageSize: 1 }),
    getAdminAlbumApi({ page: 1, pageSize: 1 })
  ])
  latestMessages.value = msgRes.records || []
  stats.messages = msgRes.total || 0
  stats.articles = articleRes.total || 0
  stats.lovelist = lovelistRes.total || 0
  stats.album = albumRes.total || 0
}

onMounted(loadData)
</script>

<style scoped>
.hero-card {
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.hero-main h3 {
  margin: 0;
  color: #3a4c76;
  font-size: 20px;
  line-height: 1.3;
}

.hero-main p {
  margin: 6px 0 0;
  color: #7a88a4;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(50, 50, 93, 0.12);
}

@media (max-width: 860px) {
  .hero-card {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
