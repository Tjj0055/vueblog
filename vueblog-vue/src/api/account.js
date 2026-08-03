import axios from 'axios'
import {authConfig} from '../utils/storage'

export function login(loginForm) {
  return axios.post('/login', loginForm)
}

export function logout() {
  return axios.get("/logout", authConfig())
}
