import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from 'src/boot/axios'
import type { LoginRequest, AuthResponse } from 'src/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<AuthResponse | null>(
    localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null
  )

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isExternal = computed(() => user.value?.role === 'EXTERNAL')

  async function login(credentials: LoginRequest) {
    const { data } = await api.post<{ data: AuthResponse }>('/api/auth/login', credentials)
    const auth = data.data
    token.value = auth.token
    user.value = auth
    localStorage.setItem('token', auth.token)
    localStorage.setItem('user', JSON.stringify(auth))
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isAuthenticated, isAdmin, isExternal, login, logout }
})
