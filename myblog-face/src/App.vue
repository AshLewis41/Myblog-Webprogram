<script setup>
</script>

<template>
  <div class="app-shell">
    <header class="app-nav">
      <h1>MyBlog</h1>
      <nav>
        <RouterLink to="/">文章列表</RouterLink>
        <RouterLink to="/new">发表文章</RouterLink>
        <RouterLink to="/journey">岁月足迹</RouterLink>
      </nav>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
/* 壳故意朴素——它的任务是"一个家",不是选美 */
.app-shell { max-width: 720px; margin: 0 auto; padding: 16px; }
.app-nav nav { display: flex; gap: 16px; margin: 8px 0 24px; }
</style>