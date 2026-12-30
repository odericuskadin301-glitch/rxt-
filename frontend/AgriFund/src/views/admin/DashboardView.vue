<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import { adminApi } from '@/api/resources'

const stats = ref({})
onMounted(async () => {
  try { stats.value = (await adminApi.statistics()) || {} } catch { stats.value = {} }
})
</script>

<template>
  <div>
    <PageHead eyebrow="PLATFORM OVERVIEW" title="平台管理概览" desc="掌握平台交易、融资与待审核内容情况。" />
    <div class="wb-stat-grid">
      <div class="wb-stat"><b>{{ stats.userCount || 0 }}</b><span>平台用户</span></div>
      <div class="wb-stat"><b>{{ stats.goodsCount || 0 }}</b><span>货源数量</span></div>
      <div class="wb-stat"><b>{{ stats.demandCount || 0 }}</b><span>求购需求</span></div>
      <div class="wb-stat"><b>{{ stats.orderCount || 0 }}</b><span>订单总数</span></div>
      <div class="wb-stat"><b>{{ stats.financeCount || 0 }}</b><span>融资申请</span></div>
      <div class="wb-stat"><b>{{ stats.pendingAuditCount || 0 }}</b><span>待审核内容</span></div>
    </div>
    <div class="wb-section">
      <h3>状态分布</h3>
      <div v-if="!stats.statusDistribution?.length" class="wb-empty__desc">暂无数据。</div>
      <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>状态</th><th>数量</th></tr></thead><tbody>
        <tr v-for="s in stats.statusDistribution" :key="s.status"><td>{{ s.name }}</td><td class="num">{{ s.count }}</td></tr>
      </tbody></table></div>
    </div>
    <div class="wb-section">
      <h3>近 7 日趋势</h3>
      <div v-if="!stats.trend?.length" class="wb-empty__desc">暂无数据。</div>
      <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>日期</th><th>订单数</th><th>融资申请金额</th></tr></thead><tbody>
        <tr v-for="t in stats.trend" :key="t.date"><td class="num">{{ t.date }}</td><td class="num">{{ t.orderCount }}</td><td class="num">¥{{ t.financeAmount }}</td></tr>
      </tbody></table></div>
    </div>
  </div>
</template>
