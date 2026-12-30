<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { userApi } from '@/api/resources'
import authState, { setAuth } from '@/store/auth'
import { toast } from '@/composables/useToast'

const form = reactive({ nickname: '', realName: '', gender: 0, email: '', phone: '', userType: '', avatarFileId: '' })
const userInfo = ref({})
const pwOpen = ref(false)
const pw = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const saving = ref(false)

const GENDERS = [{ value: 0, label: '未设置' }, { value: 1, label: '男' }, { value: 2, label: '女' }]
const TYPES = [{ value: 'FARMER', label: '农户' }, { value: 'BUYER', label: '采购方' }, { value: 'CONSUMER', label: '普通买家' }]

async function load() {
  try {
    const u = await userApi.me()
    userInfo.value = u || {}
    Object.assign(form, {
      nickname: u?.nickname || '', realName: u?.realName || '', gender: u?.gender ?? 0,
      email: u?.email || '', phone: u?.phone || '', userType: u?.userType || '', avatarFileId: u?.avatarFileId || '',
    })
  } catch (e) {
    toast(e.message || '资料加载失败', 'error')
  }
}

async function save() {
  saving.value = true
  try {
    const u = await userApi.updateMe({ ...form })
    userInfo.value = u || userInfo.value
    setAuth({ accessToken: authState.accessToken, refreshToken: authState.refreshToken, userInfo: { ...authState.userInfo, ...u } })
    toast('资料已保存', 'success')
  } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}

async function onAvatar(e) {
  const file = e.target.files?.[0]
  if (!file) return
  try {
    const f = await userApi.uploadAvatar(file)
    form.avatarFileId = f?.fileId || f?.id || ''
    await save()
    toast('头像已更新', 'success')
  } catch (err) { toast(err.message || '头像上传失败', 'error') }
}

async function changePw() {
  if (pw.newPassword !== pw.confirmPassword) return toast('两次输入的密码不一致', 'error')
  try {
    await userApi.changePassword({ ...pw })
    pwOpen.value = false
    Object.assign(pw, { oldPassword: '', newPassword: '', confirmPassword: '' })
    toast('密码已修改', 'success')
  } catch (e) { toast(e.message || '修改失败', 'error') }
}

onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="ACCOUNT" title="个人资料" desc="维护你的基础信息与登录密码。">
      <template #actions><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="pwOpen = true">修改密码</button></template>
    </PageHead>

    <div class="wb-section">
      <h3>头像</h3>
      <div style="display: flex; align-items: center; gap: 18px; flex-wrap: wrap">
        <div class="wb-cover" style="width: 84px; height: 84px; font-size: 2rem">
          <img v-if="userInfo.avatarUrl" :src="userInfo.avatarUrl" alt="头像" />
          <span v-else>{{ (form.nickname || 'A').slice(0, 1) }}</span>
        </div>
        <label class="ba-button ba-button--secondary ba-button--sm">
          上传新头像
          <input type="file" accept="image/*" hidden @change="onAvatar" />
        </label>
        <span class="ba-help">支持 JPG / PNG，单张不超过 10MB。</span>
      </div>
    </div>

    <div class="wb-section">
      <h3>基本信息</h3>
      <div class="wb-form">
        <label>用户昵称<input v-model="form.nickname" class="ba-input" /></label>
        <label>真实姓名<input v-model="form.realName" class="ba-input" /></label>
        <label>性别<select v-model="form.gender" class="ba-input"><option v-for="g in GENDERS" :key="g.value" :value="g.value">{{ g.label }}</option></select></label>
        <label>手机号<input v-model="form.phone" class="ba-input" /></label>
        <label>电子邮箱<input v-model="form.email" class="ba-input" type="email" /></label>
        <label>用户身份<select v-model="form.userType" class="ba-input"><option v-for="t in TYPES" :key="t.value" :value="t.value">{{ t.label }}</option></select></label>
      </div>
      <div style="margin-top: 18px"><button class="ba-button" type="button" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存资料' }}</button></div>
    </div>

    <div class="wb-section">
      <h3>账号信息</h3>
      <div class="wb-detail">
        <div class="wb-detail__item"><dt>登录账号</dt><dd>{{ userInfo.username || '—' }}</dd></div>
        <div class="wb-detail__item"><dt>角色</dt><dd>{{ userInfo.role || 'USER' }}</dd></div>
        <div class="wb-detail__item"><dt>注册时间</dt><dd>{{ userInfo.createdAt || '—' }}</dd></div>
      </div>
    </div>

    <ModalDialog v-model:open="pwOpen" title="修改密码">
      <div class="wb-form">
        <label class="full">当前密码<input v-model="pw.oldPassword" class="ba-input" type="password" /></label>
        <label>新密码<input v-model="pw.newPassword" class="ba-input" type="password" /></label>
        <label>确认新密码<input v-model="pw.confirmPassword" class="ba-input" type="password" /></label>
      </div>
      <p class="ba-help">新密码需 8–20 位，并包含字母与数字。</p>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="pwOpen = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="changePw">确认修改</button>
      </template>
    </ModalDialog>
  </div>
</template>
