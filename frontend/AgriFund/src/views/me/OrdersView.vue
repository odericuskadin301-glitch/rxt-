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

const role = ref('purchase')
const status = ref('')
const detail = ref(null)
const detailOpen = ref(false)
const counts = ref({})

const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.orderStatus = Number(status.value)
  return role.value === 'sale' ? orderApi.salePage(params) : orderApi.purchasePage(params)
})
async function loadCounts() {
  try { counts.value = (await orderApi.counts(role.value)) || {} } catch { counts.value = {} }
}
function switchRole(r) { role.value = r; status.value = ''; list.search({}); loadCounts() }
function filter(v) { status.value = v; list.search({ orderStatus: v === '' ? undefined : Number(v) }) }
async function openDetail(id) {
  try { detail.value = await orderApi.detail(id); detailOpen.value = true } catch (e) { toast(e.message || '加载失败', 'error') }
}
async function act(fn, ...args) {
  try { await fn(...args); toast('操作成功', 'success'); detailOpen.value = false; list.load(); loadCounts() } catch (e) { toast(e.message || '操作失败', 'error') }
}
loadCounts()
</script>

<template>
  <div>
    <PageHead eyebrow="MY ORDERS" title="我的订单" desc="跟踪采购与销售订单的每一步。" />
    <div class="wb-tabs-line" role="tablist" aria-label="订单角色">
      <button type="button" role="tab" :aria-selected="role === 'purchase'" @click="switchRole('purchase')">我采购的</button>
      <button type="button" role="tab" :aria-selected="role === 'sale'" @click="switchRole('sale')">我销售的</button>
    </div>
    <div class="wb-tabs-line" role="tablist" aria-label="订单状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:`待支付 ${counts.toPay || 0}`},{v:20,l:`待发货 ${counts.toDeliver || 0}`},{v:30,l:`待收货 ${counts.toReceive || 0}`},{v:40,l:`已完成 ${counts.completed || 0}`},{v:90,l:'已取消'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>

    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无订单。'" />
    <div v-else class="wb-table-wrap">
      <table class="wb-table">
        <thead><tr><th>订单号</th><th>商品</th><th>金额</th><th>状态</th><th>下单时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="o in list.rows.value" :key="o.id">
            <td class="num">{{ o.orderNo }}</td>
            <td>{{ (o.items || []).map((i) => i.goodsName || i.title).join('、') || '—' }}<span class="wb-table__sub">共 {{ (o.items || []).length }} 种商品</span></td>
            <td class="num">¥{{ o.payAmount ?? o.totalAmount }}</td>
            <td><StatusBadge type="order" :value="o.orderStatus" /></td>
            <td class="num">{{ o.createdAt }}</td>
            <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="openDetail(o.id)">查看详情</button></td>
          </tr>
        </tbody>
      </table>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="detailOpen" title="订单详情" wide>
      <template v-if="detail">
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>订单号</dt><dd class="num">{{ detail.orderNo }}</dd></div>
          <div class="wb-detail__item"><dt>订单状态</dt><dd><StatusBadge type="order" :value="detail.orderStatus" /></dd></div>
          <div class="wb-detail__item"><dt>订单金额</dt><dd class="wb-price">¥ {{ detail.payAmount ?? detail.totalAmount }}</dd></div>
          <div class="wb-detail__item"><dt>收货人</dt><dd>{{ detail.receiver }} {{ detail.receiverPhone }}</dd></div>
          <div class="wb-detail__item"><dt>收货地址</dt><dd>{{ detail.address }}</dd></div>
          <div class="wb-detail__item"><dt>物流单号</dt><dd>{{ detail.logisticsNo || '—' }}</dd></div>
        </div>
        <div class="wb-section">
          <h3>商品明细</h3>
          <div class="wb-table-wrap"><table class="wb-table"><thead><tr><th>商品</th><th>单价</th><th>数量</th></tr></thead>
            <tbody><tr v-for="(i, ix) in detail.items || []" :key="ix"><td>{{ i.goodsName || i.title || i.goodsId }}</td><td class="num">¥{{ i.price }}</td><td class="num">{{ i.quantity }}</td></tr></tbody>
          </table></div>
        </div>
        <p class="ba-help">下单时间：{{ detail.createdAt || '—' }} · 支付时间：{{ detail.paidAt || '—' }}</p>
      </template>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="detailOpen = false">关闭</button>
        <button v-if="detail?.orderStatus === 10" class="ba-button ba-button--accent" type="button" @click="act(orderApi.pay, detail.id, { payType: 1 })">确认支付</button>
        <button v-if="detail?.orderStatus === 10" class="ba-button ba-button--sm" type="button" @click="act(orderApi.cancel, detail.id, { reason: '用户取消' })">取消订单</button>
        <button v-if="detail?.orderStatus === 20" class="ba-button" type="button" @click="act(orderApi.deliver, detail.id, { logisticsNo: '', remark: '' })">确认发货</button>
        <button v-if="detail?.orderStatus === 30" class="ba-button" type="button" @click="act(orderApi.receive, detail.id)">确认收货</button>
        <button v-if="detail?.orderStatus === 40" class="ba-button" type="button" @click="act(orderApi.complete, detail.id)">完成订单</button>
      </template>
    </ModalDialog>
  </div>
</template>
