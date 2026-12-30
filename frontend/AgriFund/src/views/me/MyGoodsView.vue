<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { goodsApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const status = ref('')
const keyword = ref('')
const stockOpen = ref(false)
const current = ref(null)
const stockForm = reactive({ mode: 'SET', quantity: 1 })

const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.goodsStatus = Number(status.value)
  if (keyword.value) params.keyword = keyword.value
  return keyword.value ? goodsApi.mySearch(params) : goodsApi.myPage(params)
})

function filter(v) { status.value = v; list.search({ goodsStatus: v === '' ? undefined : Number(v) }) }
function search() { list.search({ keyword: keyword.value, goodsStatus: status.value === '' ? undefined : Number(status.value) }) }

async function toggle(g) {
  try {
    await goodsApi.status(g.id, { 30: 40, 40: 30 }[g.goodsStatus] ?? 30)
    toast('状态已更新', 'success')
    list.load()
  } catch (e) { toast(e.message, 'error') }
}
function openStock(g) {
  current.value = g
  stockForm.mode = 'SET'
  stockForm.quantity = g.stock || 0
  stockOpen.value = true
}
async function saveStock() {
  try {
    const decreasing = stockForm.mode === 'DEC'
    await goodsApi.stock(current.value.id, {
      mode: decreasing ? 'INCR' : stockForm.mode,
      quantity: decreasing ? -Number(stockForm.quantity) : Number(stockForm.quantity),
    })
    toast('库存已更新', 'success')
    stockOpen.value = false
    list.load()
  } catch (e) { toast(e.message, 'error') }
}
async function remove(g) {
  if (!window.confirm(`确定删除「${g.title}」？`)) return
  try { await goodsApi.remove(g.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="MY SUPPLY" title="我的货源" desc="管理你发布的农产品货源与库存。">
      <template #actions><router-link class="ba-button" to="/me/goods/new">发布新货源</router-link></template>
    </PageHead>

    <div class="wb-tabs-line" role="tablist" aria-label="货源状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:'草稿'},{v:20,l:'待审核'},{v:30,l:'已上架'},{v:40,l:'已下架'},{v:50,l:'审核驳回'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <div class="wb-toolbar">
      <div class="wb-toolbar__filters">
        <input v-model="keyword" class="ba-input" type="search" placeholder="搜索我的货源" aria-label="搜索我的货源" @keyup.enter="search" />
        <button class="ba-button ba-button--sm" type="button" @click="search">搜索</button>
      </div>
    </div>

    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有发布货源。'" />
    <div v-else class="wb-table-wrap">
      <table class="wb-table">
        <thead><tr><th>货源标题</th><th>价格</th><th>库存</th><th>状态</th><th>审核</th><th>发布时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="g in list.rows.value" :key="g.id">
            <td class="wb-table__strong">{{ g.title }}<span class="wb-table__sub">{{ g.origin || '' }}</span></td>
            <td class="num">¥{{ g.price }} / {{ g.unit || '件' }}</td>
            <td class="num">{{ g.stock }}</td>
            <td><StatusBadge type="goods" :value="g.goodsStatus" /></td>
            <td><StatusBadge type="audit" :value="g.auditStatus" /></td>
            <td class="num">{{ g.createdAt || '—' }}</td>
            <td>
              <div class="wb-actions">
                <router-link class="ba-button ba-button--secondary ba-button--sm" :to="`/me/goods/${g.id}/edit`">编辑</router-link>
                <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="toggle(g)">{{ g.goodsStatus === 30 ? '下架' : '上架' }}</button>
                <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="openStock(g)">库存</button>
                <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(g)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="stockOpen" title="调整库存">
      <p class="ba-help">当前库存：{{ current?.stock }}</p>
      <div class="wb-form">
        <label>调整方式
          <select v-model="stockForm.mode" class="ba-input"><option value="SET">设为</option><option value="INCR">增加</option><option value="DEC">减少</option></select>
        </label>
        <label>数量<input v-model.number="stockForm.quantity" class="ba-input" type="number" min="0" /></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="stockOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="saveStock">保存</button>
      </template>
    </ModalDialog>
  </div>
</template>
