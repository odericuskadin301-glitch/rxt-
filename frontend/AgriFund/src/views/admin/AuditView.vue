<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { goodsApi, demandApi, knowledgeApi, commentApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const tab = ref('goods')
const auditStatus = ref('')
const detail = ref(null)
const open = ref(false)
const form = reactive({ auditStatus: 1, auditRemark: '' })

const CONFIG = {
  goods: { fetch: goodsApi.auditPage, audit: goodsApi.audit, statusType: 'goods' },
  demand: { fetch: demandApi.auditPage, audit: demandApi.audit, statusType: 'demand' },
  knowledge: { fetch: knowledgeApi.auditPage, audit: knowledgeApi.audit, statusType: 'knowledge' },
  comment: { fetch: commentApi.managePage, audit: commentApi.status, statusType: 'audit' },
}
const list = useList((p) => {
  const params = { ...p }
  if (auditStatus.value !== '') params.auditStatus = Number(auditStatus.value)
  return CONFIG[tab.value].fetch(params)
})
function switchTab(t) { tab.value = t; auditStatus.value = ''; list.search({ auditStatus: undefined }) }
function filter(v) { auditStatus.value = v; list.search({ auditStatus: v === '' ? undefined : Number(v) }) }
function audit(row) {
  detail.value = row
  form.auditStatus = 1
  form.auditRemark = ''
  open.value = true
}
async function submit() {
  try {
    const payload = tab.value === 'comment' ? { status: form.auditStatus, remark: form.auditRemark } : { ...form }
    await CONFIG[tab.value].audit(detail.value.id, payload)
    toast('审核已提交', 'success'); open.value = false; list.load()
  } catch (e) { toast(e.message || '审核失败', 'error') }
}
const titleOf = (r) => r.title || r.content || r.id
</script>

<template>
  <div>
    <PageHead eyebrow="AUDIT CENTER" title="审核中心" desc="统一处理货源、求购、知识与评论内容。" />
    <div class="wb-tabs-line" role="tablist" aria-label="审核类别">
      <button v-for="t in [{v:'goods',l:'货源审核'},{v:'demand',l:'求购审核'},{v:'knowledge',l:'知识审核'},{v:'comment',l:'评论管理'}]" :key="t.v" type="button" role="tab" :aria-selected="tab === t.v" @click="switchTab(t.v)">{{ t.l }}</button>
    </div>
    <div class="wb-tabs-line" role="tablist" aria-label="审核状态">
      <button v-for="t in [{v:'',l:'全部'},{v:0,l:'待审核'},{v:1,l:'已通过'},{v:2,l:'已驳回'}]" :key="t.v" type="button" role="tab" :aria-selected="auditStatus === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无待处理内容。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>内容</th><th>发布者</th><th>状态</th><th>提交时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="r in list.rows.value" :key="r.id"><td class="wb-table__strong">{{ titleOf(r) }}</td><td>{{ r.userName || r.sellerName || r.authorName || '—' }}</td>
        <td><StatusBadge type="audit" :value="r.auditStatus ?? r.status" /></td><td class="num">{{ r.createdAt }}</td>
        <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="audit(r)">审核</button></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="内容审核">
      <p><strong>{{ titleOf(detail || {}) }}</strong></p>
      <p class="ba-help">{{ detail?.description || detail?.summary || detail?.content || '暂无内容摘要' }}</p>
      <div class="wb-form">
        <label>审核结果<select v-model.number="form.auditStatus" class="ba-input"><option :value="1">通过</option><option :value="2">驳回</option><option :value="0">待审核</option></select></label>
        <label class="full">审核意见<textarea v-model="form.auditRemark" class="ba-input" /></label>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="submit">提交审核</button></template>
    </ModalDialog>
  </div>
</template>
