import request from './client'
import type { BaseResponse } from './types'

export interface UserPointsData {
  id: string
  userId: string
  points: number
  level: number
  exp: number
}

export function getMyPoints(): Promise<BaseResponse<UserPointsData>> {
  return request.get('/points/my').then(r => r.data)
}

export function checkIn(): Promise<BaseResponse<UserPointsData>> {
  return request.post('/points/check-in').then(r => r.data)
}
