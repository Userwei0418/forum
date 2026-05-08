<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPostPage } from '@/api/post'
import { getTagList } from '@/api/tag'
import { useUserStore } from '@/stores/user'
import { checkIn } from '@/api/points'
import type { PostVO, TagVO } from '@/api/types'
import { ElMessage } from 'element-plus'
import PostCard from '@/components/PostCard.vue'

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

const checkLocalCheckInStatus = () => {
  if (!userStore.isLoggedIn) return
  const lastCheckIn = localStorage.getItem(`checkInDate_${userStore.userInfo?.id}`)
  if (lastCheckIn === new Date().toDateString()) {
    checkedIn.value = true
  }
}

const handleCheckIn = async () => {
  if (checkedIn.value) return
  try {
    await checkIn()
    checkedIn.value = true
    localStorage.setItem(`checkInDate_${userStore.userInfo?.id}`, new Date().toDateString())
    ElMessage.success('签到成功 +5 积分')
  } catch (e: any) {
    if (e?.response?.data?.code === 42900 || e?.message?.includes('已签到')) {
      checkedIn.value = true
      localStorage.setItem(`checkInDate_${userStore.userInfo?.id}`, new Date().toDateString())
      ElMessage.info('今日已签到')
    }
  }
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

onMounted(() => {
  loadPosts()
  loadTags()
  checkLocalCheckInStatus()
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
            <!-- Used Reusable PostCard Component -->
            <PostCard
              v-for="post in posts"
              :key="post.id"
              :post="post"
            />

            <el-pagination
              v-if="total > pageSize"
              :current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              background
              style="margin-top: 24px; justify-content: center; display: flex"
              @current-change="handlePageChange"
              :small="true"
            />
          </template>
          <el-empty v-else description="暂无帖子，快去发帖吧" :image-size="80" />
        </div>
      </div>

      <!-- ====== Sidebar ====== -->
      <aside class="home-sidebar hide-on-mobile">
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
  background: var(--card-bg);
  border-radius: 10px;
  padding: 4px;
  margin-bottom: 16px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border-color);
}
.tab-nav {
  display: flex;
  gap: 4px;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  user-select: none;
}
.tab-item:hover { color: var(--brand-color); background: var(--hover-bg); }
.tab-item.active { color: #fff; background: var(--brand-color); }

/* Post Cards */
.post-list { min-height: 400px; }

/* ====== Sidebar ====== */
.home-sidebar {
  width: 290px;
  flex-shrink: 0;
}

.sidebar-card {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: var(--card-shadow);
}
.sidebar-card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-color);
}

/* Welcome Card */
.wc-top {
  display: flex;
  align-items: center;
  gap: 12px;
}
.wc-name { font-size: 16px; font-weight: 600; color: var(--text-primary); }
.wc-bio { font-size: 13px; color: var(--text-muted); margin-top: 2px; }
.wc-guest { text-align: center; }
.wc-guest-icon { font-size: 36px; margin-bottom: 8px; }
.wc-guest-text { font-size: 18px; font-weight: 700; color: var(--text-primary); margin-bottom: 4px; }
.wc-guest-sub { font-size: 13px; color: var(--text-muted); }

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
  background: var(--hover-bg);
  color: var(--text-secondary);
  transition: all 0.2s;
  white-space: nowrap;
}
.tag-chip:hover { background: var(--brand-color); color: white; }
.tag-size-sm { font-size: 11px; padding: 2px 8px; }
.tag-size-md { font-size: 13px; padding: 4px 12px; font-weight: 500; }
.tag-size-lg { font-size: 14px; padding: 5px 14px; font-weight: 600; color: var(--brand-color); background: rgba(79, 110, 247, 0.1); }

/* Quick Links */
.quick-links { display: flex; flex-direction: column; gap: 4px; }
.ql-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  font-size: 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
  color: var(--text-secondary);
}
.ql-item:hover { background: var(--hover-bg); color: var(--brand-color); }
.ql-icon { font-size: 16px; width: 22px; text-align: center; }

/* ====== Responsive ====== */
@media (max-width: 900px) {
  .home-layout { flex-direction: column; }
  .home-sidebar { width: 100%; }
}
</style>
