import axios from "axios"

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || ""
})

http.interceptors.request.use(config => {
  const token = localStorage.getItem("admin_token")
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(response => {
  if (response.data && response.data.success) {
    return response.data.data
  }
  return Promise.reject(new Error(response.data?.message || "请求失败"))
}, error => Promise.reject(new Error(error.response?.data?.message || error.message)))

export function hasPermission(code) {
  const permissions = JSON.parse(localStorage.getItem("permissions") || "[]")
  return permissions.includes(code)
}
