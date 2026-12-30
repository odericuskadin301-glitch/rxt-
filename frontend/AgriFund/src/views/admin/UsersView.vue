<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { adminApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const keyword = ref('')
const role = ref('')
const status = ref('')
const editOpen = ref(false)
const current = ref(null)
const form = reactive({ nickname: '', realName: '', phone: '', email: '', role: 'USER', userType: 'FARMER' })
const statusForm = reactive({ status: 1, remark: '' })
const pwForm = reactive({ newPassword: '' })
const statusOpen = ref(false)
const pwOpen = ref(false)

const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.keyword = keyword.value
  if (role.value) params.role = role.value
  if (status.value !== '') params.status = Number(status.value)
  return adminApi.users(params)
})
function search() { list.search({ keyword: keyword.value, role: role.value || undefined, status: status.value === '' ? undefined : Number(status.value) }) }
async function edit(u) {
  current.value = u
  Object.assign(form, { nickname: u.nickname || '', realName: u.realName || '', phone: u.phone || '', email: u.email || '', role: u.role || 'USER', userType: u.userType || 'FARMER' })
  editOpen.value = true
}
async function save() {
  try { await adminApi.updateUser(current.value.id, { ...form }); toast('用户已更新', 'success'); editOpen.value = false; list.load() } catch (e) { toast(e.message, 'error') }
}
function openStatus(u) { current.value = u; statusForm.status = u.status === 1 ? 0 : 1; statusForm.remark = ''; statusOpen.value = true }
async function saveStatus() {
  try { await adminApi.userStatus(current.value.id, { ...statusForm }); toast('状态已更新', 'success'); statusOpen.value = false; list.load() } catch (e) { toast(e.message, 'error') }
}
function openPw(u) { current.value = u; pwForm.newPassword = ''; pwOpen.value = true }
async function resetPw() {
  try { await adminApi.resetPassword(current.value.id, { ...pwForm }); toast('密码已重置', 'success'); pwOpen.value = false } catch (e) { toast(e.message, 'error') }
}
async function remove(u) {
  if (!window.confirm(`确定删除用户「${u.username}」？`)) return
  try { await adminApi.removeUser(u.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="USER MANAGEMENT" title="用户管理" desc="查看与维护平台用户账号。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索用户名 / 手机号" aria-label="搜索用户" @keyup.enter="search" />
      <select v-model="role" class="ba-input" aria-label="角色" @change="search"><option value="">全部角色</option><option value="USER">普通用户</option><option value="EXPERT">专家</option><option value="BANK">银行</option><option value="ADMIN">管理员</option></select>
      <select v-model="status" class="ba-input" aria-label="状态" @change="search"><option value="">全部状态</option><option value="1">正常</option><option value="0">停用</option></select>
      <button class="ba-button ba-button--sm" type="button" @click="search">筛选</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无用户。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>用户名</th><th>昵称</th><th>角色</th><th>身份</th><th>手机号</th><th>状态</th><th>注册时间</th><th>操作</th></tr></thead>
      <tbody><tr v-for="u in list.rows.value" :key="u.id"><td class="wb-table__strong">{{ u.username }}</td><td>{{ u.nickname || '—' }}</td><td>{{ u.role }}</td><td>{{ u.userType }}</td><td class="num">{{ u.phone }}</td>
        <td><StatusBadge type="enabled" :value="u.status" /></td><td class="num">{{ u.createdAt }}</td>
        <td><div class="wb-actions">
          <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="edit(u)">编辑</button>
          <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="openStatus(u)">{{ u.status === 1 ? '停用' : '启用' }}</button>
          <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="openPw(u)">重置密码</button>
          <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(u)">删除</button>
        </div></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="editOpen" title="编辑用户">
      <div class="wb-form">
        <label>昵称<input v-model="form.nickname" class="ba-input" /></label>
        <label>真实姓名<input v-model="form.realName" class="ba-input" /></label>
        <label>手机号<input v-model="form.phone" class="ba-input" /></label>
        <label>邮箱<input v-model="form.email" class="ba-input" /></label>
        <label>角色<select v-model="form.role" class="ba-input"><option v-for="r in ['USER','EXPERT','BANK','ADMIN']" :key="r" :value="r">{{ r }}</option></select></label>
        <label>用户身份<select v-model="form.userType" class="ba-input"><option v-for="t in ['FARMER','BUYER','CONSUMER']" :key="t" :value="t">{{ t }}</option></select></label>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="editOpen = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="save">保存</button></template>
    </ModalDialog>
    <ModalDialog v-model:open="statusOpen" title="调整用户状态">
      <div class="wb-form">
        <label>状态<select v-model.number="statusForm.status" class="ba-input"><option :value="1">正常</option><option :value="0">停用</option></select></label>
        <label class="full">备注<textarea v-model="statusForm.remark" class="ba-input" /></label>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="statusOpen = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="saveStatus">确认</button></template>
    </ModalDialog>
    <ModalDialog v-model:open="pwOpen" title="重置密码">
      <label class="ba-field">新密码<input v-model="pwForm.newPassword" class="ba-input" type="password" /></label>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="pwOpen = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="resetPw">确认重置</button></template>
    </ModalDialog>
  </div>
</template>
