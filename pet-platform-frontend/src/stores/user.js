import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(null)

  const isLogin = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.role || '')
  const isPetOwner = computed(() => role.value === 'pet_owner')
  const isProvider = computed(() => role.value === 'service_provider')
  const isAdmin = computed(() => role.value === 'admin')

  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
    } catch (e) {
      logout()
    }
  }

  function setLoginInfo(loginVO) {
    token.value = loginVO.token
    setToken(loginVO.token)
    userInfo.value = {
      id: loginVO.userId,
      username: loginVO.username,
      nickname: loginVO.nickname,
      avatar: loginVO.avatar,
      role: loginVO.role
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
    router.push('/login')
  }

  return {
    token,
    userInfo,
    isLogin,
    role,
    isPetOwner,
    isProvider,
    isAdmin,
    fetchUserInfo,
    setLoginInfo,
    logout
  }
})
