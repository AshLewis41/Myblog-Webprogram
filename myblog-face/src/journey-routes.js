// ===== src/journey-routes.js =====
// 岁月足迹的三条路由:挂到已有的 router 上,而不是改 router.js
import router from './router.js'
import JourneyTimeline from './views/JourneyTimeline.vue'
import ExperienceForm from './views/ExperienceForm.vue'

router.addRoute({ path: '/journey', component: JourneyTimeline })          // 时间轴
router.addRoute({ path: '/journey/new', component: ExperienceForm })       // 新增经历
router.addRoute({ path: '/journey/:id/edit', component: ExperienceForm })  // 编辑经历

export default router