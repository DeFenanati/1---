import request from './index'

export const addPet = (data) => request.post('/api/pet', data)
export const updatePet = (id, data) => request.put(`/api/pet/${id}`, data)
export const deletePet = (id) => request.del(`/api/pet/${id}`)
export const getPetDetail = (id) => request.get(`/api/pet/${id}`)
export const getMyPets = () => request.get('/api/pet/my')
