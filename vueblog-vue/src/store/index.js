import Vue from 'vue'
import Vuex from 'vuex'
import {clearAuth, getUserInfo, setToken, setUserInfo} from '../utils/storage'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: '',
    userInfo: getUserInfo()
  },
  mutations: {
    // set
    SET_TOKEN: (state, token) => {
      state.token = token
      setToken(token)
    },
    SET_USERINFO: (state, userInfo) => {
      state.userInfo = userInfo
      setUserInfo(userInfo)
    },
    REMOVE_INFO: (state) => {
      state.token = ''
      state.userInfo = {}
      clearAuth()
    }

  },
  getters: {
    // get
    getUser: state => {
      return state.userInfo
    }

  },
  actions: {
  },
  modules: {
  }
})
