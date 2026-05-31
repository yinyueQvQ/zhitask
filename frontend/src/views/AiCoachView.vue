<script setup lang="ts">
import { ref, defineAsyncComponent, computed, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useI18n } from '@/i18n'

const ChatPanel = defineAsyncComponent(() => import('@/components/ChatPanel.vue'))

const auth = useAuthStore()
const { t, locale } = useI18n()
const messages = ref<{ role: string; content: string }[]>([])
const loading = ref(false)
const sessionId = ref<number | undefined>()

const welcomeMessage = computed(() =>
  t('aiCoach.welcome', { name: auth.user?.displayName ?? 'User' })
)

function initWelcome() {
  messages.value = [{ role: 'assistant', content: welcomeMessage.value }]
}

initWelcome()

watch(locale, () => {
  if (messages.value.length === 1 && messages.value[0].role === 'assistant') {
    messages.value[0].content = welcomeMessage.value
  }
})

async function onSend(text: string) {
  messages.value.push({ role: 'user', content: text })
  const assistantIdx = messages.value.length
  messages.value.push({ role: 'assistant', content: '' })
  loading.value = true

  try {
    const token = localStorage.getItem('token')
    const res = await fetch('/api/ai/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ message: text, sessionId: sessionId.value }),
    })

    if (!res.ok || !res.body) {
      throw new Error('stream failed')
    }

    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      for (const line of lines) {
        if (line.startsWith('data:')) {
          const chunk = line.slice(5).trim()
          if (chunk && chunk !== '[DONE]') {
            messages.value[assistantIdx].content += chunk
          }
        }
      }
    }
  } catch {
    messages.value[assistantIdx].content = t('aiCoach.streamFailed')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="coach-page">
    <header>
      <h2>{{ t('aiCoach.title') }}</h2>
      <p>{{ t('aiCoach.subtitle') }}</p>
    </header>
    <Suspense>
      <template #default>
        <ChatPanel v-model:messages="messages" :loading="loading" @send="onSend" />
      </template>
      <template #fallback>
        <div class="card loading-fallback">{{ t('aiCoach.loadingChat') }}</div>
      </template>
    </Suspense>
  </div>
</template>

<style scoped>
.coach-page {
  height: calc(100vh - 3rem);
  display: flex;
  flex-direction: column;
}

header {
  margin-bottom: 1rem;
}

header p {
  color: var(--muted);
  font-size: 0.9rem;
}

.coach-page :deep(.chat-panel) {
  flex: 1;
}

.loading-fallback {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--muted);
}
</style>
