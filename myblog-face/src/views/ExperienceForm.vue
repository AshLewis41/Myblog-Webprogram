<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getData, postData, putData } from '../http.js'

const route = useRoute()
const router = useRouter()

// 路由里有 id = 编辑模式,没有 id = 新增模式
const id = computed(() => route.params.id)
const isEdit = computed(() => Boolean(id.value))

const CATEGORIES = ['项目', '学习', '竞赛', '活动', '成就']

const year = ref(new Date().getFullYear())
const title = ref('')
const category = ref(CATEGORIES[0])
const description = ref('')

const loading = ref(false)
const saving = ref(false)
const error = ref('')

// 编辑时如果库里存着一个不在预设列表里的类别,也把它显示出来,别让用户"看起来没选中"
const categories = computed(() =>
  CATEGORIES.includes(category.value)
    ? CATEGORIES
    : [category.value, ...CATEGORIES].filter(Boolean)
)

// 编辑模式:打开表单时先把当前数据拉回来填上
onMounted(async () => {
  if (!isEdit.value) {
    return
  }
  loading.value = true
  try {
    const data = await getData(`/experiences/${id.value}`)
    year.value = data.year
    title.value = data.title
    category.value = data.category
    description.value = data.description || ''
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function onSubmit() {
  error.value = ''

  // 前端校验:只为体验,真正的防线在后端
  const y = Number(year.value)
  if (!y || y < 1900 || y > 2100) {
    error.value = '年份需在 1900 到 2100 之间'
    return
  }
  if (!title.value.trim()) {
    error.value = '标题不能为空'
    return
  }
  if (!category.value) {
    error.value = '请选择类别'
    return
  }

  saving.value = true
  const payload = {
    year: y,
    title: title.value.trim(),
    category: category.value,
    description: description.value,
  }
  try {
    if (isEdit.value) {
      await putData(`/experiences/${id.value}`, payload)
    } else {
      await postData('/experiences', payload)
    }
    router.push('/journey')
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="form-wrap">
    <RouterLink class="back" to="/journey">
      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" aria-hidden="true">
        <path d="M15 5l-7 7 7 7" stroke="currentColor" stroke-width="2" stroke-linecap="round"
              stroke-linejoin="round" />
      </svg>
      返回时间轴
    </RouterLink>

    <p class="eyebrow">{{ isEdit ? 'Edit Experience' : 'New Experience' }}</p>
    <h2 class="page-title">{{ isEdit ? '编辑经历' : '添加经历' }}</h2>
    <p class="page-sub">
      {{ isEdit ? '改完之后，时间轴上的那一段会立刻更新。' : '给某一个年份留下一段记录，它会出现在时间轴上。' }}
    </p>

    <!-- 编辑模式的回填:加载 skeleton,而不是空表单 -->
    <div v-if="loading" class="card skeleton-card" aria-hidden="true">
      <div class="sk sk-sm"></div>
      <div class="sk"></div>
      <div class="sk sk-sm"></div>
      <div class="sk"></div>
      <div class="sk sk-tall"></div>
    </div>

    <form v-else class="card" @submit.prevent="onSubmit">
      <div class="field">
        <label for="year">年份</label>
        <input id="year" v-model="year" type="number" min="1900" max="2100" placeholder="2025" />
        <span class="hint">范围 1900 – 2100，决定它落在时间轴的哪一段。</span>
      </div>

      <div class="field">
        <label for="title">标题</label>
        <input id="title" v-model="title" type="text" placeholder="例如：MyBlog 全栈上线" />
      </div>

      <div class="field">
        <label>类别</label>
        <div class="chips" role="group" aria-label="类别">
          <button v-for="c in categories" :key="c" type="button" class="chip"
                  :class="{ 'is-active': category === c }" @click="category = c">
            {{ c }}
          </button>
        </div>
      </div>

      <div class="field">
        <div class="label-row">
          <label for="description">描述<span class="optional">（可选）</span></label>
          <span class="counter">{{ description.length }} 字</span>
        </div>
        <textarea id="description" v-model="description" rows="6"
                  placeholder="这件事是什么、你做了什么、结果如何"></textarea>
      </div>

      <div class="actions">
        <button type="submit" class="btn-save" :disabled="saving">
          <span v-if="saving" class="spinner" aria-hidden="true"></span>
          {{ saving ? '保存中...' : (isEdit ? '保存修改' : '保存经历') }}
        </button>
        <RouterLink to="/journey" class="cancel">取消</RouterLink>
      </div>

      <div v-if="error" class="msg msg-error" role="alert">
        <span class="msg-icon">!</span>
        <span>{{ error }}</span>
      </div>
    </form>
  </div>
</template>

<style scoped>
.form-wrap { max-width: 640px; padding-bottom: 48px; }

.back {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 18px;
  font-size: 13px;
  color: #94a3b8;
  text-decoration: none;
  transition: color 0.15s, transform 0.15s;
}
.back:hover { color: #2563eb; transform: translateX(-2px); }

.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #a1a1aa;
}
.page-title {
  margin: 0;
  font-size: 27px;
  font-weight: 800;
  letter-spacing: -0.03em;
  color: #0f172a;
}
.page-sub { margin: 8px 0 22px; font-size: 14px; color: #94a3b8; }

.card {
  padding: 24px 26px;
  background: #fff;
  border: 1px solid #e8ecf1;
  border-radius: 16px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04), 0 18px 40px -34px rgba(15, 23, 42, 0.35);
  animation: rise 0.45s both;
}

.field { display: flex; flex-direction: column; gap: 7px; margin-bottom: 20px; }
label { font-size: 13px; font-weight: 600; color: #334155; }
.optional { font-weight: 400; color: #a1a1aa; }
.label-row { display: flex; align-items: baseline; justify-content: space-between; }
.counter { font-size: 12px; color: #b6c0cc; font-variant-numeric: tabular-nums; }
.hint { font-size: 12px; color: #a8b3c1; }

input, textarea {
  width: 100%;
  box-sizing: border-box;
  padding: 11px 13px;
  font-size: 15px;
  font-family: inherit;
  color: #0f172a;
  background: #fbfcfe;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  transition: border-color 0.18s, box-shadow 0.18s, background 0.18s;
}
input::placeholder, textarea::placeholder { color: #b8c2ce; }
input:hover, textarea:hover { border-color: #cbd5e1; }
input:focus, textarea:focus {
  outline: none;
  background: #fff;
  border-color: #60a5fa;
  box-shadow: 0 0 0 4px rgba(96, 165, 250, 0.16);
}
textarea { min-height: 132px; line-height: 1.75; resize: vertical; }

/* 年份输入:数字看起来更像"年份" */
#year {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.02em;
  font-variant-numeric: tabular-nums;
  max-width: 180px;
}

/* ---------- 类别胶囊 ---------- */
.chips { display: flex; flex-wrap: wrap; gap: 8px; }
.chip {
  padding: 7px 14px;
  font-size: 13px;
  font-weight: 600;
  font-family: inherit;
  color: #64748b;
  background: #f8fafc;
  border: 1px solid #e5eaf0;
  border-radius: 999px;
  cursor: pointer;
  transition: color 0.16s, background 0.16s, border-color 0.16s, transform 0.16s;
}
.chip:hover { color: #334155; background: #f1f5f9; transform: translateY(-1px); }
.chip.is-active {
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  border-color: transparent;
  box-shadow: 0 6px 14px -8px rgba(37, 99, 235, 0.9);
}

/* ---------- 操作区 ---------- */
.actions { display: flex; align-items: center; gap: 16px; margin-top: 4px; }
.btn-save {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  font-size: 15px;
  font-weight: 600;
  font-family: inherit;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  border: none;
  border-radius: 10px;
  cursor: pointer;
  box-shadow: 0 8px 20px -12px rgba(37, 99, 235, 0.9);
  transition: transform 0.16s, box-shadow 0.16s, filter 0.16s;
}
.btn-save:hover:not(:disabled) { transform: translateY(-1px); filter: brightness(1.04); }
.btn-save:active:not(:disabled) { transform: translateY(0) scale(0.99); }
.btn-save:disabled { opacity: 0.6; cursor: not-allowed; box-shadow: none; }
.cancel {
  font-size: 14px;
  color: #94a3b8;
  text-decoration: none;
  transition: color 0.15s;
}
.cancel:hover { color: #2563eb; }

.spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.45);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

.msg {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-top: 18px;
  padding: 11px 13px;
  font-size: 13.5px;
  border-radius: 10px;
  animation: rise 0.3s both;
}
.msg-error { color: #b91c1c; background: #fef2f2; border: 1px solid #fecaca; }
.msg-icon {
  flex: none;
  width: 18px;
  height: 18px;
  font-size: 12px;
  font-weight: 800;
  line-height: 18px;
  text-align: center;
  color: #fff;
  background: #ef4444;
  border-radius: 50%;
}

/* ---------- 骨架屏 ---------- */
.skeleton-card { display: flex; flex-direction: column; gap: 12px; }
.sk {
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e8edf4 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
}
.sk-sm { height: 16px; width: 30%; }
.sk-tall { height: 120px; }

/* ---------- 动画 ---------- */
@keyframes rise {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: none; }
}
@keyframes shimmer {
  0% { background-position: 100% 0; }
  100% { background-position: 0 0; }
}
@keyframes spin { to { transform: rotate(360deg); } }

@media (prefers-reduced-motion: reduce) {
  .card, .msg, .sk, .spinner { animation: none !important; }
  .back, .chip, .btn-save, .cancel { transition: none !important; }
}
</style>
