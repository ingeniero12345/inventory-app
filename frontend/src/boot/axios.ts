import { boot } from 'quasar/wrappers'
import axios, { type AxiosInstance } from 'axios'
import { Notify } from 'quasar'

declare module 'vue' {
  interface ComponentCustomProperties {
    $axios: typeof axios
    $api: AxiosInstance
  }
}

// In Docker: use relative URL so Nginx proxy handles routing to backend
// In local dev: use env variable (quasar dev server proxies /api → localhost:8080)
const baseURL = process.env.DEV
  ? (process.env.API_URL || 'http://localhost:8080')
  : ''   // Empty = relative URL, Nginx proxy takes over in production

export const api = axios.create({
  baseURL,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    } else if (status === 403) {
      Notify.create({ type: 'negative', message: 'Access denied.' })
    } else if (status === 404) {
      Notify.create({ type: 'warning', message: message || 'Not found.' })
    } else if (status && status >= 500) {
      Notify.create({ type: 'negative', message: 'Server error. Try again.' })
    }
    return Promise.reject(error)
  }
)

export default boot(({ app }) => {
  app.config.globalProperties.$axios = axios
  app.config.globalProperties.$api = api
})
