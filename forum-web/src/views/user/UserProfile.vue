<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserProfile } from '@/api/user'
import { getPostPage } from '@/api/post'
import { toggleFollow, isFollowing, getFollowCounts } from '@/api/follow'
import { useUserStore } from '@/stores/user'
import { getMyPoints, checkIn } from '@/api/points'
import type { PostVO } from '@/api/types'
import type { UserProfile as UserProfileData } from '@/api/user'
import type { UserPointsData } from '@/api/points'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const userId = route.params.id as string

const profile = ref<UserProfileData | null>(null)
const posts = ref<PostVO[]>([])
const loading = ref(true)
const following = ref(false)
const followingCount = ref(0)
const followerCount = ref(0)
const pointsData = ref<UserPointsData | null>(null)

const loadProfile = async () => {
  try {
    const [profileRes, postRes, countRes] = await Promise.all([
      getUserProfile(userId),
      getPostPage({ userId, current: 1, pageSize: 10, sortField: 'createTime', sortOrder: 'desc' }),
      getFollowCounts(userId),
    ])
    profile.value = profileRes.data
    posts.value = postRes.data?.records ?? []
    followingCount.value = countRes.data?.followingCount ?? 0
    followerCount.value = countRes.data?.followerCount ?? 0
    if (userStore.isLoggedIn && userStore.userInfo?.id === userId) {
      getMyPoints().then(r => { pointsData.value = r.data }).catch(() => {})
    }
    if (userStore.isLoggedIn) {
      isFollowing(userId, 'USER').then(r => { following.value = r.data?.following ?? false }).catch(() => {})
    }
  } finally {
    loading.value = false
  }
}

const handleCheckIn = async () => {
  const res = await checkIn()
  pointsData.value = res.data
  ElMessage.success('签到成功 +5')
}

const handleFollow = async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  const res = await toggleFollow(userId, 'USER')
  following.value = res.data?.following ?? false
  followerCount.value += following.value ? 1 : -1
}

const goToPost = (id: string) => router.push(`/post/${id}`)
const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleDateString()
}

onMounted(loadProfile)
</script>

<template>
  <div v-loading="loading" class="user-profile">
    <el-page-header @back="router.back()" content="个人主页" style="margin-bottom:20px" />

    <template v-if="profile">
      <el-card shadow="hover" class="profile-card">
        <div class="profile-header">
          <el-avatar :size="72" :src="profile.userAvatar" />
          <div class="profile-info">
            <div class="profile-top">
              <h2>
                {{ profile.userName }}
                <el-tag size="small" v-if="profile.userGender">{{ profile.userGender }}</el-tag>
                <el-tag size="small" type="success" v-if="profile.roles?.includes('verified')" style="margin-left: 4px">认证用户</el-tag>
                <el-tag size="small" type="warning" v-if="profile.roles?.includes('alumni')" style="margin-left: 4px">校友</el-tag>
                <el-tag size="small" type="" v-if="profile.roles?.includes('moderator')" style="margin-left: 4px">版主</el-tag>
              </h2>
              <el-button
                v-if="userStore.userInfo?.id !== userId"
                :type="following ? 'default' : 'primary'"
                size="small"
                @click="handleFollow"
              >
                {{ following ? '已关注' : '+ 关注' }}
              </el-button>
              <el-button
                v-if="userStore.isLoggedIn && userStore.userInfo?.id !== userId"
                size="small"
                @click="router.push(`/message?to=${userId}`)"
              >私信</el-button>
            </div>
            <p v-if="profile.userProfile">{{ profile.userProfile }}</p>
            <p class="join-date">加入于 {{ formatTime(profile.createTime) }}</p>
          </div>
        </div>
        <el-divider />
        <div class="stats-row">
          <div class="stat-item"><span class="stat-num">{{ profile.postCount }}</span><span class="stat-label">帖子</span></div>
          <div class="stat-item"><span class="stat-num">{{ profile.commentCount }}</span><span class="stat-label">评论</span></div>
          <div class="stat-item"><span class="stat-num">{{ profile.likeReceivedCount }}</span><span class="stat-label">获赞</span></div>
          <div class="stat-item clickable" @click="router.push(`/user/${userId}/follows?tab=following`)"><span class="stat-num">{{ followingCount }}</span><span class="stat-label">关注</span></div>
          <div class="stat-item clickable" @click="router.push(`/user/${userId}/follows?tab=followers`)"><span class="stat-num">{{ followerCount }}</span><span class="stat-label">粉丝</span></div>
        </div>
        <div v-if="pointsData" style="display:flex;align-items:center;gap:12px;margin-top:8px">
          <el-tag type="warning" size="small">Lv.{{ pointsData.level }}</el-tag>
          <span style="font-size:13px;color:var(--el-text-color-secondary)">{{ pointsData.points }} 积分</span>
          <el-button v-if="userStore.userInfo?.id === userId" size="small" text @click="handleCheckIn">签到</el-button>
        </div>
      </el-card>

      <el-card shadow="hover" style="margin-top:16px">
        <template #header>最近帖子</template>
        <template v-if="posts.length > 0">
          <div
            v-for="post in posts"
            :key="post.id"
            class="post-item"
            @click="goToPost(post.id)"
          >
            <h4>{{ post.title }}</h4>
            <span class="post-meta">
              <el-icon><View /></el-icon> {{ post.viewCount }}
              <el-icon style="margin-left:8px"><Star /></el-icon> {{ post.likeCount }}
              <span style="margin-left:8px">{{ formatTime(post.createTime) }}</span>
            </span>
          </div>
        </template>
        <el-empty v-else description="暂无帖子" :image-size="60" />
      </el-card>
    </template>
    <el-empty v-else description="用户不存在" />
  </div>
</template>

<style scoped>
.user-profile { max-width: 800px; margin: 0 auto; }
.profile-card { margin-bottom: 16px; }
.profile-header { display: flex; align-items: center; gap: 20px; }
.profile-info h2 { margin: 0 0 4px 0; font-size: 22px; }
.profile-info p { margin: 0; color: var(--el-text-color-secondary); }
.join-date { font-size: 13px; color: var(--el-text-color-placeholder) !important; }
.profile-top { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.stats-row { display: flex; justify-content: space-around; text-align: center; }
.stat-item { padding: 8px 0; }
.stat-item.clickable { cursor: pointer; border-radius: 4px; }
.stat-item.clickable:hover { background: var(--el-fill-color-light); }
.stat-num { display: block; font-size: 24px; font-weight: 700; color: var(--el-color-primary); }
.stat-label { font-size: 13px; color: var(--el-text-color-secondary); }
.post-item { padding: 10px 0; border-bottom: 1px solid var(--el-border-color-light); cursor: pointer; }
.post-item:hover { color: var(--el-color-primary); }
.post-item h4 { margin: 0 0 4px 0; font-size: 15px; }
.post-meta { font-size: 12px; color: var(--el-text-color-secondary); display: flex; align-items: center; }
</style>
