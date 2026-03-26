<template>
  <section class="central little-page article-page">
    <div class="article-shell central-800">
      <header class="article-header">
        <h1 class="article-title">{{ detail.articletitle || '未命名文章' }}</h1>
        <div class="article-meta">
          <span>{{ detail.articlename || '匿名' }}</span>
          <span>记录于 {{ detail.articletime || '未知日期' }}</span>
        </div>
      </header>

      <div v-if="loading" class="article-state">文章加载中...</div>
      <div v-else-if="error" class="article-state article-state-error">{{ error }}</div>
      <article v-else class="article-content" v-html="safeHtml"></article>

      <footer class="article-footer">The content ends here.</footer>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import DOMPurify from 'dompurify'
import { getSiteArticleDetailApi } from '../api/article'

const route = useRoute()
const loading = ref(false)
const error = ref('')

const detail = reactive({
  articletitle: '',
  articlename: '',
  articletime: '',
  articletext: ''
})

const safeHtml = computed(() =>
  DOMPurify.sanitize(detail.articletext || '', {
    USE_PROFILES: { html: true }
  })
)

/**
 * 根据路由参数加载文章详情并维护加载/错误状态。
 */
const loadData = async () => {
  const id = Number(route.params.id)
  if (!id) {
    return
  }

  loading.value = true
  error.value = ''
  try {
    const res = await getSiteArticleDetailApi(id)
    Object.assign(detail, res)
  } catch (e) {
    error.value = e?.message || '文章加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

watch(
  () => route.params.id,
  () => {
    loadData()
  }
)
</script>
