import request from './client'
import type { BaseResponse } from './types'

export interface NotificationItem {
  id: string
  userId: string
  senderId: string
  type: string
  targetId: string
  targetType: string
  content: string
  isRead: number
  createTime: string
}

export function getNotifications(page = 1, pageSize = 20): Promise<BaseResponse<{ records: NotificationItem[], total: number }>> {
  return request.get('/notification/page', { params: { page, pageSize } }).then(r => r.data)
}

export function getUnreadCount(): Promise<BaseResponse<number>> {
  return request.get('/notification/unread-count').then(r => r.data)
}

export function markRead(id: string): Promise<BaseResponse<null>> {
  return request.post(`/notification/read/${id}`).then(r => r.data)
}

export function markAllRead(): Promise<BaseResponse<null>> {
  return request.post('/notification/read-all').then(r => r.data)
}
