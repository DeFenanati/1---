import request from './index'

export const getProfile = () => request.get('/api/user/profile')
export const updateProfile = (data) => request.put('/api/user/profile', data)
export const updatePassword = (data) => request.put('/api/user/password', data)
export const getUserPublicInfo = (id) => request.get(`/api/user/${id}/public`)
