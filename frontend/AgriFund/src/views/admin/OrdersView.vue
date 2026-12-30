<script setup>
import { ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { orderApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const keyword = ref('')
const status = ref('')
const detail = ref(null)
const open = ref(false)
const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.orderNo = keyword.value
  if (status.value !== '') params.orderStatus = Number(status.value)
  return orderApi.adminPage(params)
})
async function show(o) {
  try { detail.value = await orderApi.adminDetail(o.id); open.value = true } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="ORDER SUPERVISION" title="订单监管" desc="查看平台全部订单及详情。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索订单号" aria-label="搜索订单号" @keyup.enter="list.search({ orderNo: keyword })" />
      <select v-model="status" class="ba-input" aria-label="订单状态" @change="list.search({ orderStatus: status === '' ? undefined : Number(status) })">
        <option value="">全部状态</option><option value="10">待支付</option><option value="20">待发货</option><option value="30">待收货</option><option value="40">已完成</option><option value="90">已取消</option><option value="91">已关闭</option>
      </select>
      <button class="ba-button ba-button--sm" type="button" @click="list.search({ orderNo: keyword || undefined, orderStatus: status === '' ? undefined : Number(status) })">筛选</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无订单。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>订单号</th><th>买家</th><th>卖家</th><th>金额</th><th>状态</th><th>下单时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="o in list.rows.value" :key="o.id"><td class="num">{{ o.orderNo }}</td><td>{{ o.buyerName || o.userName || '—' }}</td><td>{{ o.sellerName || '—' }}</td><td class="num">¥{{ o.payAmount ?? o.totalAmount }}</td>
        <td><StatusBadge type="order" :value="o.orderStatus" /></td><td class="num">{{ o.createdAt }}</td>
        <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(o)">详情</button></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="订单详情" wide>
      <div v-if="detail" class="wb-detail">
        <div class="wb-detail__item"><dt>订单号</dt><dd class="num">{{ detail.orderNo }}</dd></div>
        <div class="wb-detail__item"><dt>状态</dt><dd><StatusBadge type="order" :value="detail.orderStatus" /></dd></div>
        <div class="wb-detail__item"><dt>金额</dt><dd class="wb-price">¥{{ detail.payAmount ?? detail.totalAmount }}</dd></div>
        <div class="wb-detail__item"><dt>买家</dt><dd>{{ detail.buyerName || detail.userName }}</dd></div>
        <div class="wb-detail__item"><dt>卖家</dt><dd>{{ detail.sellerName }}</dd></div>
        <div class="wb-detail__item"><dt>物流单号</dt><dd>{{ detail.logisticsNo || '—' }}</dd></div>
      </div>
      <div v-if="detail?.items?.length" class="wb-section"><h3>商品明细</h3>
        <div class="wb-table-wrap"><table class="wb-table"><thead><tr><th>商品</th><th>单价</th><th>数量</th></tr></thead><tbody>
          <tr v-for="(i, ix) in detail.items" :key="ix"><td>{{ i.goodsName || i.title || i.goodsId }}</td><td class="num">¥{{ i.price }}</td><td class="num">{{ i.quantity }}</td></tr>
        </tbody></table></div>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button></template>
    </ModalDialog>
  </div>
</template>
