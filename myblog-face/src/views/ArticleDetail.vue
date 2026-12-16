<script setup>
// ===== W10 原样,一根汗毛不动(Task 3.2 铁律)=====
import { useRoute } from 'vue-router'
import { useRouter } from 'vue-router'
import { getData, deleteData,postData,API_BASE  } from '../http.js'
import { ref, onMounted, onUnmounted } from 'vue'      // ← onUnmounted 新增


const route = useRoute()
const router = useRouter()
const id = route.params.id            // URL 里的 /articles/123 → 123 从这里取出
const removing = ref(false)                                     // ★ 新:防手抖连点

const article = ref(null)             // ★ 单对象不是数组,拆包用 data(不带 .items)
const loading = ref(true)
const error = ref('')

const summary = ref('')          // 建议面板
const summarizing = ref(false)
const summaryError = ref('')

async function remove() {                                       // ★ 新:整个删除逻辑
  if (!confirm('确定删除这篇文章?此操作不可撤销。')) return     // 破坏性动作问第二句(必须在发请求前)
  removing.value = true
  try {
    await deleteData(`/articles/${id}`)
    router.push('/')        // 回列表 = 列表 onMounted 重取,"消失"由后端证词确认
  } catch (e) {
    error.value = e.message  // 后端的话如实转述(诚实原则照旧)
  } finally {
    removing.value = false
  }
}

onMounted(async () => {
  try {
    const data = await getData(`/articles/${id}`)
    article.value = data              // getData 已拆掉 code/message 信封,这里直接是文章
  } catch (e) {
    error.value = e.message           // 失败也用后端的话,不撒谎
  } finally {
    loading.value = false
  }
})

async function askSummary() {
  summary.value = ''; summaryError.value = ''; summarizing.value = true
  try {
    const data = await postData('/ai/articles/summarize', {
      articleId: Number(route.params.id),   // 只送 id,不送正文;params 是字符串,转数字
    })
    summary.value = data.summary            // send 引擎已查过 code,走到这里必是真话
  } catch (e) {
    summaryError.value = e.message          // 诚实的失败:后端说什么就显示什么
  } finally {
    summarizing.value = false
  }
}


// ---- ★ 流式消费者:四态 idle / streaming / done / error ----
let es = null
const panelText = ref('')          // 流面板的全文(只追加,不替换)
const streamState = ref('idle')

function askSummaryStream() {
  if (es) es.close()               // 先断旧流 —— 换文章再点不会串台
  panelText.value = ''
  summary.value = ''               // W12 老面板清空,两代不同台
  summaryError.value = ''
  streamState.value = 'streaming'

  es = new EventSource(
    `${API_BASE}/ai/articles/summarize/stream?articleId=${route.params.id}`)

  es.onmessage = (e) => {
    const msg = JSON.parse(e.data)
    if (msg.done) {
      es.close()
      streamState.value = 'done'          // 停光标,亮"已完成"
      return
    }
    panelText.value += msg.text || ''     // ★ 本周的灵魂运算符:+=(追加,不是赋值!)
  }
  es.onerror = () => {
    es.close()                            // 不 close 的话 EventSource 会自动重连,僵尸循环
    streamState.value = 'error'           // 部分文本留在 panelText 里 —— 藏起来就是说谎
  }
}

onUnmounted(() => { if (es) es.close() }) // 离开页面掐掉流,不留僵尸连接

</script>

<template>
  <div>
    <!-- 四态之一:loading -->
    <p v-if="loading">加载中...</p>

    <!-- 四态之二:error(后端的话如实转述) -->
    <p v-else-if="error" style="color: crimson">{{ error }}</p>

    <!-- ★ 四态之三:empty(文章不存在,W11 顺手补齐;W10 若已有此分支则保持原样) -->
    <p v-else-if="!article">文章不存在</p>

    <!-- 正常态 -->
   <article v-else>
     <h1>{{ article.title }}</h1>
     <p class="content">{{ article.content }}</p>

     <!-- ★ 改动:两个操作装进同一排,统一发制服 -->
     <div class="actions">
     <!-- AI 建议:AI 起草,人拍板 -->
     <section class="ai-panel">
       <div class="ai-head">
         <h3>AI 摘要</h3>
         <div class="ai-btns">
           <button class="btn btn-primary" :disabled="streamState === 'streaming'"
                   @click="askSummaryStream">
             {{ streamState === 'streaming' ? 'AI 正在思考…' : '流式生成摘要' }}
           </button>
           <button class="btn btn-ghost" :disabled="summarizing" @click="askSummary">
             {{ summarizing ? '生成中…' : '旧版·一次性' }}
           </button>
         </div>
       </div>

       <!-- W12 老路(对照组/退路):error / loading / suggestion 原样 -->
       <p v-if="summaryError" class="msg msg-error">{{ summaryError }}</p>
       <p v-else-if="summarizing" class="ai-loading">大脑正在读这篇文章…</p>
       <div v-else-if="summary" class="ai-suggestion">
         <span class="ai-tag">建议 —— 请对照原文核验后再采用</span>
         <p class="ai-text">{{ summary }}</p>
       </div>

       <!-- ★ W13 流式面板:四态分明 -->
       <div v-if="streamState === 'streaming'" class="ai-stream">
         <span class="ai-tag">建议 —— 生成中</span>
         <p class="ai-text">{{ panelText }}<span class="cursor">▌</span></p>
       </div>
       <div v-else-if="streamState === 'done'" class="ai-stream">
         <span class="ai-tag tag-green">✓ 已完成 —— 请对照原文核验后再采用</span>
         <p class="ai-text">{{ panelText }}</p>
       </div>
       <div v-else-if="streamState === 'error'" class="ai-stream">
         <span class="ai-tag tag-red">⚠ 已到达的部分,未完成</span>
         <p class="ai-text">{{ panelText }}</p>
         <p class="msg msg-error">连接中断 —— 摘要没生成完整,可重试</p>
         <button class="btn btn-primary btn-sm" @click="askSummaryStream">重试</button>
       </div>
       <!-- idle:什么都不显示 -->
     </section>


       <RouterLink class="btn btn-primary" :to="`/articles/${id}/edit`">编辑这篇文章</RouterLink>
       <button class="btn btn-danger" :disabled="removing" @click="remove">
         {{ removing ? '删除中...' : '删除这篇文章' }}
       </button>
     </div>
   </article>
  </div>

</template>

<style scoped>
/* 文章本体:套一张和发表页同款的卡片,全站视觉统一 */
article {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}
h1 { margin: 0 0 16px; font-size: 24px; line-height: 1.4; }
.content { line-height: 1.8; white-space: pre-wrap; color: #374151; margin: 0; }

/* ★ 操作排:两个按钮并排,统一间距 */
.actions { display: flex; gap: 12px; margin-top: 24px; }

/* ★ 制服底版:a 和 button 两种元素,穿上同一身 */
.btn {
  display: inline-block;
  padding: 8px 18px;
  font-size: 14px;
  font-family: inherit;
  line-height: 1.5;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  text-decoration: none;        /* ★ RouterLink 是 <a>,必须脱掉默认下划线 */
  transition: background 0.15s;
}
/* 蓝色制服:编辑(主操作,和发表页按钮同色) */
.btn-primary { color: #fff; background: #2563eb; }
.btn-primary:hover { background: #1d4ed8; }
/* 红色制服:删除(危险操作,配色和表单页的红色提示条同族) */
.btn-danger { color: #fff; background: #dc2626; }
.btn-danger:hover { background: #b91c1c; }
/* 禁用态:删除中防止手抖连点 */
.btn:disabled { opacity: 0.55; cursor: not-allowed; }
.ai-panel { margin-top: 16px; background: #f9fafb; border: 1px dashed #d1d5db;
            border-radius: 12px; padding: 14px 18px; }
.ai-head { display: flex; justify-content: space-between; align-items: center; }
.ai-head h3 { margin: 0; font-size: 15px; color: #374151; }
.ai-loading { color: #6b7280; font-size: 14px; margin: 10px 0 0; }
.ai-suggestion { margin-top: 10px; }
.ai-tag { display: inline-block; font-size: 12px; padding: 3px 10px; border-radius: 999px;
          background: #fef3c7; color: #92400e; }   /* 琥珀 = 草稿/建议,不是定稿 */
.ai-text { margin: 8px 0 0; line-height: 1.7; white-space: pre-wrap; color: #374151; }
.ai-btns { display: flex; gap: 8px; }
.btn-ghost { color: #374151; background: transparent; border: 1px solid #d1d5db; }
.btn-ghost:hover { background: #f3f4f6; }
.btn-sm { padding: 5px 12px; font-size: 13px; margin-top: 8px; }
.ai-stream { margin-top: 10px; }
.tag-green { background: #dcfce7; color: #166534; }
.tag-red   { background: #fee2e2; color: #991b1b; }
.cursor { display: inline-block; color: #2563eb; animation: blink 1s steps(1) infinite; }
@keyframes blink { 50% { opacity: 0; } }
</style>

