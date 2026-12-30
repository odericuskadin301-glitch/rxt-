<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PublicShell from '@/components/PublicShell.vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { bankApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const banks = ref([])
const detail = ref(null)
const products = ref([])
const keyword = ref('')

async function loadBanks() {
  try {
    const data = await bankApi.list(keyword.value ? { keyword: keyword.value } : {})
    banks.value = Array.isArray(data) ? data : []
  } catch (e) {
    toast(e.message || '银行列表加载失败', 'error')
    banks.value = []
  }
}

watch(
  () => route.params.id,
  async (id) => {
    detail.value = null
    products.value = []
    if (!id) return
    try {
      detail.value = await bankApi.detail(id)
      const p = await bankApi.products(id)
      products.value = Array.isArray(p) ? p : []
    } catch (e) {
      toast(e.message || '银行不存在', 'error')
    }
  },
  { immediate: true },
)

loadBanks()
</script>

<template>
  <PublicShell>
    <div v-if="!route.params.id" class="wb-page">
      <PageHead eyebrow="FINANCE PARTNERS" title="合作银行与融资产品" desc="多家银行惠农信贷产品在线比选，智能匹配最合适的融资方案。" />
      <div class="wb-toolbar">
        <div class="wb-toolbar__filters">
          <input v-model="keyword" class="ba-input" type="search" placeholder="搜索银行名称" aria-label="搜索银行" @keyup.enter="loadBanks" />
          <button class="ba-button ba-button--sm" type="button" @click="loadBanks">搜索</button>
        </div>
      </div>
      <EmptyState v-if="!banks.length" desc="暂无合作银行数据。" />
      <div v-else class="wb-cards">
        <article v-for="b in banks" :key="b.id" class="wb-article">
          <div class="wb-article__meta"><span class="wb-tag-soft">{{ b.productCount || 0 }} 款产品</span><span class="wb-status wb-status--success">{{ b.status === 1 ? '合作中' : '已停用' }}</span></div>
          <h3>{{ b.name }}</h3>
          <p>{{ b.introduction || '专注服务农户与新型农业经营主体。' }}</p>
          <div class="wb-article__meta"><span>{{ b.address || '—' }}</span><span>{{ b.contactName || '' }} {{ b.contactPhone || '' }}</span></div>
          <div class="wb-article__foot">
            <span class="wb-table__sub">{{ b.creditCode || '' }}</span>
            <button class="ba-button ba-button--sm" type="button" @click="router.push(`/banks/${b.id}`)">查看产品</button>
          </div>
        </article>
      </div>
    </div>

    <div v-else class="wb-page">
      <button class="wb-back" type="button" @click="router.push('/banks')">← 返回银行列表</button>
      <template v-if="detail">
        <PageHead :title="detail.name" :desc="detail.introduction || '惠农信贷服务'">
          <template #actions>
            <router-link class="ba-button" :to="{ path: '/me/finances/apply', query: { bankId: detail.id } }">申请融资</router-link>
          </template>
        </PageHead>
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>统一社会信用代码</dt><dd>{{ detail.creditCode || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>联系人</dt><dd>{{ detail.contactName || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>联系电话</dt><dd>{{ detail.contactPhone || '—' }}</dd></div>
          <div class="wb-detail__item"><dt>地址</dt><dd>{{ detail.address || '—' }}</dd></div>
        </div>
        <div class="wb-section">
          <h3>融资产品（{{ products.length }}）</h3>
          <EmptyState v-if="!products.length" desc="该银行暂未上架融资产品。" />
          <div v-else class="wb-cards">
            <article v-for="p in products" :key="p.id" class="wb-article">
              <h3>{{ p.name }}</h3>
              <div class="wb-article__meta">
                <span>额度 ¥{{ p.minAmount }} – {{ p.maxAmount }}</span>
                <span>期限 {{ p.minTerm }} – {{ p.maxTerm }} 月</span>
                <span>利率 {{ p.interestRate }}%</span>
                <span>担保 {{ p.guaranteeType || '—' }}</span>
              </div>
              <p>所需材料：{{ (p.requiredMaterials || []).join('、') || '详询银行' }}</p>
              <div class="wb-article__foot">
                <span class="wb-price">{{ p.interestRate }}<small> % 年化起</small></span>
                <router-link class="ba-button ba-button--sm" :to="{ path: '/me/finances/apply', query: { bankId: detail.id, productId: p.id } }">立即申请</router-link>
              </div>
            </article>
          </div>
        </div>
      </template>
      <EmptyState v-else title="银行不存在" />
    </div>
  </PublicShell>
</template>
