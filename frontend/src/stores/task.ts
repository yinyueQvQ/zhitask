import { defineStore } from 'pinia'
import { ref } from 'vue'
import client, { type ApiResponse } from '@/api/client'

export interface Task {
  id: number
  parentId?: number
  categoryId?: number
  categoryName?: string
  title: string
  description?: string
  status: string
  priority: string
  dueDate?: string
  aiSuggested?: boolean
  attachmentFileId?: string
  subtasks?: Task[]
  subtaskCount?: number
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  page: number
  size: number
}

export interface Category {
  id: number
  name: string
  color?: string
}

export const useTaskStore = defineStore('task', () => {
  const tasks = ref<Task[]>([])
  const categories = ref<Category[]>([])
  const stats = ref<Record<string, number>>({})
  const priorityStats = ref<Record<string, number>>({})
  const loading = ref(false)
  const listParams = ref<Record<string, unknown>>({ parentOnly: true, size: 50 })

  async function fetchTasks(params: Record<string, unknown> = {}) {
    if (Object.keys(params).length > 0) {
      listParams.value = { ...listParams.value, ...params }
    }
    loading.value = true
    try {
      const { data } = await client.get<ApiResponse<PageResult<Task>>>('/tasks', {
        params: listParams.value,
      })
      tasks.value = data.data.content
    } finally {
      loading.value = false
    }
  }

  async function fetchTaskDetail(id: number) {
    const { data } = await client.get<ApiResponse<Task>>(`/tasks/${id}`)
    return data.data
  }

  async function fetchCategories() {
    const { data } = await client.get<ApiResponse<Category[]>>('/categories')
    categories.value = data.data
  }

  async function fetchStats() {
    const { data } = await client.get<ApiResponse<Record<string, number>>>('/tasks/stats/overview')
    stats.value = data.data
  }

  async function fetchPriorityStats() {
    const { data } = await client.get<ApiResponse<Record<string, number>>>('/tasks/stats/priority')
    priorityStats.value = data.data
  }

  async function createCategory(payload: { name: string; color?: string }) {
    await client.post('/categories', payload)
    await fetchCategories()
  }

  async function updateCategory(id: number, payload: { name: string; color?: string }) {
    await client.put(`/categories/${id}`, payload)
    await fetchCategories()
  }

  async function deleteCategory(id: number) {
    await client.delete(`/categories/${id}`)
    await fetchCategories()
  }

  async function completeAllSubtasks(parentId: number) {
    const { data } = await client.post<ApiResponse<number>>(`/tasks/parent/${parentId}/complete-all`)
    return data.data
  }

  async function summarizeParent(parentId: number) {
    const { data } = await client.get<ApiResponse<string>>(`/ai/summarize/${parentId}`)
    return data.data
  }

  async function createTask(payload: Partial<Task>) {
    await client.post('/tasks', payload)
    await fetchTasks()
    await fetchStats()
  }

  async function updateTask(id: number, payload: Partial<Task>) {
    await client.put(`/tasks/${id}`, payload)
    await fetchTasks()
    await fetchStats()
  }

  async function deleteTask(id: number) {
    await client.delete(`/tasks/${id}`)
    await fetchTasks()
    await fetchStats()
  }

  async function aiDecompose(requirement: string, categoryId?: number) {
    const { data } = await client.post<ApiResponse<Task[]>>('/ai/decompose', { requirement, categoryId })
    await fetchTasks()
    await fetchStats()
    return data.data
  }

  async function aiPriority(taskId: number) {
    const { data } = await client.get<ApiResponse<string>>(`/ai/priority/${taskId}`)
    return data.data
  }

  async function uploadFile(file: File) {
    const form = new FormData()
    form.append('file', file)
    const { data } = await client.post<ApiResponse<{ fileId: string; originalFilename: string }>>(
      '/files',
      form,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    )
    return data.data
  }

  async function downloadFile(fileId: string, filename?: string) {
    const res = await client.get(`/files/${fileId}`, { responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = filename || 'attachment'
    a.click()
    URL.revokeObjectURL(url)
  }

  return {
    tasks,
    categories,
    stats,
    priorityStats,
    loading,
    fetchTasks,
    fetchTaskDetail,
    fetchCategories,
    fetchStats,
    fetchPriorityStats,
    createCategory,
    updateCategory,
    deleteCategory,
    completeAllSubtasks,
    summarizeParent,
    createTask,
    updateTask,
    deleteTask,
    aiDecompose,
    aiPriority,
    uploadFile,
    downloadFile,
  }
})
