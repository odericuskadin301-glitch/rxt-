<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import { knowledgeApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const categories = ref([])
const saving = ref(false)
const form = reactive({ title: '', categoryId: '', summary: '', content: '', coverFileId: '', submit: false })

onMounted(async () => {
  try {
    const [cats, k] = await Promise.all([
      knowledgeApi.categories(),
      id ? knowledgeApi.detail(id) : Promise.resolve(null),
    ])
    categories.value = Array.isArray(cats) ? cats : []
    if (k) Object.assign(form, { title: k.title || '', categoryId: k.categoryId || '', summary: k.summary || '', content: k.content || '', coverFileId: k.coverFileId || '', submit: false })
  } catch (e) { toast(e.message || '加载失败', 'error') }
})

async function upload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  try { const r = await commonApi.upload(file, 'knowledge'); form.coverFileId = r?.fileId || r?.id || ''; toast('封面已上传', 'success') } catch (err) { toast(err.message, 'error') }
}
async function save(submit) {
  const title = form.title.trim()
  if (title.length < 5 || title.length > 60) return toast('标题长度需为 5–60 字', 'error')
  if (form.summary.trim().length < 20 || form.summary.trim().length > 200) {
    return toast('摘要长度需为 20–200 字', 'error')
  }
  if (!form.content.trim()) return toast('请填写正文', 'error')
  saving.value = true
  try {
    const payload = { ...form, title, summary: form.summary.trim(), submit }
    if (id) await knowledgeApi.update(id, payload)
    else await knowledgeApi.create(payload)
    toast(submit ? '已提交审核' : '草稿已保存', 'success')
    router.push('/expert/knowledge')
  } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}
</script>

<template>
  <div>
    <PageHead :title="id ? '修改知识' : '发布知识'" eyebrow="KNOWLEDGE EDITOR" desc="分享你的种植技术与政策解读。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="router.back()">返回</button></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label class="full">标题<input v-model="form.title" class="ba-input" placeholder="例如：水稻拔节期水肥管理要点" /></label>
        <label>分类<select v-model="form.categoryId" class="ba-input"><option value="">未分类</option><option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option></select></label>
        <label>封面图<input class="ba-input" type="file" accept="image/*" @change="upload" /></label>
        <label class="full">摘要<textarea v-model="form.summary" class="ba-input" placeholder="用一两句话概括文章内容" /></label>
        <label class="full">正文（支持 HTML）<textarea v-model="form.content" class="ba-input" style="min-height: 260px" placeholder="在这里编写知识正文" /></label>
      </div>
      <div style="display:flex;gap:12px;margin-top:20px;flex-wrap:wrap">
        <button class="ba-button ba-button--secondary" type="button" :disabled="saving" @click="save(false)">保存草稿</button>
        <button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save(true)">提交审核</button>
      </div>
    </div>
  </div>
</template>
