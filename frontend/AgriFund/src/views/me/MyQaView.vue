<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { qaApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const status = ref('')
const detail = ref(null)
const open = ref(false)
const list = useList((p) => {
  const params = { ...p }
  if (status.value !== '') params.qaStatus = Number(status.value)
  return qaApi.myPage(params)
})
function filter(v) { status.value = v; list.search({ qaStatus: v === '' ? undefined : Number(v) }) }
async function show(id) {
  try { detail.value = await qaApi.myDetail(id); open.value = true } catch (e) { toast(e.message, 'error') }
}
async function remove(q) {
  if (!window.confirm('确定删除该问题？')) return
  try { await qaApi.remove(q.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
async function close(q) {
  try { await qaApi.close(q.id); toast('问题已关闭', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="MY QUESTIONS" title="我的提问" desc="查看专家回复，管理你提出的问题。">
      <template #actions><router-link class="ba-button" to="/me/qa/new">发起提问</router-link></template>
    </PageHead>
    <div class="wb-tabs-line" role="tablist" aria-label="问答状态">
      <button v-for="t in [{v:'',l:'全部'},{v:10,l:'待回复'},{v:20,l:'已回复'},{v:30,l:'已关闭'}]" :key="t.v" type="button" role="tab" :aria-selected="status === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有提问。'" />
    <div v-else class="wb-cards">
      <article v-for="q in list.rows.value" :key="q.id" class="wb-article">
        <div class="wb-article__meta"><StatusBadge type="qa" :value="q.qaStatus" /><span>{{ q.createdAt }}</span></div>
        <h3>{{ q.title }}</h3><p>{{ q.content }}</p>
        <div class="wb-article__foot">
          <span class="wb-table__sub">{{ q.fieldName || '' }}</span>
          <span class="wb-actions">
            <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(q.id)">查看</button>
            <router-link v-if="q.qaStatus === 10" class="ba-button ba-button--secondary ba-button--sm" :to="`/qa/${q.id}`">编辑</router-link>
            <button v-if="q.qaStatus !== 30" class="ba-button ba-button--secondary ba-button--sm" type="button" @click="close(q)">关闭</button>
            <button v-if="q.qaStatus === 10" class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(q)">删除</button>
          </span>
        </div>
      </article>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="提问详情">
      <template v-if="detail">
        <h3 style="margin-bottom: 10px">{{ detail.title }}</h3>
        <div class="wb-rich">{{ detail.content }}</div>
        <div class="wb-section"><h3>专家回复</h3>
          <div v-if="!(detail.answers || []).length" class="wb-empty__desc">尚无回复。</div>
          <div v-for="(a, i) in detail.answers || []" :key="i" class="wb-article" style="margin-bottom:8px;border-left-width:4px">
            <div class="wb-article__meta"><strong>{{ a.expertName }}</strong><span>{{ a.createdAt }}</span></div><p>{{ a.content }}</p>
          </div>
        </div>
      </template>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button></template>
    </ModalDialog>
  </div>
</template>
