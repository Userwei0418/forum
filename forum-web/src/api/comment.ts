import request from './client'
import type { BaseResponse, PageResult, CommentVO } from './types'

export function getCommentPage(params: {
  current?: number
  pageSize?: number
  postId: string
  parentId?: string
  sortField?: string
  sortOrder?: string
}): Promise<BaseResponse<PageResult<CommentVO>>> {
  return request.get('/comment/page', { params }).then(r => r.data)
}

export function createComment(data: {
  postId: string
  parentId?: string
  replyToUserId?: string
  content: string
  isAnonymous?: number
}): Promise<BaseResponse<string>> {
  return request.post('/comment/add', data).then(r => r.data)
}

export function deleteComment(id: string): Promise<BaseResponse<null>> {
  return request.delete(`/comment/${id}`).then(r => r.data)
}

export function getAdminCommentPage(params: {
  current?: number
  pageSize?: number
  status?: string
  keyword?: string
  userId?: string
  postId?: string
}): Promise<BaseResponse<any>> {
  return request.get('/comment/admin/page', { params }).then(r => r.data)
}

export function adminBatchDeleteComments(ids: string[]): Promise<BaseResponse<null>> {
  return request.post('/comment/admin/batch-delete', ids).then(r => r.data)
}

export function adminDeleteComment(id: string): Promise<BaseResponse<null>> {
  return request.delete(`/comment/admin/${id}`).then(r => r.data)
}
