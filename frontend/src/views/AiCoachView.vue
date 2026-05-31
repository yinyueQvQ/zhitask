<script setup lang="ts">
import { ref, defineAsyncComponent } from 'vue'
import { useAuthStore } from '@/stores/auth'

const ChatPanel = defineAsyncComponent(() => import('@/components/ChatPanel.vue'))

const auth = useAuthStore()
const messages = ref<{ role: string; content: string }[]>([
  {
    role: 'assistant',
    content: `你好 **${auth.user?.displayName}**！我是你的 AI 生产力教练。\n\n你可以问我：\n- 本周任务完成率如何？\n- 如何提升优先级管理？\n- 帮我复盘待办事项`,
  },
])
const loading = ref(false)
const sessionId = ref<number | undefined>()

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
      throw new Error('流式连接失败')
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
    messages.value[assistantIdx].content =
      '连接 AI 服务失败。请确认后端已启动；配置 `OPENAI_API_KEY` 并设置 `AI_MOCK_ENABLED=false` 可使用真实模型。'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="coach-page">
    <header>
      <h2>AI 生产力教练</h2>
      <p>支持 SSE 流式输出 · Markdown 渲染</p>
    </header>
    <Suspense>
      <template #default>
        <ChatPanel v-model:messages="messages" :loading="loading" @send="onSend" />
      </template>
      <template #fallback>
        <div class="card loading-fallback">加载对话组件…</div>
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
