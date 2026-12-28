import http from './http'

export interface AuthResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  userId: string
  meiId: string
}

export async function register(payload: { name: string; email: string; password: string }) {
  const { data } = await http.post<AuthResponse>('/auth/register', payload)
  return data
}

export async function login(payload: { email: string; password: string }) {
  const { data } = await http.post<AuthResponse>('/auth/login', payload)
  return data
}

export async function fetchMe() {
  const { data } = await http.get('/me')
  return data
}

export async function fetchMei() {
  const { data } = await http.get('/mei')
  return data
}

export async function updateMei(payload: Record<string, string | null>) {
  const { data } = await http.put('/mei', payload)
  return data
}

export async function fetchCurrentPlan() {
  const { data } = await http.get('/plans/current')
  return data
}
