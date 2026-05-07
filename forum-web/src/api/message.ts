import request from './client'
import type { BaseResponse } from './types'

export interface Contact {
  id: string
  userName: string
  userAvatar: string
}

export interface MessageItem {
  id: string
  senderId: string
  receiverId: string
  content: string
  isRead: number
  createTime: string
}

export interface SendResult {
  id: string
  receiverId: string
}

export function sendMessage(receiverId: string, content: string): Promise<BaseResponse<SendResult>> {
  return request.post('/message/send', null, { params: { receiverId, content } }).then(r => r.data)
}

export function getContacts(): Promise<BaseResponse<Contact[]>> {
  return request.get('/message/contacts').then(r => r.data)
}

export function getConversation(otherUserId: string, page = 1, pageSize = 20): Promise<BaseResponse<{ records: MessageItem[]; total: number }>> {
  return request.get(`/message/conversation/${otherUserId}`, { params: { page, pageSize } }).then(r => r.data)
}

export function getMessageUnreadCount(): Promise<BaseResponse<number>> {
  return request.get('/message/unread-count').then(r => r.data)
}

export function markConversationRead(otherUserId: string): Promise<BaseResponse<null>> {
  return request.post(`/message/read/${otherUserId}`).then(r => r.data)
}
