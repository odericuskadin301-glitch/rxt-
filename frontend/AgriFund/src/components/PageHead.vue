<script setup>
defineProps({
  eyebrow: { type: String, default: '' },
  title: { type: String, required: true },
  desc: { type: String, default: '' },
})
</script>

<template>
  <header class="wb-head">
    <div>
      <p v-if="eyebrow" class="ba-eyebrow">{{ eyebrow }}</p>
      <h1 class="wb-head__title">{{ title }}</h1>
      <p v-if="desc" class="wb-head__desc">{{ desc }}</p>
    </div>
    <div v-if="$slots.actions" class="wb-head__actions"><slot name="actions" /></div>
  </header>
</template>
