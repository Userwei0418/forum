<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostPage } from '@/api/post'
import { getTagList } from '@/api/tag'
import { getCategoryTree } from '@/api/category'
import type { PostVO, TagVO } from '@/api/types'
import PostCard from '@/components/PostCard.vue'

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
    } else {
      // Find category name from the tree if empty
      let found = false
      for (const cat of categories.value) {
        if (cat.id === id) { pageTitle.value = cat.name; found = true; break }
        if (cat.children) {
          for (const child of cat.children) {
            if (child.id === id) { pageTitle.value = child.name; found = true; break }
          }
        }
      }
      if (!found) pageTitle.value = '全部帖子'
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

    // Call loadPosts again to properly set category name if it was initially empty
    if (posts.value.length === 0) {
      const id = route.params.id as string
      for (const cat of categories.value) {
        if (cat.id === id) pageTitle.value = cat.name
        if (cat.children) {
          for (const child of cat.children) {
            if (child.id === id) pageTitle.value = child.name
          }
        }
      }
    }
  } catch { /* */ }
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
            <!-- Reusable PostCard -->
            <PostCard
              v-for="post in posts"
              :key="post.id"
              :post="post"
              :search-keyword="route.query.keyword as string"
            />

            <el-pagination
              v-if="total > pageSize"
              :current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              background
              style="margin-top:24px; justify-content:center; display:flex"
              @current-change="(p: number) => { currentPage = p; loadPosts() }"
              :small="true"
            />
          </template>
          <el-empty v-else description="暂无帖子" :image-size="80" />
        </div>
      </div>

      <!-- Sidebar -->
      <aside class="cat-sidebar hide-on-mobile">
        <!-- Sub-categories -->
        <div class="sidebar-card">
          <div class="sidebar-card-title">分类导航</div>
          <div class="sb-cat-group">
            <div
                class="sb-cat-child sb-all"
                :class="{ active: route.params.id === '0' && !route.query.tagId }"
                @click="router.push(`/category/0`)"
              >
                <span>🌍 全部帖子</span>
            </div>
          </div>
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
              :class="{ active: route.query.tagId === tag.id }"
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
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}
.cat-title { font-size: 22px; font-weight: 700; color: var(--text-primary); margin: 0; }
.cat-total { font-size: 14px; color: var(--text-muted); }

/* Sidebar */
.cat-sidebar { width: 260px; flex-shrink: 0; }
.sidebar-card {
  background: var(--card-bg);
  border-radius: 10px;
  padding: 16px 18px;
  margin-bottom: 16px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border-color);
}
.sidebar-card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
}

.sb-cat-group { margin-bottom: 8px; }
.sb-cat-parent {
  font-size: 13px;
  font-weight: 600;
  padding: 6px 0;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.sb-cat-child {
  font-size: 14px;
  padding: 8px 12px;
  cursor: pointer;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--text-secondary);
  transition: all 0.2s;
  margin-bottom: 4px;
}
.sb-cat-child:hover { background: var(--hover-bg); color: var(--brand-color); }
.sb-cat-child.active { background: var(--brand-color); color: #fff; font-weight: 500; }
.sb-cat-child.active .sb-cat-count { color: rgba(255,255,255,0.8); }
.sb-all {
  font-weight: 600;
  color: var(--text-primary);
  background: var(--hover-bg);
}
.sb-cat-count { font-size: 12px; color: var(--text-muted); background: var(--bg-page); padding: 2px 8px; border-radius: 10px; }

.tags-cloud { display: flex; flex-wrap: wrap; gap: 8px; }
.tag-chip {
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 14px;
  font-size: 12px;
  background: var(--hover-bg);
  color: var(--text-secondary);
  transition: all 0.2s;
}
.tag-chip.active { background: var(--brand-color); color: #fff; }
.tag-chip:hover:not(.active) { background: var(--border-color); color: var(--brand-color); }

@media (max-width: 900px) {
  .cat-layout { flex-direction: column; }
  .cat-sidebar { width: 100%; }
}
@media (max-width: 600px) {
  .cat-title { font-size: 18px; }
  .cat-title-bar { margin-bottom: 12px; }
}
</style>
