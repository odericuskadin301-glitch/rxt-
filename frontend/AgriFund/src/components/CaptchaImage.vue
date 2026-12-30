<script setup>
import { ref, onMounted } from 'vue'
import { getCaptcha } from '@/api/auth'

// 双向绑定 captchaKey（父组件通过 v-model:captcha-key 使用）
const captchaKey = defineModel('captchaKey', { type: String, default: '' })

const image = ref('')
const loading = ref(false)
const message = ref('')

async function refresh() {
  loading.value = true
  message.value = ''
  try {
    const data = await getCaptcha()
    image.value = data.captchaImage
    captchaKey.value = data.captchaKey
  } catch (e) {
    console.warn('captcha load failed', e)
    message.value = '验证码加载失败，点击重试'
  } finally {
    loading.value = false
  }
}

onMounted(refresh)

defineExpose({ refresh })
</script>

<template>
  <button
    type="button"
    class="captcha"
    :disabled="loading"
    :title="message || '点击刷新'"
    @click="refresh"
  >
    <img v-if="image" :src="image" alt="图形验证码" />
    <span v-else class="captcha-empty">{{ message || '加载中…' }}</span>
  </button>
</template>

<style scoped>
.captcha {
  height: 50px;
  width: 128px;
  flex: none;
  border: 1px solid #a6bfd1;
  border-radius: 4px;
  background: #fff;
  overflow: hidden;
  display: grid;
  place-items: center;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}
.captcha:hover:not(:disabled) {
  border-color: var(--ink);
  box-shadow: 0 3px 8px rgba(45, 76, 114, 0.16);
  transform: translateY(-1px);
}
.captcha:disabled {
  cursor: not-allowed;
}
.captcha img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.captcha-empty {
  font-size: 11px;
  color: var(--muted);
  padding: 0 6px;
}
</style>
