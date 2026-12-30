<script setup>
import { onMounted } from 'vue'
import ToastHost from '@/components/ToastHost.vue'

onMounted(async () => {
  try {
    const { install } = await import('./assets/ba/effects.js')
    install({ root: document.querySelector('.ba-app') })
  } catch (e) {
    console.warn('BA click effect unavailable', e)
  }
})
</script>

<template>
  <div class="ba-app ba-theme">
    <router-view />
    <ToastHost />
  </div>
</template>

<style>
.ba-app {
  min-height: 100vh;
}
</style>
