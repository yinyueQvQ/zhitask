import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ToastItem {
  id: number
  type: 'success' | 'error' | 'info'
  message: string
}

export const useToastStore = defineStore('toast', () => {
  const toasts = ref<ToastItem[]>([])
  let seq = 0

  function push(type: ToastItem['type'], message: string) {
    const id = ++seq
    toasts.value.push({ id, type, message })
    setTimeout(() => remove(id), 3200)
  }

  function remove(id: number) {
    toasts.value = toasts.value.filter((t) => t.id !== id)
  }

  function success(message: string) {
    push('success', message)
  }

  function error(message: string) {
    push('error', message)
  }

  function info(message: string) {
    push('info', message)
  }

  return { toasts, success, error, info, remove }
})
