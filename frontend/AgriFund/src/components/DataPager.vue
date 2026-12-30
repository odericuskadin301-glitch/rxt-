<script setup>
import { computed } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
})
const emit = defineEmits(['update:pageNum'])

const pages = computed(() => Math.max(1, Math.ceil(props.total / (props.pageSize || 10))))
const visible = computed(() => {
  const out = []
  const start = Math.max(1, Math.min(props.pageNum - 2, pages.value - 4))
  const end = Math.min(pages.value, start + 4)
  for (let i = start; i <= end; i++) out.push(i)
  return out
})
function go(n) {
  if (n >= 1 && n <= pages.value && n !== props.pageNum) emit('update:pageNum', n)
}
</script>

<template>
  <nav v-if="total > 0" class="wb-pager" aria-label="分页导航">
    <button type="button" :disabled="pageNum <= 1" @click="go(pageNum - 1)">上一页</button>
    <button
      v-for="n in visible"
      :key="n"
      type="button"
      :aria-current="n === pageNum ? 'page' : undefined"
      @click="go(n)"
    >{{ n }}</button>
    <button type="button" :disabled="pageNum >= pages" @click="go(pageNum + 1)">下一页</button>
    <span class="wb-pager__info">共 {{ total }} 条 / {{ pages }} 页</span>
  </nav>
</template>
