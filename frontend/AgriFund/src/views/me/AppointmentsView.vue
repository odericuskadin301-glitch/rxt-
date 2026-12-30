<script setup>
import { ref } from 'vue'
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
const list = useList((p) => appointmentApi.myPage(p))
async function show(id) {
  try { detail.value = await appointmentApi.detail(id); open.value = true } catch (e) { toast(e.message, 'error') }
}
async function cancel(a) {
  if (!window.confirm('确定取消该预约？')) return
  try { await appointmentApi.cancel(a.id); toast('预约已取消', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
</script>

<template>
  <div>
    <PageHead eyebrow="APPOINTMENTS" title="我的预约" desc="查看专家预约状态与咨询安排。">
      <template #actions><router-link class="ba-button ba-button--secondary ba-button--sm" to="/experts">预约新专家</router-link></template>
    </PageHead>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有预约记录。'" />
    <div v-else class="wb-table-wrap">
      <table class="wb-table"><thead><tr><th>专家</th><th>预约时间</th><th>咨询主题</th><th>状态</th><th>处理备注</th><th>操作</th></tr></thead>
        <tbody><tr v-for="a in list.rows.value" :key="a.id">
          <td class="wb-table__strong">{{ a.expertName || '—' }}</td>
          <td class="num">{{ a.appointmentTime || `${a.date || ''} ${a.startTime || ''}` }}</td>
          <td>{{ a.topic || '—' }}</td>
          <td><StatusBadge type="appointment" :value="a.appointmentStatus" /></td>
          <td>{{ a.handleRemark || '—' }}</td>
          <td><div class="wb-actions">
            <button class="ba-button ba-button--secondary ba-button--sm" type="button" @click="show(a.id)">详情</button>
            <button v-if="[10, 20].includes(a.appointmentStatus)" class="ba-button ba-button--sm ba-button--flat" type="button" @click="cancel(a)">取消</button>
          </div></td>
        </tr></tbody>
      </table>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />

    <ModalDialog v-model:open="open" title="预约详情">
      <div v-if="detail" class="wb-detail">
        <div class="wb-detail__item"><dt>专家</dt><dd>{{ detail.expertName }}</dd></div>
        <div class="wb-detail__item"><dt>状态</dt><dd><StatusBadge type="appointment" :value="detail.appointmentStatus" /></dd></div>
        <div class="wb-detail__item"><dt>预约时间</dt><dd>{{ detail.appointmentTime }}</dd></div>
        <div class="wb-detail__item"><dt>联系电话</dt><dd>{{ detail.phone }}</dd></div>
        <div class="wb-detail__item"><dt>咨询主题</dt><dd>{{ detail.topic }}</dd></div>
        <div class="wb-detail__item"><dt>处理备注</dt><dd>{{ detail.handleRemark || '—' }}</dd></div>
      </div>
      <div v-if="detail?.description" class="wb-section"><h3>问题描述</h3><div class="wb-rich">{{ detail.description }}</div></div>
      <template #footer><button class="ba-button ba-button--secondary" type="button" @click="open = false">关闭</button></template>
    </ModalDialog>
  </div>
</template>
