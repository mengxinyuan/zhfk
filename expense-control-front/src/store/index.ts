import { defineStore } from 'pinia'
import { ref } from 'vue'
import { menuApi } from '../api'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>('')
  const userInfo = ref<any>(null)
  const menuList = ref<any[]>([])

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: any) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    menuList.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const init = () => {
    const savedToken = localStorage.getItem('token')
    const savedUserInfo = localStorage.getItem('userInfo')
    if (savedToken) {
      token.value = savedToken
    }
    if (savedUserInfo) {
      userInfo.value = JSON.parse(savedUserInfo)
    }
  }

  const loadMenuList = async () => {
    try {
      const res = await menuApi.list() as any
      menuList.value = res || []
      return menuList.value
    } catch (error) {
      console.error('加载菜单失败', error)
      return []
    }
  }

  const hasMenuPermission = (path: string): boolean => {
    if (!menuList.value || menuList.value.length === 0) {
      return true
    }
    return menuList.value.some((menu: any) => menu.path === path && menu.visible === 1 && menu.status === 1)
  }

  return {
    token,
    userInfo,
    menuList,
    setToken,
    setUserInfo,
    logout,
    init,
    loadMenuList,
    hasMenuPermission
  }
})