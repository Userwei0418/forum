import request from './client'
import type { BaseResponse } from './types'

export interface VerificationRequestVO {
  id: string
  userId: string
  userName: string
  userAccount: string
  requestType: string
  realName: string
  campusEmail: string
  studentId: string
  reason: string
  status: string
  reviewerId: string
  reviewNote: string
  createTime: string
  updateTime: string
}

export function applyVerification(data: {
  requestType: string
  realName: string
  campusEmail: string
  studentId: string
  reason?: string
}): Promise<BaseResponse<null>> {
  return request.post('/verify/apply', data).then(r => r.data)
}

export function getMyRequest(): Promise<BaseResponse<VerificationRequestVO | null>> {
  return request.get('/verify/my-request').then(r => r.data)
}

export function getVerificationPage(page = 1, pageSize = 20, status?: string): Promise<BaseResponse<{ records: VerificationRequestVO[]; total: number }>> {
  return request.get('/verify/admin/page', { params: { page, pageSize, status } }).then(r => r.data)
}

export function reviewVerification(data: {
  requestId: string
  status: string
  reviewNote?: string
}): Promise<BaseResponse<null>> {
  return request.post('/verify/admin/review', data).then(r => r.data)
}
