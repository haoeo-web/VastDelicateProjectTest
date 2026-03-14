// import './assets/main.css'
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from '@/router/index'
import { createPinia } from 'pinia'
import { createPersistedState } from 'pinia-plugin-persistedstate'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 注册登录组件
const app = createApp(App)

// 注册状态管理库
const pinia = createPinia()
pinia.use(createPersistedState())
app.use(pinia)

// 注册路由
app.use(router)

app.use(ElementPlus, {
    locale: zhCn,  // 设置为中文
})
// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 挂载
app.mount('#app')