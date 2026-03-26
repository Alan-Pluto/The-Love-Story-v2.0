<template>
  <div class="site-root">
    <header class="header-wrap">
      <div class="header">
        <div class="logo">
          <h1><router-link class="alogo" to="/">{{ home.logo || home.title || 'Like_Girl' }}</router-link></h1>
        </div>
        <div class="word">
          <span class="wenan">{{ home.writing || '愿得一人心 白首不相离' }}</span>
        </div>
      </div>
    </header>

    <div class="bg-wrap">
      <div class="bg-img" :style="heroStyle">
        <div class="central central-800">
          <div class="middle">
            <div class="img-male">
              <img :src="boyAvatar" draggable="false" alt="boy" />
              <span>{{ home.boy || 'Boy' }}</span>
            </div>
            <div class="love-icon">
              <img src="/Style/img/like.svg" draggable="false" alt="love" />
            </div>
            <div class="img-female">
              <img :src="girlAvatar" draggable="false" alt="girl" />
              <span>{{ home.girl || 'Girl' }}</span>
            </div>
          </div>
        </div>
        <svg class="waves" xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 24 150 28" preserveAspectRatio="none" shape-rendering="auto">
          <defs>
            <path id="gentle-wave" d="M-160 44c30 0 58-18 88-18s58 18 88 18 58-18 88-18 58 18 88 18 v44h-352z" />
          </defs>
          <g class="parallax">
            <use xlink:href="#gentle-wave" x="48" y="0" fill="rgba(255,255,255,0.7)" />
            <use xlink:href="#gentle-wave" x="48" y="3" fill="rgba(255,255,255,0.5)" />
            <use xlink:href="#gentle-wave" x="48" y="5" fill="rgba(255,255,255,0.3)" />
            <use xlink:href="#gentle-wave" x="48" y="7" fill="#fff" />
          </g>
        </svg>
      </div>
    </div>

    <main>
      <router-view :home="home" />
    </main>

    <footer class="footer-warp" v-if="home.icp || home.copyright">
      <div class="footer">
        <p v-if="home.icp">
          <img src="/Style/img/icp.svg" alt="icp" />
          <a href="https://beian.miit.gov.cn/#/Integrated/index" target="_blank" rel="noreferrer">{{ home.icp }}</a>
        </p>
        <p v-if="home.copyright">{{ home.copyright }}</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive } from 'vue'
import { getSiteHomeApi } from './api/home'

const home = reactive({
  title: '',
  logo: '',
  writing: '',
  boy: '',
  girl: '',
  boyimg: '',
  girlimg: '',
  bgimg: '',
  icp: '',
  copyright: '',
  card1: '',
  card2: '',
  card3: '',
  card4: '',
  card5: '',
  deci1: '',
  deci2: '',
  deci3: '',
  deci4: '',
  deci5: '',
  startTime: '',
  animation: 0
})

const heroStyle = computed(() => ({
  backgroundImage: `url(${home.bgimg || '/Style/img/Cover.webp'})`
}))

const boyAvatar = computed(() => `https://q1.qlogo.cn/g?b=qq&nk=${home.boyimg || '647159607'}&s=640`)
const girlAvatar = computed(() => `https://q1.qlogo.cn/g?b=qq&nk=${home.girlimg || '917640289'}&s=640`)

/**
 * 根据滚动高度切换站点头部文案与Logo文字颜色。
 */
const handleScroll = () => {
  const dark = window.scrollY > 500
  const wenan = document.querySelector('.wenan')
  const alogo = document.querySelector('.alogo')
  if (wenan) {
    wenan.style.color = dark ? '#333333' : 'rgb(97 97 97)'
  }
  if (alogo) {
    alogo.style.color = dark ? '#333333' : 'rgb(97 97 97)'
  }
}

onMounted(async () => {
  const res = await getSiteHomeApi()
  Object.assign(home, res)
  window.addEventListener('scroll', handleScroll)
  handleScroll()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>
