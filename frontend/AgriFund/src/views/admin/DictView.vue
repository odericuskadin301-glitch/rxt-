<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { commonApi, adminApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const TYPES = ['GOODS_UNIT', 'KNOWLEDGE_CATEGORY', 'EXPERT_FIELD', 'GUARANTEE_TYPE', 'PRODUCT_TYPE']
const type = ref(TYPES[0])
const custom = ref('')
const items = ref([])
const saving = ref(false)
const draft = reactive({ rows: [] })

async function load() {
  const t = custom.value.trim() || type.value
  if (!t) return
  try { const d = await commonApi.dictionaries(t); draft.rows = (Array.isArray(d) ? d : []).map((x) => ({ ...x })) } catch (e) { toast(e.message || '字典加载失败', 'error'); draft.rows = [] }
}
function add() { draft.rows.push({ code: '', name: '', sort: draft.rows.length + 1 }) }
function remove(i) { draft.rows.splice(i, 1) }
async function save() {
  if (!draft.rows.length) return toast('没有可保存的字典项', 'error')
  saving.value = true
  try { await adminApi.saveDictionary(custom.value.trim() || type.value, { items: draft.rows.map((r) => ({ code: r.code, name: r.name, sort: Number(r.sort) })) }); toast('字典已保存', 'success'); load() } catch (e) { toast(e.message || '保存失败', 'error') } finally { saving.value = false }
}
watch(type, load)
onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="DICTIONARIES" title="字典维护" desc="维护平台通用字典项，如计量单位、专家领域等。" />
    <div class="wb-toolbar"><div class="wb-toolbar__filters">
      <select v-model="type" class="ba-input" aria-label="字典类型" :disabled="!!custom.trim()"><option v-for="t in TYPES" :key="t" :value="t">{{ t }}</option></select>
      <input v-model="custom" class="ba-input" placeholder="自定义类型编码（选填）" aria-label="自定义字典类型" />
      <button class="ba-button ba-button--sm" type="button" @click="load">加载</button>
      <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="add">新增一项</button>
    </div></div>
    <EmptyState v-if="!draft.rows.length" title="暂无字典项" desc="点击“新增一项”开始维护。" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>编码</th><th>名称</th><th>排序</th><th>操作</th></tr></thead>
      <tbody><tr v-for="(r, i) in draft.rows" :key="i"><td><input v-model="r.code" class="ba-input" /></td><td><input v-model="r.name" class="ba-input" /></td><td><input v-model.number="r.sort" class="ba-input" type="number" /></td>
        <td><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(i)">删除</button></td></tr></tbody></table></div>
    <div v-if="draft.rows.length" style="margin-top:20px"><button class="ba-button ba-button--accent" type="button" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存字典' }}</button></div>
  </div>
</template>
