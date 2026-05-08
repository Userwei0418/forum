<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { PostVO } from '@/api/types'

const props = defineProps<{
  post: PostVO
  searchKeyword?: string
}>()

const router = useRouter()

const goToPost = () => {
  router.push(`/post/${props.post.id}`)
}

const goToUser = () => {
  if (props.post.isAnonymous === 1) return
  router.push(`/user/${props.post.authorId}`)
}

const goToCategory = (categoryId: string) => {
  router.push(`/category/${categoryId}`)
}

const goToTag = (tagId: string) => {
  router.push(`/category/0?tagId=${tagId}`)
}

const getTypeColor = (type: string) => {
  const map: Record<string, string> = { NORMAL: '', RESOURCE: 'success', JOB: 'warning', QUESTION: 'danger' }
  return map[type] || 'info'
}

const getTypeLabel = (type: string) => {
  const map: Record<string, string> = { NORMAL: '讨论', RESOURCE: '资源', JOB: '求职', QUESTION: '问答' }
  return map[type] || type
}

const formatTime = (t: string) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  return d.toLocaleDateString('zh-CN')
}

// Highlight search keywords
const displayTitle = computed(() => {
  const title = props.post.title || ''
  if (!props.searchKeyword) return title
  const regex = new RegExp(`(${props.searchKeyword})`, 'gi')
  return title.replace(regex, '<mark>$1</mark>')
})
</script>

<template>
  <article class="post-card" @click="goToPost">
    <div class="post-card-body">
      <div class="post-card-content">
        <div class="post-card-header">
          <el-tag v-if="post.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
          <el-tag v-if="post.isFeatured" type="warning" size="small" effect="dark" style="margin-left: 6px">精华</el-tag>
          <el-tag :type="getTypeColor(post.postType) as any" size="small" style="margin-left: 6px">{{ getTypeLabel(post.postType) }}</el-tag>
        </div>
        
        <h3 class="post-card-title" v-html="displayTitle"></h3>
        
        <div v-if="post.tags && post.tags.length > 0" class="post-card-tags" @click.stop>
          <el-tag
            v-for="tag in post.tags"
            :key="tag.id"
            size="small"
            type="info"
            effect="plain"
            class="clickable-tag"
            @click="goToTag(tag.id)"
          >
            {{ tag.name }}
          </el-tag>
        </div>
        
        <div class="post-card-meta">
          <span 
            class="meta-author" 
            :class="{ 'is-clickable': post.isAnonymous !== 1 }"
            @click.stop="goToUser"
          >
            <el-avatar :size="24" :src="post.authorAvatar" />
            <span>{{ post.authorName }}</span>
          </span>
          <span class="meta-cat" @click.stop="goToCategory(post.categoryId)">
            {{ post.categoryName }}
          </span>
          <span class="meta-time">{{ formatTime(post.createTime) }}</span>
          
          <span class="meta-spacer" />
          
          <div class="meta-stats">
            <span class="meta-stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
            <span class="meta-stat"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
            <span class="meta-stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
          </div>
        </div>
      </div>
    </div>
  </article>
</template>

<style scoped>
.post-card {
  background: var(--card-bg);
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.post-card:hover {
  border-color: var(--brand-color);
  box-shadow: var(--card-hover-shadow);
  transform: translateY(-2px);
}

.post-card-body {
  padding: 16px 20px;
}

.post-card-header {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.post-card-title {
  font-size: 17px;
  font-weight: 600;
  margin: 0 0 10px 0;
  line-height: 1.5;
  color: var(--text-primary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-card:hover .post-card-title {
  color: var(--brand-color);
}

:deep(mark) {
  background-color: rgba(255, 212, 59, 0.4);
  color: inherit;
  padding: 0 2px;
  border-radius: 2px;
}

.post-card-tags {
  margin-bottom: 12px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.clickable-tag {
  cursor: pointer;
  border-radius: 4px;
}

.clickable-tag:hover {
  background-color: var(--brand-color);
  color: white;
  border-color: var(--brand-color);
}

.post-card-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--text-muted);
  flex-wrap: wrap;
}

.meta-author {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-weight: 500;
}

.meta-author.is-clickable {
  cursor: pointer;
}

.meta-author.is-clickable:hover {
  color: var(--brand-color);
}

.meta-cat {
  color: var(--brand-color);
  padding: 2px 10px;
  background: var(--hover-bg);
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.meta-cat:hover {
  background: rgba(79, 110, 247, 0.15);
}

.meta-spacer {
  flex: 1;
}

.meta-stats {
  display: flex;
  gap: 16px;
}

.meta-stat {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* Mobile Responsive */
@media (max-width: 600px) {
  .post-card-body {
    padding: 14px 16px;
  }
  
  .post-card-title {
    font-size: 16px;
  }
  
  .post-card-meta {
    gap: 8px;
  }
  
  .meta-stats {
    width: 100%;
    justify-content: flex-start;
    margin-top: 8px;
    padding-top: 8px;
    border-top: 1px dashed var(--border-color);
  }
  
  .meta-spacer {
    display: none;
  }
}
</style>
