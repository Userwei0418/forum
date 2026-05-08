import request from './client'
import type { BaseResponse, CategoryTreeNode, CategoryItem } from './types'

export function getCategoryTree(): Promise<BaseResponse<CategoryTreeNode[]>> {
  return request.get('/category/tree').then(r => r.data)
}

export function getCategoryList(parentId?: string): Promise<BaseResponse<CategoryItem[]>> {
  return request.get('/category/list', { params: { parentId } }).then(r => r.data)
}

export function updateCategory(data: {
  id: string
  name?: string
  icon?: string
  description?: string
  sort?: number
  parentId?: number
  isAnonymous?: number
  status?: number
}): Promise<BaseResponse<null>> {
  return request.post('/category/update', data).then(r => r.data)
}

