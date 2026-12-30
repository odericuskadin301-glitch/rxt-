<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import authState from '@/store/auth'
import { expertApi, qaApi, appointmentApi } from '@/api/resources'

const profile = ref(null)
const pending = ref(0)
const appointments = ref(0)
const recent = ref([])
const name = authState.userInfo?.nickname || authState.userInfo?.realName || '专家'

onMounted(async () => {
  const [p, q, a] = await Promise.allSettled([
    expertApi.me(),
    qaApi.pending({ pageNum: 1, pageSize: 1 }),
    appointmentApi.expertPage({ pageNum: 1, pageSize: 5 }),
  ])
  profile.value = p.status === 'fulfilled' ? p.value : null
  pending.value = q.status === 'fulfilled' ? Number(q.value?.total || 0) : 0
  if (a.status === 'fulfilled') {
    appointments.value = Number(a.value?.total || 0)
    recent.value = a.value?.list || []
  }
})
</script>

<template>
  <div>
    <PageHead eyebrow="EXPERT WORKBENCH" :title="`欢迎回来，${name}`" desc="处理问答、管理预约与发布农业知识。">
      <template #actions><router-link class="ba-button ba-button--secondary ba-button--sm" to="/expert/profile">完善专家资料</router-link></template>
    </PageHead>
    <div class="wb-stat-grid">
      <div class="wb-stat"><b>{{ pending }}</b><span>待回复问题</span></div>
      <div class="wb-stat"><b>{{ appointments }}</b><span>预约总数</span></div>
      <div class="wb-stat"><b>{{ profile?.answeredCount || 0 }}</b><span>累计回复</span></div>
      <div class="wb-stat"><b>★ {{ profile?.rating || '—' }}</b><span>综合评分</span></div>
    </div>
    <div class="wb-section">
      <h3>快捷入口</h3>
      <div class="wb-cards">
        <router-link v-for="l in [
          { to: '/expert/qa', ico: '?', title: '问答处理', desc: '回复农户提问，查看历史回复' },
          { to: '/expert/appointments', ico: '▤', title: '预约管理', desc: '确认、拒绝与完成专家预约' },
          { to: '/expert/schedules', ico: '▦', title: '可预约时段', desc: '维护你的咨询时间安排' },
          { to: '/expert/knowledge', ico: '▣', title: '我的知识', desc: '发布种植技术与政策解读文章' },
        ]" :key="l.to" class="wb-article" :to="l.to">
          <span class="wb-entry-card__number">{{ l.ico }}</span><h3>{{ l.title }}</h3><p>{{ l.desc }}</p>
        </router-link>
      </div>
    </div>
    <div class="wb-section">
      <h3>最近预约</h3>
      <EmptyState v-if="!recent.length" title="暂无预约" />
      <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>用户</th><th>时间</th><th>主题</th><th>状态</th></tr></thead>
        <tbody><tr v-for="a in recent" :key="a.id"><td>{{ a.userName || '用户' }}</td><td class="num">{{ a.appointmentTime }}</td><td>{{ a.topic }}</td><td><StatusBadge type="appointment" :value="a.appointmentStatus" /></td></tr></tbody>
      </table></div>
    </div>
  </div>
</template>
