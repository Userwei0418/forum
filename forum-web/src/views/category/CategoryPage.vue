<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostPage } from '@/api/post'
import { getTagList } from '@/api/tag'
import { getCategoryTree } from '@/api/category'
import type { PostVO, TagVO } from '@/api/types'

const route = useRoute()
const router = useRouter()

const posts = ref<PostVO[]>([])
const loading = ref(false)
const currentPage = ref(1)
const total = ref(0)
const pageSize = 15
const pageTitle = ref('全部帖子')

const tags = ref<TagVO[]>([])
const categories = ref<any[]>([])

const loadPosts = async () => {
  loading.value = true
  try {
    const id = route.params.id as string
    const tagId = route.query.tagId as string | undefined
    const keyword = route.query.keyword as string | undefined
    const res = await getPostPage({
      current: currentPage.value,
      pageSize,
      categoryId: id !== '0' ? id : undefined,
      tagId: tagId,
      keyword: keyword,
      sortField: 'createTime',
      sortOrder: 'desc',
    })
    posts.value = res.data?.records ?? []
    total.value = res.data?.total ?? 0

    if (keyword) {
      pageTitle.value = `搜索: ${keyword}`
    } else if (tagId) {
      const first = posts.value[0]
      pageTitle.value = `标签: ${first?.tags?.find(t => t.id === tagId)?.name || tagId}`
    } else if (posts.value.length > 0) {
      pageTitle.value = posts.value[0].categoryName || '全部帖子'
    }
  } finally {
    loading.value = false
  }
}

const loadSidebar = async () => {
  try {
    const [tagRes, catRes] = await Promise.all([getTagList(), getCategoryTree()])
    tags.value = (tagRes.data ?? []).sort((a, b) => b.useCount - a.useCount)
    categories.value = catRes.data ?? []
  } catch { /* */ }
}

const goToPost = (id: string) => router.push(`/post/${id}`)
const goToUser = (id: string) => router.push(`/user/${id}`)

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
  if (diff < 3600000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)} 小时前`
  return d.toLocaleDateString('zh-CN')
}

watch([() => route.params.id, () => route.query.tagId, () => route.query.keyword], () => {
  currentPage.value = 1
  loadPosts()
})

onMounted(() => {
  loadPosts()
  loadSidebar()
})
</script>

<template>
  <div class="category-page">
    <div class="cat-layout">
      <!-- Main -->
      <div class="cat-main">
        <!-- Breadcrumb / Title -->
        <div class="cat-title-bar">
          <h2 class="cat-title">{{ pageTitle }}</h2>
          <span class="cat-total">共 {{ total }} 篇帖子</span>
        </div>

        <div v-loading="loading" element-loading-background="transparent">
          <template v-if="posts.length > 0">
            <article
              v-for="post in posts"
              :key="post.id"
              class="post-card"
              @click="goToPost(post.id)"
            >
              <div class="post-card-header">
                <el-tag v-if="post.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
                <el-tag v-if="post.isFeatured" type="warning" size="small" effect="dark" style="margin-left:6px">精华</el-tag>
                <el-tag :type="getTypeColor(post.postType) as any" size="small" style="margin-left:6px">{{ getTypeLabel(post.postType) }}</el-tag>
              </div>
              <h3 class="post-card-title">{{ post.title }}</h3>
              <div v-if="post.tags && post.tags.length > 0" class="post-card-tags">
                <el-tag
                  v-for="tag in post.tags"
                  :key="tag.id"
                  size="small"
                  type="info"
                  effect="plain"
                  @click.stop="router.push(`/category/0?tagId=${tag.id}`)"
                >{{ tag.name }}</el-tag>
              </div>
              <div class="post-card-meta">
                <span class="meta-author" @click.stop="goToUser(post.authorId)">
                  <el-avatar :size="22" :src="post.authorAvatar" />
                  {{ post.authorName }}
                </span>
                <span class="meta-spacer" />
                <span class="meta-stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span class="meta-stat"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
                <span class="meta-stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
                <span class="meta-time">{{ formatTime(post.createTime) }}</span>
              </div>
            </article>

            <el-pagination
              v-if="total > pageSize"
              :current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              background
              style="margin-top:24px; justify-content:center; display:flex"
              @current-change="(p: number) => { currentPage = p; loadPosts() }"
            />
          </template>
          <el-empty v-else description="暂无帖子" :image-size="80" />
        </div>
      </div>

      <!-- Sidebar -->
      <aside class="cat-sidebar">
        <!-- Sub-categories -->
        <div class="sidebar-card">
          <div class="sidebar-card-title">板块分类</div>
          <template v-for="cat in categories" :key="cat.id">
            <div class="sb-cat-group">
              <div class="sb-cat-parent">{{ cat.name }}</div>
              <div
                v-for="child in cat.children"
                :key="child.id"
                class="sb-cat-child"
                :class="{ active: route.params.id === child.id }"
                @click="router.push(`/category/${child.id}`)"
              >
                {{ child.name }}
                <span class="sb-cat-count">{{ child.postCount }}</span>
              </div>
            </div>
          </template>
        </div>

        <!-- Hot Tags -->
        <div class="sidebar-card">
          <div class="sidebar-card-title">热门标签</div>
          <div class="tags-cloud">
            <span
              v-for="tag in tags.slice(0, 20)"
              :key="tag.id"
              class="tag-chip"
              @click="router.push(`/category/0?tagId=${tag.id}`)"
            >
              {{ tag.name }}
            </span>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.category-page { width: 100%; }

.cat-layout {
  display: flex;
  gap: 24px;
}

.cat-main { flex: 1; min-width: 0; }

.cat-title-bar {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 16px;
}
.cat-title { font-size: 22px; font-weight: 700; color: #1a1a2e; margin: 0; }
.cat-total { font-size: 14px; color: #999; }

/* Post Cards */
.post-card {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 10px;
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  border: 1px solid transparent;
}
.post-card:hover {
  border-color: var(--el-color-primary-light-6);
  box-shadow: 0 2px 12px rgba(64,128,255,0.08);
  transform: translateY(-1px);
}
.post-card-header { margin-bottom: 8px; }
.post-card-title {
  font-size: 17px;
  font-weight: 600;
  margin: 0 0 8px 0;
  line-height: 1.4;
  color: #1a1a2e;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.post-card:hover .post-card-title { color: var(--el-color-primary); }
.post-card-tags { margin-bottom: 8px; display: flex; gap: 4px; flex-wrap: wrap; }
.post-card-tags .el-tag { cursor: pointer; font-size: 11px; }

.post-card-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #999;
}
.meta-author { display: flex; align-items: center; gap: 6px; color: #555; font-weight: 500; font-size: 13px; }
.meta-author:hover { color: var(--el-color-primary); }
.meta-spacer { flex: 1; }
.meta-stat { display: flex; align-items: center; gap: 2px; }
.meta-time { font-size: 12px; }

/* Sidebar */
.cat-sidebar { width: 250px; flex-shrink: 0; }
.sidebar-card {
  background: #fff;
  border-radius: 10px;
  padding: 16px 18px;
  margin-bottom: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.sidebar-card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.sb-cat-parent {
  font-size: 14px;
  font-weight: 600;
  padding: 6px 0 4px;
  color: #555;
}
.sb-cat-child {
  font-size: 13px;
  padding: 5px 10px;
  cursor: pointer;
  border-radius: 6px;
  display: flex;
  justify-content: space-between;
  color: #777;
  transition: all 0.15s;
}
.sb-cat-child:hover, .sb-cat-child.active { background: var(--el-color-primary-light-9); color: var(--el-color-primary); }
.sb-cat-count { font-size: 11px; color: #bbb; }

.tags-cloud { display: flex; flex-wrap: wrap; gap: 6px; }
.tag-chip {
  cursor: pointer;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  background: #f5f5f5;
  color: #666;
  transition: all 0.2s;
}
.tag-chip:hover { background: var(--el-color-primary-light-8); color: var(--el-color-primary); }

@media (max-width: 900px) {
  .cat-layout { flex-direction: column; }
  .cat-sidebar { width: 100%; }
}
</style>
