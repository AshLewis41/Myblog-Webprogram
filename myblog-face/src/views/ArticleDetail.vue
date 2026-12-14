<script setup>
// ===== W10 原样,一根汗毛不动(Task 3.2 铁律)=====
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useRouter } from 'vue-router'
import { getData, deleteData,postData  } from '../http.js'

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
         <button class="btn btn-primary" :disabled="summarizing" @click="askSummary">
           {{ summarizing ? 'AI 思考中...' : '生成 AI 摘要' }}
         </button>
       </div>
       <p v-if="summaryError" class="msg msg-error">{{ summaryError }}</p>
       <p v-else-if="summarizing" class="ai-loading">大脑正在读这篇文章...</p>
       <div v-else-if="summary" class="ai-suggestion">
         <span class="ai-tag">建议 —— 请对照原文核验后再采用</span>
         <p class="ai-text">{{ summary }}</p>
       </div>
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
</style>