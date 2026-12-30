<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import { demandApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const categories = ref([])
const saving = ref(false)
const form = reactive({
  title: '', categoryId: '', quantity: null, unit: '', expectPrice: null,
  deliveryDate: '', province: '', city: '', description: '', contactName: '', contactPhone: '',
})

onMounted(async () => {
  try {
    const [cats, d] = await Promise.all([
      commonApi.categories({ onlyEnabled: true }),
      id ? demandApi.detail(id) : Promise.resolve(null),
    ])
    categories.value = Array.isArray(cats) ? cats : []
    if (d) Object.assign(form, {
      title: d.title || '', categoryId: d.categoryId || '', quantity: d.quantity, unit: d.unit || '',
      expectPrice: d.expectPrice, deliveryDate: d.deliveryDate || '', province: d.province || '', city: d.city || '',
      description: d.description || '', contactName: d.contactName || '', contactPhone: d.contactPhone || '',
    })
  } catch (e) { toast(e.message || '加载失败', 'error') }
})

async function save() {
  if (!form.title.trim()) return toast('请填写需求标题', 'error')
  saving.value = true
  try {
    const payload = {
      ...form,
      quantity: Number(form.quantity), expectPrice: Number(form.expectPrice),
      deliveryDate: form.deliveryDate || undefined,
    }
    if (id) await demandApi.update(id, payload)
    else await demandApi.create(payload)
    toast('需求已保存，等待平台审核', 'success')
    router.push('/me/demands')
  } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}
</script>

<template>
  <div>
    <PageHead :title="id ? '修改求购需求' : '发布求购需求'" eyebrow="NEW REQUEST" desc="填写采购需求，审核通过后将展示在需求大厅。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="router.back()">返回</button></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label class="full">需求标题<input v-model="form.title" class="ba-input" placeholder="例如：长期收购优质稻谷" /></label>
        <label>商品分类<select v-model="form.categoryId" class="ba-input"><option value="">未分类</option><option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option></select></label>
        <label>需求数量<input v-model.number="form.quantity" class="ba-input" type="number" min="0" /></label>
        <label>计量单位<input v-model="form.unit" class="ba-input" placeholder="吨 / 斤 / 箱" /></label>
        <label>期望单价（元）<input v-model.number="form.expectPrice" class="ba-input" type="number" min="0" step="0.01" /></label>
        <label>交货日期<input v-model="form.deliveryDate" class="ba-input" type="date" /></label>
        <label>省份<input v-model="form.province" class="ba-input" /></label>
        <label>城市<input v-model="form.city" class="ba-input" /></label>
        <label>联系人<input v-model="form.contactName" class="ba-input" /></label>
        <label>联系电话<input v-model="form.contactPhone" class="ba-input" /></label>
        <label class="full">需求说明<textarea v-model="form.description" class="ba-input" placeholder="描述品质要求、交付方式等" /></label>
      </div>
      <div style="margin-top: 20px"><button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save">{{ saving ? '提交中…' : '提交需求' }}</button></div>
    </div>
  </div>
</template>
