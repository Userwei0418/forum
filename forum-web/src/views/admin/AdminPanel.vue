<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import request from '@/api/client'
import { getVerificationPage, reviewVerification } from '@/api/verify'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref(userStore.isAdmin ? 'reports' : 'audit')
const loading = ref(false)

// --- Reports ---
const reports = ref<any[]>([])
const reportPage = ref(1)
const reportTotal = ref(0)
const handleDialog = ref(false)
const currentReport = ref<any>(null)
const handleStatus = ref('ACCEPTED')
const handleNote = ref('')

const loadReports = async () => {
  loading.value = true
  try {
    const res = await request.get('/report/page', { params: { page: reportPage.value, pageSize: 20 } })
    reports.value = res.data.data?.records ?? []
    reportTotal.value = res.data.data?.total ?? 0
  } finally { loading.value = false }
}

const openHandle = (r: any) => { currentReport.value = r; handleStatus.value = 'ACCEPTED'; handleNote.value = ''; handleDialog.value = true }

const submitHandle = async () => {
  if (!currentReport.value) return
  await request.post(`/report/handle/${currentReport.value.id}`, null, {
    params: { status: handleStatus.value, note: handleNote.value }
  })
  ElMessage.success('处理完成')
  handleDialog.value = false
  loadReports()
}

// --- Users ---
const users = ref<any[]>([])
const userPage = ref(1)
const userTotal = ref(0)
const userSearch = ref('')

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await request.post('/user/admin/page', {
      current: userPage.value, pageSize: 20, userAccount: userSearch.value || undefined
    })
    users.value = res.data.data?.records ?? []
    userTotal.value = res.data.data?.total ?? 0
  } finally { loading.value = false }
}

const toggleUserStatus = async (user: any) => {
  const newStatus = user.userStatus === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await request.post('/user/admin/status', { userId: user.id, status: newStatus })
  ElMessage.success(`用户已${newStatus === 'ACTIVE' ? '启用' : '禁用'}`)
  loadUsers()
}

const deleteUser = async (user: any) => {
  try {
    await ElMessageBox.confirm('确定删除用户 ' + user.userAccount + '？', '确认', { type: 'warning' as any })
    await request.delete(`/user/admin/${user.id}`)
    ElMessage.success('已删除')
    loadUsers()
  } catch { /* cancelled */ }
}

// --- Content Management (moderator/admin) ---
const auditPosts = ref<any[]>([])
const auditPage = ref(1)
const auditTotal = ref(0)
const auditStatus = ref('PUBLISHED')

const loadAudit = async () => {
  loading.value = true
  try {
    const res = await request.get('/post/page', { params: { current: auditPage.value, pageSize: 20, status: auditStatus.value } })
    auditPosts.value = res.data.data?.records ?? []
    auditTotal.value = res.data.data?.total ?? 0
  } finally { loading.value = false }
}

const auditAction = async (post: any, status: string) => {
  await request.post('/post/status', { id: post.id, status })
  const labels: Record<string, string> = { PUBLISHED: '已发布', HIDDEN: '已下架', DRAFT: '已退回草稿', REJECTED: '已拒绝' }
  ElMessage.success(labels[status] || '操作完成')
  loadAudit()
}

const deletePost = async (post: any) => {
  try {
    await ElMessageBox.confirm(`确定删除帖子「${post.title}」？`, '确认删除', { type: 'warning' as any, confirmButtonText: '删除', confirmButtonClass: 'el-button--danger' as any } as any)
    await request.delete(`/post/admin/${post.id}`)
    ElMessage.success('已删除')
    loadAudit()
  } catch { /* cancelled */ }
}

// --- Category/Tag Management ---
const adminCategories = ref<any[]>([])
const adminTags = ref<any[]>([])
const newCatName = ref('')
const newTagName = ref('')

const loadAdminCategories = async () => {
  try {
    const res = await request.get('/category/list')
    adminCategories.value = res.data.data ?? []
  } catch { /* */ }
}
const addCategory = async () => {
  if (!newCatName.value.trim()) return
  await request.post('/category/add', { name: newCatName.value.trim() })
  ElMessage.success('板块已添加')
  newCatName.value = ''
  loadAdminCategories()
}
const deleteCategory = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定删除该板块？', '确认', { type: 'warning' })
    await request.delete(`/category/${id}`)
    ElMessage.success('已删除')
    loadAdminCategories()
  } catch { /* */ }
}

const loadAdminTags = async () => {
  try {
    const res = await request.get('/tag/list')
    adminTags.value = res.data.data ?? []
  } catch { /* */ }
}
const addTag = async () => {
  if (!newTagName.value.trim()) return
  await request.post('/tag/add', { name: newTagName.value.trim() })
  ElMessage.success('标签已添加')
  newTagName.value = ''
  loadAdminTags()
}
const deleteTag = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定删除该标签？', '确认', { type: 'warning' })
    await request.delete(`/tag/${id}`)
    ElMessage.success('已删除')
    loadAdminTags()
  } catch { /* */ }
}

// --- Verification ---
const verifyRequests = ref<any[]>([])
const verifyPage = ref(1)
const verifyTotal = ref(0)
const verifyStatus = ref('PENDING')
const reviewDialog = ref(false)
const currentVerify = ref<any>(null)
const reviewStatus = ref('APPROVED')
const reviewNote = ref('')

const loadVerifies = async () => {
  loading.value = true
  try {
    const res = await getVerificationPage(verifyPage.value, 20, verifyStatus.value)
    verifyRequests.value = res.data?.records ?? []
    verifyTotal.value = res.data?.total ?? 0
  } finally { loading.value = false }
}
const openReviewDialog = (r: any) => { currentVerify.value = r; reviewStatus.value = 'APPROVED'; reviewNote.value = ''; reviewDialog.value = true }
const submitReview = async () => {
  if (!currentVerify.value) return
  await reviewVerification({ requestId: currentVerify.value.id, status: reviewStatus.value, reviewNote: reviewNote.value || undefined })
  ElMessage.success(reviewStatus.value === 'APPROVED' ? '已通过' : '已驳回')
  reviewDialog.value = false
  loadVerifies()
}

// --- Moderator ---
const modCategoryId = ref<number | null>(null)
const modUserId = ref('')
const modList = ref<string[]>([])

// --- Category/Tag reused for moderator dropdown ---
const handleTabChange = () => {
  if (activeTab.value === 'reports') loadReports()
  else if (activeTab.value === 'users') loadUsers()
  else if (activeTab.value === 'audit') loadAudit()
  else if (activeTab.value === 'verify') loadVerifies()
  else if (activeTab.value === 'moderator') { loadAdminCategories(); loadModeratorList() }
  else if (activeTab.value === 'category') { loadAdminCategories(); loadAdminTags() }
}

const loadModeratorList = () => {
  if (!modCategoryId.value) return
  request.get('/admin/moderator/list', { params: { categoryId: modCategoryId.value } })
    .then(r => { modList.value = r.data.data ?? [] })
}

const addModerator = async () => {
  if (!modCategoryId.value || !modUserId.value) return
  await request.post('/admin/moderator/add', null, { params: { categoryId: modCategoryId.value, userId: modUserId.value } })
  ElMessage.success('版主已添加')
  modUserId.value = ''
  loadModeratorList()
}
const removeModerator = async (userId: string) => {
  if (!modCategoryId.value) return
  await request.delete('/admin/moderator/remove', { params: { categoryId: modCategoryId.value, userId } })
  ElMessage.success('版主已移除')
  loadModeratorList()
}

// --- Shared ---
const statusTag = (s: string): 'warning' | 'success' | 'info' | 'danger' => {
  const map: Record<string, 'warning' | 'success' | 'info' | 'danger'> = { PENDING: 'warning', PUBLISHED: 'success', HIDDEN: 'warning', DRAFT: 'info', REJECTED: 'danger', ACCEPTED: 'success', ACTIVE: 'success', DISABLED: 'danger' }
  return map[s] || 'info'
}
const statusLabel = (s: string) => {
  const map: Record<string, string> = { PENDING: '待审核', PUBLISHED: '已发布', HIDDEN: '已下架', DRAFT: '草稿', REJECTED: '已拒绝', ACCEPTED: '已通过', ACTIVE: '正常', DISABLED: '禁用' }
  return map[s] || s
}
const targetLabel = (t: string) => ({ POST: '帖子', COMMENT: '评论', USER: '用户' } as any)[t] || t
const formatTime = (t: string) => t ? new Date(t).toLocaleString() : ''

onMounted(loadReports)
</script>

<template>
  <div class="admin-panel">
    <el-page-header @back="router.back()" content="管理后台" style="margin-bottom:16px" />

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane v-if="userStore.isAdmin" label="举报管理" name="reports" />
      <el-tab-pane v-if="userStore.isAdmin" label="用户管理" name="users" />
      <el-tab-pane label="内容审核" name="audit" />
      <el-tab-pane v-if="userStore.isAdmin" label="身份认证" name="verify" />
      <el-tab-pane v-if="userStore.isAdmin" label="版主管理" name="moderator" />
      <el-tab-pane v-if="userStore.isAdmin" label="板块标签" name="category" />
    </el-tabs>

    <!-- ===== 举报管理 ===== -->
    <div v-if="activeTab === 'reports'" v-loading="loading">
      <el-table :data="reports" stripe>
        <el-table-column prop="id" label="ID" width="160" />
        <el-table-column label="目标" width="80"><template #default="{ row }"><el-tag size="small">{{ targetLabel(row.targetType) }}</el-tag></template></el-table-column>
        <el-table-column prop="targetId" label="目标ID" width="160" />
        <el-table-column prop="reason" label="原因" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="时间" width="160"><template #default="{ row }">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" size="small" type="primary" @click="openHandle(row)">处理</el-button>
            <span v-else class="done-text">{{ statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="reportTotal > 20" :current-page="reportPage" :page-size="20" :total="reportTotal" layout="prev, pager, next" size="small" style="margin-top:16px; justify-content:center; display:flex" @current-change="(p: number) => { reportPage = p; loadReports() }" />
      <el-empty v-if="!loading && reports.length === 0" description="暂无举报" />
    </div>

    <!-- ===== 用户管理 ===== -->
    <div v-if="activeTab === 'users'" v-loading="loading">
      <div style="margin-bottom:12px">
        <el-input v-model="userSearch" placeholder="搜索账号" style="width:200px" clearable @clear="loadUsers" @keyup.enter="loadUsers" />
        <el-button style="margin-left:8px" @click="loadUsers">搜索</el-button>
      </div>
      <el-table :data="users" stripe>
        <el-table-column prop="id" label="ID" width="160" />
        <el-table-column prop="userAccount" label="账号" width="120" />
        <el-table-column prop="userName" label="昵称" width="120" />
        <el-table-column label="状态" width="80"><template #default="{ row }"><el-tag :type="statusTag(row.userStatus)" size="small">{{ statusLabel(row.userStatus) }}</el-tag></template></el-table-column>
        <el-table-column label="注册时间" width="160"><template #default="{ row }">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="toggleUserStatus(row)">{{ row.userStatus === 'ACTIVE' ? '禁用' : '启用' }}</el-button>
            <el-button size="small" type="danger" @click="deleteUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="userTotal > 20" :current-page="userPage" :page-size="20" :total="userTotal" layout="prev, pager, next" size="small" style="margin-top:16px; justify-content:center; display:flex" @current-change="(p: number) => { userPage = p; loadUsers() }" />
    </div>

    <!-- ===== 内容管理 ===== -->
    <div v-if="activeTab === 'audit'" v-loading="loading">
      <div style="margin-bottom:12px">
        <el-radio-group v-model="auditStatus" @change="() => { auditPage = 1; loadAudit() }" size="small">
          <el-radio-button value="PUBLISHED">已发布</el-radio-button>
          <el-radio-button value="PENDING">待审核</el-radio-button>
          <el-radio-button value="HIDDEN">已下架</el-radio-button>
          <el-radio-button value="DRAFT">草稿</el-radio-button>
          <el-radio-button value="REJECTED">已拒绝</el-radio-button>
        </el-radio-group>
      </div>
      <el-table :data="auditPosts" stripe>
        <el-table-column prop="id" label="ID" width="100" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="authorName" label="作者" width="100" />
        <el-table-column label="状态" width="80"><template #default="{ row }"><el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="时间" width="160"><template #default="{ row }">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button size="small" type="success" @click="auditAction(row, 'PUBLISHED')">通过</el-button>
              <el-button size="small" type="danger" @click="auditAction(row, 'REJECTED')">拒绝</el-button>
            </template>
            <template v-else-if="row.status === 'PUBLISHED'">
              <el-button size="small" type="warning" @click="auditAction(row, 'HIDDEN')">下架</el-button>
              <el-button size="small" @click="auditAction(row, 'DRAFT')">退回草稿</el-button>
            </template>
            <template v-else>
              <el-button size="small" @click="auditAction(row, 'PUBLISHED')">恢复发布</el-button>
            </template>
            <el-button size="small" type="danger" style="margin-left:4px" @click="deletePost(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="auditTotal > 20" :current-page="auditPage" :page-size="20" :total="auditTotal" layout="prev, pager, next" size="small" style="margin-top:16px; justify-content:center; display:flex" @current-change="(p: number) => { auditPage = p; loadAudit() }" />
    </div>

    <!-- ===== 板块标签管理 ===== -->
    <div v-if="activeTab === 'category'">
      <el-row :gutter="20">
        <el-col :span="12">
          <h4 style="margin-bottom:8px">板块管理</h4>
          <div style="display:flex;gap:8px;margin-bottom:12px">
            <el-input v-model="newCatName" placeholder="板块名称" size="small" />
            <el-button size="small" type="primary" @click="addCategory">添加</el-button>
          </div>
          <div v-for="c in adminCategories" :key="c.id" class="manage-item">
            <span>{{ c.name }}</span>
            <el-button size="small" text type="danger" @click="deleteCategory(c.id)">删除</el-button>
          </div>
        </el-col>
        <el-col :span="12">
          <h4 style="margin-bottom:8px">标签管理</h4>
          <div style="display:flex;gap:8px;margin-bottom:12px">
            <el-input v-model="newTagName" placeholder="标签名称" size="small" />
            <el-button size="small" type="primary" @click="addTag">添加</el-button>
          </div>
          <div v-for="t in adminTags" :key="t.id" class="manage-item">
            <span>{{ t.name }}</span>
            <el-tag size="small" type="info" style="margin:0 8px">{{ t.useCount }}</el-tag>
            <el-button size="small" text type="danger" @click="deleteTag(t.id)">删除</el-button>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- ===== 身份认证 ===== -->
    <div v-if="activeTab === 'verify'" v-loading="loading">
      <div style="margin-bottom:12px">
        <el-radio-group v-model="verifyStatus" @change="() => { verifyPage = 1; loadVerifies() }" size="small">
          <el-radio-button value="PENDING">待审核</el-radio-button>
          <el-radio-button value="APPROVED">已通过</el-radio-button>
          <el-radio-button value="REJECTED">已驳回</el-radio-button>
        </el-radio-group>
      </div>
      <el-table :data="verifyRequests" stripe>
        <el-table-column prop="id" label="ID" width="100" />
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column label="类型" width="90"><template #default="{ row }"><el-tag size="small" :type="row.requestType === 'VERIFIED' ? 'success' : ''">{{ row.requestType === 'VERIFIED' ? '校园认证' : '校友认证' }}</el-tag></template></el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="campusEmail" label="校园邮箱" width="180" show-overflow-tooltip />
        <el-table-column prop="studentId" label="学号/工号" width="120" />
        <el-table-column prop="reason" label="申请理由" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="80"><template #default="{ row }"><el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="申请时间" width="160"><template #default="{ row }">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button size="small" type="success" @click="openReviewDialog(row)">审批</el-button>
            </template>
            <span v-else class="done-text">{{ row.reviewNote || statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="verifyTotal > 20" :current-page="verifyPage" :page-size="20" :total="verifyTotal" layout="prev, pager, next" size="small" style="margin-top:16px; justify-content:center; display:flex" @current-change="(p: number) => { verifyPage = p; loadVerifies() }" />
      <el-empty v-if="!loading && verifyRequests.length === 0" description="暂无认证申请" />
    </div>

    <!-- ===== 版主管理 ===== -->
    <div v-if="activeTab === 'moderator'" v-loading="loading">
      <div style="display:flex;gap:12px;align-items:center;margin-bottom:12px">
        <span>选择板块：</span>
        <el-select v-model="modCategoryId" placeholder="选择板块" @change="loadModeratorList" style="width:200px" clearable>
          <el-option v-for="c in adminCategories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </div>
      <template v-if="modCategoryId">
        <div style="display:flex;gap:8px;margin-bottom:12px">
          <el-input v-model="modUserId" placeholder="输入用户ID" size="small" style="width:180px" />
          <el-button size="small" type="primary" @click="addModerator">添加版主</el-button>
        </div>
        <el-table :data="modList.map((id: string) => ({ userId: id }))" stripe v-if="modList.length > 0">
          <el-table-column prop="userId" label="版主用户ID" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" type="danger" @click="removeModerator(row.userId)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="该板块暂无版主" :image-size="40" />
      </template>
      <el-empty v-else description="请先选择一个板块" :image-size="40" />
    </div>

    <!-- ===== Handle Dialog ===== -->
    <el-dialog v-model="handleDialog" title="处理举报" width="450px">
      <template v-if="currentReport">
        <p><strong>目标类型：</strong>{{ targetLabel(currentReport.targetType) }}</p>
        <p><strong>目标ID：</strong>{{ currentReport.targetId }}</p>
        <p><strong>原因：</strong>{{ currentReport.reason }}</p>
        <el-divider />
        <el-form label-position="top">
          <el-form-item label="处理结果">
            <el-radio-group v-model="handleStatus">
              <el-radio value="ACCEPTED">通过（删除内容）</el-radio>
              <el-radio value="REJECTED">驳回（保留内容）</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="处理备注">
            <el-input v-model="handleNote" type="textarea" :rows="2" placeholder="可选" />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="handleDialog = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认</el-button>
      </template>
    </el-dialog>

    <!-- ===== Review Dialog ===== -->
    <el-dialog v-model="reviewDialog" title="审批认证申请" width="450px">
      <template v-if="currentVerify">
        <p><strong>申请人：</strong>{{ currentVerify.userName }}（{{ currentVerify.userAccount }}）</p>
        <p><strong>类型：</strong>{{ currentVerify.requestType === 'VERIFIED' ? '校园认证' : '校友认证' }}</p>
        <p><strong>真实姓名：</strong>{{ currentVerify.realName }}</p>
        <p><strong>校园邮箱：</strong>{{ currentVerify.campusEmail }}</p>
        <p><strong>学号/工号：</strong>{{ currentVerify.studentId }}</p>
        <p v-if="currentVerify.reason"><strong>申请理由：</strong>{{ currentVerify.reason }}</p>
        <el-divider />
        <el-form label-position="top">
          <el-form-item label="审批结果">
            <el-radio-group v-model="reviewStatus">
              <el-radio value="APPROVED">通过</el-radio>
              <el-radio value="REJECTED">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="审批备注">
            <el-input v-model="reviewNote" type="textarea" :rows="2" :placeholder="reviewStatus === 'REJECTED' ? '请填写驳回原因' : '可选'" />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin-panel { max-width: 1100px; margin: 0 auto; }
.done-text { color: var(--el-text-color-secondary); font-size: 13px; }
.manage-item { display: flex; align-items: center; justify-content: space-between; padding: 6px 0; border-bottom: 1px solid var(--el-border-color-lighter); font-size: 14px; }
</style>
