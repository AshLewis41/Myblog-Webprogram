import { createRouter, createWebHistory } from 'vue-router'
import ArticleList from './views/ArticleList.vue'
import ArticleDetail from './views/ArticleDetail.vue'
import ArticleCreate from './views/ArticleCreate.vue'   // ★ 新
import ArticleEdit from './views/ArticleEdit.vue'       // ★ 新


export default createRouter({
    history: createWebHistory(),
    routes: [
        { path: '/', component: ArticleList },                    // 列表 = 首页
        { path: '/articles/:id', component: ArticleDetail },      // 详情,带 :id 参数
        { path: '/new', component: ArticleCreate },
        { path: '/articles/:id/edit', component: ArticleEdit },
    ],
})