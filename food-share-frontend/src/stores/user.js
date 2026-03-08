import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user_info')) || null,
    token: localStorage.getItem('auth_token') || ''
  }),
  actions: {
    setUserInfo(user, token) {
      this.user = user
      this.token = token
      localStorage.setItem('user_info', JSON.stringify(user))
      localStorage.setItem('auth_token', token)
    },
    logout() {
      this.user = null
      this.token = ''
      localStorage.removeItem('user_info')
      localStorage.removeItem('auth_token')
    }
  }
})
