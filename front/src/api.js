/**
 * 前端API工具，封装与后端的HTTP交互
 */
/**
 * 前端API工具，封装与后端的HTTP交互，并自动附加令牌
 */
const BASE = (typeof import.meta !== 'undefined' && import.meta.env && import.meta.env.VITE_API_BASE_URL) || 'http://localhost:8080/api'
let token = localStorage.getItem('token') || ''

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    ...options,
  })
  if (!res.ok) throw new Error(`请求失败: ${res.status}`)
  return res.status === 204 ? null : res.json()
}

export const api = {
  // auth
  setToken(t) { token = t; localStorage.setItem('token', t) },
  clearToken() { token = ''; localStorage.removeItem('token') },
  register(body) { return request('/auth/register', { method: 'POST', body: JSON.stringify(body) }) },
  login(body) { return request('/auth/login', { method: 'POST', body: JSON.stringify(body) }) },
  me() { return request('/me') },
  updateMe(body) { return request('/me', { method: 'PUT', body: JSON.stringify(body) }) },

  // foods
  getFoods() { return request('/foods') },
  createFood(body) { return request('/foods', { method: 'POST', body: JSON.stringify(body) }) },
  updateFood(id, body) { return request(`/foods/${id}`, { method: 'PUT', body: JSON.stringify(body) }) },
  deleteFood(id) { return request(`/foods/${id}`, { method: 'DELETE' }) },

  // exercise types
  getExerciseTypes() { return request('/exercise-types') },
  createExerciseType(body) { return request('/exercise-types', { method: 'POST', body: JSON.stringify(body) }) },
  updateExerciseType(id, body) { return request(`/exercise-types/${id}`, { method: 'PUT', body: JSON.stringify(body) }) },
  deleteExerciseType(id) { return request(`/exercise-types/${id}`, { method: 'DELETE' }) },

  // daily logs
  getDailySummary(date) { return request(`/daily-logs/${date}`) },
  addIntake(date, body) { return request(`/daily-logs/${date}/intakes`, { method: 'POST', body: JSON.stringify(body) }) },
  addExercise(date, body) { return request(`/daily-logs/${date}/exercises`, { method: 'POST', body: JSON.stringify(body) }) },

  // weights & stats
  getWeights() { return request('/weights') },
  addWeight(body) { return request('/weights', { method: 'POST', body: JSON.stringify(body) }) },
  last7days() { return request('/stats/last7days') },

  // ai
  async estimateCalories(file) {
    const headers = token ? { Authorization: `Bearer ${token}` } : {}
    const fd = new FormData()
    fd.append('file', file)
    const res = await fetch(`${BASE}/ai/estimate-calories`, { method: 'POST', headers, body: fd })
    if (!res.ok) throw new Error(`请求失败: ${res.status}`)
    return res.json()
  },
}
