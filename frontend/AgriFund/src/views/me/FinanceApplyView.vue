<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import { bankApi, financeApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const banks = ref([])
const products = ref([])
const uploading = ref(false)
const saving = ref(false)
const form = reactive({ bankId: String(route.query.bankId || ''), productId: String(route.query.productId || ''), amount: null, term: null, purpose: '', submit: false })
const materials = ref([])
const MATERIAL_TYPES = [
  { code: 'ID_CARD', name: '身份证' }, { code: 'LAND_CONTRACT', name: '土地/经营合同' },
  { code: 'INCOME_PROOF', name: '收入证明' }, { code: 'BANK_FLOW', name: '银行流水' },
  { code: 'OTHER', name: '其他材料' },
]

async function loadBanks() {
  try { banks.value = (await bankApi.list()) || [] } catch (e) { toast(e.message || '银行列表加载失败', 'error') }
}
watch(() => form.bankId, async (id) => {
  products.value = []
  if (!id) return
  try { products.value = (await bankApi.products(id)) || [] } catch (e) { toast(e.message, 'error') }
})
async function upload(e, type) {
  const file = e.target.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const f = await commonApi.upload(file, 'finance')
    materials.value.push({ materialType: type, fileId: f?.fileId || f?.id, fileName: f?.fileName || file.name })
    toast('材料已上传', 'success')
  } catch (err) { toast(err.message || '上传失败', 'error') } finally { uploading.value = false }
}
async function save(submit) {
  if (!form.bankId || !form.productId) return toast('请选择银行与融资产品', 'error')
  const product = products.value.find((p) => String(p.id) === String(form.productId))
  if (product) {
    if (form.amount < Number(product.minAmount) || form.amount > Number(product.maxAmount)) {
      return toast(`申请金额需在 ${product.minAmount} – ${product.maxAmount} 之间`, 'error')
    }
    if (form.term < Number(product.minTerm) || form.term > Number(product.maxTerm)) {
      return toast(`申请期限需在 ${product.minTerm} – ${product.maxTerm} 个月之间`, 'error')
    }
  }
  if (submit) {
    const required = product?.requiredMaterials || ['ID_CARD']
    const provided = new Set(materials.value.map((m) => m.materialType))
    const missing = required.filter((t) => !provided.has(t))
    if (missing.length) return toast(`请上传必备材料：${missing.join('、')}`, 'error')
  }
  saving.value = true
  try {
    const created = await financeApi.create({
      bankId: form.bankId, productId: form.productId, amount: Number(form.amount), term: Number(form.term),
      purpose: form.purpose, submit,
      materialFileIds: materials.value.map(({ materialType, fileId }) => ({ materialType, fileId })),
    })
    toast(submit ? '申请已提交审核' : '草稿已保存', 'success')
    router.push(submit ? `/me/finances/${created?.id || ''}` : '/me/finances')
  } catch (e) { toast(e.message || '提交失败', 'error') } finally { saving.value = false }
}
onMounted(loadBanks)
</script>

<template>
  <div>
    <PageHead eyebrow="FINANCE APPLICATION" title="提交融资申请" desc="选择银行产品，填写申请信息并上传必备材料。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="router.back()">返回</button></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label>贷款银行<select v-model="form.bankId" class="ba-input"><option value="">请选择银行</option><option v-for="b in banks" :key="b.id" :value="b.id">{{ b.name }}</option></select></label>
        <label>融资产品<select v-model="form.productId" class="ba-input"><option value="">请选择产品</option><option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}（{{ p.interestRate }}%）</option></select></label>
        <label>申请金额（元）<input v-model.number="form.amount" class="ba-input" type="number" min="0" /></label>
        <label>申请期限（月）<input v-model.number="form.term" class="ba-input" type="number" min="1" /></label>
        <label class="full">资金用途<textarea v-model="form.purpose" class="ba-input" placeholder="请说明资金用途与还款来源" /></label>
      </div>
    </div>
    <div class="wb-section">
      <h3>申请材料</h3>
      <div v-if="products.length && products[0]?.requiredMaterials?.length" class="ba-help">本产品需提供：{{ products[0].requiredMaterials.map((c) => MATERIAL_TYPES.find((t) => t.code === c)?.name || c).join('、') }}</div>
      <div v-for="m in MATERIAL_TYPES" :key="m.code" class="wb-toolbar" style="margin-bottom: 8px">
        <strong style="min-width: 110px">{{ m.name }}</strong>
        <input class="ba-input" type="file" :aria-label="`上传${m.name}`" @change="upload($event, m.code)" />
        <span class="ba-help">{{ materials.filter((x) => x.materialType === m.code).length }} 份</span>
      </div>
      <ul v-if="materials.length" class="wb-rich" style="margin-top: 10px">
        <li v-for="(m, i) in materials" :key="i">· {{ MATERIAL_TYPES.find((t) => t.code === m.materialType)?.name || m.materialType }}：{{ m.fileName }}
          <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="materials.splice(i, 1)">移除</button>
        </li>
      </ul>
    </div>
    <div style="display:flex;gap:12px;flex-wrap:wrap">
      <button class="ba-button ba-button--secondary" type="button" :disabled="saving || uploading" @click="save(false)">保存草稿</button>
      <button class="ba-button ba-button--accent" type="button" :disabled="saving || uploading" @click="save(true)">{{ saving ? '提交中…' : '提交审核' }}</button>
    </div>
  </div>
</template>
