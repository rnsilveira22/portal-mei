import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/services/authApi'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(localStorage.getItem('accessToken'))
  const userId = ref<string | null>(localStorage.getItem('userId'))
  const meiId = ref<string | null>(localStorage.getItem('meiId'))
  const profile = ref<any>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)

  const isAuthenticated = computed(() => !!accessToken.value)

  function persist(auth: authApi.AuthResponse) {
    accessToken.value = auth.accessToken
    userId.value = auth.userId
    meiId.value = auth.meiId
    localStorage.setItem('accessToken', auth.accessToken)
    localStorage.setItem('userId', auth.userId)
    localStorage.setItem('meiId', auth.meiId)
  }

  async function register(name: string, email: string, password: string) {
    loading.value = true
    error.value = null
    try {
      const auth = await authApi.register({ name, email, password })
      persist(auth)
      return auth
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Não foi possível cadastrar'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function login(email: string, password: string) {
    loading.value = true
    error.value = null
    try {
      const auth = await authApi.login({ email, password })
      persist(auth)
      return auth
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Credenciais inválidas'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function loadProfile() {
    profile.value = await authApi.fetchMe()
    return profile.value
  }

  function logout() {
    accessToken.value = null
    userId.value = null
    meiId.value = null
    profile.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('userId')
    localStorage.removeItem('meiId')
  }

  return {
    accessToken,
    userId,
    meiId,
    profile,
    loading,
    error,
    isAuthenticated,
    register,
    login,
    loadProfile,
    logout,
  }
})
