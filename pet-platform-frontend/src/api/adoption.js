import request from './index'

export const publishAdoption = (data) => request.post('/api/adoption', data)
export const updateAdoption = (id, data) => request.put(`/api/adoption/${id}`, data)
export const deleteAdoption = (id) => request.del(`/api/adoption/${id}`)
export const getAdoptionDetail = (id) => request.get(`/api/adoption/${id}`)
export const getAdoptionList = (params) => request.get('/api/adoption/list', { params })
export const getMyAdoptions = (params) => request.get('/api/adoption/my', { params })
export const applyAdoption = (id, data) => request.post(`/api/adoption/${id}/apply`, data)
export const getAdoptionApplications = (id) => request.get(`/api/adoption/${id}/applications`)
export const approveApplication = (applicationId) => request.post(`/api/adoption/application/${applicationId}/approve`)
export const rejectApplication = (applicationId, reason) => request.post(`/api/adoption/application/${applicationId}/reject`, null, { params: { reason } })
