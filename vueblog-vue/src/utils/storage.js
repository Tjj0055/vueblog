const TOKEN_KEY = "token"
const USER_INFO_KEY = "userInfo"

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getUserInfo() {
  return JSON.parse(sessionStorage.getItem(USER_INFO_KEY))
}

export function setUserInfo(userInfo) {
  sessionStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo))
}

export function clearAuth() {
  setToken('')
  setUserInfo('')
}

// 需要认证的请求统一带上 token 请求头
export function authConfig() {
  return {
    headers: {
      "Authorization": getToken()
    }
  }
}
