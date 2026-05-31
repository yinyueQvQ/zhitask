<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useChatStore } from '@/stores/chat'
import { useI18n } from '@/i18n'
import ChatPanel from '@/components/ChatPanel.vue'

const auth = useAuthStore()
const chatStore = useChatStore()
const { t, locale } = useI18n()
const messages = ref<{ role: string; content: string }[]>([])
const loading = ref(false)
const sessionId = ref<number | undefined>()

const quickPrompts = computed(() => [
  t('aiCoach.prompt1'),
  t('aiCoach.prompt2'),
  t('aiCoach.prompt3'),
])

const welcomeMessage = computed(() =>
  t('aiCoach.welcome', { name: auth.user?.displayName ?? 'User' })
)

function initWelcome() {
  sessionId.value = undefined
  messages.value = [{ role: 'assistant', content: welcomeMessage.value }]
}

onMounted(async () => {
  initWelcome()
  await chatStore.fetchSessions()
})

watch(locale, () => {
  if (!sessionId.value && messages.value.length === 1 && messages.value[0].role === 'assistant') {
    messages.value[0].content = welcomeMessage.value
  }
})

async function loadSession(id: number) {
  sessionId.value = id
  loading.value = true
  try {
    const list = await chatStore.fetchMessages(id)
    messages.value = list.map((m) => ({ role: m.role, content: m.content }))
    if (!messages.value.length) {
      messages.value = [{ role: 'assistant', content: welcomeMessage.value }]
    }
  } finally {
    loading.value = false
  }
}

function newChat() {
  initWelcome()
}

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

    const sessions = await chatStore.fetchSessions()
    if (!sessionId.value && sessions.length) {
      sessionId.value = sessions[0].id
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

    <div class="coach-layout">
      <aside class="session-panel card">
        <button class="btn btn-primary sm full" type="button" @click="newChat">
          {{ t('aiCoach.newChat') }}
        </button>
        <h4>{{ t('aiCoach.history') }}</h4>
        <ul v-if="chatStore.sessions.length" class="session-list">
          <li
            v-for="s in chatStore.sessions"
            :key="s.id"
            :class="{ active: sessionId === s.id }"
            @click="loadSession(s.id)"
          >
            {{ s.title }}
          </li>
        </ul>
        <p v-else class="empty-sessions">{{ t('aiCoach.noHistory') }}</p>
      </aside>

      <div class="chat-area">
        <div class="quick-prompts">
          <span class="quick-label">{{ t('aiCoach.quickAsk') }}</span>
          <button
            v-for="(p, i) in quickPrompts"
            :key="i"
            class="btn btn-ghost sm prompt-chip"
            type="button"
            :disabled="loading"
            @click="onSend(p)"
          >
            {{ p }}
          </button>
        </div>
        <ChatPanel v-model:messages="messages" :loading="loading" @send="onSend" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.coach-page {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 5rem);
  max-height: calc(100vh - 5rem);
}

header {
  margin-bottom: 1rem;
  flex-shrink: 0;
}

header p {
  color: var(--muted);
  font-size: 0.9rem;
}

.coach-layout {
  display: flex;
  gap: 1rem;
  flex: 1;
  min-height: 0;
}

.session-panel {
  width: 200px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 0.75rem;
  overflow: hidden;
}

.session-panel h4 {
  font-size: 0.8rem;
  color: var(--muted);
  margin-top: 0.5rem;
}

.full {
  width: 100%;
}

.session-list {
  list-style: none;
  overflow-y: auto;
  flex: 1;
}

.session-list li {
  padding: 0.45rem 0.5rem;
  font-size: 0.8rem;
  border-radius: 6px;
  cursor: pointer;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.session-list li:hover,
.session-list li.active {
  background: var(--surface-hover);
  color: var(--text);
}

.empty-sessions {
  font-size: 0.75rem;
  color: var(--muted);
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  min-width: 0;
}

.quick-prompts {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
  margin-bottom: 0.75rem;
  flex-shrink: 0;
}

.quick-label {
  font-size: 0.8rem;
  color: var(--muted);
}

.prompt-chip {
  font-size: 0.75rem;
}

.chat-area :deep(.chat-panel) {
  flex: 1;
  min-height: 360px;
}

.sm {
  padding: 0.35rem 0.6rem;
  font-size: 0.8rem;
}

@media (max-width: 768px) {
  .coach-layout {
    flex-direction: column;
  }
  .session-panel {
    width: 100%;
    max-height: 120px;
  }
}
</style>
