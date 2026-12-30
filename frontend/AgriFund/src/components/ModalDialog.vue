<script setup>
import { ref, watch, nextTick } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  title: { type: String, default: '' },
  wide: { type: Boolean, default: false },
})
const emit = defineEmits(['update:open', 'close'])
const el = ref(null)

watch(
  () => props.open,
  (v) => {
    nextTick(() => {
      if (!el.value) return
      if (v && !el.value.open) el.value.showModal()
      else if (!v && el.value.open) el.value.close()
    })
  },
  { immediate: true },
)

function close() {
  emit('update:open', false)
  emit('close')
}
function onBackdrop(e) {
  if (e.target === el.value) close()
}
defineExpose({ close })
</script>

<template>
  <dialog
    ref="el"
    class="wb-modal"
    :class="{ 'wb-modal--wide': wide }"
    @click="onBackdrop"
    @close="emit('update:open', false), emit('close')"
  >
    <header class="wb-modal__head">
      <h2 class="wb-modal__title">{{ title }}</h2>
      <button class="wb-modal__close" type="button" aria-label="关闭" @click="close">×</button>
    </header>
    <div class="wb-modal__body"><slot /></div>
    <footer v-if="$slots.footer" class="wb-modal__footer"><slot name="footer" /></footer>
  </dialog>
</template>
