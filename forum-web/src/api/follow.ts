import request from './client'
import type { BaseResponse } from './types'

export function toggleFollow(followingId: string, followType: string): Promise<BaseResponse<{ following: boolean }>> {
  return request.post('/follow/toggle', null, { params: { followingId, followType } }).then(r => r.data)
}

export function isFollowing(followingId: string, followType: string): Promise<BaseResponse<{ following: boolean }>> {
  return request.get('/follow/status', { params: { followingId, followType } }).then(r => r.data)
}

export function getFollowing(userId: string, followType?: string, page = 1, pageSize = 20): Promise<BaseResponse<any[]>> {
  return request.get(`/follow/following/${userId}`, { params: { followType, page, pageSize } }).then(r => r.data)
}

export function getFollowers(userId: string, page = 1, pageSize = 20): Promise<BaseResponse<any[]>> {
  return request.get(`/follow/followers/${userId}`, { params: { page, pageSize } }).then(r => r.data)
}

export function getFollowCounts(userId: string): Promise<BaseResponse<{ followingCount: number, followerCount: number }>> {
  return request.get(`/follow/counts/${userId}`).then(r => r.data)
}
