import request from './client'
import type { BaseResponse, TagVO } from './types'

export function getTagList(): Promise<BaseResponse<TagVO[]>> {
  return request.get('/tag/list').then(r => r.data)
}

export function getTagPage(params: {
  current?: number
  pageSize?: number
  keyword?: string
  category?: string
}): Promise<BaseResponse<any>> {
  return request.get('/tag/page', { params }).then(r => r.data)
}

export function createTag(name: string, category?: string): Promise<BaseResponse<string>> {
  return request.post('/tag/add', { name, category }).then(r => r.data)
}

export function resolveTags(names: string[]): Promise<BaseResponse<TagVO[]>> {
  return request.post('/tag/resolve', names).then(r => r.data)
}
