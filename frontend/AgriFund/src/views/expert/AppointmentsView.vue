<script setup>
import { reactive, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import { useList } from '@/composables/useList'
import { appointmentApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const detail = ref(null)
const open = ref(false)
const handle = reactive({ appointmentStatus: 20, handleRemark: '' })
const completeForm = reactive({ summary: '' })
const list = useList((p) => appointmentApi.expertPage(p))

async function show(a) {
  try { detail.value = await appointmentApi.detail(a.id); handle.appointmentStatus = 20; handle.handleRemark = ''; open.value = true } catch (e) { toast(e.message, 'error') }
}
async function submitHandle() {
  try { await appointmentApi.handle(detail.value.id, { ...handle }); toast('处理成功', 'success'); open.value = false; list.load() } catch (e) { toast(e.message, 'error') }
}
async function complete() {
  try { await appointmentApi.complete(detail.value.id, { ...completeForm }); toast('预约已完成', 'success'); open.value = false; list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="EXPERT APPOINTMENTS" title="预约管理" desc="确认用户预约并记录咨询结果。" />
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '暂无预约。'" />
    <div v-else class="wb-table-wrap"><table class="wb-table"><thead><tr><th>用户</th><th>预约时间</th><th>咨询主题</th><th>联系电话</th><th>状态</th><th>操作</th></tr></thead>
      <tbody><tr v-for="a in list.rows.value" :key="a.id"><td>{{ a.userName || '用户' }}</td><td class="num">{{ a.appointmentTime }}</td><td>{{ a.topic }}</td><td class="num">{{ a.phone }}</td>
        <td><StatusBadge type="appointment" :value="a.appointmentStatus" /></td>
        <td><button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(a)">处理</button></td></tr></tbody>
    </table></div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="预约处理" wide>
      <template v-if="detail">
        <div class="wb-detail">
          <div class="wb-detail__item"><dt>咨询主题</dt><dd>{{ detail.topic }}</dd></div>
          <div class="wb-detail__item"><dt>预约时间</dt><dd>{{ detail.appointmentTime }}</dd></div>
          <div class="wb-detail__item"><dt>联系电话</dt><dd>{{ detail.phone }}</dd></div>
          <div class="wb-detail__item"><dt>当前状态</dt><dd><StatusBadge type="appointment" :value="detail.appointmentStatus" /></dd></div>
        </div>
        <div class="wb-section"><h3>问题描述</h3><div class="wb-rich">{{ detail.description || '无' }}</div></div>
        <div v-if="detail.appointmentStatus === 10" class="wb-section">
          <h3>确认或拒绝</h3>
          <div class="wb-form">
            <label>处理结果<select v-model.number="handle.appointmentStatus" class="ba-input"><option :value="20">确认预约</option><option :value="30">拒绝预约</option></select></label>
            <label>处理备注<input v-model="handle.handleRemark" class="ba-input" /></label>
          </div>
        </div>
        <div v-if="detail.appointmentStatus === 20" class="wb-section">
          <h3>完成咨询</h3>
          <div class="wb-form">
            <label class="full">咨询总结<textarea v-model="completeForm.summary" class="ba-input" placeholder="记录本次咨询的结论与建议" /></label>
          </div>
        </div>
      </template>
      <template #footer>
        <button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button>
        <button v-if="detail?.appointmentStatus === 10" class="ba-button ba-button--accent" type="button" @click="submitHandle">提交处理</button>
        <button v-if="detail?.appointmentStatus === 20" class="ba-button ba-button--accent" type="button" @click="complete">标记完成</button>
      </template>
    </ModalDialog>
  </div>
</template>
