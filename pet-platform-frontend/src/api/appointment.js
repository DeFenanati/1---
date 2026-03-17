import request from './index'

export const createAppointment = (data) => request.post('/api/appointment', data)
export const getAppointmentDetail = (id) => request.get(`/api/appointment/${id}`)
export const getMyAppointments = (params) => request.get('/api/appointment/my', { params })
export const cancelAppointment = (id, reason) => request.post(`/api/appointment/${id}/cancel`, null, { params: { reason } })
export const getProviderAppointments = (params) => request.get('/api/appointment/provider', { params })
export const confirmAppointment = (id) => request.post(`/api/appointment/${id}/confirm`)
export const rejectAppointment = (id, reason) => request.post(`/api/appointment/${id}/reject`, null, { params: { reason } })
export const completeAppointment = (id) => request.post(`/api/appointment/${id}/complete`)
