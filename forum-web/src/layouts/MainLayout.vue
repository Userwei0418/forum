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
const mobileDrawerVisible = ref(false)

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
    router.push(`/search?keyword=${encodeURIComponent(kw)}`)
  }
}

const goToCategory = (id: string) => {
  activeCategory.value = id
  mobileDrawerVisible.value = false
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

/* Verification */
const showVerifyDialog = ref(false)
const verifyForm = ref({ requestType: 'VERIFIED', realName: '', campusEmail: '', studentId: '', reason: '' })
const verifySubmitting = ref(false)

const openVerifyDialog = async () => {
  mobileDrawerVisible.value = false
  try {
    const res = await getMyRequest()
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

const activeBottomTab = computed(() => {
  const path = route.path
  if (path === '/') return 'home'
  if (path.startsWith('/category') && !path.includes('search')) return 'category'
  if (path.startsWith('/search')) return 'search'
  if (path === '/post/create') return 'create'
  if (path === '/message') return 'message'
  if (path.startsWith('/user')) return 'profile'
  return ''
})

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
    <header class="app-header">
      <div class="header-inner">
        <div class="mobile-menu-btn show-on-mobile-flex" @click="mobileDrawerVisible = true">
          <el-icon :size="24"><Menu /></el-icon>
        </div>

        <router-link to="/" class="logo-area">
          <span class="logo-text">码上校园</span>
        </router-link>

        <nav class="cat-nav hide-on-mobile">
          <router-link to="/" class="cat-nav-item" :class="{ active: route.path === '/' }">首页</router-link>
          <template v-for="cat in categories" :key="cat.id">
            <el-dropdown v-if="cat.children && cat.children.length > 0" trigger="hover" popper-class="cat-dropdown-popper">
              <span class="cat-nav-item" :class="{ active: flatCategories.some(c => c.id === activeCategory && c.parentName === cat.name) }">
                {{ cat.name }}<el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="child in cat.children" :key="child.id" @click="goToCategory(child.id)">
                    <span>{{ child.name }}</span><span class="cat-count">{{ child.postCount }}</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <router-link v-else :to="`/category/${cat.id}`" class="cat-nav-item" :class="{ active: activeCategory === cat.id }">{{ cat.name }}</router-link>
          </template>
        </nav>

        <div class="header-actions">
          <router-link to="/search" class="search-link" style="color: var(--text-primary); margin-right: 12px; display: flex; align-items: center;" title="全站搜索">
            <el-icon :size="20"><Search /></el-icon>
          </router-link>

          <el-button class="hide-on-mobile" type="primary" size="small" round @click="router.push('/post/create')">
            <el-icon><EditPen /></el-icon><span class="btn-label">发帖</span>
          </el-button>

          <template v-if="userStore.isLoggedIn">
            <router-link to="/message" class="notify-link hide-on-mobile">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
                <el-button circle size="small"><el-icon><Bell /></el-icon></el-button>
              </el-badge>
            </router-link>

            <el-dropdown trigger="click" class="hide-on-mobile">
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

          <template v-else>
            <div class="hide-on-mobile">
              <el-button size="small" round @click="router.push('/login')">登录</el-button>
              <el-button size="small" type="primary" round @click="router.push('/register')">注册</el-button>
            </div>
            <div class="show-on-mobile">
              <el-button size="small" type="primary" round @click="router.push('/login')">登录</el-button>
            </div>
          </template>
        </div>
      </div>
    </header>

    <el-drawer v-model="mobileDrawerVisible" title="菜单" direction="ltr" size="260px" :with-header="false">
      <div class="mobile-drawer-header">
        <template v-if="userStore.isLoggedIn">
          <el-avatar :size="50" :src="userStore.userInfo?.userAvatar" @click="router.push(`/user/${userStore.userInfo?.id}`); mobileDrawerVisible = false" />
          <div class="m-user-info">
            <div class="m-name">{{ userStore.userInfo?.userName }}</div>
            <div class="m-id">ID: {{ userStore.userInfo?.id }}</div>
          </div>
        </template>
        <template v-else>
          <div class="m-guest" @click="router.push('/login'); mobileDrawerVisible = false">
            <el-avatar :size="50" icon="UserFilled" />
            <span style="font-weight: 600; margin-left: 12px; font-size: 16px;">点击登录</span>
          </div>
        </template>
      </div>

      <div class="mobile-drawer-menu">
        <div class="m-menu-group-title">板块分类</div>
        <div class="m-menu-item" @click="router.push('/'); mobileDrawerVisible = false">
          <el-icon><HomeFilled /></el-icon> 全部帖子
        </div>

        <el-collapse accordion>
          <el-collapse-item v-for="cat in categories" :key="cat.id" :title="cat.name" :name="cat.id">
            <div v-if="cat.children && cat.children.length > 0" class="m-sub-cats">
              <div v-for="child in cat.children" :key="child.id" class="m-sub-cat-item" @click="goToCategory(child.id)">
                {{ child.name }}<span class="m-sub-cat-count">{{ child.postCount }}</span>
              </div>
            </div>
            <div v-else class="m-sub-cats">
              <div class="m-sub-cat-item" @click="goToCategory(cat.id)">前往 {{ cat.name }}</div>
            </div>
          </el-collapse-item>
        </el-collapse>

        <template v-if="userStore.isLoggedIn">
          <div class="m-menu-group-title" style="margin-top: 20px;">我的</div>
          <div class="m-menu-item" @click="router.push('/drafts'); mobileDrawerVisible = false"><el-icon><Document /></el-icon> 草稿箱</div>
          <div class="m-menu-item" @click="router.push('/favorites'); mobileDrawerVisible = false"><el-icon><Star /></el-icon> 我的收藏</div>
          <div class="m-menu-item" @click="openVerifyDialog"><el-icon><Stamp /></el-icon> 申请认证</div>
          <div v-if="userStore.isAdmin || userStore.isModerator" class="m-menu-item" @click="router.push('/admin'); mobileDrawerVisible = false"><el-icon><Setting /></el-icon> 管理后台</div>
          <div class="m-menu-item" style="color: var(--el-color-danger);" @click="handleLogout(); mobileDrawerVisible = false"><el-icon><SwitchButton /></el-icon> 退出登录</div>
        </template>
      </div>
    </el-drawer>

    <main class="app-main">
      <router-view />
    </main>

    <footer class="app-footer hide-on-mobile">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="footer-logo">码上校园</span>
          <span class="footer-desc">计算机社区 · 学习交流 · 技术分享</span>
        </div>
        <div class="footer-links">
          <router-link to="/">首页</router-link>
          <router-link to="/category/0">全部帖子</router-link>
          <router-link to="/search">全站搜索</router-link>
          <a href="#" @click.prevent="router.push('/message')">消息中心</a>
        </div>
        <div class="footer-copy">© 2026 码上校园 · 江服大数据 · 红软先锋</div>
      </div>
    </footer>

    <div class="mobile-tab-bar show-on-mobile-flex">
      <div class="m-tab-item" :class="{ active: activeBottomTab === 'home' }" @click="router.push('/')">
        <el-icon><HomeFilled /></el-icon><span>首页</span>
      </div>
      <div class="m-tab-item" :class="{ active: activeBottomTab === 'search' }" @click="router.push('/search')">
        <el-icon><Search /></el-icon><span>搜索</span>
      </div>
      <div class="m-tab-item m-tab-create" :class="{ active: activeBottomTab === 'create' }" @click="userStore.isLoggedIn ? router.push('/post/create') : router.push('/login')">
        <div class="m-create-btn"><el-icon><Plus /></el-icon></div>
      </div>
      <div class="m-tab-item" :class="{ active: activeBottomTab === 'message' }" @click="userStore.isLoggedIn ? router.push('/message') : router.push('/login')">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99"><el-icon><ChatDotRound /></el-icon></el-badge>
        <span>消息</span>
      </div>
      <div class="m-tab-item" :class="{ active: activeBottomTab === 'profile' }" @click="userStore.isLoggedIn ? router.push(`/user/${userStore.userInfo?.id}`) : router.push('/login')">
        <el-icon><User /></el-icon><span>我的</span>
      </div>
    </div>

    <!-- Verification Dialog -->
    <el-dialog v-model="showVerifyDialog" title="校园身份认证" width="460px" :close-on-click-modal="false" custom-class="mobile-friendly-dialog">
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
.app-shell { min-height: 100vh; display: flex; flex-direction: column; background: var(--bg-page); }
.app-header { position: sticky; top: 0; z-index: 1000; background: var(--card-bg); border-bottom: 1px solid var(--border-color); box-shadow: 0 1px 4px rgba(0,0,0,0.04); height: 56px; }
.header-inner { max-width: 1280px; margin: 0 auto; height: 100%; display: flex; align-items: center; padding: 0 24px; gap: 8px; }
.mobile-menu-btn { margin-right: 12px; cursor: pointer; color: var(--text-primary); }
.logo-area { display: flex; align-items: center; gap: 8px; text-decoration: none; flex-shrink: 0; margin-right: 8px; }
.logo-icon { font-size: 24px; }
.logo-text { font-size: 18px; font-weight: 700; color: var(--text-primary); letter-spacing: 0.5px; }

.cat-nav { display: flex; align-items: center; gap: 4px; flex: 1; overflow-x: auto; scrollbar-width: none; margin-right: 16px; padding-right: 12px; }
.cat-nav::-webkit-scrollbar { display: none; }
.cat-nav-item { display: inline-flex; align-items: center; gap: 4px; padding: 6px 14px; font-size: 15px; color: var(--text-secondary); border-radius: 20px; cursor: pointer; white-space: nowrap; transition: all 0.2s; text-decoration: none; font-weight: 500; }
.cat-nav-item:hover { color: var(--brand-color); background: var(--hover-bg); }
.cat-nav-item.active { color: #fff; background: var(--brand-color); font-weight: 600; }
.cat-nav-item.active:hover { color: #fff; background: var(--brand-color); }
.cat-count { font-size: 11px; color: var(--text-muted); margin-left: 4px; }

.header-actions { display: flex; align-items: center; gap: 10px; flex-shrink: 0; margin-left: auto; }
.search-box { display: flex; align-items: center; }
.search-box.expanded .el-input { width: 200px; }
.search-toggle { color: var(--text-secondary); border-color: transparent !important; background: transparent !important; }
.btn-label { display: inline; margin-left: 2px; }
.notify-link { display: flex; }
.user-avatar { cursor: pointer; border: 2px solid transparent; transition: border-color 0.2s; }
.user-avatar:hover { border-color: var(--brand-color); }

.app-main { flex: 1; max-width: 1280px; width: 100%; margin: 0 auto; padding: 24px; }
.app-footer { background: #1a1a2e; color: rgba(255,255,255,0.7); margin-top: auto; }
.footer-inner { max-width: 1280px; margin: 0 auto; padding: 32px 24px 20px; display: flex; flex-direction: column; align-items: center; gap: 12px; }
.footer-brand { display: flex; flex-direction: column; align-items: center; gap: 4px; }
.footer-logo { font-size: 18px; font-weight: 700; color: #fff; }
.footer-desc { font-size: 13px; }
.footer-links { display: flex; gap: 24px; font-size: 14px; }
.footer-links a { color: rgba(255,255,255,0.6); text-decoration: none; }
.footer-links a:hover { color: #fff; }
.footer-copy { font-size: 12px; opacity: 0.5; }

/* Mobile Drawer */
.mobile-drawer-header { padding: 24px 20px; background: var(--hover-bg); display: flex; align-items: center; margin-bottom: 10px; gap: 12px; }
.m-user-info { display: flex; flex-direction: column; }
.m-name { font-size: 18px; font-weight: 600; color: var(--text-primary); }
.m-id { font-size: 12px; color: var(--text-muted); }
.m-guest { display: flex; align-items: center; cursor: pointer; color: var(--text-primary); }
.mobile-drawer-menu { padding: 0 16px; }
.m-menu-group-title { font-size: 13px; color: var(--text-muted); margin: 16px 0 8px 8px; font-weight: 600; }
.m-menu-item { padding: 12px 16px; font-size: 15px; color: var(--text-primary); border-radius: 8px; display: flex; align-items: center; gap: 12px; cursor: pointer; }
.m-menu-item:hover { background: var(--hover-bg); color: var(--brand-color); }
.m-menu-item .el-icon { font-size: 18px; }
.m-sub-cats { padding: 4px 0 8px 16px; }
.m-sub-cat-item { padding: 10px 16px; font-size: 14px; color: var(--text-secondary); border-radius: 6px; display: flex; justify-content: space-between; }
.m-sub-cat-item:hover { background: var(--hover-bg); color: var(--brand-color); }

/* Mobile Bottom Tab Bar */
.mobile-tab-bar { display: none; position: fixed; bottom: 0; left: 0; right: 0; height: 60px; background: var(--card-bg); border-top: 1px solid var(--border-color); z-index: 1000; justify-content: space-around; align-items: center; padding-bottom: env(safe-area-inset-bottom); }
.m-tab-item { display: flex; flex-direction: column; align-items: center; justify-content: center; color: var(--text-secondary); font-size: 11px; gap: 4px; width: 20%; height: 100%; }
.m-tab-item.active { color: var(--brand-color); }
.m-tab-item .el-icon { font-size: 22px; }
.m-tab-create { position: relative; }
.m-create-btn { position: absolute; top: -20px; width: 48px; height: 48px; background: var(--brand-color); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; box-shadow: 0 4px 10px rgba(79, 110, 247, 0.4); border: 4px solid var(--card-bg); }
.m-create-btn .el-icon { font-size: 24px; font-weight: bold; }

@media (max-width: 768px) {
  .header-inner { padding: 0 16px; }
  .app-main { padding: 12px 12px 80px 12px; }
}
</style>

<style>
.cat-dropdown-popper { min-width: 160px !important; }
.cat-dropdown-popper .el-dropdown-menu__item { display: flex; justify-content: space-between; gap: 16px; }
.dropdown-user-info { display: flex; align-items: center; gap: 12px; padding: 12px 16px 8px; }
.du-name { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.du-id { font-size: 12px; color: var(--text-muted); }
.el-drawer { background-color: var(--card-bg) !important; }
.el-collapse { border-top: none !important; border-bottom: none !important; }
.el-collapse-item__header { background-color: transparent !important; border-bottom: none !important; font-size: 15px !important; padding-left: 16px !important; color: var(--text-primary) !important; }
.el-collapse-item__wrap { background-color: transparent !important; border-bottom: none !important; }
@media (max-width: 500px) { .mobile-friendly-dialog { width: 90% !important; } }
</style>