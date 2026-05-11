import { defineStore } from 'pinia'
import { login, register } from '@/api/auth'

const STORAGE_KEY = 'healthcare-user'

export const useSessionStore = defineStore('session', {
  state: () => ({
    user: JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  }),
  getters: {
    userId: (state) => state.user?.userId || state.user?.id || null,
    isLoggedIn: (state) => Boolean(state.user),
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(payload) {
      const user = await login(payload)
      this.user = user
      localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
    },
    async register(payload) {
      const user = await register(payload)
      this.user = {
        userId: user.id,
        phone: user.phone,
        email: user.email,
        role: user.role || 'PATIENT'
      }
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.user))
    },
    logout() {
      this.user = null
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})
