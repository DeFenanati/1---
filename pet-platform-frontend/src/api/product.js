import request from './index'

export const publishProduct = (data) => request.post('/api/product', data)
export const updateProduct = (id, data) => request.put(`/api/product/${id}`, data)
export const deleteProduct = (id) => request.del(`/api/product/${id}`)
export const getProductDetail = (id) => request.get(`/api/product/${id}`)
export const getProductList = (params) => request.get('/api/product/list', { params })
export const getMyProducts = (params) => request.get('/api/product/my', { params })
export const getProductCategories = () => request.get('/api/product/categories')
