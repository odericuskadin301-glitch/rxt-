<script setup>
import { toasts, dismiss } from '@/composables/useToast'
</script>

<template>
  <div class="wb-toast-host" aria-live="polite" aria-atomic="false">
    <div v-for="t in toasts.items" :key="t.id" class="wb-toast" :class="t.type" role="status">
      <span aria-hidden="true">{{ t.type === 'error' ? '!' : t.type === 'success' ? '✓' : 'i' }}</span>
      <span>{{ t.message }}</span>
      <button type="button" aria-label="关闭提示" @click="dismiss(t.id)">×</button>
    </div>
  </div>
</template>
