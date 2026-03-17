import request from './index'

export const addReview = (data) => request.post('/api/review', data)
export const getReviews = (params) => request.get('/api/review/target', { params })
export const getMyReviews = (params) => request.get('/api/review/my', { params })
export const deleteReview = (id) => request.del(`/api/review/${id}`)
export const replyReview = (id, reply) => request.post(`/api/review/${id}/reply`, null, { params: { reply } })
