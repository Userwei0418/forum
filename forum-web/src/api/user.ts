import request from './client'
import type { BaseResponse } from './types'

export interface UserProfile {
  id: string
  userName: string
  userAvatar: string
  userProfile: string
  userGender: string
  roles: string[]
  postCount: number
  commentCount: number
  likeReceivedCount: number
  createTime: string
}

export function getUserProfile(id: string): Promise<BaseResponse<UserProfile>> {
  return request.get(`/user/${id}/profile`).then(r => r.data)
}

export function nukeUser(userId: string): Promise<BaseResponse<boolean>> {
  return request.post(`/user/admin/nuke/${userId}`).then(r => r.data)
}

