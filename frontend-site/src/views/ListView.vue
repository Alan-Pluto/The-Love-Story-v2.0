<template>
  <section class="central">
    <div class="title">
      <h1>总有些惊奇的际遇 比方说当我遇见你</h1>
    </div>
    <div class="row central central-800">
      <div v-if="records.length" class="card col-lg-12 col-md-12 col-sm-12 col-sm-x-12">
        <div class="list_texts">
          <div class="lovelist">
            <template v-for="item in records" :key="item.id">
              <li class="cike" @click="toggle(item.id)">
                <i :class="item.icon === 1 ? 'com' : 'air'">●</i>
                <span>{{ item.eventname }}</span>
                <svg v-if="item.imgurl" class="little_icon" aria-hidden="true" viewBox="0 0 1024 1024">
                  <path d="M896 192H128a64 64 0 0 0-64 64v512a64 64 0 0 0 64 64h768a64 64 0 0 0 64-64V256a64 64 0 0 0-64-64zM352 384a96 96 0 1 1 0 192 96 96 0 0 1 0-192zm512 352H160l160-192 128 128 96-96 224 160z" fill="currentColor" />
                </svg>
              </li>
              <ul v-show="openIds.includes(item.id)">
                <li>
                  <img v-if="item.imgurl" :src="item.imgurl" :alt="item.eventname" @click="openPreview(item.imgurl, item.eventname)" />
                </li>
              </ul>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div v-if="previewVisible" class="preview-mask" @click="closePreview">
      <div class="preview-dialog" @click.stop>
        <button class="preview-close" type="button" @click="closePreview">×</button>
        <img class="preview-image" :src="previewImageUrl" :alt="previewImageAlt" />
      </div>
    </div>
  </section>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { getSiteLovelistApi } from '../api/lovelist'

const pageSize = 200
const records = ref([])
const openIds = ref([])
const previewVisible = ref(false)
const previewImageUrl = ref('')
const previewImageAlt = ref('')

/**
 * 拉取恋爱清单列表并初始化展开状态。
 */
const loadData = async () => {
  const res = await getSiteLovelistApi({ page: 1, pageSize })
  records.value = res.records || []
  openIds.value = []
}

/**
 * 切换指定条目的展开/收起状态。
 */
const toggle = (id) => {
  openIds.value = openIds.value.includes(id) ? [] : [id]
}

/**
 * 打开图片预览弹层并设置展示内容。
 */
const openPreview = (url, alt) => {
  previewImageUrl.value = url
  previewImageAlt.value = alt || 'lovelist-image'
  previewVisible.value = true
}

/**
 * 关闭图片预览弹层并清理状态。
 */
const closePreview = () => {
  previewVisible.value = false
  previewImageUrl.value = ''
  previewImageAlt.value = ''
}

/**
 * 监听ESC按键快捷关闭预览。
 */
const onEscClose = (event) => {
  if (event.key === 'Escape') {
    closePreview()
  }
}

onMounted(() => {
  loadData()
  window.addEventListener('keydown', onEscClose)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onEscClose)
})
</script>

<style scoped>
.lovelist ul img {
  cursor: zoom-in;
}

.preview-mask {
  position: fixed;
  inset: 0;
  z-index: 999;
  background: rgba(12, 18, 32, 0.68);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.preview-dialog {
  position: relative;
  max-width: min(1100px, 96vw);
  max-height: 92vh;
}

.preview-close {
  position: absolute;
  top: -14px;
  right: -14px;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 50%;
  background: #2c374f;
  color: #fff;
  font-size: 22px;
  line-height: 1;
  cursor: pointer;
}

.preview-image {
  display: block;
  max-width: min(1080px, 94vw);
  max-height: 92vh;
  object-fit: contain;
  border-radius: 12px;
  box-shadow: 0 16px 42px rgba(0, 0, 0, 0.35);
}
</style>
