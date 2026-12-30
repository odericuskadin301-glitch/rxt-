<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import { bankApi, commonApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const info = ref({})
const form = reactive({ logoFileId: '', contactName: '', contactPhone: '', address: '', introduction: '' })
const saving = ref(false)
onMounted(async () => {
  try { const b = await bankApi.profile(); info.value = b || {}; Object.assign(form, { logoFileId: b?.logoFileId || '', contactName: b?.contactName || '', contactPhone: b?.contactPhone || '', address: b?.address || '', introduction: b?.introduction || '' }) } catch (e) { toast(e.message || '资料加载失败', 'error') }
})
async function upload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  try { const r = await commonApi.upload(file, 'avatar'); form.logoFileId = r?.fileId || r?.id || ''; toast('标识已上传', 'success') } catch (err) { toast(err.message, 'error') }
}
async function save() {
  saving.value = true
  try { await bankApi.updateProfile({ ...form }); toast('银行资料已保存', 'success') } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}
</script>

<template>
  <div>
    <PageHead eyebrow="BANK PROFILE" title="银行资料" desc="维护对外展示的联系信息。">
      <template #actions><span class="wb-tag-soft">{{ info.name || '银行用户' }}</span></template>
    </PageHead>
    <div class="wb-section">
      <div class="wb-form">
        <label>联系人<input v-model="form.contactName" class="ba-input" /></label>
        <label>联系电话<input v-model="form.contactPhone" class="ba-input" /></label>
        <label>联系地址<input v-model="form.address" class="ba-input" /></label>
        <label>银行标识<input class="ba-input" type="file" accept="image/*" @change="upload" /></label>
        <label class="full">银行简介<textarea v-model="form.introduction" class="ba-input" /></label>
      </div>
      <div style="margin-top:20px"><button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存资料' }}</button></div>
    </div>
  </div>
</template>
