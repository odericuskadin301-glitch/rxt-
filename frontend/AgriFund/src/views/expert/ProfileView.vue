<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import { expertApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const form = reactive({ name: '', fieldCode: '', title: '', organization: '', province: '', city: '', introduction: '', serviceModes: [], avatarFileId: '' })
const fields = ref([])
const saving = ref(false)
const MODES = [{ v: 'ONLINE', l: '线上咨询' }, { v: 'OFFLINE', l: '线下指导' }]

onMounted(async () => {
  try {
    const [p, f] = await Promise.all([expertApi.me(), expertApi.fields()])
    fields.value = Array.isArray(f) ? f : []
    Object.assign(form, {
      name: p?.name || '', fieldCode: p?.fieldCode || '', title: p?.title || '', organization: p?.organization || '',
      province: p?.province || '', city: p?.city || '', introduction: p?.introduction || '',
      serviceModes: p?.serviceModes || [], avatarFileId: p?.avatarFileId || '',
    })
  } catch (e) { toast(e.message || '资料加载失败', 'error') }
})

async function upload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  try { const r = await commonApi.upload(file, 'avatar'); form.avatarFileId = r?.fileId || r?.id || ''; toast('头像已上传', 'success') } catch (err) { toast(err.message, 'error') }
}
async function save() {
  saving.value = true
  try { await expertApi.updateMe({ ...form }); toast('专家资料已保存', 'success') } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}
</script>

<template>
  <div>
    <PageHead eyebrow="EXPERT PROFILE" title="专家资料" desc="完善资料后可获得更多咨询与预约机会。" />
    <div class="wb-section">
      <div class="wb-form">
        <label>姓名<input v-model="form.name" class="ba-input" /></label>
        <label>专业领域<select v-model="form.fieldCode" class="ba-input"><option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option></select></label>
        <label>职称<input v-model="form.title" class="ba-input" placeholder="例如：高级农艺师" /></label>
        <label>所在单位<input v-model="form.organization" class="ba-input" /></label>
        <label>省份<input v-model="form.province" class="ba-input" /></label>
        <label>城市<input v-model="form.city" class="ba-input" /></label>
        <label class="full">专家简介<textarea v-model="form.introduction" class="ba-input" placeholder="介绍你的研究方向与服务经验" /></label>
        <label class="full">头像<input class="ba-input" type="file" accept="image/*" @change="upload" /></label>
        <fieldset class="full" style="border:0;padding:0"><legend style="font-weight:700;margin-bottom:8px">服务方式</legend>
          <label v-for="m in MODES" :key="m.v" class="ba-check" style="margin-right: 20px">
            <input v-model="form.serviceModes" type="checkbox" :value="m.v" /><span class="ba-check__box"></span>{{ m.l }}
          </label>
        </fieldset>
      </div>
      <div style="margin-top:20px"><button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存资料' }}</button></div>
    </div>
  </div>
</template>
