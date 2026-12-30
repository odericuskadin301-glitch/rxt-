<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { bankApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const status = ref('')
const keyword = ref('')
const detail = ref(null)
const open = ref(false)
const review = reactive({ result: 'APPROVE', auditRemark: '', approvedAmount: null, approvedTerm: null })
const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.financeStatus = Number(status.value)
  if (keyword.value) params.keyword = keyword.value
  return bankApi.finances(params)
})
function search() { list.search({ keyword: keyword.value, financeStatus: status.value === '' ? undefined : Number(status.value) }) }
function filter(v) { status.value = v; search() }
async function show(f) {
  try { detail.value = await bankApi.financeDetail(f.id); review.result = 'APPROVE'; review.auditRemark = ''; review.approvedAmount = detail.value?.amount; review.approvedTerm = detail.value?.term; open.value = true } catch (e) { toast(e.message, 'error') }
}
async function submitReview() {
  try {
    await bankApi.review(detail.value.id, { ...review, approvedAmount: Number(review.approvedAmount), approvedTerm: Number(review.approvedTerm) })
    toast('审核已提交', 'success'); open.value = false; list.load()
  } catch (e) { toast(e.message || '审核失败', 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="BANK FINANCING" title="融资审核" desc="受理农户融资申请，给出审批意见。" />
    <div class="wb-tabs-line" role="tablist" aria-label="融资状态">
      <button v-for="t in [{v:'',l:'全部'},{v:20,l:'待审核'},{v:30,l:'补充材料'},{v:40,l:'审核通过'},{v:50,l:'审核拒绝'},{v:60,l:'已放款'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索申请编号 / 用户" aria-label="搜索融资申请" @keyup.enter="search" />
      <button class="ba-button ba-button--sm" type="button" @click="search">搜索</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无融资申请。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>申请编号</th><th>申请人</th><th>金额</th><th>期限</th><th>状态</th><th>申请时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="f in list.rows.value" :key="f.id"><td class="num">{{ f.financeNo }}</td><td>{{ f.userName || f.nickname || '—' }}</td><td class="num">¥{{ f.amount }}</td><td class="num">{{ f.term }} 月</td>
        <td><StatusBadge type="finance" :value="f.financeStatus" /></td><td class="num">{{ f.createdAt }}</td>
        <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(f)">审核</button></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="融资申请审核" wide>
      <template v-if="detail">
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>申请编号</dt><dd class="num">{{ detail.financeNo }}</dd></div>
          <div class="wb-detail__item"><dt>申请人</dt><dd>{{ detail.userName || detail.nickname }}</dd></div>
          <div class="wb-detail__item"><dt>申请金额</dt><dd class="wb-price">¥{{ detail.amount }}</dd></div>
          <div class="wb-detail__item"><dt>期限</dt><dd>{{ detail.term }} 月</dd></div>
          <div class="wb-detail__item"><dt>用途</dt><dd>{{ detail.purpose }}</dd></div>
          <div class="wb-detail__item"><dt>状态</dt><dd><StatusBadge type="finance" :value="detail.financeStatus" /></dd></div>
        </div>
        <div v-if="detail.materials?.length" class="wb-section"><h3>申请材料</h3>
          <div class="wb-table-wrap"><table class="wb-table"><thead><tr><th>材料类型</th><th>文件名</th></tr></thead><tbody>
            <tr v-for="(m, i) in detail.materials" :key="i"><td>{{ m.materialType }}</td><td>{{ m.fileName }}</td></tr>
          </tbody></table></div>
        </div>
        <div class="wb-section">
          <h3>审批意见</h3>
          <div class="wb-form">
            <label>审核结果<select v-model="review.result" class="ba-input"><option value="APPROVE">通过</option><option value="REJECT">拒绝</option><option value="SUPPLEMENT">要求补充材料</option></select></label>
            <label>核定金额<input v-model.number="review.approvedAmount" class="ba-input" type="number" min="0" /></label>
            <label>核定期限（月）<input v-model.number="review.approvedTerm" class="ba-input" type="number" min="1" /></label>
            <label class="full">审核备注<textarea v-model="review.auditRemark" class="ba-input" /></label>
          </div>
        </div>
      </template>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="submitReview">提交审核</button>
      </template>
    </ModalDialog>
  </div>
</template>
