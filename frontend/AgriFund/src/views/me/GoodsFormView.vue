<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import { goodsApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const categories = ref([])
const files = ref([])
const coverFileId = ref('')
const saving = ref(false)
const form = reactive({ title: '', categoryId: '', price: null, unit: '', stock: null, origin: '', description: '', attributes: '', submit: false })

function flatten(nodes, depth = 0, out = []) {
  nodes.forEach((n) => {
    out.push({ id: n.id, name: `${'　'.repeat(depth)}${n.name}` })
    flatten(n.children || [], depth + 1, out)
  })
  return out
}

async function upload(e, multi) {
  const list = Array.from(e.target.files || [])
  if (!list.length) return
  try {
    const uploaded = await Promise.all(list.map((f) => commonApi.upload(f, 'goods')))
    const ids = uploaded.map((u) => u?.fileId || u?.id).filter(Boolean)
    if (multi) files.value = [...files.value, ...ids]
    else coverFileId.value = ids[0] || ''
    toast('图片上传成功', 'success')
  } catch (err) { toast(err.message || '上传失败', 'error') }
}

async function load() {
  try {
    const [cats, g] = await Promise.all([
      commonApi.categories({ onlyEnabled: true }),
      id ? goodsApi.detail(id) : Promise.resolve(null),
    ])
    categories.value = flatten(Array.isArray(cats) ? cats : [])
    if (g) {
      Object.assign(form, {
        title: g.title || '', categoryId: g.categoryId || '', price: g.price, unit: g.unit || '',
        stock: g.stock, origin: g.origin || '', description: g.description || '',
        attributes: g.attributes ? JSON.stringify(g.attributes) : '', submit: false,
      })
      coverFileId.value = g.coverFileId || ''
      files.value = g.imageFileIds || []
    }
  } catch (e) { toast(e.message || '数据加载失败', 'error') }
}

async function save(submit) {
  const title = form.title.trim()
  if (title.length < 5 || title.length > 50) return toast('标题长度需为 5–50 字', 'error')
  if (!coverFileId.value) return toast('请上传封面图', 'error')
  if (form.description.trim().length < 10 || form.description.trim().length > 2000) {
    return toast('商品描述长度需为 10–2000 字', 'error')
  }
  saving.value = true
  try {
    let attributes = null
    if (form.attributes.trim()) { try { attributes = JSON.parse(form.attributes) } catch { return toast('属性 JSON 格式不正确', 'error') } }
    const payload = {
      title, categoryId: form.categoryId || undefined, price: Number(form.price),
      unit: form.unit, stock: Number(form.stock), origin: form.origin, description: form.description,
      coverFileId: coverFileId.value || undefined, imageFileIds: files.value, attributes, submit,
    }
    if (id) await goodsApi.update(id, payload)
    else await goodsApi.create(payload)
    toast(submit ? '已提交审核' : '已保存草稿', 'success')
    router.push('/me/goods')
  } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}

onMounted(load)
</script>

<template>
  <div>
    <PageHead :eyebrow="id ? 'EDIT SUPPLY' : 'NEW SUPPLY'" :title="id ? '修改货源' : '发布货源'" desc="填写货源信息，提交后由平台审核上架。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="router.back()">返回</button></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label class="full">货源标题<input v-model="form.title" class="ba-input" placeholder="例如：赣南脐橙 · 精选果" /></label>
        <label>商品分类
          <select v-model="form.categoryId" class="ba-input"><option value="">未分类</option><option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        </label>
        <label>产地<input v-model="form.origin" class="ba-input" placeholder="例如：江西赣州" /></label>
        <label>价格（元）<input v-model.number="form.price" class="ba-input" type="number" min="0" step="0.01" /></label>
        <label>库存数量<input v-model.number="form.stock" class="ba-input" type="number" min="0" /></label>
        <label>计价单位<input v-model="form.unit" class="ba-input" placeholder="箱 / 袋 / 斤" /></label>
        <label class="full">货源描述<textarea v-model="form.description" class="ba-input" placeholder="介绍产品特点、规格与供应能力" /></label>
        <label>封面图
          <input class="ba-input" type="file" accept="image/*" @change="upload($event, false)" />
          <span class="wb-form-help">已选择：{{ coverFileId || '无' }}</span>
        </label>
        <label>详情图片（可多选）
          <input class="ba-input" type="file" accept="image/*" multiple @change="upload($event, true)" />
          <span class="wb-form-help">已上传 {{ files.length }} 张</span>
        </label>
        <label class="full">扩展属性（JSON，选填）<textarea v-model="form.attributes" class="ba-input" placeholder='例如：{"甜度":"13°"}' /></label>
      </div>
      <div style="display: flex; gap: 12px; margin-top: 20px; flex-wrap: wrap">
        <button class="ba-button ba-button--secondary" type="button" :disabled="saving" @click="save(false)">保存草稿</button>
        <button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save(true)">{{ saving ? '提交中…' : '提交审核' }}</button>
      </div>
    </div>
  </div>
</template>
