<template>
  <section>
    <div class="time">
      <span>这是我们一起走过的</span>
      <b>{{ elapsed.days }}天</b>
      <b>{{ elapsed.hours }}时</b>
      <b>{{ elapsed.minutes }}分</b>
      <b>{{ elapsed.seconds }}秒</b>
    </div>

    <div class="card-wrap">
      <div class="row central home-card-grid">
          <router-link class="card home-card col-lg-4 col-sm-12 col-sm-x-12 flex-h" to="/articles">
          <img src="/Style/img/home/home-page.svg" alt="articles" />
          <div class="text">
            <span>{{ home.card1 || '记事' }}</span>
            <p>{{ home.deci1 || '记录我们的点滴' }}</p>
          </div>
        </router-link>

          <router-link class="card home-card col-lg-4 col-sm-12 col-sm-x-12 flex-h" to="/message">
          <img src="/Style/img/home/home-msg.svg" alt="message" />
          <div class="text">
            <span>{{ home.card2 || '留言板' }}</span>
            <p>{{ home.deci2 || '写下彼此的想念' }}</p>
          </div>
        </router-link>

          <router-link class="card home-card col-lg-4 col-sm-12 col-sm-x-12 flex-h" to="/simulator">
          <img src="/Style/img/home/home-about.svg" alt="about" />
          <div class="text">
            <span>{{ home.card3 || '模拟器' }}</span>
            <p>{{ home.deci3 || '我们之间的坎坷' }}</p>
          </div>
        </router-link>

          <router-link class="card home-card col-lg-4 col-sm-12 col-sm-x-12 flex-h" to="/album">
          <img src="/Style/img/home/home-photo.svg" alt="album" />
          <div class="text">
              <span>{{ home.card4 || 'Love Photo' }}</span>
              <p>{{ home.deci4 || '恋爱相册 记录最美瞬间' }}</p>
          </div>
        </router-link>

          <router-link class="card home-card col-lg-4 col-sm-12 col-sm-x-12 flex-h" to="/list">
          <img src="/Style/img/home/home-list.svg" alt="list" />
          <div class="text">
              <span>{{ home.card5 || 'Love List' }}</span>
              <p>{{ home.deci5 || '恋爱列表 你我之间的约定' }}</p>
          </div>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, onUnmounted, reactive, watch } from 'vue'

/**
 * 首页视图脚本。
 *
 * 负责根据纪念日起始时间实时计算并展示“相识时长”，
 * 同时渲染首页卡片入口文案。
 */

const props = defineProps({
  home: {
    type: Object,
    required: true
  }
})

const elapsed = reactive({
  days: '0',
  hours: '0',
  minutes: '0',
  seconds: '00'
})

let timer = null

/**
 * 计算并刷新首页“在一起时长”。
 *
 * 当未配置 startTime 时保持现状不更新。
 */
const tick = () => {
  if (!props.home.startTime) {
    return
  }
  const start = new Date(props.home.startTime).getTime()
  const now = Date.now()
  const diff = Math.max(0, now - start)
  const totalSeconds = Math.floor(diff / 1000)
  const days = Math.floor(totalSeconds / (24 * 3600))
  const hours = Math.floor((totalSeconds % (24 * 3600)) / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60

  elapsed.days = String(days)
  elapsed.hours = String(hours)
  elapsed.minutes = String(minutes)
  elapsed.seconds = String(seconds).padStart(2, '0')
}

onMounted(() => {
  tick()
  timer = setInterval(tick, 1000)
})

watch(
  () => props.home.startTime,
  () => {
    tick()
  }
)

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>
