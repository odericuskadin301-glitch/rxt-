<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const keyword = ref(route.query.q || '')
const type = ref(route.query.type || '')
const results = ref([])
const loading = ref(false)

const TYPES = [
  { value: '', label: '全部' },
  { value: 'goods', label: '货源' },
  { value: 'demand', label: '求购' },
  { value: 'knowledge', label: '知识' },
  { value: 'expert', label: '专家' },
  { value: 'qa', label: '问答' },
]
const ROUTE = { goods: 'goods', demand: 'demands', knowledge: 'knowledge', expert: 'experts', qa: 'qa' }
const LABEL = { goods: '货源', demand: '求购', knowledge: '知识', expert: '专家', qa: '问答', bank: '银行' }

async function run() {
  if (!keyword.value.trim()) {
    results.value = []
    return
  }
  loading.value = true
  try {
    const data = await commonApi.search({ keyword: keyword.value.trim(), type: type.value || undefined, pageNum: 1, pageSize: 30 })
    results.value = Array.isArray(data) ? data : data?.list || []
  } catch (e) {
    toast(e.message || '搜索失败', 'error')
    results.value = []
  } finally {
    loading.value = false
  }
}

function target(r) {
  const base = ROUTE[r.type] || r.type
  return `/${base}/${r.id}`
}

watch(() => route.query.q, (q) => { keyword.value = q || ''; run() })
run()
</script>

<template>
  <PublicShell>
    <div class="wb-page">
      <PageHead eyebrow="SEARCH" title="全站搜索" desc="一次搜索货源、求购、知识、专家与问答。" />
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="输入关键词" aria-label="搜索关键词" style="min-width: 260px" @keyup.enter="router.replace({ path: '/search', query: { q: keyword, type } })" />
          <select v-model="type" class="ba-input" aria-label="搜索类型" @change="router.replace({ path: '/search', query: { q: keyword, type } })">
            <option v-for="t in TYPES" :key="t.value" :value="t.value">{{ t.label }}</option>
          </select>
          <button class="ba-button" type="button" @click="router.replace({ path: '/search', query: { q: keyword, type } })">搜索</button>
        </div>
      </div>

      <EmptyState v-if="!loading && !results.length" :title="keyword ? '没有找到相关内容' : '输入关键词开始搜索'" :desc="keyword ? '换个关键词或分类再试试。' : ''" />
      <div v-else class="wb-table-wrap">
        <table class="wb-table">
          <thead><tr><th>类型</th><th>标题</th><th>摘要</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="(r, i) in results" :key="r.id || i">
              <td><span class="wb-tag-soft">{{ LABEL[r.type] || r.type || '内容' }}</span></td>
              <td class="wb-table__strong">{{ r.title || r.name || '—' }}</td>
              <td>{{ r.summary || r.description || '—' }}</td>
              <td><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="router.push(target(r))">查看</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </PublicShell>
</template>
