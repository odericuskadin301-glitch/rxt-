import { reactive, readonly } from 'vue'

let seed = 0
const state = reactive({ items: [] })

function remove(id) {
  const i = state.items.findIndex((t) => t.id === id)
  if (i !== -1) state.items.splice(i, 1)
}

export function toast(message, type = 'info', duration = 3200) {
  const id = ++seed
  state.items.push({ id, message: String(message || ''), type })
  if (duration > 0) setTimeout(() => remove(id), duration)
  return id
}

export function dismiss(id) {
  remove(id)
}

export const toasts = readonly(state)

export default toast
