<script setup>
import { ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { adminApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const keyword = ref('')
const status = ref('')
const detail = ref(null)
const open = ref(false)
const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (status.value !== '') params.financeStatus = Number(status.value)
  return adminApi.finances(params)
})
async function show(f) {
  try { detail.value = await adminApi.financeDetail(f.id); open.value = true } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="FINANCE SUPERVISION" title="融资监管" desc="查看平台融资申请全流程状态。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索申请编号 / 用户" aria-label="搜索融资申请" @keyup.enter="list.search({ keyword })" />
      <select v-model="status" class="ba-input" aria-label="融资状态" @change="list.search({ financeStatus: status === '' ? undefined : Number(status) })">
        <option value="">全部状态</option><option value="10">草稿</option><option value="20">待审核</option><option value="30">补充材料</option><option value="40">审核通过</option><option value="50">审核拒绝</option><option value="60">已放款</option><option value="90">已撤回</option>
      </select>
      <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword: keyword || undefined, financeStatus: status === '' ? undefined : Number(status) })">筛选</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无融资申请。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>申请编号</th><th>申请人</th><th>银行</th><th>金额</th><th>状态</th><th>时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="f in list.rows.value" :key="f.id"><td class="num">{{ f.financeNo }}</td><td>{{ f.userName || f.nickname || '—' }}</td><td>{{ f.bankName || '—' }}</td><td class="num">¥{{ f.amount }}</td>
        <td><StatusBadge type="finance" :value="f.financeStatus" /></td><td class="num">{{ f.createdAt }}</td>
        <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(f)">详情</button></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="融资详情" wide>
      <div v-if="detail" class="wb-detail">
        <div class="wb-detail__item"><dt>申请编号</dt><dd class="num">{{ detail.financeNo }}</dd></div>
        <div class="wb-detail__item"><dt>状态</dt><dd><StatusBadge type="finance" :value="detail.financeStatus" /></dd></div>
        <div class="wb-detail__item"><dt>申请人</dt><dd>{{ detail.userName || detail.nickname }}</dd></div>
        <div class="wb-detail__item"><dt>银行</dt><dd>{{ detail.bankName }}</dd></div>
        <div class="wb-detail__item"><dt>金额</dt><dd class="wb-price">¥{{ detail.amount }}</dd></div>
        <div class="wb-detail__item"><dt>期限</dt><dd>{{ detail.term }} 月</dd></div>
        <div class="wb-detail__item"><dt>用途</dt><dd>{{ detail.purpose }}</dd></div>
        <div class="wb-detail__item"><dt>审核意见</dt><dd>{{ detail.auditRemark || '—' }}</dd></div>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button></template>
    </ModalDialog>
  </div>
</template>
