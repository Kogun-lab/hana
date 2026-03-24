import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import tracker from './tracker'

// 全局挂载埋点 SDK
window.$tracker = tracker

const app = createApp(App)
app.use(ElementPlus)
app.mount('#app')
