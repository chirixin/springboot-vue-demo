import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
// 1. 引入中文语言包
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'

// 2. 在 use(ElementPlus) 时传入 locale 配置
createApp(App).use(router).use(ElementPlus, { locale: zhCn }).mount('#app')