<script setup>
// ===== W10 原样,一根汗毛不动 =====
import { ref, onMounted } from 'vue'
import { getData } from '../http.js'

const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const data = await getData('/articles', { params: { page: 1, size: 10 } })
    articles.value = data.items        // getData 已拆 Result 外层,这里只取菜
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <!-- 四态:loading / error / empty / 正常列表 -->
    <p v-if="loading">加载中...</p>

    <p v-else-if="error" style="color: crimson">{{ error }}</p>

    <!-- empty 态:诚实地承认没有(如果 W10 已有这段,保持你的原样) -->
    <p v-else-if="articles.length === 0">还没有文章,去<a href="/new">发表</a>一篇吧</p>

    <ul v-else>
      <li v-for="a in articles" :key="a.id">
        <!-- 标题 → 详情页(W10 原有) -->
        <RouterLink :to="`/articles/${a.id}`">{{ a.title }}</RouterLink>

        <!-- ★ W11 唯一新增:编辑快捷门 -->
        <RouterLink :to="`/articles/${a.id}/edit`">编辑</RouterLink>
      </li>
    </ul>
  </div>
</template>

<style scoped>
li { margin: 8px 0; }
li a { margin-right: 12px; }   /* 让"标题"和"编辑"两个链接隔开一点 */
</style>