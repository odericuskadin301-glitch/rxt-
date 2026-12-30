<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { qaApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const tab = ref('pending')
const detail = ref(null)
const open = ref(false)
const content = ref('')
const list = useList((p) => tab.value === 'pending' ? qaApi.pending(p) : qaApi.answered(p))
function switchTab(t) { tab.value = t; list.search({}) }
async function show(q) {
  try { detail.value = await qaApi.detail(q.id); content.value = ''; open.value = true } catch (e) { toast(e.message, 'error') }
}
async function answer() {
  if (!content.value.trim()) return toast('请填写回复内容', 'error')
  try { await qaApi.answer(detail.value.id, { content: content.value.trim() }); toast('回复成功', 'success'); open.value = false; list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="EXPERT Q & A" title="问答处理" desc="回复待处理问题，查看你的历史回复。" />
    <div class="wb-tabs-line" role="tablist" aria-label="问答分类">
      <button type="button" role="tab" :aria-selected="tab === 'pending'" @click="switchTab('pending')">待回复</button>
      <button type="button" role="tab" :aria-selected="tab === 'answered'" @click="switchTab('answered')">已回复</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '当前没有问答。'" />
    <div v-else class="wb-cards">
      <article v-for="q in list.rows.value" :key="q.id" class="wb-article">
        <div class="wb-article__meta"><StatusBadge type="qa" :value="q.qaStatus" /><span class="wb-tag-soft">{{ q.fieldName }}</span><span>{{ q.createdAt }}</span></div>
        <h3>{{ q.title }}</h3><p>{{ q.content }}</p>
        <div class="wb-article__foot"><span class="wb-table__sub">{{ q.userName || '用户' }}</span>
          <button class="ba-button ba-button--sm" type="button" @click="show(q)">查看并回复</button>
        </div>
      </article>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="问题详情" wide>
      <template v-if="detail">
        <h3 style="margin-bottom: 8px">{{ detail.title }}</h3>
        <div class="wb-rich">{{ detail.content }}</div>
        <div v-if="detail.answers?.length" class="wb-section"><h3>已有回复</h3>
          <div v-for="(a, i) in detail.answers" :key="i" class="wb-article" style="border-left-width:4px;margin-bottom:8px"><p>{{ a.content }}</p></div>
        </div>
        <div v-if="detail.qaStatus !== 30" class="wb-form" style="margin-top: 16px">
          <label class="full">我的回复<textarea v-model="content" class="ba-input" placeholder="给出专业、具体的解答" /></label>
        </div>
      </template>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button>
        <button v-if="detail?.qaStatus !== 30" class="ba-button ba-button--accent" type="button" @click="answer">提交回复</button>
      </template>
    </ModalDialog>
  </div>
</template>
