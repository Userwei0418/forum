<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getFollowing, getFollowers } from '@/api/follow'

const route = useRoute()
const router = useRouter()
const userId = route.params.id as string
const activeTab = ref(route.query.tab as string || 'following')

const list = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = 20
const total = ref(0)

const load = async () => {
  loading.value = true
  try {
    const fn = activeTab.value === 'followers'
      ? getFollowers(userId, page.value, pageSize)
      : getFollowing(userId, 'USER', page.value, pageSize)
    const res = await fn
    list.value = res.data ?? []
    total.value = list.value.length >= pageSize ? page.value * pageSize + 1 : page.value * pageSize
  } finally {
    loading.value = false
  }
}

const goToUser = (id: string) => router.push(`/user/${id}`)

watch([() => activeTab.value], () => { page.value = 1; load() })
onMounted(load)
</script>

<template>
  <div class="follow-page">
    <el-page-header @back="router.back()" content="关注与粉丝" style="margin-bottom:16px" />

    <el-tabs v-model="activeTab" @tab-change="() => {}">
      <el-tab-pane label="我关注的" name="following" />
      <el-tab-pane label="关注我的" name="followers" />
    </el-tabs>

    <div v-loading="loading">
      <template v-if="list.length > 0">
        <div v-for="u in list" :key="u.id" class="follow-item" @click="goToUser(u.id)">
          <el-avatar :size="40" :src="u.userAvatar" />
          <div class="user-info">
            <span class="user-name">{{ u.userName || u.userAccount }}</span>
            <span class="user-bio" v-if="u.userProfile">{{ u.userProfile }}</span>
          </div>
        </div>

        <el-pagination
          v-if="total > pageSize"
          :current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          size="small"
          style="margin-top:16px; justify-content:center; display:flex"
          @current-change="(p: number) => { page = p; load() }"
        />
      </template>
      <el-empty v-else :description="activeTab === 'followers' ? '暂无粉丝' : '暂未关注任何人'" />
    </div>
  </div>
</template>

<style scoped>
.follow-page { max-width: 600px; margin: 0 auto; }
.follow-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-light);
  cursor: pointer;
}
.follow-item:hover { background: var(--el-fill-color-light); }
.user-info { display: flex; flex-direction: column; }
.user-name { font-size: 15px; font-weight: 500; }
.user-bio { font-size: 13px; color: var(--el-text-color-secondary); margin-top: 2px; }
</style>
