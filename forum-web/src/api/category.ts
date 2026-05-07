import request from './client'
import type { BaseResponse, CategoryTreeNode, CategoryItem } from './types'

export function getCategoryTree(): Promise<BaseResponse<CategoryTreeNode[]>> {
  return request.get('/category/tree').then(r => r.data)
}

export function getCategoryList(parentId?: string): Promise<BaseResponse<CategoryItem[]>> {
  return request.get('/category/list', { params: { parentId } }).then(r => r.data)
}
