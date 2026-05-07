import request from './client'
import type { BaseResponse, PageResult, PostVO, PostDetailVO } from './types'

export interface PostQueryParams {
  current?: number
  pageSize?: number
  categoryId?: string
  tagId?: string
  userId?: string
  followingUserId?: string
  status?: string
  postType?: string
  keyword?: string
  isTop?: number
  isFeatured?: number
  sortField?: string
  sortOrder?: string
}

export function getPostPage(params: PostQueryParams): Promise<BaseResponse<PageResult<PostVO>>> {
  return request.get('/post/page', { params }).then(r => r.data)
}

export function getPostDetail(id: string): Promise<BaseResponse<PostDetailVO>> {
  return request.get(`/post/detail/${id}`).then(r => r.data)
}

export function createPost(data: {
  categoryId: string
  title: string
  content: string
  contentHtml?: string
  postType?: string
  isAnonymous?: number
  tagIds?: string[]
  isDraft?: number
}): Promise<BaseResponse<string>> {
  return request.post('/post/add', data).then(r => r.data)
}

export function updatePost(data: {
  id: string
  title?: string
  content?: string
  contentHtml?: string
  postType?: string
  isAnonymous?: number
  tagIds?: string[]
}): Promise<BaseResponse<null>> {
  return request.post('/post/update', data).then(r => r.data)
}

export function deletePost(id: string): Promise<BaseResponse<null>> {
  return request.delete(`/post/${id}`).then(r => r.data)
}

export function setPostTop(id: string, isTop: number): Promise<BaseResponse<null>> {
  return request.post('/post/top', { id, isTop }).then(r => r.data)
}

export function setPostFeatured(id: string, isFeatured: number): Promise<BaseResponse<null>> {
  return request.post('/post/featured', { id, isFeatured }).then(r => r.data)
}
