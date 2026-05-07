<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter, useRoute } from 'vue-router'
import { getUnreadCount } from '@/api/notification'
import { getMessageUnreadCount } from '@/api/message'
import { getCategoryTree } from '@/api/category'
import { applyVerification, getMyRequest } from '@/api/verify'
import type { CategoryTreeNode } from '@/api/types'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const unreadCount = ref(0)
const searchKeyword = ref('')
const searchVisible = ref(false)
const categories = ref<CategoryTreeNode[]>([])
const activeCategory = ref('')

const flatCategories = computed(() => {
  const result: { id: string; name: string; parentName: string; postCount: number }[] = []
  for (const cat of categories.value) {
    for (const child of (cat.children || [])) {
      result.push({ id: child.id, name: child.name, parentName: cat.name, postCount: child.postCount })
    }
  }
  return result
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const handleSearch = () => {
  const kw = searchKeyword.value.trim()
  if (kw) {
    searchVisible.value = false
    router.push(`/category/0?keyword=${encodeURIComponent(kw)}`)
  }
}

const goToCategory = (id: string) => {
  activeCategory.value = id
  router.push(`/category/${id}`)
}

const fetchUnread = async () => {
  if (!userStore.isLoggedIn) { unreadCount.value = 0; return }
  try {
    const [notifRes, msgRes] = await Promise.all([
      getUnreadCount(),
      getMessageUnreadCount(),
    ])
    unreadCount.value = (Number(notifRes.data) || 0) + (Number(msgRes.data) || 0)
  } catch { unreadCount.value = 0 }
}

const loadCategories = async () => {
  try {
    const res = await getCategoryTree()
    categories.value = res.data ?? []
  } catch { /* */ }
}

let pollTimer: any = null

// --- Verification dialog ---
const showVerifyDialog = ref(false)
const verifyForm = ref({ requestType: 'VERIFIED', realName: '', campusEmail: '', studentId: '', reason: '' })
const verifySubmitting = ref(false)
const myVerifyRequest = ref<any>(null)

const openVerifyDialog = async () => {
  try {
    const res = await getMyRequest()
    myVerifyRequest.value = res.data
    if (res.data && res.data.status === 'PENDING') {
      ElMessage.warning('你已有一个待审核的认证申请，请耐心等待')
      return
    }
  } catch { /* */ }
  showVerifyDialog.value = true
}

const submitVerify = async () => {
  const f = verifyForm.value
  if (!f.realName.trim() || !f.campusEmail.trim() || !f.studentId.trim()) {
    ElMessage.warning('请填写完整信息')
    return
  }
  verifySubmitting.value = true
  try {
    await applyVerification({ ...f, reason: f.reason || undefined })
    ElMessage.success('认证申请已提交，请等待管理员审核')
    showVerifyDialog.value = false
    verifyForm.value = { requestType: 'VERIFIED', realName: '', campusEmail: '', studentId: '', reason: '' }
  } catch { /* */ }
  finally { verifySubmitting.value = false }
}

watch(() => userStore.token, () => { fetchUnread() })
watch(() => route.params.id, (id) => { if (id) activeCategory.value = id as string })

onMounted(() => {
  fetchUnread()
  loadCategories()
  pollTimer = setInterval(fetchUnread, 30000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<template>
  <div class="app-shell">
    <!-- ====== Top Header ====== -->
    <header class="app-header">
      <div class="header-inner">
        <!-- Logo -->
        <router-link to="/" class="logo-area">
          <span class="logo-icon">📡</span>
          <span class="logo-text">码上校园</span>
        </router-link>

        <!-- Category Nav -->
        <nav class="cat-nav">
          <router-link
            to="/"
            class="cat-nav-item"
            :class="{ active: route.path === '/' }"
          >首页</router-link>
          <template v-for="cat in categories" :key="cat.id">
            <!-- Categories WITH children: dropdown -->
            <el-dropdown
              v-if="cat.children && cat.children.length > 0"
              trigger="hover"
              popper-class="cat-dropdown-popper"
            >
              <span
                class="cat-nav-item"
                :class="{ active: flatCategories.some(c => c.id === activeCategory && c.parentName === cat.name) }"
              >
                {{ cat.name }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="child in cat.children"
                    :key="child.id"
                    @click="goToCategory(child.id)"
                  >
                    <span>{{ child.name }}</span>
                    <span class="cat-count">{{ child.postCount }}</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <!-- Categories WITHOUT children: direct link -->
            <router-link
              v-else
              :to="`/category/${cat.id}`"
              class="cat-nav-item"
              :class="{ active: activeCategory === cat.id }"
            >
              {{ cat.name }}
            </router-link>
          </template>
        </nav>

        <!-- Right Actions -->
        <div class="header-actions">
          <!-- Search -->
          <div class="search-box" :class="{ expanded: searchVisible }">
            <template v-if="searchVisible">
              <el-input
                ref="searchInputRef"
                v-model="searchKeyword"
                placeholder="搜索帖子..."
                size="small"
                clearable
                @keyup.enter="handleSearch"
                @blur="() => { if (!searchKeyword) searchVisible = false }"
              />
            </template>
            <el-button
              circle
              size="small"
              class="search-toggle"
              @click="searchVisible = !searchVisible"
            >
              <el-icon><Search /></el-icon>
            </el-button>
          </div>

          <!-- Create Post -->
          <el-button type="primary" size="small" round @click="router.push('/post/create')">
            <el-icon><EditPen /></el-icon>
            <span class="btn-label">发帖</span>
          </el-button>

          <!-- Notifications -->
          <template v-if="userStore.isLoggedIn">
            <router-link to="/message" class="notify-link">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
                <el-button circle size="small"><el-icon><Bell /></el-icon></el-button>
              </el-badge>
            </router-link>

            <!-- User Dropdown -->
            <el-dropdown trigger="click">
              <el-avatar :size="34" :src="userStore.userInfo?.userAvatar" class="user-avatar" />
              <template #dropdown>
                <el-dropdown-menu>
                  <div class="dropdown-user-info">
                    <el-avatar :size="40" :src="userStore.userInfo?.userAvatar" />
                    <div>
                      <div class="du-name">{{ userStore.userInfo?.userName }}</div>
                      <div class="du-id">ID: {{ userStore.userInfo?.id }}</div>
                    </div>
                  </div>
                  <el-dropdown-item divided @click="router.push(`/user/${userStore.userInfo?.id}`)">个人主页</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/drafts')">草稿箱</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/favorites')">我的收藏</el-dropdown-item>
                  <el-dropdown-item @click="openVerifyDialog">申请认证</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin || userStore.isModerator" divided @click="router.push('/admin')">管理后台</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout()" style="color: var(--el-color-danger)">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <!-- Guest -->
          <template v-else>
            <el-button size="small" round @click="router.push('/login')">登录</el-button>
            <el-button size="small" type="primary" round @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- ====== Main Content ====== -->
    <main class="app-main">
      <router-view />
    </main>

    <!-- ====== Footer ====== -->
    <footer class="app-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="footer-logo">码上校园</span>
          <span class="footer-desc">计算机社区 · 学习交流 · 技术分享</span>
        </div>
        <div class="footer-links">
          <router-link to="/">首页</router-link>
          <router-link to="/category/0">全部帖子</router-link>
          <a href="#" @click.prevent="router.push('/message')">消息中心</a>
        </div>
        <div class="footer-copy">
          © 2026 码上校园 · 江服大数据 · 红软先锋
        </div>
      </div>
    </footer>
    <!-- Verification Dialog -->
    <el-dialog v-model="showVerifyDialog" title="校园身份认证" width="460px" :close-on-click-modal="false">
      <el-form label-position="top" :model="verifyForm">
        <el-form-item label="认证类型">
          <el-radio-group v-model="verifyForm.requestType">
            <el-radio value="VERIFIED">校园认证</el-radio>
            <el-radio value="ALUMNI">校友/教师认证</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="真实姓名" required>
          <el-input v-model="verifyForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="校园邮箱" required>
          <el-input v-model="verifyForm.campusEmail" placeholder="xxx@campus.edu.cn" />
        </el-form-item>
        <el-form-item label="学号/工号" required>
          <el-input v-model="verifyForm.studentId" placeholder="请输入学号或工号" />
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input v-model="verifyForm.reason" type="textarea" :rows="2" placeholder="可选，简述申请原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showVerifyDialog = false">取消</el-button>
        <el-button type="primary" :loading="verifySubmitting" @click="submitVerify">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* ========== App Shell ========== */
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6f8;
}

/* ========== Header ========== */
.app-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  height: 56px;
}

.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 8px;
}

/* Logo */
.logo-area {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  flex-shrink: 0;
  margin-right: 8px;
}
.logo-icon { font-size: 24px; }
.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a2e;
  letter-spacing: 0.5px;
}

/* Category Nav */
.cat-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  overflow-x: auto;
  scrollbar-width: none;
}
.cat-nav::-webkit-scrollbar { display: none; }

.cat-nav-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  font-size: 14px;
  color: #555;
  border-radius: 20px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
  text-decoration: none;
}
.cat-nav-item:hover { color: var(--el-color-primary); background: var(--el-color-primary-light-9); }
.cat-nav-item.active { color: #fff; background: var(--el-color-primary); font-weight: 500; }
.cat-nav-item.active:hover { color: #fff; background: var(--el-color-primary); }

.cat-count {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
  margin-left: 4px;
}

/* Header Actions */
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.search-box {
  display: flex;
  align-items: center;
}
.search-box.expanded .el-input {
  width: 200px;
}
.search-toggle {
  color: #666;
}

.btn-label {
  display: inline;
  margin-left: 2px;
}

.notify-link { display: flex; }

.user-avatar {
  cursor: pointer;
  border: 2px solid transparent;
  transition: border-color 0.2s;
}
.user-avatar:hover { border-color: var(--el-color-primary); }

/* ========== Main ========== */
.app-main {
  flex: 1;
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
  padding: 20px 24px;
}

/* ========== Footer ========== */
.app-footer {
  background: #1a1a2e;
  color: rgba(255,255,255,0.7);
  margin-top: auto;
}
.footer-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 32px 24px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}
.footer-brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.footer-logo { font-size: 18px; font-weight: 700; color: #fff; }
.footer-desc { font-size: 13px; }
.footer-links { display: flex; gap: 24px; font-size: 14px; }
.footer-links a { color: rgba(255,255,255,0.6); text-decoration: none; }
.footer-links a:hover { color: #fff; }
.footer-copy { font-size: 12px; opacity: 0.5; }
</style>

<!-- Global (non-scoped) dropdown styles -->
<style>
.cat-dropdown-popper {
  min-width: 160px !important;
}
.cat-dropdown-popper .el-dropdown-menu__item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.dropdown-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px 8px;
}
.du-name { font-size: 15px; font-weight: 600; }
.du-id { font-size: 12px; color: var(--el-text-color-placeholder); }
</style>
