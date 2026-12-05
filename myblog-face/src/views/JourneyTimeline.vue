<script setup>
import { ref, computed, onMounted } from 'vue'
import { getData, deleteData } from '../http.js'

const experiences = ref([])
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const data = await getData('/experiences')
    experiences.value = data || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(load)

/**
 * 按年份分组。
 * 后端已经把"年份降序 + 同年内新的在前"排好了,这里只做一次 O(n) 归堆,
 * Map 保持插入顺序,所以组的先后 = 首次出现的先后 = 年份降序。
 */
const grouped = computed(() => {
  const byYear = new Map()
  for (const item of experiences.value) {
    if (!byYear.has(item.year)) {
      byYear.set(item.year, [])
    }
    byYear.get(item.year).push(item)
  }
  return [...byYear.entries()]
    .sort((a, b) => b[0] - a[0])
    .map(([year, items]) => ({ year, items }))
})

/** 只用来看的统计:总条数 + 跨了几个年份 */
const total = computed(() => experiences.value.length)
const yearCount = computed(() => grouped.value.length)

// ★ 防手抖连点:记住"正在删哪一条"。
//   ArticleDetail 里是一个布尔 removing;列表里有多条,所以精确到 id。
const removingId = ref(null)

async function onDelete(item) {
  // 破坏性动作先问第二句 —— 和 ArticleDetail 一个规矩(而且必须在发请求之前问)
  if (!window.confirm(`确定删除「${item.title}」?此操作不可撤销。`)) {
    return
  }
  removingId.value = item.id
  try {
    await deleteData(`/experiences/${item.id}`)
    await load()          // 本来就在时间轴上,重取一次即可,不必像详情页那样跳走
  } catch (e) {
    error.value = e.message   // 后端的话如实转述
  } finally {
    removingId.value = null
  }
}

// ---- 纯展示:按类别给标签配色(不影响任何数据) ----
const CATEGORY_STYLE = {
  项目: { fg: '#1d4ed8', bg: '#eff6ff', ring: '#dbeafe' },
  学习: { fg: '#6d28d9', bg: '#f5f3ff', ring: '#ede9fe' },
  竞赛: { fg: '#b45309', bg: '#fffbeb', ring: '#fef3c7' },
  活动: { fg: '#0f766e', bg: '#f0fdfa', ring: '#ccfbf1' },
  成就: { fg: '#be123c', bg: '#fff1f2', ring: '#ffe4e6' },
}
function tagStyle(category) {
  const s = CATEGORY_STYLE[category] || { fg: '#047857', bg: '#ecfdf5', ring: '#d1fae5' }
  return { color: s.fg, background: s.bg, boxShadow: `inset 0 0 0 1px ${s.ring}` }
}
</script>

<template>
  <div class="journey">
    <header class="journey-head">
      <p class="eyebrow">My Journey Through the Years</p>
      <div class="head-row">
        <div>
          <h2>岁月足迹</h2>
          <p class="subtitle">那些把我变成今天的我的事</p>
        </div>
        <RouterLink class="add-btn" to="/journey/new">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" />
          </svg>
          添加经历
        </RouterLink>
      </div>
      <p v-if="!loading && !error && total > 0" class="stats">
        <strong>{{ total }}</strong> 段经历 · 跨越
        <strong>{{ yearCount }}</strong> 个年份
      </p>
    </header>

    <!-- 加载中:三道骨架占位,比一句"加载中..."更诚实 -->
    <div v-if="loading" class="skeleton" aria-hidden="true">
      <div v-for="n in 3" :key="n" class="sk-card">
        <div class="sk sk-year"></div>
        <div class="sk sk-title"></div>
        <div class="sk sk-line"></div>
      </div>
    </div>

    <!-- 出错:把后端的话原样转述,并给一个重试的出口 -->
    <div v-else-if="error" class="alert" role="alert">
      <span class="alert-icon">!</span>
      <div class="alert-body">
        <p class="alert-title">没能加载时间轴</p>
        <p class="alert-msg">{{ error }}</p>
      </div>
      <button type="button" class="alert-btn" @click="load">重试</button>
    </div>

    <!-- 空态:给一条明确的路,而不是空页面 -->
    <div v-else-if="grouped.length === 0" class="empty">
      <div class="empty-icon" aria-hidden="true">
        <svg width="46" height="46" viewBox="0 0 24 24" fill="none">
          <circle cx="12" cy="12" r="9" stroke="#cbd5e1" stroke-width="1.6" />
          <path d="M12 8v4.5l3 1.8" stroke="#cbd5e1" stroke-width="1.6" stroke-linecap="round" />
        </svg>
      </div>
      <p class="empty-title">时间轴还是空的</p>
      <p class="empty-text">记录第一件事,它会成为这条线的起点。</p>
      <RouterLink class="empty-btn" to="/journey/new">添加第一条经历</RouterLink>
    </div>

    <!-- 时间轴 -->
    <div v-else class="timeline">
      <section v-for="group in grouped" :key="group.year" class="year-group">
        <h3 class="year">{{ group.year }}</h3>
        <ul class="entries">
          <li v-for="(item, i) in group.items" :key="item.id" class="entry"
              :style="{ '--d': i * 70 + 'ms' }">
            <span class="dot" aria-hidden="true"></span>
            <article class="card" :class="{ 'is-removing': removingId === item.id }">
              <div class="card-top">
                <h4 class="card-title">{{ item.title }}</h4>
                <span class="tag" :style="tagStyle(item.category)">{{ item.category }}</span>
              </div>
              <p v-if="item.description" class="desc">{{ item.description }}</p>
              <div class="ops">
                <RouterLink class="op" :to="`/journey/${item.id}/edit`">
                  <svg width="13" height="13" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M4 20h4l10-10-4-4L4 16v4Z" stroke="currentColor" stroke-width="1.8"
                          stroke-linejoin="round" />
                  </svg>
                  编辑
                </RouterLink>
                <button type="button" class="op op-danger" :disabled="removingId === item.id"
                        @click="onDelete(item)">
                  <svg width="13" height="13" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M5 7h14M10 11v6M14 11v6M6 7l1 12h10l1-12M9 7V5h6v2"
                          stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                          stroke-linejoin="round" />
                  </svg>
                  {{ removingId === item.id ? '删除中...' : '删除' }}
                </button>
              </div>
            </article>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>

<style scoped>
.journey { max-width: 680px; padding-bottom: 48px; }

/* ---------- 页头 ---------- */
.journey-head {
  position: relative;
  padding: 4px 0 18px;
}
.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #a1a1aa;
}
.head-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}
.journey-head h2 {
  margin: 0;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -0.035em;
  color: #0f172a;
}
.subtitle { margin: 6px 0 0; font-size: 14px; color: #94a3b8; }
.stats {
  margin: 14px 0 0;
  font-size: 13px;
  color: #94a3b8;
  font-variant-numeric: tabular-nums;
}
.stats strong { color: #475569; font-weight: 700; }

.add-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex: none;
  padding: 9px 16px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  border-radius: 10px;
  text-decoration: none;
  box-shadow: 0 8px 18px -10px rgba(37, 99, 235, 0.75);
  transition: transform 0.18s ease, box-shadow 0.18s ease, filter 0.18s ease;
}
.add-btn:hover { transform: translateY(-1px); box-shadow: 0 12px 24px -12px rgba(37, 99, 235, 0.8); filter: brightness(1.04); }
.add-btn:active { transform: translateY(0) scale(0.99); }

/* ---------- 骨架屏 ---------- */
.skeleton { margin-top: 26px; }
.sk-card { margin-bottom: 26px; }
.sk {
  background: linear-gradient(90deg, #f1f5f9 25%, #e8edf4 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  border-radius: 8px;
  animation: shimmer 1.5s ease-in-out infinite;
}
.sk-year { width: 92px; height: 34px; margin-bottom: 14px; }
.sk-title { height: 54px; border-radius: 14px; margin-bottom: 10px; }
.sk-line { height: 40px; border-radius: 14px; width: 82%; opacity: 0.7; }
@keyframes shimmer {
  0% { background-position: 100% 0; }
  100% { background-position: 0 0; }
}

/* ---------- 错误 ---------- */
.alert {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-top: 24px;
  padding: 14px 16px;
  background: #fff7f7;
  border: 1px solid #fee2e2;
  border-radius: 14px;
  animation: rise 0.35s both;
}
.alert-icon {
  flex: none;
  width: 20px;
  height: 20px;
  margin-top: 1px;
  font-size: 13px;
  font-weight: 800;
  line-height: 20px;
  text-align: center;
  color: #fff;
  background: #ef4444;
  border-radius: 50%;
}
.alert-body { flex: 1; min-width: 0; }
.alert-title { margin: 0; font-size: 14px; font-weight: 700; color: #b91c1c; }
.alert-msg { margin: 2px 0 0; font-size: 13px; color: #dc2626; word-break: break-word; }
.alert-btn {
  flex: none;
  padding: 5px 12px;
  font-size: 13px;
  font-family: inherit;
  color: #b91c1c;
  background: #fff;
  border: 1px solid #fecaca;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
}
.alert-btn:hover { background: #fef2f2; }

/* ---------- 空态 ---------- */
.empty {
  margin-top: 40px;
  padding: 48px 24px;
  text-align: center;
  border: 1px dashed #e2e8f0;
  border-radius: 18px;
  background: linear-gradient(180deg, #fcfdff, #fff);
  animation: rise 0.4s both;
}
.empty-icon { margin-bottom: 10px; opacity: 0.9; }
.empty-title { margin: 0; font-size: 16px; font-weight: 700; color: #334155; }
.empty-text { margin: 6px 0 18px; font-size: 13px; color: #94a3b8; }
.empty-btn {
  display: inline-block;
  padding: 9px 18px;
  font-size: 14px;
  font-weight: 600;
  color: #1d4ed8;
  background: #eff6ff;
  border-radius: 10px;
  text-decoration: none;
  transition: background 0.15s, transform 0.15s;
}
.empty-btn:hover { background: #dbeafe; transform: translateY(-1px); }

/* ---------- 时间轴本体 ---------- */
.timeline { position: relative; padding-left: 30px; margin-top: 10px; }
.timeline::before {
  content: '';
  position: absolute;
  left: 9px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  border-radius: 2px;
  background: linear-gradient(180deg, rgba(16, 185, 129, 0.55), #e6eaef 22%, #eef1f5 100%);
}

.year-group { margin-bottom: 30px; animation: rise 0.5s both; }
.year {
  margin: 0 0 14px;
  font-size: 38px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.045em;
  font-variant-numeric: tabular-nums;
  background: linear-gradient(180deg, #dfe3e9, #cbd2da);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.entries { margin: 0; padding: 0; list-style: none; }
.entry {
  position: relative;
  margin-bottom: 16px;
  animation: rise 0.5s both;
  animation-delay: var(--d, 0ms);
}

/* 绿点:压在那条竖线上(容器左内边距 30,点距左 5,宽 10,圆心 10 = 线中心) */
.dot {
  position: absolute;
  left: -25px;
  top: 26px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 0 4px #fff, 0 0 0 5px #d1fae5;
}
.dot::after {
  content: '';
  position: absolute;
  inset: -5px;
  border-radius: 50%;
  border: 1px solid rgba(16, 185, 129, 0.5);
  animation: ping 2.8s cubic-bezier(0, 0, 0.2, 1) infinite;
}

.card {
  padding: 16px 18px 14px;
  background: #fff;
  border: 1px solid #e8ecf1;
  border-radius: 14px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}
.card:hover {
  transform: translateY(-2px);
  border-color: #dbeafe;
  box-shadow: 0 14px 30px -18px rgba(37, 99, 235, 0.45);
}
.card.is-removing { opacity: 0.5; }

.card-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; }
.card-title {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.45;
  color: #0f172a;
}
.tag {
  flex: none;
  margin-top: 2px;
  padding: 2px 9px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 999px;
  white-space: nowrap;
}

.desc {
  margin: 10px 0 0;
  font-size: 14px;
  line-height: 1.75;
  color: #64748b;
  white-space: pre-wrap;   /* 保留用户在描述里敲的换行 */
}

.ops {
  display: flex;
  gap: 6px;
  margin-top: 14px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
}
.op {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 9px;
  font-size: 13px;
  font-family: inherit;
  color: #94a3b8;
  background: none;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  text-decoration: none;
  transition: color 0.15s, background 0.15s;
}
.op:hover { color: #2563eb; background: #eff6ff; }
.op-danger:hover { color: #dc2626; background: #fef2f2; }
.op:disabled { opacity: 0.5; cursor: not-allowed; }

/* ---------- 动画 ---------- */
@keyframes rise {
  from { opacity: 0; transform: translateY(14px); }
  to { opacity: 1; transform: none; }
}
@keyframes ping {
  0% { transform: scale(0.7); opacity: 0.85; }
  70%, 100% { transform: scale(1.7); opacity: 0; }
}

/* 尊重系统"减少动态效果"设置 */
@media (prefers-reduced-motion: reduce) {
  .year-group, .entry, .alert, .empty, .dot::after, .sk { animation: none !important; }
  .card, .add-btn, .empty-btn, .op, .alert-btn { transition: none !important; }
}

@media (max-width: 560px) {
  .head-row { flex-direction: column; align-items: flex-start; }
  .journey-head h2 { font-size: 25px; }
  .year { font-size: 30px; }
}
</style>
