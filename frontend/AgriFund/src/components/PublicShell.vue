<script setup>
import SiteNav from '@/components/SiteNav.vue'
import SiteFooter from '@/components/SiteFooter.vue'
</script>

<template>
  <div class="ba-shell">
    <SiteNav />
    <main><slot /></main>
    <SiteFooter />
  </div>
</template>
