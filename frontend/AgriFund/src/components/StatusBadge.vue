<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: { type: String, default: '' },
  value: { type: [Number, String], default: null },
  label: { type: String, default: '' },
})

const MAP = {
  goods: { 10: '草稿', 20: '待审核', 30: '已上架', 40: '已下架', 50: '审核驳回' },
  demand: { 10: '待审核', 20: '进行中', 30: '已完成', 40: '已关闭', 50: '审核驳回' },
  order: { 10: '待支付', 20: '待发货', 30: '待收货', 40: '已完成', 90: '已取消', 91: '已关闭' },
  finance: { 10: '草稿', 20: '待审核', 30: '补充材料', 40: '审核通过', 50: '审核拒绝', 60: '已放款', 90: '已撤回' },
  appointment: { 10: '待确认', 20: '已确认', 30: '已拒绝', 40: '已完成', 90: '已取消' },
  knowledge: { 10: '草稿', 20: '待审核', 30: '已发布', 40: '已下架', 50: '审核驳回' },
  qa: { 10: '待回复', 20: '已回复', 30: '已关闭' },
  audit: { 0: '待审核', 1: '审核通过', 2: '审核驳回' },
  enabled: { 0: '已停用', 1: '正常' },
}

const text = computed(() => {
  if (props.label) return props.label
  if (props.value === null || props.value === undefined || props.value === '') return '—'
  const n = Number(props.value)
  return MAP[props.type]?.[n] ?? String(props.value)
})
const tone = computed(() => {
  if (props.label && ['success', 'warn', 'muted', 'info'].includes(props.type)) return props.type
  const n = Number(props.value)
  if ([30, 40, 60, 1].includes(n) && ['goods', 'demand', 'order', 'finance', 'appointment', 'knowledge', 'audit', 'enabled'].includes(props.type)) return 'success'
  if ([20, 10].includes(n) && ['finance', 'qa', 'appointment'].includes(props.type)) return 'info'
  if ([50, 90, 91, 2, 0].includes(n)) return 'muted'
  if ([20, 10].includes(n)) return 'warn'
  return 'info'
})
</script>

<template>
  <span class="wb-status" :class="`wb-status--${tone}`">{{ text }}</span>
</template>
