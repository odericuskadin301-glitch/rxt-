<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import authState from '@/store/auth'
import { orderApi, financeApi, commonApi, cartApi } from '@/api/resources'

const counts = ref({ orders: {}, finances: {}, unread: 0, cart: 0 })
const notifications = ref([])
const name = authState.userInfo?.nickname || authState.userInfo?.realName || authState.userInfo?.username || '用户'

const links = [
  { to: '/me/goods', ico: '▣', title: '我的货源', desc: '发布、上下架与管理农产品货源' },
  { to: '/me/demands', ico: '◎', title: '我的求购', desc: '发布采购需求，对接产地供应商' },
  { to: '/me/orders', ico: '▥', title: '我的订单', desc: '采购与销售订单全流程跟踪' },
  { to: '/me/finances', ico: '¥', title: '融资申请', desc: '在线申请、上传材料、查看进度' },
  { to: '/me/appointments', ico: '▦', title: '专家预约', desc: '预约农业专家一对一指导' },
  { to: '/me/qa', ico: '?', title: '我的提问', desc: '向专家提问并查看回复' },
]

onMounted(async () => {
  const results = await Promise.allSettled([
    orderApi.counts(),
    financeApi.counts(),
    commonApi.unreadCount(),
    cartApi.count(),
    commonApi.notifications({ pageNum: 1, pageSize: 5 }),
  ])
  counts.value = {
    orders: results[0].status === 'fulfilled' ? results[0].value || {} : {},
    finances: results[1].status === 'fulfilled' ? results[1].value || {} : {},
    unread: results[2].status === 'fulfilled' ? Number(results[2].value) || 0 : 0,
    cart: results[3].status === 'fulfilled' ? Number(results[3].value) || 0 : 0,
  }
  const n = results[4]
  notifications.value = n.status === 'fulfilled' ? n.value?.list || [] : []
})

const notifyRoute = (n) => ({ order: '/me/orders', finance: '/me/finances', qa: '/me/qa', appointment: '/me/appointments' }[n.notifyType] || '/me/notifications')
</script>

<template>
  <div>
    <PageHead eyebrow="MY WORKBENCH" :title="`你好，${name}`" desc="从这里管理你的交易、融资与专家服务。">
      <template #actions>
        <router-link class="ba-button ba-button--secondary ba-button--sm" to="/me/profile">完善资料</router-link>
      </template>
    </PageHead>

    <div class="wb-stat-grid">
      <div class="wb-stat"><b>{{ counts.orders?.toPay ?? 0 }}</b><span>待支付订单</span></div>
      <div class="wb-stat"><b>{{ counts.orders?.toReceive ?? 0 }}</b><span>待收货订单</span></div>
      <div class="wb-stat"><b>{{ counts.finances?.pending ?? 0 }}</b><span>审核中融资</span></div>
      <div class="wb-stat"><b>{{ counts.cart }}</b><span>购物车商品</span></div>
      <div class="wb-stat"><b>{{ counts.unread }}</b><span>未读消息</span></div>
    </div>

    <div class="wb-section">
      <h3>快捷入口</h3>
      <div class="wb-cards">
        <router-link v-for="l in links" :key="l.to" class="wb-article" :to="l.to">
          <span class="wb-entry-card__number">{{ l.ico }}</span>
          <h3>{{ l.title }}</h3>
          <p>{{ l.desc }}</p>
          <span class="wb-article__foot" style="justify-content: flex-end">进入 →</span>
        </router-link>
      </div>
    </div>

    <div class="wb-section">
      <h3>最近消息</h3>
      <EmptyState v-if="!notifications.length" title="暂无消息" desc="订单、融资与系统通知会出现在这里。" />
      <div v-else>
        <router-link v-for="n in notifications" :key="n.id" class="wb-article" :to="notifyRoute(n)" style="margin-bottom: 10px">
          <div class="wb-article__meta"><strong class="wb-table__strong">{{ n.title }}</strong><span>{{ n.createdAt }}</span><span v-if="!n.isRead" class="wb-tag-soft">未读</span></div>
          <p>{{ n.content }}</p>
        </router-link>
      </div>
    </div>
  </div>
</template>
