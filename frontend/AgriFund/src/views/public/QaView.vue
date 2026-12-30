<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import DataPager from '@/components/DataPager.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { qaApi, expertApi } from '@/api/resources'
import authState, { isLoggedIn } from '@/store/auth'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const keyword = ref('')
const status = ref('')
const fields = ref([])
const askOpen = ref(false)
const answerOpen = ref(false)
const form = ref({ title: '', content: '', fieldCode: '', expertId: '' })
const answer = ref('')

const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (status.value !== '') params.qaStatus = Number(status.value)
  return keyword.value || status.value !== '' ? qaApi.search(params) : qaApi.page(params)
})

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    if (!id) return
    try { detail.value = await qaApi.detail(id) } catch (e) { toast(e.message || '问答不存在', 'error') }
  },
  { immediate: true },
)

expertApi.fields().then((d) => { fields.value = Array.isArray(d) ? d : [] }).catch(() => {})

function openAsk() {
  if (!isLoggedIn()) {
    toast('请先登录后再提问', 'error')
    router.push({ path: '/auth', query: { redirect: route.fullPath } })
    return
  }
  form.value = { title: '', content: '', fieldCode: fields.value[0]?.code || '', expertId: '' }
  askOpen.value = true
}
async function submitAsk() {
  if (!form.value.title.trim() || !form.value.content.trim()) return toast('请填写标题和内容', 'error')
  try {
    await qaApi.create({ ...form.value, expertId: form.value.expertId || undefined })
    toast('问题已提交', 'success')
    askOpen.value = false
    router.push('/me/qa')
  } catch (e) { toast(e.message || '提交失败', 'error') }
}
async function submitAnswer() {
  if (!answer.value.trim()) return
  try {
    await qaApi.answer(detail.value.id, { content: answer.value.trim() })
    toast('回复成功', 'success')
    answerOpen.value = false
    detail.value = await qaApi.detail(detail.value.id)
  } catch (e) { toast(e.message || '回复失败', 'error') }
}
const canAnswer = () => ['EXPERT', 'ADMIN'].includes(authState.userInfo?.role)
</script>

<template>
  <PublicShell>
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="Q & A" title="专家问答" desc="遇到种植养殖难题？向专家提问，获取专业解答。">
        <template #actions><button class="ba-button" type="button" @click="openAsk">我要提问</button></template>
      </PageHead>
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索问题" aria-label="搜索问答" @keyup.enter="list.search({ keyword })" />
          <select v-model="status" class="ba-input" aria-label="问答状态" @change="list.search({ status })">
            <option value="">全部状态</option><option value="10">待回复</option><option value="20">已回复</option><option value="30">已关闭</option>
          </select>
          <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword, status })">筛选</button>
        </div>
      </div>
      <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有问答，来提第一个问题吧。'" />
      <div v-else class="wb-cards">
        <article v-for="q in list.rows.value" :key="q.id" class="wb-article">
          <div class="wb-article__meta"><StatusBadge type="qa" :value="q.qaStatus" /><span class="wb-tag-soft">{{ q.fieldName || '农业技术' }}</span><span>{{ q.createdAt }}</span></div>
          <h3>{{ q.title || '未命名问题' }}</h3>
          <p>{{ q.content || '暂无描述' }}</p>
          <div class="wb-article__foot">
            <span class="wb-table__sub">{{ q.answerCount || 0 }} 个回答 · {{ q.userName || '用户' }}</span>
            <button class="ba-button ba-button--sm" type="button" @click="router.push(`/qa/${q.id}`)">查看详情</button>
          </div>
        </article>
      </div>
      <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
    </div>

    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="router.push('/qa')">← 返回问答列表</button>
      <template v-if="detail">
        <PageHead :title="detail.title || '问答详情'" :desc="`${detail.fieldName || '农业技术'} · ${detail.createdAt || ''}`">
          <template #actions>
            <StatusBadge type="qa" :value="detail.qaStatus" />
            <button v-if="canAnswer() && detail.qaStatus !== 30" class="ba-button" type="button" @click="answerOpen = true">回复问题</button>
          </template>
        </PageHead>
        <div class="wb-section"><h3>问题描述</h3><div class="wb-rich">{{ detail.content || '暂无描述' }}</div></div>
        <div class="wb-section">
          <h3>专家回复（{{ (detail.answers || []).length }}）</h3>
          <div v-if="!(detail.answers || []).length" class="wb-empty__desc">尚无专家回复。</div>
          <div v-for="(a, i) in detail.answers || []" :key="a.id || i" class="wb-article" style="margin-bottom: 10px; border-left-width: 4px">
            <div class="wb-article__meta"><strong class="wb-table__strong">{{ a.expertName || '专家' }}</strong><span>{{ a.createdAt }}</span></div>
            <p>{{ a.content }}</p>
          </div>
        </div>
      </template>
      <EmptyState v-else title="问答不存在" />
    </div>

    <ModalDialog v-model:open="askOpen" title="发起提问">
      <div class="wb-form">
        <label class="full">问题标题<input v-model="form.title" class="ba-input" placeholder="一句话描述你的问题" /></label>
        <label>专业领域
          <select v-model="form.fieldCode" class="ba-input"><option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option></select>
        </label>
        <label>指定专家（选填）<input v-model="form.expertId" class="ba-input" placeholder="专家 ID，可留空" /></label>
        <label class="full">问题描述<textarea v-model="form.content" class="ba-input" placeholder="请详细描述问题、作物类型与发生情况" /></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="askOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="submitAsk">提交问题</button>
      </template>
    </ModalDialog>

    <ModalDialog v-model:open="answerOpen" title="回复问题">
      <label class="ba-field">回复内容<textarea v-model="answer" class="ba-input" placeholder="请输入专业解答" /></label>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="answerOpen = false">取消</button>
        <button class="ba-button" type="button" @click="submitAnswer">提交回复</button>
      </template>
    </ModalDialog>
  </PublicShell>
</template>
