<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import SiteNav from '@/components/SiteNav.vue'
import SiteFooter from '@/components/SiteFooter.vue'
import { commonApi, bankApi, goodsApi, demandApi, expertApi, knowledgeApi, qaApi } from '@/api/resources'

/* ---------- 工具 ---------- */
const guaranteeLabel = { CREDIT: '信用', MORTGAGE: '抵押', GUARANTEE: '保证' }
const formatNumber = (v) => Number(v || 0).toLocaleString('zh-CN')
const formatPrice = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : String(v ?? '—')
}
const formatAmount = (v) => {
  const n = Number(v || 0)
  if (n >= 10000) {
    const w = n / 10000
    return `¥${Number.isInteger(w) ? w : w.toFixed(1)}万`
  }
  return `¥${formatNumber(n)}`
}
const formatRange = (min, max) => `${formatAmount(min)} – ${formatAmount(max).replace('¥', '')}`
const formatDate = (v) => (v ? String(v).slice(0, 10) : '—')
const bankShort = (name = '') => {
  if (name.includes('农业银行')) return '农行'
  if (name.includes('邮政')) return '邮储'
  if (name.includes('农商')) return '农商'
  return name.slice(0, 2) || '银行'
}

/* ---------- 数据 ---------- */
const services = [
  { title: '融资申请', desc: '对接多家银行惠农产品，在线申请、进度可视、快速放款。' },
  { title: '农产品交易', desc: '源头货源直采，产地溯源，购销双方可信对接。' },
  { title: '专家咨询', desc: '农业专家在线答疑、预约一对一指导，覆盖种植到储运。' },
  { title: '知识问答', desc: '种植技术、病虫害防治、储运加工，一站掌握。' },
]

const processSteps = [
  { title: '实名注册', desc: '免费注册并完善主体信息，平台审核通过后即可使用全部服务。' },
  { title: '发布对接', desc: '发布农产品货源或求购需求，平台审核后精准展示给潜在合作方。' },
  { title: '专家与融资', desc: '在线提问或预约专家，选择合作银行融资产品并实时查看审批进度。' },
  { title: '交易履约', desc: '在线下单、支付、发货、收货，订单全程留痕，融资放款进度可查。' },
]

const financeProducts = ref([
  { id: 'FP-2026-0107', bankId: '1', productId: '2', bank: '湖南农商银行', name: '乡村振兴贷', rate: '3.85', amountRange: '¥1万 – 50万', termRange: '6 – 36 月', guarantee: '抵押' },
  { id: 'FP-2026-0108', bankId: '1', productId: '1', bank: '湖南农商银行', name: '惠农贷', rate: '4.35', amountRange: '¥5,000 – 20万', termRange: '3 – 24 月', guarantee: '信用' },
])
const goods = ref([
  { id: '', title: '赣南脐橙 · 现摘现发精选果', categoryName: '柑橘', origin: '江西赣州', stock: 1200, unit: '箱', price: 68, cls: 'c1', name: '赣南脐橙' },
  { id: '', title: '五常稻花香 · 2026新米真空装', categoryName: '稻谷', origin: '黑龙江五常', stock: 860, unit: '袋', price: 118, cls: 'c2', name: '五常稻花香' },
  { id: '', title: '洞庭湖晚籼稻 · 优质原粮', categoryName: '稻谷', origin: '湖南岳阳', stock: 50000, unit: '斤', price: 2.85, cls: 'c3', name: '晚籼稻' },
])
const demands = ref([])
const experts = ref([])
const knowledge = ref([])
const qaList = ref([])
const banks = ref([])
const liveCounts = reactive({ goods: 9, demands: 6, experts: 5, knowledge: 8 })

/* ---------- 统计数字滚动 ---------- */
const stats = reactive([
  { target: 9, decimals: 0, suffix: '款', label: '在售优质货源', display: '0' },
  { target: 6, decimals: 0, suffix: '条', label: '活跃求购需求', display: '0' },
  { target: 5, decimals: 0, suffix: '位', label: '入驻农业专家', display: '0' },
  { target: 8, decimals: 0, suffix: '篇', label: '专业农业知识', display: '0' },
])

function fmt(v, decimals) {
  if (decimals > 0) return v.toFixed(decimals)
  return Math.round(v).toLocaleString('zh-CN')
}

function animateStats() {
  stats.forEach((s) => {
    const dur = 1600
    const start = performance.now()
    function tick(now) {
      const t = Math.min((now - start) / dur, 1)
      const eased = 1 - Math.pow(1 - t, 3)
      s.display = fmt(s.target * eased, s.decimals)
      if (t < 1) requestAnimationFrame(tick)
      else s.display = fmt(s.target, s.decimals)
    }
    requestAnimationFrame(tick)
  })
}

const heroProduct = computed(() => financeProducts.value[0] || {
  id: 'FP-2026-0107', bankId: '1', productId: '1', bank: '湖南农商银行', name: '惠农贷', rate: '4.35', amountRange: '¥5,000 – 20万', termRange: '3 – 24 月', guarantee: '信用',
})

/* ---------- 首页数据加载 ---------- */
async function loadHomepage() {
  const [homeRes, bankRes] = await Promise.allSettled([commonApi.home(), bankApi.list()])
  const home = homeRes.status === 'fulfilled' ? homeRes.value : null
  const bankList = bankRes.status === 'fulfilled' && Array.isArray(bankRes.value) ? bankRes.value : []
  if (bankList.length) banks.value = bankList

  if (home) {
    if (Array.isArray(home.hotGoods) && home.hotGoods.length) goods.value = home.hotGoods.slice(0, 6)
    if (Array.isArray(home.hotDemands)) demands.value = home.hotDemands.slice(0, 6)
    if (Array.isArray(home.experts) && home.experts.length) experts.value = home.experts
    if (Array.isArray(home.recommendKnowledge) && home.recommendKnowledge.length) knowledge.value = home.recommendKnowledge
  }

  const productGroups = await Promise.allSettled(bankList.map(async (bank) => ({ bank, products: await bankApi.products(bank.id) })))
  const products = []
  for (const group of productGroups) {
    if (group.status !== 'fulfilled') continue
    const { bank, products: list } = group.value
    for (const p of list || []) {
      if (Number(p.status) === 0) continue
      products.push({
        id: p.id,
        bankId: p.bankId || bank.id,
        productId: p.id,
        bank: bank.name,
        name: p.name,
        rate: Number(p.interestRate || 0).toFixed(2),
        amountRange: formatRange(p.minAmount, p.maxAmount),
        termRange: `${p.minTerm} – ${p.maxTerm} 月`,
        guarantee: guaranteeLabel[p.guaranteeType] || p.guaranteeType || '信用',
        requiredMaterials: p.requiredMaterials || [],
      })
    }
  }
  products.sort((a, b) => Number(a.rate) - Number(b.rate))
  if (products.length) financeProducts.value = products

  const [gPage, dPage, ePage, kPage, qPage] = await Promise.allSettled([
    goodsApi.page({ pageNum: 1, pageSize: 1 }),
    demandApi.page({ pageNum: 1, pageSize: 1 }),
    expertApi.page({ pageNum: 1, pageSize: 1 }),
    knowledgeApi.page({ pageNum: 1, pageSize: 1 }),
    qaApi.page({ pageNum: 1, pageSize: 4, qaStatus: 20 }),
  ])
  if (gPage.status === 'fulfilled' && gPage.value?.total != null) {
    liveCounts.goods = Number(gPage.value.total)
    stats[0].target = liveCounts.goods
  }
  if (dPage.status === 'fulfilled' && dPage.value?.total != null) {
    liveCounts.demands = Number(dPage.value.total)
    stats[1].target = liveCounts.demands
  }
  if (ePage.status === 'fulfilled' && ePage.value?.total != null) {
    liveCounts.experts = Number(ePage.value.total)
    stats[2].target = liveCounts.experts
  }
  if (kPage.status === 'fulfilled' && kPage.value?.total != null) {
    liveCounts.knowledge = Number(kPage.value.total)
    stats[3].target = liveCounts.knowledge
  }
  if (qPage.status === 'fulfilled' && Array.isArray(qPage.value?.list)) {
    qaList.value = qPage.value.list.slice(0, 4)
  }
}

/* ---------- 滚动交互 ---------- */
const progress = ref(0)
const showTop = ref(false)
const panel = ref(null)

function onScroll() {
  const h = document.documentElement
  const sc = h.scrollTop / (h.scrollHeight - h.clientHeight || 1)
  progress.value = sc * 100
  showTop.value = h.scrollTop > 600
}

function toTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function onHeroMove(e) {
  if (!panel.value || !window.matchMedia('(pointer: fine)').matches) return
  const r = e.currentTarget.getBoundingClientRect()
  const x = (e.clientX - r.left) / r.width - 0.5
  const y = (e.clientY - r.top) / r.height - 0.5
  panel.value.style.transform = `translate(${x * 8}px, ${y * 8}px)`
}
function onHeroLeave() {
  if (panel.value) panel.value.style.transform = ''
}

/* ---------- 进入视口淡入 + 数字 ---------- */
let io
onMounted(async () => {
  window.addEventListener('scroll', onScroll, { passive: true })
  onScroll()
  await loadHomepage()
  await nextTick()
  io = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return
        entry.target.classList.add('revealed')
        if (entry.target.dataset.count) animateStats()
        io.unobserve(entry.target)
      })
    },
    { threshold: 0.18 },
  )
  document.querySelectorAll('[data-reveal]').forEach((el) => io.observe(el))
})
onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  if (io) io.disconnect()
})
</script>

<template>
  <div class="home ba-shell">
    <div class="progress" :style="{ width: progress + '%' }" aria-hidden="true"></div>

    <SiteNav />

    <main>
      <!-- Hero -->
      <section class="hero" id="home" @mousemove="onHeroMove" @mouseleave="onHeroLeave">
        <div class="hero-grid">
          <div class="hero-copy">
            <p class="ba-eyebrow">AGRICULTURAL FUND PLATFORM · 农业产业基金</p>
            <h1 class="hero-title">让每一寸土地<br />都值得被投资</h1>
            <p class="hero-desc">连接农户、采购方与资本，提供融资申请、农产品交易、专家咨询与农业知识的一站式可信服务。</p>
            <div class="hero-points">
              <span>平台审核</span><span>银行直连</span><span>专家在线</span><span>全程留痕</span>
            </div>
            <div class="hero-cta">
              <router-link class="btn-main" to="/banks">立即融资 <span>→</span></router-link>
              <router-link class="btn-line" to="/experts">预约专家</router-link>
            </div>
            <ul class="hero-trust">
              <li><b>{{ liveCounts.goods }}+</b> 优质货源</li>
              <li><b>{{ liveCounts.demands }}+</b> 活跃求购</li>
              <li><b>{{ liveCounts.experts }} 位</b> 农业专家</li>
            </ul>
          </div>

          <div class="hero-panel" ref="panel">
            <div class="panel-head">
              <span class="panel-title">LIVE / 热门融资产品</span>
              <span class="status-dot"><i></i>在售</span>
            </div>
            <div class="prod">
              <div class="prod-tag">{{ heroProduct.name }}</div>
              <div class="prod-rate"><b>{{ heroProduct.rate }}</b><span>%</span><em>年化利率</em></div>
              <div class="prod-row">
                <div><label>额度范围</label><b>{{ heroProduct.amountRange }}</b></div>
                <div><label>期限</label><b>{{ heroProduct.termRange }}</b></div>
              </div>
              <div class="prod-row">
                <div><label>担保方式</label><b>{{ heroProduct.guarantee }}</b></div>
                <div><label>合作机构</label><b class="hero-bank-name">{{ heroProduct.bank }}</b></div>
              </div>
              <div class="meter"><span style="width: 72%"></span></div>
              <div class="meter-meta"><span>本期额度进度</span><span>72%</span></div>
            </div>
            <div class="panel-foot">
              <span class="mono">REF: #{{ heroProduct.id ? String(heroProduct.id).slice(-6) : 'FP2026' }}</span>
              <router-link to="/banks">查看详情 →</router-link>
            </div>
          </div>
        </div>
        <div class="scroll-hint"><span>SCROLL</span><i></i></div>
      </section>

      <!-- 统计 -->
      <section class="stats" data-reveal data-count="1">
        <div v-for="s in stats" :key="s.label" class="stat">
          <b>{{ s.display }}</b><em>{{ s.suffix }}</em>
          <span>{{ s.label }}</span>
        </div>
      </section>

      <!-- 核心服务 -->
      <section class="section" id="services">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">CORE SERVICES</p>
            <h2 class="sec-title">四大核心服务</h2>
          </div>
        </div>
        <div class="cards-grid">
          <a v-for="(s, i) in services" :key="s.title" class="s-card" :href="'#' + ['finance', 'market', 'expert', 'knowledge'][i]"
             @click.prevent="document.getElementById(['finance', 'market', 'expert', 'knowledge'][i]).scrollIntoView({ behavior: 'smooth' })" data-reveal>
            <span class="idx">{{ String(i + 1).padStart(2, '0') }}</span>
            <h3>{{ s.title }}</h3>
            <p>{{ s.desc }}</p>
            <span class="arrow">→</span>
          </a>
        </div>
      </section>

      <!-- 融资产品 -->
      <section class="section section-alt" id="finance">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">FINANCE PRODUCTS</p>
            <h2 class="sec-title">热门融资产品</h2>
          </div>
          <router-link class="sec-more" to="/banks">查看全部 →</router-link>
        </div>
        <div class="prod-grid">
          <article v-for="p in financeProducts" :key="p.id || p.name" class="f-card ba-card-flat ba-card-flat--edge" data-reveal>
            <div class="f-top"><span class="f-bank">{{ p.bank }}</span><span class="f-status">在售</span></div>
            <h3>{{ p.name }}</h3>
            <div class="f-rate"><b>{{ p.rate }}</b><span>%</span><em>年化利率</em></div>
            <ul class="f-meta">
              <li><span>额度</span><b>{{ p.amountRange }}</b></li>
              <li><span>期限</span><b>{{ p.termRange }}</b></li>
              <li><span>担保</span><b>{{ p.guarantee }}</b></li>
            </ul>
            <router-link class="f-cta" :to="{ path: '/me/finances/apply', query: { bankId: p.bankId, productId: p.productId } }">申请融资 →</router-link>
          </article>
        </div>
      </section>

      <!-- 农产品 -->
      <section class="section" id="market">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">MARKET</p>
            <h2 class="sec-title">源头好物直采</h2>
          </div>
          <router-link class="sec-more" to="/goods">进入商城 →</router-link>
        </div>
        <div class="goods-grid">
          <router-link v-for="g in goods" :key="g.id || g.title" class="g-card ba-card-flat" :to="g.id ? `/goods/${g.id}` : '/goods'" data-reveal>
            <div class="g-cover" :class="g.cls || ''">
              <img v-if="g.coverUrl" :src="g.coverUrl" :alt="g.title" loading="lazy" />
              <span v-else>{{ g.name || g.categoryName || (g.title || '货源').slice(0, 4) }}</span>
            </div>
            <div class="g-body">
              <div class="g-tags"><span>{{ g.categoryName || '源头好物' }}</span><span>{{ formatNumber(g.viewCount) }} 次浏览</span></div>
              <h3>{{ g.title }}</h3>
              <div class="g-meta"><span>产地 {{ g.origin || '—' }}</span><span>库存 {{ formatNumber(g.stock) }}{{ g.unit || '' }}</span></div>
              <div class="g-price"><b>¥ {{ formatPrice(g.price) }}</b><em>/{{ g.unit || '件' }}</em></div>
            </div>
          </router-link>
        </div>
      </section>

      <!-- 求购需求 -->
      <section v-if="demands.length" class="section section-alt" id="demands">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">PURCHASE DEMANDS</p>
            <h2 class="sec-title">最新求购需求</h2>
          </div>
          <router-link class="sec-more" to="/demands">查看全部求购 →</router-link>
        </div>
        <div class="demand-grid">
          <router-link v-for="d in demands" :key="d.id || d.title" class="d-card" :to="`/demands/${d.id}`" data-reveal>
            <div class="d-top"><span class="d-tag">{{ d.categoryName || '求购' }}</span><span class="d-status">进行中</span></div>
            <h3>{{ d.title }}</h3>
            <p>{{ d.description }}</p>
            <div class="d-meta">
              <div><label>求购数量</label><b>{{ formatNumber(d.quantity) }} {{ d.unit || '' }}</b></div>
              <div><label>期望单价</label><b>{{ d.expectPrice ? `¥ ${formatPrice(d.expectPrice)}` : '面议' }}</b></div>
              <div><label>交付地点</label><b>{{ d.province }}{{ d.city }}</b></div>
            </div>
            <div class="d-foot"><span>发布方 {{ d.publisherName || '采购商' }}</span><span>交付 {{ formatDate(d.deliveryDate) }} →</span></div>
          </router-link>
        </div>
      </section>

      <!-- 专家 -->
      <section class="section" id="expert">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">EXPERTS</p>
            <h2 class="sec-title">权威专家团队</h2>
          </div>
          <router-link class="sec-more" to="/experts">全部专家 →</router-link>
        </div>
        <div class="expert-grid">
          <article v-for="e in experts" :key="e.id || e.name" class="e-card ba-card-flat" data-reveal>
            <div class="e-head">
              <div class="e-avatar">{{ (e.name || '专').slice(0, 1) }}</div>
              <div>
                <h3>{{ e.name }}</h3>
                <p class="e-title">{{ e.title || '农业专家' }}</p>
              </div>
            </div>
            <p class="e-org">{{ e.organization || '—' }} · {{ e.province }}{{ e.city }}</p>
            <div class="e-tags">
              <span>{{ e.fieldName || '农业技术' }}</span>
              <span v-for="m in (e.serviceModes || [])" :key="m">{{ m === 'ONLINE' ? '线上咨询' : '线下指导' }}</span>
            </div>
            <p class="e-intro">{{ e.introduction || '暂无简介' }}</p>
            <div class="e-foot"><span class="rating">★ {{ e.rating ?? '—' }}</span><span>回复 {{ e.answeredCount || 0 }}</span><span>预约 {{ e.appointmentCount || 0 }}</span></div>
            <router-link class="e-link" :to="`/experts/${e.id}`">查看专家主页 →</router-link>
          </article>
        </div>
      </section>

      <!-- 知识 -->
      <section class="section section-alt" id="knowledge">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">KNOWLEDGE</p>
            <h2 class="sec-title">农业知识精选</h2>
          </div>
          <router-link class="sec-more" to="/knowledge">更多内容 →</router-link>
        </div>
        <div class="k-list">
          <router-link v-for="k in knowledge" :key="k.id || k.title" class="k-item k-item--rich" :to="k.id ? `/knowledge/${k.id}` : '/knowledge'" data-reveal>
            <span class="k-tag">{{ k.categoryName || '农业知识' }}</span>
            <div class="k-thumb">
              <img v-if="k.coverUrl" :src="k.coverUrl" :alt="k.title" loading="lazy" />
              <span v-else>知识</span>
            </div>
            <div class="k-main">
              <h3>{{ k.title }}</h3>
              <p>{{ k.summary }}</p>
              <div class="k-author">{{ k.authorName || '平台专家' }} · {{ formatNumber(k.viewCount) }} 阅读</div>
            </div>
            <span class="k-meta">{{ formatDate(k.publishedAt || k.createdAt) }}</span>
          </router-link>
        </div>
      </section>

      <!-- 问答精选 -->
      <section v-if="qaList.length" class="section" id="qa">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">Q &amp; A</p>
            <h2 class="sec-title">专家问答精选</h2>
          </div>
          <router-link class="sec-more" to="/qa">进入问答社区 →</router-link>
        </div>
        <div class="qa-grid">
          <router-link v-for="q in qaList" :key="q.id" class="q-card" :to="`/qa/${q.id}`" data-reveal>
            <div class="q-top"><span class="q-field">{{ q.fieldName || '农业技术' }}</span><span class="q-answered">已解答</span></div>
            <h3>{{ q.title }}</h3>
            <p>{{ q.content }}</p>
            <div class="q-foot"><span>{{ q.answerCount || 0 }} 个专业回答</span><span>{{ q.askerName || '用户' }} · {{ formatDate(q.createdAt) }} →</span></div>
          </router-link>
        </div>
      </section>

      <!-- 服务流程 -->
      <section class="section section-alt" id="process">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">HOW IT WORKS</p>
            <h2 class="sec-title">四步开启农业服务</h2>
          </div>
        </div>
        <div class="process-grid">
          <div v-for="(step, i) in processSteps" :key="step.title" class="step-card" data-reveal>
            <span class="step-no">{{ String(i + 1).padStart(2, '0') }}</span>
            <h3>{{ step.title }}</h3>
            <p>{{ step.desc }}</p>
          </div>
        </div>
      </section>

      <!-- 合作机构 -->
      <section v-if="banks.length" class="section" id="banks">
        <div class="sec-head" data-reveal>
          <div>
            <p class="ba-eyebrow">PARTNER BANKS</p>
            <h2 class="sec-title">合作金融机构</h2>
          </div>
          <router-link class="sec-more" to="/banks">查看融资服务 →</router-link>
        </div>
        <div class="bank-grid">
          <router-link v-for="b in banks" :key="b.id" class="bank-card" :to="`/banks/${b.id}`" data-reveal>
            <div class="bank-logo">{{ bankShort(b.name) }}</div>
            <div class="bank-main">
              <h3>{{ b.name }}</h3>
              <p>{{ b.introduction || '提供面向农业经营主体的综合金融服务。' }}</p>
              <div class="bank-meta"><span>在售产品 {{ b.productCount || 0 }} 款</span><span>联系人 {{ b.contactName || '客户经理' }}</span></div>
            </div>
            <span class="bank-arrow">→</span>
          </router-link>
        </div>
      </section>

      <!-- CTA -->
      <section class="cta" data-reveal>
        <div class="cta-inner">
          <h2>准备好开启你的<br />农业投资了吗？</h2>
          <p>注册即享融资产品智能匹配与专家一对一咨询。</p>
          <router-link class="btn-main light" :to="{ path: '/auth', query: { tab: 'register' } }">立即注册 <span>→</span></router-link>
        </div>
      </section>
    </main>

    <SiteFooter />

    <button class="to-top" :class="{ show: showTop }" @click="toTop" aria-label="返回顶部">↑</button>
  </div>
</template>

<style scoped>
/* ============ Hero ============ */
.hero {
  position: relative;
  padding: calc(var(--nav-h) + 64px) 28px 90px;
  max-width: 1240px;
  margin: 0 auto;
}
.hero-grid {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 56px;
  align-items: center;
}
.progress {
  position: fixed;
  left: 0;
  top: 0;
  height: 4px;
  background: var(--accent);
  z-index: 100;
}
.hero-title {
  position: relative;
  font-size: clamp(40px, 5.2vw, 64px);
  font-weight: 800;
  line-height: 1.14;
  letter-spacing: -0.04em;
  margin-top: 16px;
  color: var(--ink);
}
.hero-title::after {
  content: "";
  display: block;
  width: 96px;
  height: 5px;
  margin-top: 18px;
  background: var(--yellow);
}
.hero-desc {
  margin-top: 22px;
  font-size: 16px;
  line-height: 1.9;
  color: var(--muted);
  max-width: 480px;
}
.hero-cta {
  display: flex;
  gap: 16px;
  margin-top: 34px;
  flex-wrap: wrap;
}
.hero-trust {
  display: flex;
  gap: 34px;
  margin-top: 38px;
}
.hero-trust li {
  font-size: 13px;
  color: var(--muted);
}
.hero-trust b {
  display: block;
  font-size: 22px;
  font-weight: 800;
  color: var(--ink);
}

/* 右侧信息卡：白底、青边、右下装饰 */
.hero-panel {
  position: relative;
  isolation: isolate;
  background: #fff;
  border-radius: 8px;
  border-left: 8px solid var(--accent);
  box-shadow: 0 10px 26px rgba(45, 76, 114, 0.16);
  padding: 24px 26px;
  overflow: hidden;
  transition: transform 0.2s ease;
}
.hero-panel::after {
  content: "";
  position: absolute;
  right: -10px;
  bottom: -10px;
  width: 62%;
  height: 58%;
  z-index: -1;
  background: url("../assets/ba/background/Image_AngleBtn_Deco.png") right bottom / contain no-repeat;
  opacity: 0.8;
  pointer-events: none;
}
.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
}
.panel-title {
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  color: var(--muted);
}
.status-dot {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 11px;
  font-weight: 700;
  color: var(--green);
}
.status-dot i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent);
  animation: blink 2s steps(2, end) infinite;
}
@keyframes blink {
  50% {
    opacity: 0.25;
  }
}
.prod {
  padding: 22px 0 16px;
}
.prod-tag {
  display: inline-block;
  padding: 4px 12px;
  font-size: 11.5px;
  font-weight: 700;
  color: #fff;
  background: var(--panel);
  border-radius: 2px;
}
.prod-rate {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin: 16px 0;
}
.prod-rate b {
  font-size: 52px;
  font-weight: 800;
  line-height: 1;
  color: var(--panel);
  letter-spacing: -0.04em;
}
.prod-rate span {
  font-size: 22px;
  font-weight: 800;
  color: var(--accent);
}
.prod-rate em {
  margin-left: 10px;
  font-size: 13px;
  font-style: normal;
  color: var(--muted);
}
.prod-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-bottom: 14px;
}
.prod-row label {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-bottom: 4px;
}
.prod-row b {
  font-size: 14.5px;
}
.meter {
  height: 10px;
  background: var(--paper);
  border-radius: 999px;
  overflow: hidden;
}
.meter span {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, var(--accent), #4ec5f0);
}
.meter-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 11px;
  color: var(--muted);
}
.panel-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
  border-top: 1px solid var(--line);
}
.panel-foot a {
  font-size: 13px;
  font-weight: 700;
  color: var(--ink);
}
.panel-foot a:hover {
  color: var(--green);
}
.scroll-hint {
  position: absolute;
  left: 50%;
  bottom: 26px;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.scroll-hint span {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.3em;
  color: var(--muted);
}
.scroll-hint i {
  width: 2px;
  height: 34px;
  background: var(--accent);
  animation: drop 1.6s ease infinite;
}
@keyframes drop {
  0% {
    transform: scaleY(0);
    transform-origin: top;
  }
  50% {
    transform: scaleY(1);
    transform-origin: top;
  }
  50.1% {
    transform-origin: bottom;
  }
  100% {
    transform: scaleY(0);
    transform-origin: bottom;
  }
}

/* ============ 统计 ============ */
.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  max-width: 1184px;
  margin: 0 auto;
  padding: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 10px 26px rgba(45, 76, 114, 0.14);
  overflow: hidden;
}
.stat {
  padding: 32px 20px;
  text-align: center;
  border-right: 1px solid var(--line);
}
.stat:last-child {
  border-right: 0;
}
.stat b {
  font-size: 42px;
  font-weight: 800;
  letter-spacing: -0.03em;
  color: var(--ink);
}
.stat em {
  font-style: normal;
  font-size: 19px;
  font-weight: 800;
  color: var(--accent);
  margin-left: 2px;
}
.stat span {
  display: block;
  margin-top: 6px;
  font-size: 13px;
  color: var(--muted);
}

/* ============ 区块 ============ */
.section {
  max-width: 1240px;
  margin: 0 auto;
  padding: 92px 28px 0;
}
.sec-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 40px;
}
.sec-title {
  position: relative;
  isolation: isolate;
  display: inline-block;
  margin: 0;
  padding: 8px 30px 9px;
  color: #fff;
  font-size: clamp(26px, 3vw, 34px);
  font-weight: 800;
  letter-spacing: -0.03em;
  line-height: 1.25;
}
.sec-title::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background: var(--panel);
  transform: skewX(-30deg);
  border-left: 6px solid var(--accent);
  border-radius: 2px;
}
.sec-title::after {
  content: "";
  position: absolute;
  left: 30px;
  bottom: 2px;
  width: 54px;
  height: 3px;
  background: var(--yellow);
}
.sec-more {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink);
  border-bottom: 2px solid var(--accent);
  padding-bottom: 3px;
  white-space: nowrap;
}
.sec-more:hover {
  border-bottom-color: var(--yellow);
}

/* ============ 服务卡片 ============ */
.cards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}
.s-card {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 210px;
  padding: 26px 24px;
  color: var(--ink);
  background: #fff;
  border-left: 6px solid var(--accent);
  border-radius: 6px;
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.1);
  overflow: hidden;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.s-card::after {
  content: "";
  position: absolute;
  right: -8px;
  bottom: -8px;
  width: 70%;
  height: 55%;
  z-index: -1;
  background: url("../assets/ba/background/Image_AngleBtn_Deco.png") right bottom / contain no-repeat;
  opacity: 0.55;
  pointer-events: none;
}
.s-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.16);
}
.s-card .idx {
  font-size: 2.2rem;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.06em;
  color: #72daff70;
}
.s-card h3 {
  margin: 0;
  font-size: 19px;
  font-weight: 800;
  letter-spacing: -0.02em;
}
.s-card p {
  font-size: 13.5px;
  line-height: 1.7;
  color: var(--muted);
}
.s-card .arrow {
  margin-top: auto;
  font-size: 18px;
  color: var(--icon, #466397);
  transition: transform 0.2s ease;
}
.s-card:hover .arrow {
  transform: translateX(6px);
}

/* ============ 融资产品 ============ */
.prod-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}
.f-card {
  padding: 26px;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.f-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.16);
}
.f-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}
.f-bank {
  font-size: 12px;
  font-weight: 700;
  color: var(--muted);
}
.f-status {
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  background: var(--green);
  padding: 3px 10px;
  border-radius: 999px;
}
.f-card h3 {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.02em;
}
.f-rate {
  display: flex;
  align-items: baseline;
  gap: 3px;
  margin: 14px 0 18px;
}
.f-rate b {
  font-size: 40px;
  font-weight: 800;
  color: var(--panel);
  letter-spacing: -0.04em;
}
.f-rate span {
  font-size: 18px;
  font-weight: 800;
  color: var(--accent);
}
.f-rate em {
  margin-left: 8px;
  font-size: 12px;
  font-style: normal;
  color: var(--muted);
}
.f-meta {
  border-top: 1px solid var(--line);
  margin-bottom: 20px;
}
.f-meta li {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid var(--line);
  font-size: 13.5px;
}
.f-meta li span {
  color: var(--muted);
}
.f-cta {
  position: relative;
  isolation: isolate;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 46px;
  padding: 10px;
  font-size: 14px;
  font-weight: 700;
  color: var(--ink);
  cursor: pointer;
  transition: transform 167ms cubic-bezier(0.42, 0.34, 0.12, 1);
}
.f-cta::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  transform: skewX(-10deg);
  border-radius: 4px;
  background: var(--accent);
  box-shadow: 0 3px 5px rgba(45, 76, 114, 0.15);
}
.f-cta::after {
  content: "";
  position: absolute;
  inset: 2px;
  z-index: -1;
  transform: skewX(-10deg);
  border-radius: 3px;
  background: linear-gradient(120deg, transparent 56%, #ffffff35 56%, #ffffff35 75%, transparent 75%);
}
.f-cta:hover {
  transform: translateY(-2px);
}
.f-cta:active {
  transform: scale(0.95);
}

/* ============ 农产品 ============ */
.goods-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}
.g-card {
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.g-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.16);
}
.g-cover {
  position: relative;
  height: 170px;
  display: grid;
  place-items: center;
  overflow: hidden;
}
.g-cover span {
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 0.06em;
  color: var(--panel);
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 255, 255, 0.9);
  padding: 6px 14px;
  border-radius: 3px;
}
.c1 {
  background: linear-gradient(140deg, #9fe9ff, #47b7e0);
}
.c2 {
  background: linear-gradient(140deg, #e3f3ff, #a9d4ec);
}
.c3 {
  background: linear-gradient(140deg, #5a86ad, #2d4c72);
}
.c3 span {
  color: var(--panel);
}
.g-body {
  padding: 20px;
}
.g-body h3 {
  font-size: 17px;
  font-weight: 800;
  letter-spacing: -0.02em;
}
.g-meta {
  display: flex;
  justify-content: space-between;
  margin: 10px 0;
  font-size: 12px;
  color: var(--muted);
}
.g-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  border-top: 1px solid var(--line);
  padding-top: 14px;
}
.g-price b {
  font-size: 22px;
  font-weight: 800;
  color: var(--panel);
}
.g-price em {
  font-size: 12.5px;
  font-style: normal;
  color: var(--muted);
}

/* ============ 专家 ============ */
.expert-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}
.e-card {
  padding: 26px;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.e-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.16);
}
.e-avatar {
  width: 56px;
  height: 56px;
  display: grid;
  place-items: center;
  font-size: 24px;
  font-weight: 800;
  color: #fff;
  background: var(--panel);
  border-left: 4px solid var(--accent);
  border-radius: 6px;
  margin-bottom: 16px;
}
.e-card h3 {
  font-size: 19px;
  font-weight: 800;
}
.e-title {
  margin-top: 4px;
  font-size: 13px;
  color: var(--green);
  font-weight: 700;
}
.e-org {
  margin-top: 4px;
  font-size: 12px;
  color: var(--muted);
}
.e-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 14px 0 18px;
}
.e-tags span {
  font-size: 11px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 999px;
  background: var(--paper);
  border: 1px solid #c7dff0;
  color: var(--icon, #466397);
}
.e-foot {
  display: flex;
  gap: 18px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
  font-size: 12.5px;
  color: var(--muted);
}
.e-foot .rating {
  color: var(--green);
  font-weight: 800;
}

/* ============ 知识 ============ */
.k-list {
  display: grid;
  gap: 12px;
}
.k-item {
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 20px;
  align-items: center;
  padding: 22px 24px;
  background: #fff;
  border-left: 6px solid transparent;
  border-radius: 6px;
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.09);
  transition: border-color 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease;
}
.k-item:hover {
  border-left-color: var(--accent);
  transform: translateX(3px);
  box-shadow: 0 8px 20px rgba(45, 76, 114, 0.14);
}
.k-tag {
  font-size: 11.5px;
  font-weight: 700;
  padding: 4px 12px;
  border-radius: 2px;
  background: var(--panel);
  color: #fff;
}
.k-main h3 {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: -0.02em;
  transition: color 0.2s ease;
}
.k-item:hover .k-main h3 {
  color: var(--panel);
}
.k-main p {
  margin-top: 6px;
  font-size: 13.5px;
  color: var(--muted);
  line-height: 1.7;
  max-width: 680px;
}
.k-meta {
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
}

/* ============ CTA ============ */
.cta {
  max-width: 1240px;
  margin: 92px auto 0;
  padding: 0 28px;
}
.cta-inner {
  position: relative;
  isolation: isolate;
  background: linear-gradient(150deg, #2d4c72, #203b5a);
  color: #fff;
  padding: 66px 56px;
  border-radius: 10px;
  box-shadow: 0 14px 34px rgba(23, 43, 64, 0.3);
  overflow: hidden;
}
.cta-inner::before {
  content: "";
  position: absolute;
  right: -30px;
  top: -60px;
  width: 260px;
  height: 260px;
  border: 2px solid rgba(114, 218, 255, 0.55);
  transform: rotate(18deg);
  z-index: -1;
}
.cta-inner::after {
  content: "";
  position: absolute;
  right: 90px;
  bottom: -40px;
  width: 180px;
  height: 180px;
  background: rgba(114, 218, 255, 0.16);
  transform: skewX(-30deg);
  z-index: -1;
}
.cta-inner h2 {
  font-size: clamp(28px, 3.6vw, 42px);
  font-weight: 800;
  line-height: 1.18;
  letter-spacing: -0.035em;
}
.cta-inner p {
  margin: 16px 0 28px;
  color: rgba(255, 255, 255, 0.74);
}

/* ============ 返回顶部 ============ */
.to-top {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 80;
  width: 48px;
  height: 48px;
  font-size: 18px;
  font-weight: 800;
  color: var(--ink);
  background: var(--accent);
  border: 0;
  border-radius: 4px;
  box-shadow: 0 4px 10px rgba(45, 76, 114, 0.22);
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.to-top.show {
  opacity: 1;
  visibility: visible;
}
.to-top:hover {
  transform: translateY(-3px);
}
.to-top:active {
  transform: scale(0.95);
}

/* ============ 淡入 ============ */
[data-reveal] {
  opacity: 0;
  transform: translateY(26px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}
[data-reveal].revealed {
  opacity: 1;
  transform: none;
}

/* ============ 响应式 ============ */
@media (max-width: 960px) {
  .hero-grid {
    grid-template-columns: 1fr;
    gap: 40px;
  }
  .cards-grid,
  .prod-grid,
  .goods-grid,
  .expert-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }
  .stat:nth-child(2) {
    border-right: 0;
  }
  .stat:nth-child(-n + 2) {
    border-bottom: 1px solid var(--line);
  }
}
@media (max-width: 720px) {
  .cards-grid,
  .prod-grid,
  .goods-grid,
  .expert-grid {
    grid-template-columns: 1fr;
  }
  .k-item {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  .k-meta {
    white-space: normal;
  }
  .cta-inner {
    padding: 44px 26px;
  }
  .sec-title {
    font-size: 24px;
    padding: 7px 20px 8px;
  }
  .sec-title::after {
    left: 20px;
  }
}
/* ============ 首页增强区块 ============ */
.hero-points {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}
.hero-points span {
  font-size: 12px;
  font-weight: 700;
  color: var(--panel);
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid #cfe6f5;
  padding: 5px 12px;
  border-radius: 999px;
}
.hero-bank-name {
  font-size: 12.5px;
  line-height: 1.35;
}
.g-card {
  display: block;
  color: inherit;
  text-decoration: none;
  overflow: hidden;
}
.g-cover {
  height: 190px;
}
.g-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.45s ease;
}
.g-card:hover .g-cover img {
  transform: scale(1.05);
}
.g-tags {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
  font-size: 11.5px;
  color: var(--muted);
}
.g-tags span:first-child {
  color: var(--green);
  font-weight: 700;
}

.expert-grid {
  grid-template-columns: repeat(4, 1fr);
}
.e-head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 12px;
}
.e-head .e-avatar {
  margin-bottom: 0;
  flex: none;
}
.e-org {
  margin-bottom: 0;
}
.e-intro {
  margin: 0 0 16px;
  font-size: 12.5px;
  line-height: 1.75;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 66px;
}
.e-link {
  display: inline-flex;
  margin-top: 14px;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--panel);
}
.e-link:hover {
  color: var(--green);
}

.k-item--rich {
  grid-template-columns: auto 132px 1fr auto;
  color: inherit;
  text-decoration: none;
}
.k-thumb {
  width: 132px;
  height: 88px;
  border-radius: 4px;
  overflow: hidden;
  background: linear-gradient(135deg, #dff2ff, #a9d4ec);
  display: grid;
  place-items: center;
  flex: none;
}
.k-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.k-thumb span {
  font-size: 12px;
  font-weight: 800;
  color: var(--panel);
}
.k-author {
  margin-top: 8px;
  font-size: 11.5px;
  color: var(--muted);
}

/* 求购需求 */
.demand-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}
.d-card {
  display: flex;
  flex-direction: column;
  min-height: 262px;
  padding: 24px;
  background: #fff;
  border-left: 6px solid var(--accent);
  border-radius: 6px;
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.09);
  color: var(--ink);
  text-decoration: none;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.d-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.16);
}
.d-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.d-tag {
  font-size: 11.5px;
  font-weight: 700;
  color: #fff;
  background: var(--panel);
  padding: 3px 10px;
  border-radius: 2px;
}
.d-status {
  font-size: 11.5px;
  font-weight: 700;
  color: var(--green);
}
.d-card h3 {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: -0.02em;
  line-height: 1.4;
}
.d-card > p {
  margin: 8px 0 16px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.d-meta {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  padding: 12px 0;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
  margin-top: auto;
}
.d-meta label {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-bottom: 4px;
}
.d-meta b {
  font-size: 12.5px;
  font-weight: 700;
}
.d-foot {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding-top: 13px;
  font-size: 11.5px;
  color: var(--muted);
}

/* 问答精选 */
.qa-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}
.q-card {
  display: flex;
  flex-direction: column;
  padding: 24px;
  background: #fff;
  border-radius: 6px;
  border-top: 4px solid var(--accent);
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.09);
  color: var(--ink);
  text-decoration: none;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.q-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 26px rgba(45, 76, 114, 0.15);
}
.q-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.q-field {
  font-size: 11.5px;
  font-weight: 700;
  color: var(--panel);
  background: var(--paper);
  padding: 3px 10px;
  border-radius: 999px;
  border: 1px solid #c7dff0;
}
.q-answered {
  font-size: 11.5px;
  font-weight: 700;
  color: var(--green);
}
.q-card h3 {
  font-size: 18px;
  font-weight: 800;
  line-height: 1.4;
}
.q-card > p {
  margin: 8px 0 16px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.q-foot {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid var(--line);
  font-size: 11.5px;
  color: var(--muted);
}

/* 服务流程 */
.process-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
.step-card {
  position: relative;
  min-height: 190px;
  padding: 24px;
  background: #fff;
  border-radius: 6px;
  border-bottom: 4px solid var(--accent);
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.09);
  overflow: hidden;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.step-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 24px rgba(45, 76, 114, 0.14);
}
.step-card::after {
  content: "";
  position: absolute;
  right: -24px;
  bottom: -24px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(114, 218, 255, 0.16);
  pointer-events: none;
}
.step-no {
  display: inline-block;
  font-size: 30px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.04em;
  color: #72daff70;
  margin-bottom: 14px;
}
.step-card h3 {
  font-size: 18px;
  font-weight: 800;
}
.step-card p {
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--muted);
}

/* 合作机构 */
.bank-grid {
  display: grid;
  gap: 14px;
}
.bank-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 22px 24px;
  background: #fff;
  border-left: 6px solid var(--accent);
  border-radius: 6px;
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.09);
  color: var(--ink);
  text-decoration: none;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.bank-card:hover {
  transform: translateX(4px);
  box-shadow: 0 10px 24px rgba(45, 76, 114, 0.15);
}
.bank-logo {
  width: 64px;
  height: 64px;
  flex: none;
  display: grid;
  place-items: center;
  font-size: 18px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(145deg, var(--panel), #3c6d9c);
  border-left: 4px solid var(--accent);
  border-radius: 6px;
}
.bank-main {
  flex: 1;
  min-width: 0;
}
.bank-main h3 {
  font-size: 18px;
  font-weight: 800;
}
.bank-main p {
  margin: 5px 0 8px;
  font-size: 13px;
  line-height: 1.65;
  color: var(--muted);
}
.bank-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 11.5px;
  color: var(--muted);
}
.bank-meta span:first-child {
  color: var(--green);
  font-weight: 700;
}
.bank-arrow {
  font-size: 20px;
  font-weight: 800;
  color: var(--accent);
}

@media (max-width: 960px) {
  .expert-grid,
  .demand-grid,
  .process-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .k-item--rich {
    grid-template-columns: auto 112px 1fr;
  }
  .k-item--rich .k-meta {
    display: none;
  }
}
@media (max-width: 720px) {
  .expert-grid,
  .demand-grid,
  .qa-grid,
  .process-grid {
    grid-template-columns: 1fr;
  }
  .k-item--rich {
    grid-template-columns: 1fr;
  }
  .k-thumb {
    width: 100%;
    height: 160px;
  }
  .bank-card {
    align-items: flex-start;
    padding: 18px;
  }
  .bank-logo {
    width: 52px;
    height: 52px;
    font-size: 15px;
  }
  .hero-trust {
    gap: 20px;
    flex-wrap: wrap;
  }
  .d-meta {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
