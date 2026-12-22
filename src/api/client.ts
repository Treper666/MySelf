import type { Profile } from '../data/profile'

const TOKEN_KEY = 'myself_admin_token'
const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/$/, '')

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export interface LoginResponse {
  token: string
  username: string
  expiresIn: number
}

export interface MeResponse {
  username: string
}

export interface UploadResponse {
  url: string
  originalName: string
  size: number
  contentType: string
}

export interface MessageResponse {
  message: string
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
}

function resolveUrl(path: string) {
  if (/^https?:\/\//i.test(path)) return path
  return `${API_BASE}${path}`
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (init.body && !(init.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  let response: Response
  try {
    response = await fetch(resolveUrl(path), { ...init, headers })
  } catch {
    throw new ApiError(0, '无法连接后端服务，请确认后端已启动。')
  }

  const contentType = response.headers.get('content-type') ?? ''
  const data = contentType.includes('application/json') ? await response.json() : null

  if (!response.ok) {
    if (response.status === 401 && path !== '/api/auth/login') clearToken()
    const message = typeof data?.message === 'string' ? data.message : `请求失败（${response.status}）`
    throw new ApiError(response.status, message)
  }

  return data as T
}

export function getPublicProfile() {
  return request<Profile>('/api/public/profile')
}

export function login(username: string, password: string) {
  return request<LoginResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  })
}

export function getMe() {
  return request<MeResponse>('/api/auth/me')
}

export function updateProfile(profile: Profile) {
  return request<Profile>('/api/admin/profile', {
    method: 'PUT',
    body: JSON.stringify(profile),
  })
}

export function uploadFile(file: File, type: 'avatar' | 'resume' | 'image') {
  const formData = new FormData()
  formData.append('file', file)
  return request<UploadResponse>(`/api/admin/upload?type=${type}`, {
    method: 'POST',
    body: formData,
  })
}

export function changePassword(currentPassword: string, newPassword: string) {
  return request<MessageResponse>('/api/auth/change-password', {
    method: 'POST',
    body: JSON.stringify({ currentPassword, newPassword }),
  })
}