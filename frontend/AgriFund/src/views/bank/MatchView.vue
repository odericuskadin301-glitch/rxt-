<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { bankApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const products = ref([])
const productId = ref('')
const results = ref([])
const loading = ref(false)
onMounted(async () => {
  try {
    const profile = await bankApi.profile()
    const list = await bankApi.products(profile?.id)
    products.value = Array.isArray(list) ? list : []
    productId.value = products.value[0]?.id || ''
    if (productId.value) run()
  } catch (e) { toast(e.message || '产品加载失败', 'error') }
})
async function run() {
  if (!productId.value) return
  loading.value = true
  try { const r = await bankApi.match({ productId: productId.value }); results.value = Array.isArray(r) ? r : [] } catch (e) { toast(e.message || '匹配失败', 'error'); results.value = [] } finally { loading.value = false }
}
</script>

<template>
  <div>
    <PageHead eyebrow="SMART MATCH" title="智能匹配" desc="根据产品条件筛选适合的融资申请。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <select v-model="productId" class="ba-input" aria-label="融资产品" @change="run"><option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option></select>
      <button class="ba-button ba-button--sm" type="button" @click="run">重新匹配</button>
    </div></div>
    <EmptyState v-if="!loading && !results.length" title="暂无匹配结果" desc="调整产品条件或稍后再试。" />
    <div v-else class="wb-cards">
      <article v-for="(m, i) in results" :key="i" class="wb-article">
        <div class="wb-article__meta"><span class="wb-tag-soft">匹配度 {{ m.matchScore }}</span><span>{{ m.userName || '农户' }}</span></div>
        <h3>{{ m.financeNo || m.name || `申请 ${i + 1}` }}</h3>
        <p>申请金额 ¥{{ m.amount }} · {{ m.term }} 个月</p>
        <div class="wb-article__meta"><span v-for="t in m.matchTags || []" :key="t" class="wb-tag-soft">{{ t }}</span></div>
      </article>
    </div>
  </div>
</template>
