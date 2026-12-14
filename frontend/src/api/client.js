import axios from 'axios'
import keycloak from '../auth/keycloak'

const api = axios.create({ baseURL: '' })
api.interceptors.request.use(async (config) => {
  if (keycloak.authenticated) {
    try { await keycloak.updateToken(30) } catch { await keycloak.login() }
    if (keycloak.token) config.headers.Authorization = `Bearer ${keycloak.token}`
  }
  return config
})

export const errText = (error) => error.response?.data?.detail || error.response?.data?.message || error.message || 'Request failed'
export default api
