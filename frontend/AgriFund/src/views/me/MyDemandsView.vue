<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useList } from '@/composables/useList'
import { demandApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const status = ref('')
const keyword = ref('')
const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.demandStatus = Number(status.value)
  if (keyword.value) params.keyword = keyword.value
  return keyword.value ? demandApi.mySearch(params) : demandApi.myPage(params)
})
function filter(v) { status.value = v; list.search({ demandStatus: v === '' ? undefined : Number(v) }) }
function search() { list.search({ keyword: keyword.value, demandStatus: status.value === '' ? undefined : Number(status.value) }) }
async function close(d) {
  try { await demandApi.status(d.id, 40); toast('需求已关闭', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
async function remove(d) {
  if (!window.confirm(`确定删除「${d.title}」？`)) return
  try { await demandApi.remove(d.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="MY REQUESTS" title="我的求购" desc="发布与管理采购需求。">
      <template #actions><router-link class="ba-button" to="/me/demands/new">发布求购</router-link></template>
    </PageHead>
    <div class="wb-tabs-line" role="tablist" aria-label="需求状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:'待审核'},{v:20,l:'进行中'},{v:30,l:'已完成'},{v:40,l:'已关闭'},{v:50,l:'审核驳回'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <div class="wb-toolbar">
      <div class="wb-toolbar__filters">
        <input v-model="keyword" class="ba-input" type="search" placeholder="搜索我的需求" aria-label="搜索我的需求" @keyup.enter="search" />
        <button class="ba-button ba-button--sm" type="button" @click="search">搜索</button>
      </div>
    </div>

    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有发布需求。'" />
    <div v-else class="wb-table-wrap">
      <table class="wb-table">
        <thead><tr><th>需求标题</th><th>数量</th><th>期望价</th><th>交货日期</th><th>状态</th><th>审核</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="d in list.rows.value" :key="d.id">
            <td class="wb-table__strong">{{ d.title }}<span class="wb-table__sub">{{ d.province }}{{ d.city }}</span></td>
            <td class="num">{{ d.quantity }} {{ d.unit || '' }}</td>
            <td class="num">¥{{ d.expectPrice ?? '—' }}</td>
            <td class="num">{{ d.deliveryDate || '—' }}</td>
            <td><StatusBadge type="demand" :value="d.demandStatus" /></td>
            <td><StatusBadge type="audit" :value="d.auditStatus" /></td>
            <td>
              <div class="wb-actions">
                <router-link class="ba-button ba-button--secondary ba-button--sm" :to="`/me/demands/${d.id}/edit`">编辑</router-link>
                <button v-if="d.demandStatus !== 40" class="ba-button ba-button--secondary ba-button--sm" type="button" @click="close(d)">关闭</button>
                <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(d)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>
