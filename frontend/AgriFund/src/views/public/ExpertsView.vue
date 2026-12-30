<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import DataPager from '@/components/DataPager.vue'
import EmptyState from '@/components/EmptyState.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { expertApi, appointmentApi } from '@/api/resources'
import authState, { isLoggedIn } from '@/store/auth'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const schedules = ref([])
const fields = ref([])
const keyword = ref('')
const fieldCode = ref('')
const bookOpen = ref(false)
const form = ref({ scheduleId: '', phone: '', topic: '', description: '' })

const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (fieldCode.value) params.fieldCode = fieldCode.value
  return keyword.value || fieldCode.value ? expertApi.search(params) : expertApi.page(params)
})

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    schedules.value = []
    if (!id) return
    try {
      detail.value = await expertApi.detail(id)
      const data = await expertApi.schedules(id)
      schedules.value = Array.isArray(data) ? data : []
    } catch (e) {
      toast(e.message || '专家不存在', 'error')
    }
  },
  { immediate: true },
)

expertApi.fields().then((d) => { fields.value = Array.isArray(d) ? d : [] }).catch(() => {})

function openBook() {
  if (!isLoggedIn()) {
    toast('请先登录后再预约专家', 'error')
    router.push({ path: '/auth', query: { redirect: route.fullPath } })
    return
  }
  form.value = {
    scheduleId: schedules.value[0]?.id || '',
    phone: authState.userInfo?.phone || '',
    topic: '',
    description: '',
  }
  bookOpen.value = true
}

async function submitBook() {
  if (!form.value.scheduleId) return toast('请选择预约时段', 'error')
  try {
    await appointmentApi.create({ ...form.value, expertId: detail.value.id })
    toast('预约已提交，请等待专家确认', 'success')
    bookOpen.value = false
    router.push('/me/appointments')
  } catch (e) {
    toast(e.message || '预约失败', 'error')
  }
}

const mode = (m) => ({ ONLINE: '线上咨询', OFFLINE: '线下指导' }[m] || m)
</script>

<template>
  <PublicShell>
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="EXPERT TEAM" title="农业专家团队" desc="按领域筛选专家，在线提问或预约一对一指导。" />
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索专家姓名 / 机构" aria-label="搜索专家" @keyup.enter="list.search({ keyword })" />
          <select v-model="fieldCode" class="ba-input" aria-label="专家领域" @change="list.search({ fieldCode })">
            <option value="">全部领域</option>
            <option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option>
          </select>
          <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword, fieldCode })">筛选</button>
        </div>
        <span class="wb-tag-soft">共 {{ list.total.value }} 位专家</span>
      </div>

      <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无专家数据。'" />
      <div v-else class="wb-cards">
        <article v-for="e in list.rows.value" :key="e.id" class="wb-article">
          <div class="wb-article__meta">
            <span class="wb-tag-soft">{{ e.fieldName || '农业技术' }}</span>
            <span class="wb-status wb-status--success">★ {{ e.rating ?? '—' }}</span>
          </div>
          <h3>{{ e.name }} <small class="wb-table__sub">{{ e.title }}</small></h3>
          <p>{{ e.introduction || '暂无简介' }}</p>
          <div class="wb-article__meta"><span>{{ e.organization || '—' }}</span><span>{{ e.province }}{{ e.city }}</span></div>
          <div class="wb-article__foot">
            <span class="wb-table__sub">已回复 {{ e.answeredCount || 0 }} · 预约 {{ e.appointmentCount || 0 }}</span>
            <button class="ba-button ba-button--sm" type="button" @click="router.push(`/experts/${e.id}`)">查看主页</button>
          </div>
        </article>
      </div>
      <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
    </div>

    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="router.push('/experts')">← 返回专家列表</button>
      <template v-if="detail">
        <PageHead :title="detail.name" :desc="`${detail.title || ''} · ${detail.organization || ''}`">
          <template #actions>
            <button class="ba-button" type="button" @click="openBook">预约咨询</button>
          </template>
        </PageHead>
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>专业领域</dt><dd>{{ detail.fieldName || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>所在地区</dt><dd>{{ detail.province }}{{ detail.city }}</dd></div>
          <div class="wb-detail__item"><dt>服务方式</dt><dd>{{ (detail.serviceModes || []).map(mode).join(' / ') || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>综合评分</dt><dd>★ {{ detail.rating ?? '—' }}</dd></div>
          <div class="wb-detail__item"><dt>回复数</dt><dd>{{ detail.answeredCount || 0 }}</dd></div>
          <div class="wb-detail__item"><dt>预约数</dt><dd>{{ detail.appointmentCount || 0 }}</dd></div>
        </div>
        <div class="wb-section"><h3>专家简介</h3><div class="wb-rich">{{ detail.introduction || '暂无简介' }}</div></div>
        <div class="wb-section">
          <h3>可预约时段</h3>
          <div v-if="!schedules.length" class="wb-empty__desc">当前没有可预约时段。</div>
          <div v-else class="wb-cards">
            <div v-for="s in schedules" :key="s.id" class="wb-tag-soft" style="padding: 10px 14px; font-size: 0.85rem">
              {{ s.date }} {{ s.startTime }}–{{ s.endTime }} · 余 {{ s.capacity ?? '—' }}
            </div>
          </div>
        </div>
      </template>
      <EmptyState v-else title="专家不存在" />
    </div>

    <ModalDialog v-model:open="bookOpen" title="预约专家">
      <div class="wb-form">
        <label class="full">预约时段
          <select v-model="form.scheduleId" class="ba-input">
            <option v-for="s in schedules" :key="s.id" :value="s.id">{{ s.date }} {{ s.startTime }}–{{ s.endTime }}</option>
          </select>
        </label>
        <label>联系电话<input v-model="form.phone" class="ba-input" placeholder="请输入手机号" /></label>
        <label>咨询主题<input v-model="form.topic" class="ba-input" placeholder="例如：水稻病虫害防治" /></label>
        <label class="full">问题描述<textarea v-model="form.description" class="ba-input" placeholder="请简要描述需要咨询的问题" /></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="bookOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="submitBook">提交预约</button>
      </template>
    </ModalDialog>
  </PublicShell>
</template>
