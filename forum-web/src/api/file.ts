import request from './client'
import type { BaseResponse } from './types'

export interface UploadResult {
  fileName: string
  fileUrl: string
  fileSize: number
  fileType: string
  attachmentId?: string
}

export function uploadFile(file: File, postId?: string): Promise<BaseResponse<UploadResult>> {
  const formData = new FormData()
  formData.append('file', file)
  if (postId) {
    formData.append('postId', postId)
  }
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000,
  }).then(r => r.data)
}
