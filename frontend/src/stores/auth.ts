import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import client, { type ApiResponse } from '@/api/client'

export interface AuthData {
  token: string
  userId: number
  username: string
  displayName: string
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref<Omit<AuthData, 'token'> | null>(
    localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null
  )

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(data: AuthData) {
    token.value = data.token
    user.value = {
      userId: data.userId,
      username: data.username,
      displayName: data.displayName,
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function login(username: string, password: string) {
    const { data } = await client.post<ApiResponse<AuthData>>('/auth/login', { username, password })
    setAuth(data.data)
  }

  async function register(username: string, email: string, password: string, displayName?: string) {
    const { data } = await client.post<ApiResponse<AuthData>>('/auth/register', {
      username,
      email,
      password,
      displayName,
    })
    setAuth(data.data)
  }

  return { token, user, isLoggedIn, login, register, logout, setAuth }
})
