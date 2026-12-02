<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { postData } from '../http.js'

const router = useRouter()
const title = ref('')
const content = ref('')
const loading = ref(false)
const error = ref('')
const success = ref('')

async function onSubmit() {
  if (!title.value.trim() || !content.value.trim()) {
    error.value = '标题和内容都不能为空'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await postData('/articles', { title: title.value, content: content.value })
    success.value = '发布成功'
    setTimeout(() => router.push('/'), 800)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="form-card">
    <h2>发表文章</h2>
    <form @submit.prevent="onSubmit">
      <div class="field">
        <label for="title">标题</label>
        <input id="title" v-model="title" type="text" placeholder="给文章起个名字" />
      </div>

      <div class="field">
        <label for="content">内容</label>
        <textarea id="content" v-model="content" rows="10" placeholder="想写点什么..."></textarea>
      </div>

      <div class="actions">
        <button type="submit" :disabled="loading">
          {{ loading ? '发布中...' : '发布' }}
        </button>
        <RouterLink to="/" class="cancel">返回列表</RouterLink>
      </div>

      <p v-if="error" class="msg msg-error">{{ error }}</p>
      <p v-if="success" class="msg msg-success">{{ success }}</p>
    </form>
  </div>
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