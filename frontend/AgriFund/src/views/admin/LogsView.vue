<script setup>
import { ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useList } from '@/composables/useList'
import { adminApi } from '@/api/resources'

const keyword = ref('')
const result = ref('')
const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.operation = keyword.value
  if (result.value) params.result = result.value
  return adminApi.logs(params)
})
</script>

<template>
  <div>
    <PageHead eyebrow="OPERATION LOGS" title="操作日志" desc="追踪平台关键操作与结果。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索操作类型" aria-label="搜索操作" @keyup.enter="list.search({ operation: keyword })" />
      <select v-model="result" class="ba-input" aria-label="操作结果" @change="list.search({ result: result || undefined })"><option value="">全部结果</option><option value="SUCCESS">成功</option><option value="FAIL">失败</option></select>
      <button class="ba-button ba-button--sm" type="button" @click="list.search({ operation: keyword || undefined, result: result || undefined })">筛选</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无日志。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>操作人</th><th>操作</th><th>请求</th><th>结果</th><th>耗时</th><th>IP</th><th>时间</th></tr></thead>
      <tbody><tr v-for="l in list.rows.value" :key="l.id"><td>{{ l.userName || '—' }} <span class="wb-table__sub">{{ l.role }}</span></td><td>{{ l.operation }}</td>
        <td class="num">{{ l.method }} {{ l.path }}</td>
        <td><StatusBadge :label="l.result === 'SUCCESS' ? '成功' : '失败'" :type="l.result === 'SUCCESS' ? 'success' : 'muted'" /></td>
        <td class="num">{{ l.costMs }} ms</td><td class="num">{{ l.ip }}</td><td class="num">{{ l.createdAt }}</td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>
