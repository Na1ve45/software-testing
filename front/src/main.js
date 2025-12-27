import './assets/main.css'

/**
 * 应用入口：注册路由并挂载应用
 */
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

createApp(App).use(router).mount('#app')
