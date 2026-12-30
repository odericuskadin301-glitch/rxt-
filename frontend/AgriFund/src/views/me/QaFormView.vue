<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import { qaApi, expertApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const fields = ref([])
const experts = ref([])
const saving = ref(false)
const form = reactive({ title: '', content: '', fieldCode: '', expertId: '', imageFileIds: [] })

onMounted(async () => {
  try {
    const [f, e] = await Promise.all([expertApi.fields(), expertApi.page({ pageNum: 1, pageSize: 50 })])
    fields.value = Array.isArray(f) ? f : []
    experts.value = e?.list || []
    form.fieldCode = fields.value[0]?.code || ''
  } catch { /* 字典加载失败不阻断表单 */ }
})

async function save() {
  if (!form.title.trim() || !form.content.trim()) return toast('请填写标题和内容', 'error')
  saving.value = true
  try {
    await qaApi.create({ title: form.title.trim(), content: form.content.trim(), fieldCode: form.fieldCode, expertId: form.expertId || undefined })
    toast('问题已提交', 'success')
    router.push('/me/qa')
  } catch (e) { toast(e.message || '提交失败', 'error') } finally { saving.value = false }
}
</script>

<template>
  <div>
    <PageHead eyebrow="ASK EXPERT" title="发起提问" desc="描述你遇到的问题，专家会尽快回复。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="router.back()">返回</button></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label class="full">问题标题<input v-model="form.title" class="ba-input" placeholder="一句话概括你的问题" /></label>
        <label>专业领域<select v-model="form.fieldCode" class="ba-input"><option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option></select></label>
        <label>指定专家<select v-model="form.expertId" class="ba-input"><option value="">不限专家</option><option v-for="e in experts" :key="e.id" :value="e.id">{{ e.name }} · {{ e.fieldName }}</option></select></label>
        <label class="full">问题描述<textarea v-model="form.content" class="ba-input" placeholder="请描述问题细节、发生时间与作物情况" /></label>
      </div>
      <div style="margin-top: 20px"><button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save">{{ saving ? '提交中…' : '提交问题' }}</button></div>
    </div>
  </div>
</template>
