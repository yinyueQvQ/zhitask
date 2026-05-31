<script setup lang="ts">
import { ref, nextTick, watch } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { useI18n } from '@/i18n'

const props = defineProps<{
  loading?: boolean
}>()

const messages = defineModel<{ role: string; content: string }[]>('messages', { default: () => [] })
const input = ref('')
const listRef = ref<HTMLElement | null>(null)
const { t } = useI18n()

const emit = defineEmits<{
  send: [text: string]
}>()

function renderMd(text: string) {
  return DOMPurify.sanitize(marked.parse(text, { async: false }) as string)
}

async function scrollBottom() {
  await nextTick()
  if (listRef.value) {
    listRef.value.scrollTop = listRef.value.scrollHeight
  }
}

watch(messages, scrollBottom, { deep: true })

function submit() {
  const text = input.value.trim()
  if (!text || props.loading) return
  emit('send', text)
  input.value = ''
}
</script>

<template>
  <div class="chat-panel card">
    <div ref="listRef" class="chat-messages">
      <div
        v-for="(msg, i) in messages"
        :key="i"
        class="chat-bubble"
        :class="msg.role"
      >
        <span class="role-label">{{ msg.role === 'user' ? t('chat.you') : t('chat.coach') }}</span>
        <div
          v-if="msg.role === 'assistant'"
          class="md-body"
          v-html="renderMd(msg.content)"
        />
        <p v-else>{{ msg.content }}</p>
      </div>
      <div v-if="loading" class="typing">
        <span></span><span></span><span></span>
      </div>
    </div>
    <form class="chat-input" @submit.prevent="submit">
      <textarea
        v-model="input"
        rows="2"
        :placeholder="t('chat.placeholder')"
        :disabled="loading"
      />
      <button type="submit" class="btn btn-primary" :disabled="loading || !input.trim()">
        {{ t('chat.send') }}
      </button>
    </form>
  </div>
</template>

<style scoped>
.chat-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 480px;
  padding: 0;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.chat-bubble {
  max-width: 88%;
  padding: 0.75rem 1rem;
  border-radius: 12px;
  font-size: 0.95rem;
}

.chat-bubble.user {
  align-self: flex-end;
  background: #1e3a5f;
}

.chat-bubble.assistant {
  align-self: flex-start;
  background: var(--surface-hover);
}

.role-label {
  display: block;
  font-size: 0.7rem;
  color: var(--muted);
  margin-bottom: 0.35rem;
}

.chat-input {
  display: flex;
  gap: 0.5rem;
  padding: 0.85rem;
  border-top: 1px solid var(--border);
}

.chat-input textarea {
  flex: 1;
  resize: none;
}

.md-body :deep(h2) {
  font-size: 1rem;
  margin: 0.5rem 0 0.25rem;
}

.md-body :deep(ul) {
  padding-left: 1.2rem;
}

.typing {
  display: flex;
  gap: 4px;
  padding: 0.5rem 1rem;
}

.typing span {
  width: 8px;
  height: 8px;
  background: var(--muted);
  border-radius: 50%;
  animation: bounce 1.2s infinite;
}

.typing span:nth-child(2) { animation-delay: 0.15s; }
.typing span:nth-child(3) { animation-delay: 0.3s; }

@keyframes bounce {
  0%, 80%, 100% { transform: translateY(0); opacity: 0.4; }
  40% { transform: translateY(-6px); opacity: 1; }
}
</style>
