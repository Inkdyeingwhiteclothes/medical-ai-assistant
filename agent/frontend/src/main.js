import { createApp } from 'vue'
import { createPinia } from 'pinia'
import * as echarts from 'echarts'

// 导入 Element Plus 样式
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.config.globalProperties.$echarts = echarts

app.mount('#app')
