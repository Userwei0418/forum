import request from './client'
import type { BaseResponse } from './types'

export interface SensitiveWord {
  id: string
  word: string
  level: string
  category: string
  status: number
}

export function getSensitiveWordPage(page: number, pageSize: number): Promise<BaseResponse<any>> {
  return request.get('/admin/sensitive-word/page', { params: { page, pageSize } }).then(r => r.data)
}

export function addSensitiveWord(word: string, level: string): Promise<BaseResponse<null>> {
  return request.post('/admin/sensitive-word/add', { word, level }).then(r => r.data)
}

export function deleteSensitiveWord(id: string): Promise<BaseResponse<null>> {
  return request.delete(`/admin/sensitive-word/${id}`).then(r => r.data)
}

export function reloadSensitiveWords(): Promise<BaseResponse<null>> {
  return request.post('/admin/sensitive-word/reload').then(r => r.data)
}
