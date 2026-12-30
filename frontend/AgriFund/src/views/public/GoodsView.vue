<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import DataPager from '@/components/DataPager.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { goodsApi, commonApi, cartApi, commentApi } from '@/api/resources'
import { isLoggedIn } from '@/store/auth'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const comments = ref([])
const categories = ref([])
const keyword = ref('')
const categoryId = ref('')
const cartOpen = ref(false)
const qty = ref(1)
const commentText = ref('')

const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (categoryId.value) params.categoryId = categoryId.value
  return keyword.value || categoryId.value ? goodsApi.search(params) : goodsApi.page(params)
})

function goDetail(id) {
  router.push(`/goods/${id}`)
}
function goBack() {
  router.push('/goods')
}

function loadComments(id) {
  commentApi
    .list({ targetType: 'goods', targetId: id, pageNum: 1, pageSize: 10 })
    .then((d) => { comments.value = d?.list || [] })
    .catch(() => { comments.value = [] })
}

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    if (!id) return
    try {
      detail.value = await goodsApi.detail(id)
      loadComments(id)
    } catch (e) {
      toast(e.message || '货源不存在', 'error')
    }
  },
  { immediate: true },
)

async function addCart() {
  if (!isLoggedIn()) {
    toast('请先登录后再加入购物车', 'error')
    router.push({ path: '/auth', query: { redirect: route.fullPath } })
    return
  }
  try {
    await cartApi.add({ goodsId: detail.value.id, quantity: Number(qty.value) || 1 })
    toast('已加入购物车', 'success')
    cartOpen.value = false
  } catch (e) {
    toast(e.message || '加入购物车失败', 'error')
  }
}

async function postComment() {
  if (!isLoggedIn()) {
    toast('请先登录后再发表评论', 'error')
    return
  }
  if (!commentText.value.trim()) return
  try {
    await commentApi.create({ targetType: 'goods', targetId: detail.value.id, content: commentText.value.trim() })
    commentText.value = ''
    toast('评论已发表', 'success')
    loadComments(detail.value.id)
  } catch (e) {
    toast(e.message || '评论失败', 'error')
  }
}

onMounted(async () => {
  try {
    const data = await commonApi.categories({ onlyEnabled: true })
    categories.value = Array.isArray(data) ? data : []
  } catch {
    categories.value = []
  }
})

const attrs = (v) => {
  if (!v) return []
  if (Array.isArray(v)) return v
  if (typeof v === 'object') return Object.entries(v).map(([k, x]) => ({ name: k, value: x }))
  return []
}
const cover = (g) => g?.coverUrl || ''
</script>

<template>
  <PublicShell>
    <!-- ============ 列表 ============ -->
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="FRESH SUPPLY" title="源头好物 · 农产品货源" desc="产地直供，价格透明，支持在线询价与批量采购。">
        <template #actions>
          <router-link v-if="isLoggedIn()" class="ba-button ba-button--sm" to="/me/goods/new">发布货源</router-link>
        </template>
      </PageHead>

      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索货源名称 / 产地" aria-label="搜索货源" @keyup.enter="list.search({ keyword })" />
          <select v-model="categoryId" class="ba-input" aria-label="商品分类" @change="list.search({ categoryId })">
            <option value="">全部分类</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
          <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword, categoryId })">筛选</button>
          <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="keyword = ''; categoryId = ''; list.search({ keyword: '', categoryId: '' })">重置</button>
        </div>
        <span class="wb-tag-soft">共 {{ list.total.value }} 条货源</span>
      </div>

      <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无货源，换个条件试试。'" />
      <div v-else class="wb-cards">
        <article v-for="g in list.rows.value" :key="g.id" class="wb-article" tabindex="0" @click="goDetail(g.id)" @keyup.enter="goDetail(g.id)">
          <div class="wb-cover"><img v-if="cover(g)" :src="cover(g)" :alt="g.title" /><span v-else>{{ (g.title || '货源').slice(0, 4) }}</span></div>
          <div>
            <h3>{{ g.title || '未命名货源' }}</h3>
            <div class="wb-article__meta">
              <span>产地 {{ g.origin || '—' }}</span>
              <span>库存 {{ g.stock ?? '—' }}{{ g.unit || '' }}</span>
              <StatusBadge type="goods" :value="g.goodsStatus" />
            </div>
          </div>
          <div class="wb-article__foot">
            <span class="wb-price">¥ {{ g.price ?? '—' }} <small>/ {{ g.unit || '件' }}</small></span>
            <button class="ba-button ba-button--sm" type="button" @click.stop="goDetail(g.id)">查看详情</button>
          </div>
        </article>
      </div>
      <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
    </div>

    <!-- ============ 详情 ============ -->
    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="goBack">← 返回货源列表</button>
      <template v-if="detail">
        <PageHead :title="detail.title || '货源详情'" :desc="`产地：${detail.origin || '—'}`">
          <template #actions>
            <StatusBadge type="goods" :value="detail.goodsStatus" />
            <button v-if="detail.goodsStatus === 30" class="ba-button" type="button" @click="cartOpen = true">加入购物车</button>
          </template>
        </PageHead>

        <div class="wb-detail">
          <div class="wb-detail__item"><dt>价格</dt><dd class="wb-price">¥ {{ detail.price }} / {{ detail.unit || '件' }}</dd></div>
          <div class="wb-detail__item"><dt>可售库存</dt><dd>{{ detail.stock ?? '—' }} {{ detail.unit || '' }}</dd></div>
          <div class="wb-detail__item"><dt>产地</dt><dd>{{ detail.origin || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>发布方</dt><dd>{{ detail.sellerName || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>商品状态</dt><dd><StatusBadge type="goods" :value="detail.goodsStatus" /></dd></div>
          <div class="wb-detail__item"><dt>发布时间</dt><dd>{{ detail.createdAt || '—' }}</dd></div>
        </div>

        <div v-if="attrs(detail.attributes).length || detail.description" class="wb-section">
          <h3>商品说明</h3>
          <div class="wb-rich">{{ detail.description || '暂无描述' }}</div>
          <div v-if="attrs(detail.attributes).length" class="wb-article__meta" style="margin-top: 14px">
            <span v-for="(a, i) in attrs(detail.attributes)" :key="i" class="wb-tag-soft">{{ a.name || a.fieldName }}：{{ a.value ?? a.fieldValue }}</span>
          </div>
        </div>

        <div class="wb-section">
          <h3>买家评论（{{ comments.length }}）</h3>
          <div v-if="!comments.length" class="wb-empty__desc">暂无评论，来说点什么吧。</div>
          <div v-for="c in comments" :key="c.id" class="wb-article" style="margin-bottom: 10px; border-left-width: 4px">
            <div class="wb-article__meta"><strong class="wb-table__strong">{{ c.userName || '用户' }}</strong><span>{{ c.createdAt }}</span></div>
            <p>{{ c.content }}</p>
          </div>
          <div style="display: flex; gap: 10px; margin-top: 14px">
            <input v-model="commentText" class="ba-input" placeholder="写下你的评论…" @keyup.enter="postComment" />
            <button class="ba-button" type="button" @click="postComment">发表</button>
          </div>
        </div>
      </template>
      <EmptyState v-else title="货源不存在" desc="该货源可能已下架或删除。" />
    </div>

    <ModalDialog v-model:open="cartOpen" title="加入购物车">
      <p>商品：<strong>{{ detail?.title }}</strong></p>
      <label class="ba-field">购买数量
        <input v-model.number="qty" class="ba-input" type="number" min="1" :max="detail?.stock || 999" />
      </label>
      <p class="ba-help">单价 ¥{{ detail?.price }} / {{ detail?.unit || '件' }}</p>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="cartOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="addCart">确认加入</button>
      </template>
    </ModalDialog>
  </PublicShell>
</template>
