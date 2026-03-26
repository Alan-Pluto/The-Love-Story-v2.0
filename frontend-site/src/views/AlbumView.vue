<template>
  <section>
    <h4 class="text-ce central">记录下你的最美瞬间</h4>
    <div class="row central">
      <div v-for="item in records" :key="item.id" class="img_card col-lg-4 col-md-6 col-sm-12 col-sm-x-12">
        <div class="love_img">
          <img :src="item.imgUrl" :alt="item.imgText" :data-description="item.imgDatd" @click="openPreview(item.imgUrl, item.imgText)" />
          <div class="words">
            <i>Date：{{ item.imgDatd }}</i>
            <span>{{ item.imgText }}</span>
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
import { getSiteAlbumApi } from '../api/album'

/**
 * 前台相册页面脚本。
 *
 * 功能包括：相册分页加载、图片预览弹窗、ESC 快捷关闭预览。
 */

const pageSize = 12
const records = ref([])
const previewVisible = ref(false)
const previewImageUrl = ref('')
const previewImageAlt = ref('')

/**
 * 加载相册数据。
 *
 * 固定查询第一页，按页面默认条数展示。
 */
const loadData = async () => {
  const res = await getSiteAlbumApi({ page: 1, pageSize })
  records.value = res.records || []
}

/**
 * 打开图片预览弹窗。
 *
 * @param url 预览图片地址
 * @param alt 图片说明文本
 */
const openPreview = (url, alt) => {
  previewImageUrl.value = url
  previewImageAlt.value = alt || 'album-image'
  previewVisible.value = true
}

/**
 * 关闭预览弹窗并清空预览状态。
 */
const closePreview = () => {
  previewVisible.value = false
  previewImageUrl.value = ''
  previewImageAlt.value = ''
}

/**
 * 键盘事件处理：按 ESC 关闭预览。
 *
 * @param event 键盘事件对象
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
.love_img img {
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
