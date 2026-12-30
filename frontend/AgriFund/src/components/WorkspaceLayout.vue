<script setup>
import { computed, onMounted, ref } from 'vue'
import authState, { clearAuth } from '@/store/auth'
import { commonApi } from '@/api/resources'
import { useRouter } from 'vue-router'
import { toast } from '@/composables/useToast'
import logo from '@/assets/ba/app-title.png'

const router = useRouter()
const unread = ref(0)

const COMMON = [
  { to: '/me/profile', label: '个人资料', ico: '◉' },
  { to: '/me/addresses', label: '收货地址', ico: '◇' },
  { to: '/me/notifications', label: '消息通知', ico: '✉', badge: true },
]
const USER = [
  { to: '/me', label: '我的工作台', ico: '⌂', exact: true },
  { to: '/me/goods', label: '我的货源', ico: '▣' },
  { to: '/me/demands', label: '我的求购', ico: '◎' },
  { to: '/me/cart', label: '购物车', ico: '▤' },
  { to: '/me/orders', label: '我的订单', ico: '▥' },
  { to: '/me/finances', label: '融资申请', ico: '¥' },
  { to: '/me/appointments', label: '我的预约', ico: '▦' },
  { to: '/me/qa', label: '我的提问', ico: '?' },
  { to: '/me/comments', label: '我的评论', ico: '✎' },
]
const EXPERT = [
  { to: '/expert', label: '专家工作台', ico: '⌂', exact: true },
  { to: '/expert/profile', label: '专家资料', ico: '◉' },
  { to: '/expert/schedules', label: '可预约时段', ico: '▦' },
  { to: '/expert/qa', label: '待回复问答', ico: '?' },
  { to: '/expert/appointments', label: '预约管理', ico: '▤' },
  { to: '/expert/knowledge', label: '我的知识', ico: '▣' },
]
const BANK = [
  { to: '/bank', label: '银行工作台', ico: '⌂', exact: true },
  { to: '/bank/finances', label: '融资审核', ico: '¥' },
  { to: '/bank/match', label: '智能匹配', ico: '◎' },
  { to: '/bank/profile', label: '银行资料', ico: '◉' },
]
const ADMIN = [
  { to: '/admin', label: '管理概览', ico: '⌂', exact: true },
  { to: '/admin/users', label: '用户管理', ico: '◉' },
  { to: '/admin/experts', label: '专家账号', ico: '✦' },
  { to: '/admin/banks', label: '银行账号', ico: '▤' },
  { to: '/admin/audit', label: '审核中心', ico: '✓' },
  { to: '/admin/orders', label: '订单监管', ico: '▥' },
  { to: '/admin/finances', label: '融资监管', ico: '¥' },
  { to: '/admin/logs', label: '操作日志', ico: '≡' },
  { to: '/admin/dict', label: '字典维护', ico: '⚙' },
]

const role = computed(() => authState.userInfo?.role || 'USER')
const groups = computed(() => {
  const r = role.value
  const out = []
  if (r === 'ADMIN') {
    out.push({ label: '平台管理', items: ADMIN })
    out.push({ label: '快捷入口', items: [{ to: '/', label: '返回网站首页', ico: '←' }] })
  } else if (r === 'BANK') {
    out.push({ label: '银行服务', items: BANK })
    out.push({ label: '账户', items: COMMON })
  } else if (r === 'EXPERT') {
    out.push({ label: '专家服务', items: EXPERT })
    out.push({ label: '账户', items: COMMON })
  } else {
    out.push({ label: '我的业务', items: USER })
    out.push({ label: '账户', items: COMMON })
  }
  return out
})
const displayName = computed(
  () => authState.userInfo?.nickname || authState.userInfo?.realName || authState.userInfo?.username || '用户',
)
const homeTo = computed(() => ({ ADMIN: '/admin', BANK: '/bank', EXPERT: '/expert', USER: '/me' })[role.value] || '/me')

function isActive(item) {
  return item.exact ? router.currentRoute.value.path === item.to : router.currentRoute.value.path.startsWith(item.to)
}
function logout() {
  clearAuth()
  toast('已退出登录', 'info')
  router.push('/')
}
onMounted(async () => {
  try {
    unread.value = Number((await commonApi.unreadCount()) || 0)
  } catch {
    unread.value = 0
  }
})
</script>

<template>
  <div class="ba-shell">
    <header class="ba-topbar">
      <router-link class="wb-brand" :to="homeTo">
        <img :src="logo" alt="AgriFund" />
      </router-link>
      <div class="wb-topbar-right">
        <router-link class="ba-button ba-button--secondary ba-button--sm" to="/">网站首页</router-link>
        <span class="wb-user">◉ {{ displayName }}</span>
        <span class="wb-role">{{ role }}</span>
        <button class="ba-button ba-button--sm" type="button" @click="logout">退出</button>
      </div>
    </header>

    <div class="wb-layout">
      <aside class="wb-sidebar" aria-label="工作台导航">
        <div v-for="g in groups" :key="g.label" class="wb-sidebar__group">
          <p class="wb-sidebar__label">{{ g.label }}</p>
          <router-link
            v-for="it in g.items"
            :key="it.to"
            class="wb-sidebar__link"
            :to="it.to"
            :aria-current="isActive(it) ? 'page' : undefined"
          >
            <span class="wb-sidebar__ico" aria-hidden="true">{{ it.ico }}</span>
            <span>{{ it.label }}</span>
            <span v-if="it.badge && unread" class="wb-sidebar__badge">{{ unread }}</span>
          </router-link>
        </div>
      </aside>
      <div class="wb-content"><slot /></div>
    </div>
  </div>
</template>

<style scoped>
.wb-brand {
  display: flex;
  align-items: center;
}
.wb-brand img {
  height: 40px;
}
.wb-topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.wb-user {
  font-weight: 800;
  color: var(--ba-navy);
}
.wb-role {
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--ba-pale);
  color: #35688f;
  font-size: 0.7rem;
  font-weight: 800;
}
@media (max-width: 620px) {
  .wb-role {
    display: none;
  }
}
</style>
