<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useList } from '@/composables/useList'
import { financeApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const status = ref('')
const counts = ref({})
const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.financeStatus = Number(status.value)
  return financeApi.myPage(params)
})
function filter(v) { status.value = v; list.search({ financeStatus: v === '' ? undefined : Number(v) }) }
async function remove(f) {
  if (!window.confirm(`确定撤回申请「${f.financeNo}」？`)) return
  try { await financeApi.remove(f.id); toast('已撤回', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
onMounted(async () => {
  try { counts.value = (await financeApi.counts()) || {} } catch { counts.value = {} }
})
</script>

<template>
  <div>
    <PageHead eyebrow="FINANCING" title="我的融资申请" desc="查看申请进度、补充材料与匹配结果。">
      <template #actions><router-link class="ba-button" to="/me/finances/apply">提交融资申请</router-link></template>
    </PageHead>
    <div class="wb-stat-grid" style="margin-bottom: 18px">
      <div class="wb-stat"><b>{{ counts.draft || 0 }}</b><span>草稿</span></div>
      <div class="wb-stat"><b>{{ counts.pending || 0 }}</b><span>待审核</span></div>
      <div class="wb-stat"><b>{{ counts.supplement || 0 }}</b><span>待补充材料</span></div>
      <div class="wb-stat"><b>{{ counts.approved || 0 }}</b><span>审核通过</span></div>
      <div class="wb-stat"><b>{{ counts.loaned || 0 }}</b><span>已放款</span></div>
    </div>
    <div class="wb-tabs-line" role="tablist" aria-label="融资状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:'草稿'},{v:20,l:'待审核'},{v:30,l:'补充材料'},{v:40,l:'审核通过'},{v:50,l:'审核拒绝'},{v:60,l:'已放款'},{v:90,l:'已撤回'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>

    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有融资申请。'" />
    <div v-else class="wb-table-wrap">
      <table class="wb-table">
        <thead><tr><th>申请编号</th><th>申请金额</th><th>期限</th><th>银行</th><th>状态</th><th>申请时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="f in list.rows.value" :key="f.id">
            <td class="num">{{ f.financeNo || f.id }}</td>
            <td class="num">¥{{ f.amount }}</td>
            <td class="num">{{ f.term }} 月</td>
            <td>{{ f.bankName || '—' }}</td>
            <td><StatusBadge type="finance" :value="f.financeStatus" /></td>
            <td class="num">{{ f.createdAt }}</td>
            <td>
              <div class="wb-actions">
                <router-link class="ba-button ba-button--secondary ba-button--sm" :to="`/me/finances/${f.id}`">详情</router-link>
                <button v-if="[10, 20].includes(f.financeStatus)" class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(f)">撤回</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>
