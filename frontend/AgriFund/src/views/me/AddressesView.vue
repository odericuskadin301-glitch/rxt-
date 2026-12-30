<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { userApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const rows = ref([])
const loading = ref(false)
const open = ref(false)
const editing = ref(null)
const form = reactive({ receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: '0' })

async function load() {
  loading.value = true
  try { rows.value = (await userApi.addresses()) || [] } catch (e) { toast(e.message || '地址加载失败', 'error'); rows.value = [] } finally { loading.value = false }
}
function add() {
  editing.value = null
  Object.assign(form, { receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: '0' })
  open.value = true
}
function edit(a) {
  editing.value = a.id
  Object.assign(form, { receiver: a.receiver, phone: a.phone, province: a.province, city: a.city, district: a.district, detail: a.detail, isDefault: String(a.isDefault === '1' || a.isDefault === 1 ? 1 : 0) })
  open.value = true
}
async function save() {
  try {
    if (editing.value) await userApi.updateAddress(editing.value, form)
    else await userApi.addAddress(form)
    toast('地址已保存', 'success')
    open.value = false
    load()
  } catch (e) { toast(e.message || '保存失败', 'error') }
}
async function setDefault(id) {
  try { await userApi.defaultAddress(id); toast('已设为默认地址', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
async function remove(id) {
  if (!window.confirm('确定删除该收货地址？')) return
  try { await userApi.deleteAddress(id); toast('已删除', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="ADDRESS BOOK" title="收货地址" desc="管理下单时使用的收货地址。">
      <template #actions><button class="ba-button" type="button" @click="add">新增地址</button></template>
    </PageHead>

    <EmptyState v-if="!loading && !rows.length" title="还没有收货地址" desc="新增地址后即可快速下单。" />
    <div v-else class="wb-cards">
      <article v-for="a in rows" :key="a.id" class="wb-article">
        <div class="wb-article__meta">
          <strong class="wb-table__strong">{{ a.receiver }}</strong>
          <span>{{ a.phone }}</span>
          <StatusBadge v-if="a.isDefault === '1' || a.isDefault === 1" label="默认地址" type="success" />
        </div>
        <p>{{ a.province }} {{ a.city }} {{ a.district }} {{ a.detail }}</p>
        <div class="wb-article__foot">
          <button v-if="!(a.isDefault === '1' || a.isDefault === 1)" class="ba-button ba-button--secondary ba-button--sm" type="button" @click="setDefault(a.id)">设为默认</button>
          <span v-else></span>
          <span class="wb-actions">
            <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="edit(a)">编辑</button>
            <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(a.id)">删除</button>
          </span>
        </div>
      </article>
    </div>

    <ModalDialog v-model:open="open" :title="editing ? '编辑地址' : '新增地址'">
      <div class="wb-form">
        <label>收货人<input v-model="form.receiver" class="ba-input" /></label>
        <label>手机号<input v-model="form.phone" class="ba-input" /></label>
        <label>省<input v-model="form.province" class="ba-input" /></label>
        <label>市<input v-model="form.city" class="ba-input" /></label>
        <label>区/县<input v-model="form.district" class="ba-input" /></label>
        <label>详细地址<input v-model="form.detail" class="ba-input" /></label>
        <label class="full"><span class="ba-check"><input v-model="form.isDefault" type="checkbox" true-value="1" false-value="0" /><span class="ba-check__box"></span>设为默认地址</span></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="save">保存</button>
      </template>
    </ModalDialog>
  </div>
</template>
