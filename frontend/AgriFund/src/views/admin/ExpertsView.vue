<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { adminApi, expertApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const fields = ref([])
const keyword = ref('')
const open = ref(false)
const editing = ref(null)
const form = reactive({ username: '', password: '', phone: '', name: '', fieldCode: '', title: '', organization: '', introduction: '', status: 1 })
const list = useList((p) => {
  const params = { ...p }
  if (keyword.value) params.fieldCode = keyword.value
  return adminApi.experts(params)
})
function add() {
  editing.value = null
  Object.assign(form, { username: '', password: '', phone: '', name: '', fieldCode: '', title: '', organization: '', introduction: '', status: 1 })
  open.value = true
}
function edit(e) {
  editing.value = e.id
  Object.assign(form, { username: e.username || '', password: '', phone: e.phone || '', name: e.name || '', fieldCode: e.fieldCode || '', title: e.title || '', organization: e.organization || '', introduction: e.introduction || '', status: e.status ?? 1 })
  open.value = true
}
async function save() {
  try {
    if (editing.value) await adminApi.updateExpert(editing.value, { status: form.status, name: form.name, fieldCode: form.fieldCode, title: form.title, organization: form.organization })
    else await adminApi.createExpert({ ...form })
    toast('专家账号已保存', 'success'); open.value = false; list.load()
  } catch (e) { toast(e.message, 'error') }
}
async function remove(e) {
  if (!window.confirm(`确定删除专家「${e.name}」？`)) return
  try { await adminApi.removeExpert(e.id); toast('已删除', 'success'); list.load() } catch (err) { toast(err.message, 'error') }
}
expertApi.fields().then((d) => { fields.value = Array.isArray(d) ? d : [] }).catch(() => {})
</script>

<template>
  <div>
    <PageHead eyebrow="EXPERT ACCOUNTS" title="专家账号" desc="创建与维护平台农业专家账号。">
      <template #actions><button class="ba-button" type="button" @click="add">新增专家</button></template>
    </PageHead>
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <select v-model="keyword" class="ba-input" aria-label="领域筛选" @change="list.search({ fieldCode: keyword || undefined })"><option value="">全部领域</option><option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option></select>
    </div></div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无专家账号。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>姓名</th><th>领域</th><th>职称</th><th>单位</th><th>账号</th><th>状态</th><th>操作</th></tr></thead>
      <tbody><tr v-for="e in list.rows.value" :key="e.id"><td class="wb-table__strong">{{ e.name }}</td><td>{{ e.fieldName || e.fieldCode }}</td><td>{{ e.title || '—' }}</td><td>{{ e.organization || '—' }}</td><td class="num">{{ e.username || '—' }}</td>
        <td><StatusBadge type="enabled" :value="e.status" /></td>
        <td><div class="wb-actions"><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="edit(e)">编辑</button><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(e)">删除</button></div></td></tr></tbody></table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" :title="editing ? '编辑专家' : '新增专家'">
      <div class="wb-form">
        <label>姓名<input v-model="form.name" class="ba-input" /></label>
        <label>专业领域<select v-model="form.fieldCode" class="ba-input"><option v-for="f in fields" :key="f.code" :value="f.code">{{ f.name }}</option></select></label>
        <label>职称<input v-model="form.title" class="ba-input" /></label>
        <label>所在单位<input v-model="form.organization" class="ba-input" /></label>
        <template v-if="!editing">
          <label>登录账号<input v-model="form.username" class="ba-input" /></label>
          <label>初始密码<input v-model="form.password" class="ba-input" type="password" /></label>
          <label>手机号<input v-model="form.phone" class="ba-input" /></label>
        </template>
        <label v-else>状态<select v-model.number="form.status" class="ba-input"><option :value="1">正常</option><option :value="0">停用</option></select></label>
        <label class="full">简介<textarea v-model="form.introduction" class="ba-input" /></label>
      </div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button><button class="ba-button ba-button--accent" type="button" @click="save">保存</button></template>
    </ModalDialog>
  </div>
</template>
