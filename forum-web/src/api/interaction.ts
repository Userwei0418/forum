import request from './client'
import type { BaseResponse } from './types'

export function toggleLike(targetId: string, targetType: string): Promise<BaseResponse<{ liked: boolean }>> {
  return request.post('/interaction/like', null, { params: { targetId, targetType } }).then(r => r.data)
}

export function isLiked(targetId: string, targetType: string): Promise<BaseResponse<{ liked: boolean }>> {
  return request.get('/interaction/like/status', { params: { targetId, targetType } }).then(r => r.data)
}

export function toggleFavorite(postId: string): Promise<BaseResponse<{ favorited: boolean }>> {
  return request.post('/interaction/favorite', null, { params: { postId } }).then(r => r.data)
}

export function isFavorited(postId: string): Promise<BaseResponse<{ favorited: boolean }>> {
  return request.get('/interaction/favorite/status', { params: { postId } }).then(r => r.data)
}

export function getFavorites(page = 1, pageSize = 20): Promise<BaseResponse<any[]>> {
  return request.get('/interaction/favorites', { params: { page, pageSize } }).then(r => r.data)
}
