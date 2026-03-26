<template>
  <section class="central little-page article-list-page">
    <div class="title">
      <h1>{{ home.deci1 || '记录日常生活 留住感动' }}</h1>
    </div>

    <div class="article-list-grid">
      <article v-for="item in cardRecords" :key="item.id" class="article-list-card">
        <router-link
          class="article-list-card-cover"
          :to="`/articles/${item.id}`"
          :style="{ backgroundImage: `url(${item.cover})` }"
          :aria-label="item.articletitle"
        />

        <div class="article-list-card-body">
          <router-link class="article-list-card-title" :to="`/articles/${item.id}`">
            {{ item.articletitle }}
          </router-link>
          <p class="article-list-card-excerpt">{{ item.excerpt }}</p>

          <div class="article-list-card-meta">
            <span>{{ item.articlename || '匿名' }}</span>
            <span>·</span>
            <span>{{ item.articletime || '未知日期' }}</span>
          </div>
        </div>
      </article>

      <div v-if="!cardRecords.length" class="article-list-empty">还没有点滴内容，先去管理端新增一篇文章吧。</div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { getSiteArticleApi } from '../api/article'

/**
 * 前台文章列表页脚本。
 *
 * 负责文章卡片数据组装：封面解析、摘要提取、站点背景兜底。
 */

const props = defineProps({
  home: {
    type: Object,
    default: () => ({})
  }
})

const pageSize = 200
const records = ref([])
const cardRecords = ref([])
const DEFAULT_COVER = '/Style/img/Cover.webp'

const COVER_META_REG = /<!--\s*cover:\s*([^>]+?)\s*-->/i

/**
 * 去除文章内容中的封面元注释。
 *
 * @param html 原始文章 HTML
 * @returns 清理后的 HTML 字符串
 */
const stripCoverMeta = (html) => String(html || '').replace(/<!--\s*cover:[\s\S]*?-->/gi, '').trim()

/**
 * 提取纯文本内容。
 *
 * @param html 原始文章 HTML
 * @returns 去标签后的纯文本
 */
const stripHtml = (html) => stripCoverMeta(html).replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ').trim()

/**
 * 兼容旧内容中的封面来源。
 *
 * 优先解析 `<!-- cover: xxx -->`，其次解析正文首图。
 *
 * @param html 原始文章 HTML
 * @returns 封面地址
 */
const extractLegacyCover = (html) => {
  const content = String(html || '')
  const metaMatched = content.match(COVER_META_REG)
  if (metaMatched?.[1]) {
    return metaMatched[1].trim()
  }

  const matched = content.match(/<img[^>]*src=["']([^"']+)["'][^>]*>/i)
  if (matched?.[1]) {
    return matched[1].trim()
  }
  return ''
}

/**
 * 解析文章卡片封面图。
 *
 * 优先顺序：articlebg -> 旧封面元信息/首图 -> 站点背景图 -> 默认封面。
 *
 * @param item 文章记录
 * @returns 封面 URL
 */
const resolveCardCover = (item) => {
  const articleCover = String(item.articlebg || '').trim() || extractLegacyCover(item.articletext)
  const siteBg = String(props.home?.bgimg || '').trim()
  return articleCover || siteBg || DEFAULT_COVER
}

/**
 * 构建卡片摘要文案。
 *
 * @param html 原始文章 HTML
 * @returns 摘要字符串
 */
const buildExcerpt = (html) => {
  const plain = stripHtml(html)
  if (!plain) {
    return '点击查看文章详情'
  }
  return plain.length > 38 ? `${plain.slice(0, 38)}...` : plain
}

/**
 * 刷新卡片展示数据。
 *
 * 将原始记录映射为包含 cover 与 excerpt 的卡片对象。
 */
const refreshCardRecords = () => {
  cardRecords.value = records.value.map((item) => ({
    ...item,
    cover: resolveCardCover(item),
    excerpt: buildExcerpt(item.articletext)
  }))
}

/**
 * 加载文章列表数据并刷新卡片。
 */
const loadData = async () => {
  const res = await getSiteArticleApi({ page: 1, pageSize })
  records.value = res.records || []
  refreshCardRecords()
}

onMounted(loadData)

watch(
  () => props.home?.bgimg,
  () => {
    refreshCardRecords()
  }
)
</script>
