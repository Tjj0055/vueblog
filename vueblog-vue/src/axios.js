import axios from 'axios'
import Element from 'element-ui'
import router from './router'
import store from './store'


axios.defaults.baseURL = "http://localhost:8081"

const showError = (message) => {
  Element.Message.error(message || '请求失败，请稍后再试', {duration: 3 * 1000})
}

const toLogin = () => {
  store.commit("REMOVE_INFO")
  if (router.currentRoute.path !== '/login') {
    router.push("/login")
  }
}

// 前置拦截
axios.interceptors.request.use(config => {
  const token = localStorage.getItem("token")
  if (token && !config.headers["Authorization"]) {
    config.headers["Authorization"] = token
  }
  return config
}, error => Promise.reject(error))

axios.interceptors.response.use(response => {
    const res = response.data || {}

    if (res.code === 200) {
      return response
    }

    if (res.code === 401) {
      toLogin()
    }

    showError(res.msg)
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  error => {
    const response = error.response

    if (response) {
      const message = (response.data && response.data.msg) || error.message
      error.message = message

      if (response.status === 401) {
        toLogin()
      }

      showError(message)
    } else {
      // 请求未到达服务端（网络错误、超时、跨域失败等）
      showError('网络异常，请检查网络连接后重试')
    }

    return Promise.reject(error)
  }
)
