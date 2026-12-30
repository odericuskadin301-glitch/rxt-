<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { expertApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const rows = ref([])
const open = ref(false)
const form = reactive({ date: '', startTime: '09:00', endTime: '11:00', capacity: 1 })

async function load() {
  try {
    const me = await expertApi.me()
    const data = await expertApi.schedules(me?.id)
    rows.value = Array.isArray(data) ? data : []
  } catch (e) { toast(e.message || '时段加载失败', 'error'); rows.value = [] }
}
function add() {
  Object.assign(form, { date: '', startTime: '09:00', endTime: '11:00', capacity: 1 })
  open.value = true
}
async function save() {
  try {
    await expertApi.addSchedule({ ...form, capacity: Number(form.capacity) })
    toast('时段已添加', 'success'); open.value = false; load()
  } catch (e) { toast(e.message || '添加失败', 'error') }
}
async function remove(s) {
  if (!window.confirm('确定删除该可预约时段？')) return
  try { await expertApi.removeSchedule(s.id); toast('已删除', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="SCHEDULES" title="可预约时段" desc="维护你向用户开放的咨询时间。">
      <template #actions><button class="ba-button" type="button" @click="add">新增时段</button></template>
    </PageHead>
    <EmptyState v-if="!rows.length" title="还没有开放时段" desc="新增时段后用户才能预约你的服务。" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>日期</th><th>开始时间</th><th>结束时间</th><th>可预约人数</th><th>操作</th></tr></thead>
      <tbody><tr v-for="s in rows" :key="s.id"><td class="num">{{ s.date }}</td><td class="num">{{ s.startTime }}</td><td class="num">{{ s.endTime }}</td><td class="num">{{ s.capacity }}</td>
        <td><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(s)">删除</button></td></tr></tbody>
    </table></div>
    <ModalDialog v-model:open="open" title="新增可预约时段">
      <div class="wb-form">
        <label>日期<input v-model="form.date" class="ba-input" type="date" /></label>
        <label>可预约人数<input v-model.number="form.capacity" class="ba-input" type="number" min="1" /></label>
        <label>开始时间<input v-model="form.startTime" class="ba-input" type="time" /></label>
        <label>结束时间<input v-model="form.endTime" class="ba-input" type="time" /></label>
      </div>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="open = false">取消</button>
        <button class="ba-button ba-button--accent" type="button" @click="save">确认添加</button>
      </template>
    </ModalDialog>
  </div>
</template>
