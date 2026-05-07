<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/client'
import { ElMessage } from 'element-plus'

const router = useRouter()
const posts = ref<any[]>([])
const loading = ref(true)

const loadDrafts = async () => {
  loading.value = true
  try {
    const res = await request.get('/post/drafts')
    posts.value = res.data.data ?? []
  } finally { loading.value = false }
}

const goEdit = (id: string) => router.push(`/post/create?draft=${id}`)
const publish = async (id: string) => {
  await request.post(`/post/publish/${id}`)
  ElMessage.success('已发布')
  loadDrafts()
}
const formatTime = (t: string) => t ? new Date(t).toLocaleString() : ''

onMounted(loadDrafts)
</script>

<template>
  <div class="drafts-page">
    <el-page-header @back="router.back()" content="草稿箱" style="margin-bottom:16px" />

    <div v-loading="loading">
      <template v-if="posts.length > 0">
        <el-card v-for="p in posts" :key="p.id" shadow="hover" class="draft-card">
          <h4>{{ p.title || '无标题' }}</h4>
          <div class="draft-meta">{{ formatTime(p.updateTime) }}</div>
          <div class="draft-actions">
            <el-button size="small" @click="goEdit(p.id)">编辑</el-button>
            <el-button size="small" type="primary" @click="publish(p.id)">发布</el-button>
          </div>
        </el-card>
      </template>
      <el-empty v-else description="草稿箱为空" />
    </div>
  </div>
</template>

<style scoped>
.drafts-page { max-width: 700px; margin: 0 auto; }
.draft-card { margin-bottom: 12px; }
.draft-card h4 { margin: 0 0 6px 0; }
.draft-meta { font-size: 12px; color: var(--el-text-color-placeholder); margin-bottom: 8px; }
.draft-actions { display: flex; gap: 8px; }
</style>
