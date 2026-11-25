import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { formatTime } from './utils/time'
// 全局移动端响应式样式（放在 element-plus 之后以便覆盖）
import './assets/mobile.css'

const app = createApp(App)

// 注册所有Element Plus图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册自定义 Cat 图标（Element Plus 不内置此图标）
import { defineComponent, h } from 'vue'
const CatIcon = defineComponent({
  name: 'Cat',
  render() {
    return h('svg', { viewBox: '0 0 1024 1024', xmlns: 'http://www.w3.org/2000/svg' }, [
      h('path', {
        d: 'M512 128c-35.3 0-64 28.7-64 64v89.6C350.4 320 272 422.4 272 544c0 150.4 107.2 272 240 272s240-121.6 240-272c0-121.6-78.4-224-176-262.4V192c0-35.3-28.7-64-64-64zM208 192c0-35.3-28.7-64-64-64s-64 28.7-64 64v192c0 35.3 28.7 64 64 64s64-28.7 64-64V192zm736 0c0-35.3-28.7-64-64-64s-64 28.7-64 64v192c0 35.3 28.7 64 64 64s64-28.7 64-64V192zM432 576a32 32 0 1 1 0-64 32 32 0 0 1 0 64zm160 0a32 32 0 1 1 0-64 32 32 0 0 1 0 64zm-128 80h96c8.8 0 16 7.2 16 16s-7.2 16-16 16h-96c-8.8 0-16-7.2-16-16s7.2-16 16-16z',
        fill: 'currentColor'
      })
    ])
  }
})
app.component('Cat', CatIcon)

// 注册全局时间格式化函数
app.config.globalProperties.$formatTime = formatTime

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
