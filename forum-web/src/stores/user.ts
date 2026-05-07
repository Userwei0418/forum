import { defineStore } from 'pinia'
import request from '@/api/client'

interface UserInfo {
  id: string
  userName: string
  userAvatar: string
  userEmail: string
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    token: localStorage.getItem('token') || '',
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.roles?.includes('admin') ?? false,
    isModerator: (state) => state.userInfo?.roles?.includes('moderator') ?? false,
    isVerified: (state) => state.userInfo?.roles?.includes('verified') ?? false,
  },
  actions: {
    // 启动时调用：验证已有 token 是否有效
    async initAuth() {
      if (!this.token) return
      try {
        await this.fetchUserInfo()
      } catch {
        this.token = ''
        this.userInfo = null
        localStorage.removeItem('token')
      }
    },
    async login(userAccount: string, userPassword: string) {
      const res: any = await request.post('/auth/login', { userAccount, userPassword })
      const { accessToken } = res.data.data
      this.token = accessToken
      localStorage.setItem('token', accessToken)
      await this.fetchUserInfo()
    },
    async fetchUserInfo() {
      const res: any = await request.get('/auth/me')
      this.userInfo = res.data.data
    },
    logout() {
      request.post('/auth/logout').catch(() => {})
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    },
  },
})
