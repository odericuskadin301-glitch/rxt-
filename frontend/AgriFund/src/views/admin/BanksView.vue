<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { adminApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const keyword = ref('')
const open = ref(false)
const editing = ref(null)
const form = reactive({ name: '', creditCode: '', contactName: '', contactPhone: '', username: '', password: '', phone: '', status: 1 })
const list = useList((p) => ({ ...p, ...(keyword.value ? { keyword: keyword.value } : {}) }))
function add() {
  editing.value = null
  Object.assign(form, { name: '', creditCode: '', contactName: '', contactPhone: '', username: '', password: '', phone: '', status: 1 })
  open.value = true
}
function edit(b) {
  editing.value = b.id
  Object.assign(form, { name: b.name || '', creditCode: b.creditCode || '', contactName: b.contactName || '', contactPhone: b.contactPhone || '', username: b.username || '', password: '', phone: b.phone || '', status: b.status ?? 1 })
  open.value = true
}
async function save() {
  try {
    if (editing.value) await adminApi.updateBank(editing.value, { name: form.name, contactName: form.contactName, contactPhone: form.contactPhone, status: form.status })
    else await adminApi.createBank({ ...form })
    toast('银行账号已保存', 'success'); open.value = false; list.load()
  } catch (e) { toast(e.message, 'error') }
}
async function remove(b) {
  if (!window.confirm(`确定停用/删除银行「${b.name}」？`)) return
  try { await adminApi.removeBank(b.id); toast('已处理', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="BANK ACCOUNTS" title="银行账号" desc="管理平台合作银行及其登录账号。">
      <template #actions><button class="ba-button" type="button" @click="add">新增银行</button></template>
    </PageHead>
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <input v-model="keyword" class="ba-input" type="search" placeholder="搜索银行名称" aria-label="搜索银行" @keyup.enter="list.search({ keyword })" />
      <button class="ba-button ba-button--sm" type="button" @click="list.search({ keyword })">搜索</button>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无银行账号。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>银行名称</th><th>信用代码</th><th>联系人</th><th>联系电话</th><th>账号</th><th>状态</th><th>操作</th></tr></thead>
      <tbody><tr v-for="b in list.rows.value" :key="b.id"><td class="wb-table__strong">{{ b.name }}</td><td class="num">{{ b.creditCode }}</td><td>{{ b.contactName || '—' }}</td><td class="num">{{ b.contactPhone }}</td><td class="num">{{ b.username || '—' }}</td>
        <td><StatusBadge type="enabled" :value="b.status" /></td>
        <td><div class="wb-actions"><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="edit(b)">编辑</button><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(b)">删除</button></div></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" :title="editing ? '编辑银行' : '新增银行'">
      <div class="wb-form">
        <label>银行名称<input v-model="form.name" class="ba-input" /></label>
        <label>统一社会信用代码<input v-model="form.creditCode" class="ba-input" /></label>
        <label>联系人<input v-model="form.contactName" class="ba-input" /></label>
        <label>联系电话<input v-model="form.contactPhone" class="ba-input" /></label>
        <template v-if="!editing">
          <label>登录账号<input v-model="form.username" class="ba-input" /></label>
          <label>初始密码<input v-model="form.password" class="ba-input" type="password" /></label>
          <label>手机号<input v-model="form.phone" class="ba-input" /></label>
        </template>
        <label v-else>状态<select v-model.number="form.status" class="ba-input"><option :value="1">正常</option><option :value="0">停用</option></select></label>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="save">保存</button></template>
    </ModalDialog>
  </div>
</template>
