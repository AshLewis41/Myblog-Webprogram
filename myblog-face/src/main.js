import { createApp } from 'vue'
import App from './App.vue'
import router from './router.js'
import './journey-routes.js'   // ★ 新增:把三条路由挂上去

createApp(App).use(router).mount('#app')