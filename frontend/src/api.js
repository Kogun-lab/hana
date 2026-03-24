import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:10010',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.message || error.message || '请求失败'
    return Promise.reject(new Error(message))
  }
)

export const login = payload => request.post('/api/user/login', payload)

export const register = payload => request.post('/api/user/register', payload)

export const fetchBrands = () => request.get('/api/product/brands')

export const fetchProducts = params => request.get('/api/product/list', { params })

export const fetchProductDetail = id => request.get(`/api/product/${id}`)

export const fetchOrders = params => request.get('/api/order/list', { params })

export const fetchOrderDetail = id => request.get(`/api/order/${id}`)

export const fetchCartOverview = params => request.get('/api/order/cart/overview', { params })

export const fetchAdminDashboard = () => request.get('/api/admin/dashboard')

export const fetchAdminProducts = params => request.get('/api/admin/products', { params })

export const fetchAdminOrders = params => request.get('/api/admin/orders', { params })

export const toggleProductSale = (id, isSale) =>
  request.post(`/api/admin/products/${id}/sale`, null, { params: { isSale } })
