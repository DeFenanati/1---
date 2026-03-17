import request from './index'

export const publishService = (data) => request.post('/api/service', data)
export const updateService = (id, data) => request.put(`/api/service/${id}`, data)
export const deleteService = (id) => request.del(`/api/service/${id}`)
export const getServiceDetail = (id) => request.get(`/api/service/${id}`)
export const getServiceList = (params) => request.get('/api/service/list', { params })
export const getMyServices = (params) => request.get('/api/service/my', { params })
export const getServiceCategories = () => request.get('/api/service/categories')
