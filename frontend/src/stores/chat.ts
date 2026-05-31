import { defineStore } from 'pinia'
import { ref } from 'vue'
import client, { type ApiResponse } from '@/api/client'

export interface ChatSession {
  id: number
  title: string
  updatedAt?: string
}

export interface ChatMessage {
  id: number
  sessionId: number
  role: string
  content: string
}

export const useChatStore = defineStore('chat', () => {
  const sessions = ref<ChatSession[]>([])
  const weeklyReport = ref('')
  const reportLoading = ref(false)

  async function fetchSessions() {
    const { data } = await client.get<ApiResponse<ChatSession[]>>('/ai/chat/sessions')
    sessions.value = data.data
    return data.data
  }

  async function fetchMessages(sessionId: number) {
    const { data } = await client.get<ApiResponse<ChatMessage[]>>(`/ai/chat/sessions/${sessionId}/messages`)
    return data.data
  }

  async function fetchWeeklyReport() {
    reportLoading.value = true
    try {
      const { data } = await client.get<ApiResponse<string>>('/ai/weekly-report')
      weeklyReport.value = data.data
      return data.data
    } finally {
      reportLoading.value = false
    }
  }

  return { sessions, weeklyReport, reportLoading, fetchSessions, fetchMessages, fetchWeeklyReport }
})
