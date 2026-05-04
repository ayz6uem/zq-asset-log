import axios from 'axios'
import { useUserStore } from '../stores/userStore'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    const token = useUserStore.getState().token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code === 200) {
      return data
    }
    return Promise.reject(new Error(data.message || '请求失败'))
  },
  (error) => {
    if (error.response?.status === 401) {
      useUserStore.getState().logout()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const requestApi = {
  create: (data) => api.post('/requests', data),
  getMyRequests: (params) => api.get('/requests/mine', { params }),
  getAllRequests: (params) => api.get('/requests', { params }),
  getById: (id) => api.get(`/requests/${id}`),
  approve: (id, data) => api.put(`/requests/${id}/approve`, data),
  reject: (id, data) => api.put(`/requests/${id}/reject`, data),
  assign: (id, data) => api.put(`/requests/${id}/assign`, data),
  cancel: (id) => api.put(`/requests/${id}/cancel`),
}

export const assetApi = {
  create: (data) => api.post('/assets', data),
  update: (id, data) => api.put(`/assets/${id}`, data),
  getById: (id) => api.get(`/assets/${id}`),
  query: (params) => api.get('/assets', { params }),
  getMyAssets: () => api.get('/assets/mine'),
  returnAsset: (id, data) => api.post(`/assets/${id}/return`, data),
  scrap: (id, data) => api.put(`/assets/${id}/scrap`, data),
  getQRCode: (id) => api.get(`/assets/${id}/qrcode`, { responseType: 'blob' }),
  export: (params) => api.get('/assets/export', { params, responseType: 'blob' }),
}

export const inventoryApi = {
  create: (data) => api.post('/inventories', data),
  getById: (id) => api.get(`/inventories/${id}`),
  start: (id) => api.put(`/inventories/${id}/start`),
  complete: (id) => api.put(`/inventories/${id}/complete`),
  addRecord: (id, data) => api.post(`/inventories/${id}/records`, data),
  getRecords: (id) => api.get(`/inventories/${id}/records`),
  getReport: (id) => api.get(`/inventories/${id}/report`),
}

export const maintenanceApi = {
  create: (assetId, data) => api.post(`/assets/${assetId}/maintenance`, data),
  getByAsset: (assetId) => api.get(`/assets/${assetId}/maintenance`),
  start: (assetId, id) => api.put(`/assets/${assetId}/maintenance/${id}/start`),
  complete: (assetId, id) => api.put(`/assets/${assetId}/maintenance/${id}/complete`),
}

export const statsApi = {
  getOverview: () => api.get('/stats/overview'),
}

export const authApi = {
  getCurrentUser: () => api.get('/auth/me'),
  login: (data) => api.post('/auth/login', data),
  logout: () => api.post('/auth/logout'),
}

export default api
