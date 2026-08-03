import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

const loadUserInfo = () => {
  const raw = sessionStorage.getItem("userInfo")
  if (!raw) {
    return {}
  }
  try {
    return JSON.parse(raw) || {}
  } catch (e) {
    console.error('解析本地用户信息失败，已清空', e)
    sessionStorage.removeItem("userInfo")
    return {}
  }
}

export default new Vuex.Store({
  state: {
    token: localStorage.getItem("token") || '',
    userInfo: loadUserInfo()
  },
  mutations: {
    // set
    SET_TOKEN: (state, token) => {
      state.token = token
      localStorage.setItem("token", token)
    },
    SET_USERINFO: (state, userInfo) => {
      state.userInfo = userInfo
      sessionStorage.setItem("userInfo", JSON.stringify(userInfo))
    },
    REMOVE_INFO: (state) => {
      state.token = ''
      state.userInfo = {}
      localStorage.removeItem("token")
      sessionStorage.removeItem("userInfo")
    }

  },
  getters: {
    // get
    getUser: state => {
      return state.userInfo || {}
    }

  },
  actions: {
  },
  modules: {
  }
})
