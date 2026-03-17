import request from './index'

export const publishPost = (data) => request.post('/api/community/post', data)
export const deletePost = (id) => request.del(`/api/community/post/${id}`)
export const getPostDetail = (id) => request.get(`/api/community/post/${id}`)
export const getPostList = (params) => request.get('/api/community/post/list', { params })
export const getMyPosts = (params) => request.get('/api/community/post/my', { params })
export const likePost = (id) => request.post('/api/community/like', null, { params: { targetType: 'post', targetId: id } })
export const addComment = (postId, data) => request.post('/api/community/comment', { ...data, postId })
export const getComments = (id, params) => request.get(`/api/community/post/${id}/comments`, { params })
export const deleteComment = (postId, commentId) => request.del(`/api/community/comment/${commentId}`)
export const toggleFavorite = (targetType, targetId) => request.post('/api/community/favorite', null, { params: { targetType, targetId } })
export const getMyFavorites = (params) => request.get('/api/community/favorite/my', { params })
