<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getData, putData } from '../http.js'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const title = ref('')
const content = ref('')
const loading = ref(true)
const saving = ref(false)
const error = ref('')

// 第一步 load:表单打开时是当前真话(load 没跳过——空表单 = 脸在瞎猜)
onMounted(async () => {
  try {
    const article = await getData(`/articles/${id}`)
    title.value = article.title
    content.value = article.content
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function onSave() {
  saving.value = true
  error.value = ''
  try {
    // 第三步 update:PUT 默认(Week08 后端就是 PUT;PATCH 仅当后端已标准化)
    await putData(`/articles/${id}`, { title: title.value, content: content.value })
    // 第四步 confirm:回详情页复核(详情 onMounted 重新从后端拉取)
    router.push(`/articles/${id}`)
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <p v-if="loading">加载中...</p>
  <form v-else @submit.prevent="onSave">
    <h2>编辑文章 #{{ id }}</h2>
    <input v-model="title" />
    <textarea v-model="content" rows="8"></textarea>
    <button type="submit" :disabled="saving">{{ saving ? '保存中...' : '保存' }}</button>
    <p v-if="error" style="color:crimson">{{ error }}</p>
  </form>
</template>

<style scoped>
/* 卡片容器:白底 + 细边框 + 轻阴影 + 圆角 */
.form-card {
  max-width: 640px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}
h2 { margin: 0 0 20px; font-size: 22px; }

/* ★ 核心修复:字段纵向排列,间距统一 */
.field { display: flex; flex-direction: column; gap: 6px; margin-bottom: 16px; }
label  { font-size: 14px; font-weight: 600; color: #374151; }

/* ★ 输入框现代化:内边距 + 圆角 + 聚焦蓝框 */
input, textarea {
  width: 100%;
  box-sizing: border-box;        /* ★ 防止 padding 把 100% 宽撑出屏幕 */
  padding: 10px 12px;
  font-size: 15px;
  font-family: inherit;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  transition: border-color 0.15s, box-shadow 0.15s;
}
input:focus, textarea:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}
textarea { min-height: 180px; line-height: 1.7; resize: vertical; }

/* ★ 按钮:主色 + hover + 禁用态 */
.actions { display: flex; align-items: center; gap: 14px; margin-top: 4px; }
button {
  padding: 9px 22px;
  font-size: 15px;
  color: #fff;
  background: #2563eb;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
}
button:hover { background: #1d4ed8; }
button:disabled { opacity: 0.55; cursor: not-allowed; }
.cancel { font-size: 14px; color: #6b7280; text-decoration: none; }
.cancel:hover { color: #2563eb; }

/* ★ 提示消息:从裸文字升级为小色块 */
.msg { margin-top: 14px; padding: 10px 12px; border-radius: 8px; font-size: 14px; }
.msg-error   { background: #fef2f2; color: #b91c1c; border: 1px solid #fecaca; }
.msg-success { background: #f0fdf4; color: #15803d; border: 1px solid #bbf7d0; }
</style>