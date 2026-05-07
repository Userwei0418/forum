<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFavorites } from '@/api/interaction'
import { useUserStore } from '@/stores/user'
import type { PostVO } from '@/api/types'

const router = useRouter()
const userStore = useUserStore()

const posts = ref<PostVO[]>([])
const loading = ref(true)
const page = ref(1)
const total = ref(0)
const pageSize = 20

const loadFavorites = async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  loading.value = true
  try {
    const res = await getFavorites(page.value, pageSize)
    posts.value = res.data ?? []
    total.value = posts.value.length >= pageSize ? page.value * pageSize + 1 : page.value * pageSize
  } finally {
    loading.value = false
  }
}

const goToPost = (id: string) => router.push(`/post/${id}`)
const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleDateString()
}

onMounted(loadFavorites)
</script>

<template>
  <div class="favorites-page">
    <el-page-header @back="router.back()" content="我的收藏" style="margin-bottom:20px" />

    <div v-loading="loading">
      <template v-if="posts.length > 0">
        <el-card
          v-for="post in posts"
          :key="post.id"
          shadow="hover"
          class="post-card"
          @click="goToPost(post.id)"
        >
          <h3 class="post-title">{{ post.title }}</h3>
          <div class="post-footer">
            <span class="post-author">
              <el-avatar :size="20" :src="post.authorAvatar" />
              {{ post.authorName }}
            </span>
            <span class="post-cat">{{ post.categoryName }}</span>
            <span class="post-stats">
              <el-icon><View /></el-icon> {{ post.viewCount }}
              <el-icon style="margin-left:8px"><Star /></el-icon> {{ post.likeCount }}
            </span>
            <span class="post-time">{{ formatTime(post.createTime) }}</span>
          </div>
        </el-card>

        <el-pagination
          v-if="total > pageSize"
          :current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          style="margin-top:16px; justify-content:center; display:flex"
          @current-change="(p: number) => { page = p; loadFavorites() }"
        />
      </template>
      <el-empty v-else description="还没有收藏的帖子" />
    </div>
  </div>
</template>

<style scoped>
.favorites-page { max-width: 800px; margin: 0 auto; }
.post-card { margin-bottom: 12px; cursor: pointer; }
.post-card:hover { border-color: var(--el-color-primary); }
.post-title { font-size: 16px; font-weight: 600; margin: 0 0 8px 0; }
.post-footer { display: flex; align-items: center; gap: 12px; font-size: 13px; color: var(--el-text-color-secondary); }
.post-author { display: flex; align-items: center; gap: 6px; }
.post-stats { display: flex; align-items: center; gap: 2px; }
.post-time { margin-left: auto; }
</style>
