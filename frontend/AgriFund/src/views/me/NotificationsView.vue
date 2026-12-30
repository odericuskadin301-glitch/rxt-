<script setup>
import { ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import { useList } from '@/composables/useList'
import { commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const isRead = ref('')
const type = ref('')
const list = useList((p) => {
  const params = { ...p }
  if (isRead.value !== '') params.isRead = isRead.value === '1'
  if (type.value) params.notifyType = type.value
  return commonApi.notifications(params)
})
function filter(extra) { list.search({ isRead: isRead.value === '' ? undefined : isRead.value === '1', notifyType: type.value || undefined, ...extra }) }
async function mark(n) {
  try { await commonApi.markRead(n.id); n.isRead = true; toast('已标记为已读', 'success') } catch (e) { toast(e.message, 'error') }
}
async function readAll() {
  try { await commonApi.readAll(); toast('全部消息已读', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
const TYPES = { order: '订单', finance: '融资', qa: '问答', appointment: '预约', system: '系统' }
const ROUTE = { order: '/me/orders', finance: '/me/finances', qa: '/me/qa', appointment: '/me/appointments', system: '/me' }
</script>

<template>
  <div>
    <PageHead eyebrow="NOTIFICATIONS" title="消息通知" desc="订单、融资、问答与预约的最新进展。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="readAll">全部标为已读</button></template>
    </PageHead>
    <div class="wb-tabs-line" role="tablist" aria-label="消息类型">
      <button v-for="t in [{v:'',l:'全部'},{v:'order',l:'订单'},{v:'finance',l:'融资'},{v:'qa',l:'问答'},{v:'appointment',l:'预约'},{v:'system',l:'系统'}]" :key="t.v" type="button" role="tab" :aria-selected="type === t.v" @click="type = t.v; filter()">{{ t.l }}</button>
      <button type="button" :aria-selected="isRead === '0'" @click="isRead = isRead === '0' ? '' : '0'; filter()">仅未读</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无消息。'" />
    <div v-else class="wb-cards">
      <article v-for="n in list.rows.value" :key="n.id" class="wb-article" :style="n.isRead ? {} : { background: '#f4fbff' }">
        <div class="wb-article__meta"><span class="wb-tag-soft">{{ TYPES[n.notifyType] || n.notifyType }}</span><strong class="wb-table__strong">{{ n.title }}</strong><span>{{ n.createdAt }}</span><span v-if="!n.isRead" class="wb-status wb-status--warn">未读</span></div>
        <p>{{ n.content }}</p>
        <div class="wb-article__foot">
          <router-link class="ba-button ba-button--secondary ba-button--sm" :to="ROUTE[n.notifyType] || '/me'">查看相关业务</router-link>
          <button v-if="!n.isRead" class="ba-button ba-button--sm" type="button" @click="mark(n)">标为已读</button>
        </div>
      </article>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>
