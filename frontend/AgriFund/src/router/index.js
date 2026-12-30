import { createRouter, createWebHistory } from 'vue-router'
import authState, { isLoggedIn } from '@/store/auth'

const pub = (name) => () => import(`@/views/public/${name}.vue`)
const me = (name) => () => import(`@/views/me/${name}.vue`)
const expert = (name) => () => import(`@/views/expert/${name}.vue`)
const bank = (name) => () => import(`@/views/bank/${name}.vue`)
const admin = (name) => () => import(`@/views/admin/${name}.vue`)
const workspace = () => import('@/views/WorkspaceView.vue')

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: 'AgriFund · 农业产业基金服务平台' },
  },
  {
    path: '/auth',
    name: 'auth',
    component: () => import('@/views/AuthView.vue'),
    props: (route) => ({
      initialTab: route.query.tab === 'register' ? 'register' : 'login',
      redirect: route.query.redirect || '',
    }),
    meta: { title: '登录 / 注册' },
  },

  /* ---------- 公开浏览 ---------- */
  { path: '/goods', name: 'goods', component: pub('GoodsView'), meta: { title: '农产品货源' } },
  { path: '/goods/:id', name: 'goods-detail', component: pub('GoodsView'), meta: { title: '货源详情' } },
  { path: '/demands', name: 'demands', component: pub('DemandsView'), meta: { title: '求购需求' } },
  { path: '/demands/:id', name: 'demand-detail', component: pub('DemandsView'), meta: { title: '需求详情' } },
  { path: '/knowledge', name: 'knowledge', component: pub('KnowledgeView'), meta: { title: '农业知识' } },
  { path: '/knowledge/:id', name: 'knowledge-detail', component: pub('KnowledgeView'), meta: { title: '知识详情' } },
  { path: '/experts', name: 'experts', component: pub('ExpertsView'), meta: { title: '农业专家' } },
  { path: '/experts/:id', name: 'expert-detail', component: pub('ExpertsView'), meta: { title: '专家详情' } },
  { path: '/qa', name: 'qa', component: pub('QaView'), meta: { title: '专家问答' } },
  { path: '/qa/:id', name: 'qa-detail', component: pub('QaView'), meta: { title: '问答详情' } },
  { path: '/banks', name: 'banks', component: pub('BanksView'), meta: { title: '合作银行与融资产品' } },
  { path: '/banks/:id', name: 'bank-detail', component: pub('BanksView'), meta: { title: '银行详情' } },
  { path: '/search', name: 'search', component: pub('SearchView'), meta: { title: '全站搜索' } },

  /* ---------- 用户工作台 ---------- */
  {
    path: '/me',
    component: workspace(),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'me-dashboard', component: me('DashboardView'), meta: { title: '我的工作台' } },
      { path: 'profile', name: 'me-profile', component: me('ProfileView'), meta: { title: '个人资料' } },
      { path: 'addresses', name: 'me-addresses', component: me('AddressesView'), meta: { title: '收货地址' } },
      { path: 'goods', name: 'me-goods', component: me('MyGoodsView'), meta: { title: '我的货源' } },
      { path: 'goods/new', name: 'goods-new', component: me('GoodsFormView'), meta: { title: '发布货源' } },
      { path: 'goods/:id/edit', name: 'goods-edit', component: me('GoodsFormView'), meta: { title: '修改货源' } },
      { path: 'demands', name: 'me-demands', component: me('MyDemandsView'), meta: { title: '我的求购' } },
      { path: 'demands/new', name: 'demand-new', component: me('DemandFormView'), meta: { title: '发布求购' } },
      { path: 'demands/:id/edit', name: 'demand-edit', component: me('DemandFormView'), meta: { title: '修改求购' } },
      { path: 'cart', name: 'cart', component: me('CartView'), meta: { title: '购物车' } },
      { path: 'checkout', name: 'checkout', component: me('CheckoutView'), meta: { title: '确认订单' } },
      { path: 'orders', name: 'orders', component: me('OrdersView'), meta: { title: '我的订单' } },
      { path: 'finances', name: 'finances', component: me('FinancesView'), meta: { title: '融资申请' } },
      { path: 'finances/apply', name: 'finance-apply', component: me('FinanceApplyView'), meta: { title: '提交融资申请' } },
      { path: 'finances/:id', name: 'finance-detail', component: me('FinanceDetailView'), meta: { title: '融资详情' } },
      { path: 'appointments', name: 'appointments', component: me('AppointmentsView'), meta: { title: '我的预约' } },
      { path: 'qa', name: 'me-qa', component: me('MyQaView'), meta: { title: '我的提问' } },
      { path: 'qa/new', name: 'qa-new', component: me('QaFormView'), meta: { title: '发起提问' } },
      { path: 'comments', name: 'me-comments', component: me('CommentsView'), meta: { title: '我的评论' } },
      { path: 'notifications', name: 'notifications', component: me('NotificationsView'), meta: { title: '消息通知' } },
    ],
  },

  /* ---------- 专家工作台 ---------- */
  {
    path: '/expert',
    component: workspace(),
    meta: { requiresAuth: true, roles: ['EXPERT', 'ADMIN'] },
    children: [
      { path: '', name: 'expert-dashboard', component: expert('DashboardView'), meta: { title: '专家工作台' } },
      { path: 'profile', name: 'expert-profile', component: expert('ProfileView'), meta: { title: '专家资料' } },
      { path: 'schedules', name: 'expert-schedules', component: expert('SchedulesView'), meta: { title: '可预约时段' } },
      { path: 'qa', name: 'expert-qa', component: expert('QaView'), meta: { title: '问答处理' } },
      { path: 'appointments', name: 'expert-appointments', component: expert('AppointmentsView'), meta: { title: '预约管理' } },
      { path: 'knowledge', name: 'expert-knowledge', component: expert('KnowledgeView'), meta: { title: '我的知识' } },
      { path: 'knowledge/new', name: 'expert-knowledge-new', component: expert('KnowledgeFormView'), meta: { title: '发布知识' } },
      { path: 'knowledge/:id/edit', name: 'expert-knowledge-edit', component: expert('KnowledgeFormView'), meta: { title: '修改知识' } },
    ],
  },

  /* ---------- 银行工作台 ---------- */
  {
    path: '/bank',
    component: workspace(),
    meta: { requiresAuth: true, roles: ['BANK', 'ADMIN'] },
    children: [
      { path: '', name: 'bank-dashboard', component: bank('DashboardView'), meta: { title: '银行工作台' } },
      { path: 'finances', name: 'bank-finances', component: bank('FinancesView'), meta: { title: '融资审核' } },
      { path: 'match', name: 'bank-match', component: bank('MatchView'), meta: { title: '智能匹配' } },
      { path: 'profile', name: 'bank-profile', component: bank('ProfileView'), meta: { title: '银行资料' } },
    ],
  },

  /* ---------- 平台管理 ---------- */
  {
    path: '/admin',
    component: workspace(),
    meta: { requiresAuth: true, roles: ['ADMIN'] },
    children: [
      { path: '', name: 'admin-dashboard', component: admin('DashboardView'), meta: { title: '平台概览' } },
      { path: 'users', name: 'admin-users', component: admin('UsersView'), meta: { title: '用户管理' } },
      { path: 'experts', name: 'admin-experts', component: admin('ExpertsView'), meta: { title: '专家账号' } },
      { path: 'banks', name: 'admin-banks', component: admin('BanksView'), meta: { title: '银行账号' } },
      { path: 'audit', name: 'admin-audit', component: admin('AuditView'), meta: { title: '审核中心' } },
      { path: 'orders', name: 'admin-orders', component: admin('OrdersView'), meta: { title: '订单监管' } },
      { path: 'finances', name: 'admin-finances', component: admin('FinancesView'), meta: { title: '融资监管' } },
      { path: 'logs', name: 'admin-logs', component: admin('LogsView'), meta: { title: '操作日志' } },
      { path: 'dict', name: 'admin-dict', component: admin('DictView'), meta: { title: '字典维护' } },
    ],
  },

  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 }
  },
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn()) {
    return { path: '/auth', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(authState.userInfo?.role)) {
    return { path: authState.userInfo?.role === 'ADMIN' ? '/admin' : '/me' }
  }
})

router.afterEach((to) => {
  let title = to.meta.title || 'AgriFund'
  const parent = to.matched.find((r) => ['/me', '/expert', '/bank', '/admin'].includes(r.path))
  if (parent && parent.meta.title) title = `${title} · AgriFund 工作台`
  document.title = title
})

export default router
