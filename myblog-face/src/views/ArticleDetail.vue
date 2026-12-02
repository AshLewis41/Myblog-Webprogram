<script setup>
// ===== W10 原样,一根汗毛不动(Task 3.2 铁律)=====
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getData } from '../http.js'

const route = useRoute()
const id = route.params.id            // URL 里的 /articles/123 → 123 从这里取出

const article = ref(null)             // ★ 单对象不是数组,拆包用 data(不带 .items)
const loading = ref(true)
const error = ref('')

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

      <!-- ★ W11 唯一必须新增:编辑入口(门只指路,写逻辑住在 ArticleEdit) -->
      <RouterLink class="edit-link" :to="`/articles/${id}/edit`">编辑这篇文章</RouterLink>
    </article>
  </div>
</template>

<style scoped>
.content { line-height: 1.8; white-space: pre-wrap; }  /* 保留换行的可选小改进 */
.edit-link { display: inline-block; margin-top: 16px; }
</style>