<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { financeApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const detail = ref(null)
const progress = ref([])
const materials = ref([])
const matches = ref([])
const uploadOpen = ref(false)
const matType = ref('OTHER')
const file = ref(null)

async function load() {
  try {
    const [d, p, m] = await Promise.allSettled([
      financeApi.detail(id), financeApi.progress(id), financeApi.materials(id),
    ])
    detail.value = d.status === 'fulfilled' ? d.value : null
    progress.value = p.status === 'fulfilled' ? (Array.isArray(p.value) ? p.value : p.value?.list || []) : []
    materials.value = m.status === 'fulfilled' ? (Array.isArray(m.value) ? m.value : m.value?.list || []) : []
    if (detail.value) {
      try { const r = await financeApi.match(id); matches.value = Array.isArray(r) ? r : [] } catch { matches.value = [] }
    }
  } catch (e) { toast(e.message || '加载失败', 'error') }
}
async function uploadMaterial() {
  if (!file.value) return toast('请选择文件', 'error')
  try {
    const f = await commonApi.upload(file.value, 'finance')
    await financeApi.addMaterial(id, { materialType: matType.value, fileId: f?.fileId || f?.id })
    toast('材料已上传', 'success')
    uploadOpen.value = false
    file.value = null
    load()
  } catch (e) { toast(e.message || '上传失败', 'error') }
}
async function removeMaterial(mid) {
  try { await financeApi.removeMaterial(id, mid); toast('已删除', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
async function withdraw() {
  if (!window.confirm('确定撤回该融资申请？')) return
  try { await financeApi.remove(id); toast('已撤回', 'success'); router.push('/me/finances') } catch (e) { toast(e.message, 'error') }
}

const TYPES = [{ code: 'IDENTITY', name: '身份证明' }, { code: 'LAND', name: '经营证明' }, { code: 'INCOME', name: '收入证明' }, { code: 'OTHER', name: '其他材料' }]
const typeName = (c) => TYPES.find((t) => t.code === c)?.name || c
onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="FINANCE DETAIL" :title="detail?.financeNo || '融资详情'" :desc="`申请金额 ¥${detail?.amount || '—'} · ${detail?.term || '—'} 个月`">
      <template #actions>
        <button v-if="detail && [10, 20, 30].includes(detail.financeStatus)" class="ba-button ba-button--secondary ba-button--sm" type="button" @click="withdraw">撤回申请</button>
        <button v-if="detail && [10, 30].includes(detail.financeStatus)" class="ba-button ba-button--sm" type="button" @click="uploadOpen = true">补充材料</button>
      </template>
    </PageHead>

    <EmptyState v-if="!detail" title="申请不存在" />
    <template v-else>
      <div class="wb-detail">
        <div class="wb-detail__item"><dt>当前状态</dt><dd><StatusBadge type="finance" :value="detail.financeStatus" /></dd></div>
        <div class="wb-detail__item"><dt>申请金额</dt><dd class="wb-price">¥ {{ detail.amount }}</dd></div>
        <div class="wb-detail__item"><dt>申请期限</dt><dd>{{ detail.term }} 个月</dd></div>
        <div class="wb-detail__item"><dt>贷款银行</dt><dd>{{ detail.bankName || '—' }}</dd></div>
        <div class="wb-detail__item"><dt>融资产品</dt><dd>{{ detail.productName || '—' }}</dd></div>
        <div class="wb-detail__item"><dt>审核意见</dt><dd>{{ detail.auditRemark || '—' }}</dd></div>
      </div>
      <div class="wb-section"><h3>资金用途</h3><div class="wb-rich">{{ detail.purpose || '未填写' }}</div></div>

      <div class="wb-section">
        <h3>审核进度</h3>
        <ul v-if="progress.length" class="wb-timeline">
          <li v-for="(p, i) in progress" :key="i">
            <strong>{{ p.toStatusName || p.opinion || '状态更新' }}</strong>
            <div>{{ p.opinion || '' }}</div>
            <time>{{ p.operatorName || '' }} {{ p.createdAt || '' }}</time>
          </li>
        </ul>
        <div v-else class="wb-empty__desc">暂无进度记录。</div>
      </div>

      <div class="wb-section">
        <h3>申请材料（{{ materials.length }}）</h3>
        <div v-if="!materials.length" class="wb-empty__desc">暂无材料。</div>
        <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>材料类型</th><th>文件名</th><th>上传时间</th><th>操作</th></tr></thead>
          <tbody><tr v-for="m in materials" :key="m.id"><td>{{ typeName(m.materialType) }}</td><td>{{ m.fileName || m.name }}</td><td class="num">{{ m.uploadedAt }}</td>
            <td><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="removeMaterial(m.id)">删除</button></td></tr></tbody>
        </table></div>
      </div>

      <div v-if="matches.length" class="wb-section">
        <h3>智能匹配结果</h3>
        <div class="wb-cards">
          <article v-for="(m, i) in matches" :key="i" class="wb-article"><h3>{{ m.bankName }}</h3><p>匹配度 {{ m.matchScore }}</p><div class="wb-article__meta"><span v-for="t in m.matchTags || []" :key="t" class="wb-tag-soft">{{ t }}</span></div></article>
        </div>
      </div>
    </template>

    <ModalDialog v-model:open="uploadOpen" title="补充材料">
      <div class="wb-form">
        <label>材料类型<select v-model="matType" class="ba-input"><option v-for="t in TYPES" :key="t.code" :value="t.code">{{ t.name }}</option></select></label>
        <label class="full">选择文件<input class="ba-input" type="file" @change="file = $event.target.files?.[0] || null" /></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="uploadOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="uploadMaterial">上传</button>
      </template>
    </ModalDialog>
  </div>
</template>
