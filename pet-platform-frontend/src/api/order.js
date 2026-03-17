import request from './index'

export const createOrder = (data) => request.post('/api/order/create', data)
export const getOrderDetail = (id) => request.get(`/api/order/${id}`)
export const getMyOrders = (params) => request.get('/api/order/my', { params })
export const cancelOrder = (id, reason) => request.post(`/api/order/${id}/cancel`, null, { params: { reason } })
export const payOrder = (id, data) => request.post(`/api/order/${id}/pay`, null, { params: { payMethod: data?.payMethod || 'wechat' } })
export const completeOrder = (id) => request.post(`/api/order/${id}/complete`)
export const acceptOrder = (id) => request.post(`/api/order/${id}/accept`)
export const getProviderOrders = (params) => request.get('/api/order/provider', { params })
