<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useList } from '@/composables/useList'
import { knowledgeApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const status = ref('')
const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.knowledgeStatus = Number(status.value)
  return knowledgeApi.myPage(params)
})
function filter(v) { status.value = v; list.search({ knowledgeStatus: v === '' ? undefined : Number(v) }) }
async function toggle(k) {
  try { await knowledgeApi.status(k.id, k.knowledgeStatus === 30 ? 40 : 30); toast('状态已更新', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
async function remove(k) {
  if (!window.confirm(`确定删除「${k.title}」？`)) return
  try { await knowledgeApi.remove(k.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="MY KNOWLEDGE" title="我的知识" desc="发布与管理农业技术文章。">
      <template #actions><router-link class="ba-button" to="/expert/knowledge/new">发布知识</router-link></template>
    </PageHead>
    <div class="wb-tabs-line" role="tablist" aria-label="知识状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:'草稿'},{v:20,l:'待审核'},{v:30,l:'已发布'},{v:40,l:'已下架'},{v:50,l:'审核驳回'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有发布知识。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>标题</th><th>分类</th><th>阅读</th><th>状态</th><th>审核</th><th>发布时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="k in list.rows.value" :key="k.id"><td class="wb-table__strong">{{ k.title }}</td><td>{{ k.categoryName || '—' }}</td><td class="num">{{ k.viewCount || 0 }}</td>
        <td><StatusBadge type="knowledge" :value="k.knowledgeStatus" /></td><td><StatusBadge type="audit" :value="k.auditStatus" /></td><td class="num">{{ k.createdAt }}</td>
        <td><div class="wb-actions">
          <router-link class="ba-button ba-button--secondary ba-button--sm" :to="`/expert/knowledge/${k.id}/edit`">编辑</router-link>
          <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="toggle(k)">{{ k.knowledgeStatus === 30 ? '下架' : '发布' }}</button>
          <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(k)">删除</button>
        </div></td></tr></tbody>
    </table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>
