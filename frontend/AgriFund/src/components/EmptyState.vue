<script setup>
defineProps({
  title: { type: String, default: '这里还没有内容' },
  desc: { type: String, default: '' },
  loading: { type: Boolean, default: false },
})
</script>

<template>
  <div class="wb-empty">
    <div class="wb-empty__mark" aria-hidden="true">{{ loading ? '◌' : '△' }}</div>
    <div class="wb-empty__title">{{ loading ? '正在加载…' : title }}</div>
    <p v-if="!loading && desc" class="wb-empty__desc">{{ desc }}</p>
    <div v-if="!loading && $slots.default" style="margin-top: 14px"><slot /></div>
  </div>
</template>
