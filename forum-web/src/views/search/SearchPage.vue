<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostPage } from '@/api/post'
import { getCategoryTree } from '@/api/category'
import type { PostVO, CategoryTreeNode } from '@/api/types'
import PostCard from '@/components/PostCard.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const posts = ref<PostVO[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 15

// Filter states
const keyword = ref(route.query.keyword as string || '')
const selectedCategoryId = ref('')
const postType = ref('')
const onlyFeatured = ref(false)
const timeRange = ref('') // 'week', 'month', 'year', ''

// Form options map for API
const timeRangeMap: Record<string, number> = {
  'week': 7 * 24 * 60 * 60 * 1000,
  'month': 30 * 24 * 60 * 60 * 1000,
  'year': 365 * 24 * 60 * 60 * 1000,
}

const categories = ref<CategoryTreeNode[]>([])

const performSearch = async () => {
  loading.value = true
  try {
    const params: any = {
      current: currentPage.value,
      pageSize,
      keyword: keyword.value,
      sortField: 'createTime',
      sortOrder: 'desc'
    }

    if (selectedCategoryId.value) params.categoryId = selectedCategoryId.value
    if (postType.value) params.postType = postType.value
    if (onlyFeatured.value) params.isFeatured = 1

    if (timeRange.value && timeRangeMap[timeRange.value]) {
      const start = new Date(Date.now() - timeRangeMap[timeRange.value])
      // Format as YYYY-MM-DD HH:mm:ss for backend
      params.startTime = start.toISOString().replace('T', ' ').substring(0, 19)
    }

    const res = await getPostPage(params)
    posts.value = res.data?.records ?? []
    total.value = res.data?.total ?? 0

    // Update URL query silently for sharing
    router.replace({
      query: {
        ...route.query,
        keyword: keyword.value || undefined
      }
    })
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  selectedCategoryId.value = ''
  postType.value = ''
  onlyFeatured.value = false
  timeRange.value = ''
  currentPage.value = 1
  performSearch()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  performSearch()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(async () => {
  // Load initial options
  try {
    const catRes = await getCategoryTree()
    categories.value = catRes.data ?? []
  } catch { /* */ }

  // Auto search if keyword in URL
  if (keyword.value) {
    performSearch()
  } else {
    // Show recent globally
    performSearch()
  }
})
</script>

<template>
  <div class="search-page">
    <div class="search-header-panel">
      <h2 class="page-title">全站搜索与高级过滤</h2>

      <div class="search-input-wrapper">
        <el-input
          v-model="keyword"
          placeholder="输入想要搜索的任何内容..."
          autocomplete="off"
          size="large"
          clearable
          class="main-search-input"
          @keyup.enter="currentPage = 1; performSearch()"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="currentPage = 1; performSearch()" class="search-btn">
              探索出发
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- Advanced Filters -->
      <div class="filters-panel">
        <div class="filter-group">
          <span class="filter-label">所在专区</span>
          <el-select v-model="selectedCategoryId" placeholder="全部专区" size="small" clearable @change="performSearch" style="width: 140px">
            <template v-for="cat in categories" :key="cat.id">
              <el-option-group v-if="cat.children?.length" :label="cat.name">
                <el-option v-for="child in cat.children" :key="child.id" :label="child.name" :value="child.id" />
              </el-option-group>
              <el-option v-else :label="cat.name" :value="cat.id" />
            </template>
          </el-select>
        </div>

        <div class="filter-group">
          <span class="filter-label">帖子类型</span>
          <el-select v-model="postType" placeholder="全部类型" size="small" clearable @change="performSearch" style="width: 120px">
            <el-option label="讨论" value="NORMAL" />
            <el-option label="求职" value="JOB" />
            <el-option label="资源" value="RESOURCE" />
            <el-option label="问答" value="QUESTION" />
          </el-select>
        </div>

        <div class="filter-group">
          <span class="filter-label">时间范围</span>
          <el-select v-model="timeRange" placeholder="不限时间" size="small" clearable @change="performSearch" style="width: 120px">
            <el-option label="最近一周" value="week" />
            <el-option label="最近一月" value="month" />
            <el-option label="最近一年" value="year" />
          </el-select>
        </div>

        <div class="filter-group checks-group">
          <el-checkbox v-model="onlyFeatured" @change="performSearch">仅看精华</el-checkbox>
          <el-button size="small" text type="info" @click="resetFilters" style="margin-left: 8px">重置过滤</el-button>
        </div>
      </div>
    </div>

    <!-- Results Area -->
    <div class="results-area" v-loading="loading">
      <div class="results-stats" v-if="!loading">
        找到了 <strong>{{ total }}</strong> 篇符合条件的帖子
      </div>

      <div class="post-list">
        <template v-if="posts.length > 0">
          <PostCard
            v-for="post in posts"
            :key="post.id"
            :post="post"
            :search-keyword="keyword"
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
          />
        </template>

        <el-empty
          v-else-if="!loading"
          description="没有找到你要的内容，换个关键词试试？"
          :image-size="120"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.search-page {
  max-width: 900px;
  margin: 0 auto;
}

.search-header-panel {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 32px 40px;
  margin-bottom: 24px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border-color);
  text-align: center;
}

.page-title {
  margin: 0 0 24px 0;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.search-input-wrapper {
  max-width: 600px;
  margin: 0 auto 24px;
  box-shadow: 0 4px 14px rgba(0,0,0,0.05);
  border-radius: 8px;
}

.main-search-input :deep(.el-input-group__append) {
  background-color: var(--brand-color);
  color: white;
  border-color: var(--brand-color);
}
.main-search-input :deep(.el-input-group__append:hover) {
  opacity: 0.9;
}
.search-btn {
  color: white !important;
  font-weight: 500;
  padding: 0 20px;
}

/* Filters */
.filters-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 20px;
  padding-top: 20px;
  border-top: 1px dashed var(--border-color);
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}

.checks-group {
  margin-left: 10px;
}

/* Results */
.results-area {
  min-height: 400px;
}

.results-stats {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 16px;
  padding-left: 8px;
}
.results-stats strong {
  color: var(--brand-color);
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* Mobile Responsive */
@media (max-width: 768px) {
  .search-header-panel {
    padding: 20px;
  }

  .filters-panel {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .filter-group {
    width: 100%;
    justify-content: space-between;
  }

  .filter-group .el-select {
    flex: 1;
    max-width: none;
    margin-left: 12px;
  }

  .checks-group {
    margin-left: 0;
    width: 100%;
    margin-top: 8px;
  }
}
</style>
