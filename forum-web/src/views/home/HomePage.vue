<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPostPage } from '@/api/post'
import { getTagList } from '@/api/tag'
import { useUserStore } from '@/stores/user'
import { checkIn } from '@/api/points'
import type { PostVO, TagVO } from '@/api/types'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('latest')
const posts = ref<PostVO[]>([])
const loading = ref(false)
const currentPage = ref(1)
const total = ref(0)
const pageSize = 15

const tags = ref<TagVO[]>([])
const tagLoading = ref(true)
const checkedIn = ref(false)

const tabOrders: Record<string, { sortField: string; sortOrder: string }> = {
  latest: { sortField: 'createTime', sortOrder: 'desc' },
  recommend: { sortField: 'hotness', sortOrder: 'desc' },
  following: { sortField: 'createTime', sortOrder: 'desc' },
}

const loadPosts = async () => {
  loading.value = true
  try {
    const order = tabOrders[activeTab.value]
    const params: any = {
      current: currentPage.value,
      pageSize,
      sortField: order.sortField,
      sortOrder: order.sortOrder,
    }
    if (activeTab.value === 'following' && userStore.isLoggedIn) {
      params.followingUserId = userStore.userInfo?.id
    }
    if (activeTab.value === 'following' && !userStore.isLoggedIn) {
      posts.value = []
      total.value = 0
      loading.value = false
      return
    }
    const res = await getPostPage(params)
    posts.value = res.data?.records ?? []
    total.value = res.data?.total ?? 0
  } finally {
    loading.value = false
  }
}

const loadTags = async () => {
  tagLoading.value = true
  try {
    const res = await getTagList()
    tags.value = (res.data ?? []).sort((a, b) => b.useCount - a.useCount)
  } finally {
    tagLoading.value = false
  }
}

const handleCheckIn = async () => {
  try {
    await checkIn()
    checkedIn.value = true
    ElMessage.success('签到成功 +5 积分')
  } catch { /* duplicate check-in handled by interceptor */ }
}

const handleTabChange = () => {
  currentPage.value = 1
  loadPosts()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadPosts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const goToPost = (id: string) => router.push(`/post/${id}`)
const goToUser = (id: string) => router.push(`/user/${id}`)
const goToCategory = (id: string) => router.push(`/category/${id}`)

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
  if (diff < 604800000) return `${Math.floor(diff / 86400000)} 天前`
  return d.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadPosts()
  loadTags()
})
</script>

<template>
  <div class="home-page">
    <div class="home-layout">
      <!-- ====== Main Content ====== -->
      <div class="home-main">
        <!-- Tab Bar -->
        <div class="tab-bar">
          <div class="tab-nav">
            <span
              v-for="tab in [
                { key: 'latest', label: '最新', icon: '⏱' },
                { key: 'recommend', label: '热门', icon: '🔥' },
                { key: 'following', label: '关注', icon: '👥' },
              ]"
              :key="tab.key"
              class="tab-item"
              :class="{ active: activeTab === tab.key }"
              @click="activeTab = tab.key; handleTabChange()"
            >
              {{ tab.icon }} {{ tab.label }}
            </span>
          </div>
        </div>

        <!-- Post List -->
        <div v-loading="loading" class="post-list" element-loading-background="transparent">
          <template v-if="posts.length > 0">
            <article
              v-for="post in posts"
              :key="post.id"
              class="post-card"
              @click="goToPost(post.id)"
            >
              <div class="post-card-body">
                <div class="post-card-left">
                  <div class="post-card-header">
                    <el-tag
                      v-if="post.isTop"
                      type="danger"
                      size="small"
                      effect="dark"
                    >置顶</el-tag>
                    <el-tag
                      v-if="post.isFeatured"
                      type="warning"
                      size="small"
                      effect="dark"
                      style="margin-left:6px"
                    >精华</el-tag>
                    <el-tag
                      :type="getTypeColor(post.postType) as any"
                      size="small"
                      style="margin-left:6px"
                    >{{ getTypeLabel(post.postType) }}</el-tag>
                  </div>
                  <h3 class="post-card-title">{{ post.title }}</h3>
                  <div v-if="post.tags && post.tags.length > 0" class="post-card-tags" @click.stop>
                    <el-tag
                      v-for="tag in post.tags"
                      :key="tag.id"
                      size="small"
                      type="info"
                      effect="plain"
                      class="clickable-tag"
                      @click="router.push(`/category/0?tagId=${tag.id}`)"
                    >
                      {{ tag.name }}
                    </el-tag>
                  </div>
                  <div class="post-card-meta">
                    <span class="meta-author" @click.stop="goToUser(post.authorId)">
                      <el-avatar :size="22" :src="post.authorAvatar" />
                      <span>{{ post.authorName }}</span>
                    </span>
                    <span class="meta-cat" @click.stop="goToCategory(post.categoryId)">
                      {{ post.categoryName }}
                    </span>
                    <span class="meta-time">{{ formatTime(post.createTime) }}</span>
                    <span class="meta-spacer" />
                    <span class="meta-stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                    <span class="meta-stat"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
                    <span class="meta-stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
                  </div>
                </div>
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
              @current-change="handlePageChange"
            />
          </template>
          <el-empty v-else description="暂无帖子，快去发帖吧" :image-size="80" />
        </div>
      </div>

      <!-- ====== Sidebar ====== -->
      <aside class="home-sidebar">
        <!-- Welcome / Sign-in Card -->
        <div class="sidebar-card welcome-card">
          <template v-if="userStore.isLoggedIn">
            <div class="wc-top">
              <el-avatar :size="44" :src="userStore.userInfo?.userAvatar" />
              <div class="wc-info">
                <div class="wc-name">{{ userStore.userInfo?.userName }}</div>
                <div class="wc-bio">欢迎回来</div>
              </div>
            </div>
            <el-button
              size="small"
              round
              :type="checkedIn ? 'info' : 'warning'"
              :disabled="checkedIn"
              style="width:100%; margin-top:12px"
              @click="handleCheckIn"
            >
              {{ checkedIn ? '今日已签到' : '签到赚积分' }}
            </el-button>
          </template>
          <template v-else>
            <div class="wc-guest">
              <div class="wc-guest-icon">📡</div>
              <div class="wc-guest-text">码上校园</div>
              <div class="wc-guest-sub">计算机学院交流社区</div>
              <div style="display:flex;gap:8px;margin-top:12px">
                <el-button size="small" round style="flex:1" @click="router.push('/login')">登录</el-button>
                <el-button size="small" type="primary" round style="flex:1" @click="router.push('/register')">注册</el-button>
              </div>
            </div>
          </template>
        </div>

        <!-- Hot Tags -->
        <div class="sidebar-card">
          <div class="sidebar-card-title">热门标签</div>
          <div v-loading="tagLoading" class="tags-cloud">
            <template v-if="tags.length > 0">
              <span
                v-for="tag in tags.slice(0, 25)"
                :key="tag.id"
                class="tag-chip"
                :class="'tag-size-' + (tag.useCount > 50 ? 'lg' : tag.useCount > 20 ? 'md' : 'sm')"
                @click="router.push(`/category/0?tagId=${tag.id}`)"
              >
                {{ tag.name }}
              </span>
            </template>
            <el-empty v-else description="暂无标签" :image-size="40" />
          </div>
        </div>

        <!-- Quick Links -->
        <div class="sidebar-card">
          <div class="sidebar-card-title">快捷入口</div>
          <div class="quick-links">
            <div class="ql-item" @click="router.push('/post/create')">
              <span class="ql-icon">✏️</span> 发布帖子
            </div>
            <div class="ql-item" @click="router.push('/drafts')">
              <span class="ql-icon">📄</span> 草稿箱
            </div>
            <div class="ql-item" @click="router.push('/favorites')">
              <span class="ql-icon">⭐</span> 我的收藏
            </div>
            <div class="ql-item" @click="router.push('/message')">
              <span class="ql-icon">💬</span> 消息中心
            </div>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.home-page { width: 100%; }

.home-layout {
  display: flex;
  gap: 24px;
}

/* ====== Main Content ====== */
.home-main {
  flex: 1;
  min-width: 0;
}

/* Tab Bar */
.tab-bar {
  background: #fff;
  border-radius: 10px;
  padding: 4px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.tab-nav {
  display: flex;
  gap: 2px;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  user-select: none;
}
.tab-item:hover { color: var(--el-color-primary); background: var(--el-color-primary-light-9); }
.tab-item.active { color: #fff; background: var(--el-color-primary); }

/* Post Cards */
.post-list { min-height: 400px; }

.post-card {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  border: 1px solid transparent;
}
.post-card:hover {
  border-color: var(--el-color-primary-light-6);
  box-shadow: 0 2px 12px rgba(64, 128, 255, 0.08);
  transform: translateY(-1px);
}
.post-card-body {
  display: flex;
  padding: 16px 20px;
}
.post-card-left { flex: 1; min-width: 0; }

.post-card-header { margin-bottom: 8px; display: flex; align-items: center; }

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
.clickable-tag { cursor: pointer; font-size: 11px; }
.clickable-tag:hover { opacity: 0.75; }

.post-card-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #999;
  flex-wrap: wrap;
}
.meta-author {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #555;
  font-weight: 500;
}
.meta-author:hover { color: var(--el-color-primary); }
.meta-cat {
  color: var(--el-color-primary);
  font-size: 12px;
  padding: 1px 8px;
  background: var(--el-color-primary-light-9);
  border-radius: 10px;
}
.meta-cat:hover { background: var(--el-color-primary-light-7); }
.meta-time { font-size: 12px; }
.meta-spacer { flex: 1; }
.meta-stat {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
}

/* ====== Sidebar ====== */
.home-sidebar {
  width: 290px;
  flex-shrink: 0;
}

.sidebar-card {
  background: #fff;
  border-radius: 10px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.sidebar-card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

/* Welcome Card */
.wc-top {
  display: flex;
  align-items: center;
  gap: 12px;
}
.wc-name { font-size: 16px; font-weight: 600; }
.wc-bio { font-size: 13px; color: #999; margin-top: 2px; }
.wc-guest { text-align: center; }
.wc-guest-icon { font-size: 36px; margin-bottom: 8px; }
.wc-guest-text { font-size: 18px; font-weight: 700; color: #1a1a2e; margin-bottom: 4px; }
.wc-guest-sub { font-size: 13px; color: #999; }

/* Tags Cloud */
.tags-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.tag-chip {
  cursor: pointer;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  background: #f5f5f5;
  color: #666;
  transition: all 0.2s;
  white-space: nowrap;
}
.tag-chip:hover { background: var(--el-color-primary-light-8); color: var(--el-color-primary); }
.tag-size-sm { font-size: 11px; padding: 2px 8px; }
.tag-size-md { font-size: 13px; padding: 4px 12px; font-weight: 500; }
.tag-size-lg { font-size: 14px; padding: 5px 14px; font-weight: 600; color: var(--el-color-primary); background: var(--el-color-primary-light-9); }

/* Quick Links */
.quick-links { display: flex; flex-direction: column; gap: 2px; }
.ql-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  font-size: 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
  color: #555;
}
.ql-item:hover { background: var(--el-fill-color-light); color: var(--el-color-primary); }
.ql-icon { font-size: 16px; width: 22px; text-align: center; }

/* ====== Responsive ====== */
@media (max-width: 900px) {
  .home-layout { flex-direction: column; }
  .home-sidebar { width: 100%; }
}
</style>
