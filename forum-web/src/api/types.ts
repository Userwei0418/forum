// 后端统一响应体（Long 型序列化为 String，避免 JS 精度丢失）
export interface BaseResponse<T> {
  code: number
  message: string
  description?: string
  data: T
  timestamp: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

// Category
export interface CategoryTreeNode {
  id: string
  name: string
  icon: string
  sort: number
  postCount: number
  children: CategoryTreeNode[]
}

export interface CategoryItem {
  id: string
  parentId: string
  name: string
  icon: string
  description: string
  sort: number
  postCount: number
  isAnonymous: number
  status: number
  createTime: string
  updateTime: string
}

// Post
export interface PostVO {
  id: string
  title: string
  postType: string
  isTop: number
  isFeatured: number
  viewCount: number
  likeCount: number
  commentCount: number
  favoriteCount: number
  createTime: string
  authorId: string
  authorName: string
  authorAvatar: string
  categoryId: string
  categoryName: string
  tags: TagVO[]
}

export interface PostDetailVO extends PostVO {
  content: string
  contentHtml: string
  isAnonymous: number
  anonymousId: string
  status: string
  isDraft: number
  updateTime: string
  isLiked: boolean
  isFavorited: boolean
}

// Tag
export interface TagVO {
  id: string
  name: string
  category: string
  useCount: number
  isOfficial: number
}

// Comment
export interface CommentVO {
  id: string
  postId: string
  parentId: string
  replyToUserId: string
  replyToUserName: string
  content: string
  likeCount: number
  isAnonymous: number
  anonymousId: string
  createTime: string
  authorId: string
  authorName: string
  authorAvatar: string
  replies: CommentVO[]
}
