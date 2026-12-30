<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import DataPager from '@/components/DataPager.vue'
import EmptyState from '@/components/EmptyState.vue'
import { useList } from '@/composables/useList'
import { knowledgeApi } from '@/api/resources'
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
  return keyword.value || categoryId.value ? knowledgeApi.search(params) : knowledgeApi.page(params)
})

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    if (!id) return
    try { detail.value = await knowledgeApi.detail(id) } catch (e) { toast(e.message || '知识不存在', 'error') }
  },
  { immediate: true },
)

knowledgeApi.categories().then((d) => { categories.value = Array.isArray(d) ? d : [] }).catch(() => {})
</script>

<template>
  <PublicShell>
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="AGRI KNOWLEDGE" title="农业知识库" desc="种植技术、政策解读与市场行情，权威内容一目了然。" />
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索知识标题 / 内容" aria-label="搜索知识" @keyup.enter="list.search({ keyword })" />
          <select v-model="categoryId" class="ba-input" aria-label="知识分类" @change="list.search({ categoryId })">
            <option value="">全部分类</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
          <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword, categoryId })">搜索</button>
        </div>
      </div>
      <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无知识内容。'" />
      <div v-else class="wb-cards">
        <article v-for="k in list.rows.value" :key="k.id" class="wb-article">
          <div class="wb-article__meta"><span class="wb-tag-soft">{{ k.categoryName || '农业知识' }}</span><span>{{ k.createdAt }}</span></div>
          <h3>{{ k.title || '未命名知识' }}</h3>
          <p>{{ k.summary || '暂无摘要' }}</p>
          <div class="wb-article__foot">
            <span class="wb-table__sub">{{ k.authorName || '平台' }} · {{ k.viewCount || 0 }} 阅读</span>
            <button class="ba-button ba-button--sm" type="button" @click="router.push(`/knowledge/${k.id}`)">阅读全文</button>
          </div>
        </article>
      </div>
      <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
    </div>

    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="router.push('/knowledge')">← 返回知识列表</button>
      <template v-if="detail">
        <PageHead :title="detail.title || '知识详情'" :desc="`${detail.categoryName || '农业知识'} · ${detail.authorName || '平台'}`" />
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>发布时间</dt><dd>{{ detail.createdAt || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>阅读次数</dt><dd>{{ detail.viewCount || 0 }}</dd></div>
          <div class="wb-detail__item"><dt>作者</dt><dd>{{ detail.authorName || '平台' }}</dd></div>
        </div>
        <div class="wb-section"><h3>正文内容</h3><div class="wb-rich" v-html="detail.content || detail.summary || '暂无内容'"></div></div>
      </template>
      <EmptyState v-else title="知识不存在" />
    </div>
  </PublicShell>
</template>
