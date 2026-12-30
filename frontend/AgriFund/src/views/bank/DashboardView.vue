<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import authState from '@/store/auth'
import { bankApi } from '@/api/resources'

const stats = ref({})
const name = authState.userInfo?.nickname || authState.userInfo?.username || '银行用户'
onMounted(async () => {
  try { stats.value = (await bankApi.statistics()) || {} } catch { stats.value = {} }
})
</script>

<template>
  <div>
    <PageHead eyebrow="BANK WORKBENCH" :title="`${name}，欢迎回来`" desc="审核融资申请，查看智能匹配结果与业务趋势。" />
    <div class="wb-stat-grid">
      <div class="wb-stat"><b>{{ stats.financeCount || 0 }}</b><span>融资申请总数</span></div>
      <div class="wb-stat"><b>{{ stats.pendingFinanceCount || 0 }}</b><span>待审核融资</span></div>
      <div class="wb-stat"><b>¥ {{ stats.monthFinanceAmount || 0 }}</b><span>本月申请金额</span></div>
      <div class="wb-stat"><b>{{ stats.todayOrderCount || 0 }}</b><span>今日订单数</span></div>
    </div>
    <div class="wb-section">
      <h3>融资状态分布</h3>
      <div v-if="!stats.statusDistribution?.length" class="wb-empty__desc">暂无数据。</div>
      <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>状态</th><th>数量</th></tr></thead>
        <tbody><tr v-for="s in stats.statusDistribution" :key="s.status"><td>{{ s.name }}</td><td class="num">{{ s.count }}</td></tr></tbody></table></div>
    </div>
    <div class="wb-section">
      <h3>近 7 日趋势</h3>
      <div v-if="!stats.trend?.length" class="wb-empty__desc">暂无数据。</div>
      <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>日期</th><th>订单数</th><th>融资申请金额</th></tr></thead>
        <tbody><tr v-for="t in stats.trend" :key="t.date"><td class="num">{{ t.date }}</td><td class="num">{{ t.orderCount }}</td><td class="num">¥{{ t.financeAmount }}</td></tr></tbody></table></div>
    </div>
  </div>
</template>
