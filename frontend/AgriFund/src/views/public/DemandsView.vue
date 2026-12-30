<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import DataPager from '@/components/DataPager.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useList } from '@/composables/useList'
import { demandApi, commonApi } from '@/api/resources'
import { isLoggedIn } from '@/store/auth'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const keyword = ref('')
const categoryId = ref('')
const categories = ref([])

const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (categoryId.value) params.categoryId = categoryId.value
  return keyword.value || categoryId.value ? demandApi.search(params) : demandApi.page(params)
})

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    if (!id) return
    try {
      detail.value = await demandApi.detail(id)
    } catch (e) {
      toast(e.message || '需求不存在', 'error')
    }
  },
  { immediate: true },
)

commonApi.categories({ onlyEnabled: true }).then((d) => { categories.value = Array.isArray(d) ? d : [] }).catch(() => {})
</script>

<template>
  <PublicShell>
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="BUYER REQUESTS" title="求购需求大厅" desc="发布你的采购需求，让产地供应商主动联系你。">
        <template #actions>
          <router-link v-if="isLoggedIn()" class="ba-button" to="/me/demands/new">发布求购</router-link>
        </template>
      </PageHead>
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索需求标题" aria-label="搜索需求" @keyup.enter="list.search({ keyword })" />
          <select v-model="categoryId" class="ba-input" aria-label="需求分类" @change="list.search({ categoryId })">
            <option value="">全部分类</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
          <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword, categoryId })">筛选</button>
        </div>
        <span class="wb-tag-soft">共 {{ list.total.value }} 条需求</span>
      </div>

      <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无求购需求。'" />
      <div v-else class="wb-cards">
        <article v-for="d in list.rows.value" :key="d.id" class="wb-article">
          <div class="wb-article__meta"><StatusBadge type="demand" :value="d.demandStatus" /><span class="wb-tag-soft">{{ d.categoryName || '其他' }}</span><span>{{ d.createdAt }}</span></div>
          <h3>{{ d.title || '未命名需求' }}</h3>
          <p>{{ d.description || '暂无详细说明' }}</p>
          <div class="wb-article__meta">
            <span>需求 {{ d.quantity }}{{ d.unit || '' }}</span>
            <span>期望 ¥{{ d.expectPrice ?? '面议' }}</span>
            <span>交货 {{ d.deliveryDate || '待定' }}</span>
            <span>{{ d.province || '' }}{{ d.city || '' }}</span>
          </div>
          <div class="wb-article__foot">
            <span class="wb-table__sub">联系人：{{ d.contactName || '—' }}</span>
            <button class="ba-button ba-button--sm" type="button" @click="router.push(`/demands/${d.id}`)">查看详情</button>
          </div>
        </article>
      </div>
      <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
    </div>

    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="router.push('/demands')">← 返回需求列表</button>
      <template v-if="detail">
        <PageHead :title="detail.title || '需求详情'" :desc="`${detail.province || ''}${detail.city || ''} · ${detail.categoryName || ''}`">
          <template #actions><StatusBadge type="demand" :value="detail.demandStatus" /></template>
        </PageHead>
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>需求数量</dt><dd>{{ detail.quantity }} {{ detail.unit || '' }}</dd></div>
          <div class="wb-detail__item"><dt>期望价格</dt><dd class="wb-price">¥ {{ detail.expectPrice ?? '面议' }}</dd></div>
          <div class="wb-detail__item"><dt>交货日期</dt><dd>{{ detail.deliveryDate || '待定' }}</dd></div>
          <div class="wb-detail__item"><dt>所在地</dt><dd>{{ detail.province || '—' }} {{ detail.city || '' }}</dd></div>
          <div class="wb-detail__item"><dt>联系人</dt><dd>{{ detail.contactName || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>联系电话</dt><dd>{{ detail.contactPhone || '登录后可见' }}</dd></div>
        </div>
        <div class="wb-section"><h3>需求说明</h3><div class="wb-rich">{{ detail.description || '暂无说明' }}</div></div>
      </template>
      <EmptyState v-else title="需求不存在" />
    </div>
  </PublicShell>
</template>
