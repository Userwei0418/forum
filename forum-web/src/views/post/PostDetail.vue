<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { marked } from 'marked'
import hljs from 'highlight.js'
import katex from 'katex'
import 'highlight.js/styles/github-dark.css'
import 'katex/dist/katex.min.css'
import { getPostDetail, deletePost } from '@/api/post'
import { getCommentPage, createComment, deleteComment } from '@/api/comment'
import { toggleLike, isLiked, toggleFavorite, isFavorited } from '@/api/interaction'
import { useUserStore } from '@/stores/user'
import request from '@/api/client'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { PostDetailVO, CommentVO } from '@/api/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const postId = route.params.id as string
const post = ref<PostDetailVO | null>(null)
const loading = ref(true)

const liked = ref(false)
const favorited = ref(false)

const comments = ref<CommentVO[]>([])
const commentLoading = ref(false)
const commentPage = ref(1)
const commentTotal = ref(0)

const newComment = ref('')
const submitting = ref(false)

// --- Image lightbox ---
const lightboxVisible = ref(false)
const lightboxSrc = ref('')
const openLightbox = (src: string) => { lightboxSrc.value = src; lightboxVisible.value = true }
const closeLightbox = () => { lightboxVisible.value = false }

// --- Markdown rendering (cached) ---
marked.setOptions({ breaks: true, gfm: true })

// Custom extensions for marked v18 (object-based renderer)
marked.use({
  renderer: {
    code({ text, lang: language }: { text: string; lang?: string }) {
      const lang = language && hljs.getLanguage(language) ? language : 'plaintext'
      try {
        return `<pre><code class="hljs language-${lang}">${hljs.highlight(text, { language: lang }).value}</code></pre>`
      } catch { return `<pre><code>${text}</code></pre>` }
    },
    image({ href, title, text }: { href: string; title?: string | null; text: string }) {
      const t = title || ''
      return `<span class="md-img-wrap" data-src="${href}"><img src="${href}" alt="${text}" title="${t}" loading="lazy" /></span>`
    }
  }
})

// Pre-process math, then marked, with try-catch
function renderContent(md: string): string {
  if (!md) return ''
  try {
    const withMath = renderMath(md)
    return marked.parse(withMath, { async: false }) as string
  } catch (e) {
    console.error('Markdown render error:', e)
    return '<p style="color:red">内容渲染失败，请刷新重试</p>'
  }
}

// Cache rendered HTML
const renderedHtml = ref('')
const lastContent = ref('')

function updateRendered() {
  const content = post.value?.content
  if (!content) { renderedHtml.value = ''; return }
  if (content === lastContent.value) return
  lastContent.value = content
  renderedHtml.value = renderContent(content)
  nextTick(bindImageClicks)
}

// --- KaTeX math ---
function renderMath(text: string): string {
  let result = text
  // Block math: $$...$$
  result = result.replace(/\$\$([\s\S]*?)\$\$/g, (_m: string, formula: string) => {
    try { return katex.renderToString(formula.trim(), { displayMode: true, throwOnError: false }) }
    catch { return _m }
  })
  // Inline math: $...$ (non-greedy, must not be empty)
  result = result.replace(/\$(.+?)\$/g, (_m: string, formula: string) => {
    try { return katex.renderToString(formula.trim(), { displayMode: false, throwOnError: false }) }
    catch { return _m }
  })
  return result
}

// --- Image click bindings ---
const headings = ref<{ id: string; text: string; level: number }[]>([])
const activeHeading = ref('')

const bindImageClicks = () => {
  setTimeout(() => {
    // Bind image lightbox
    document.querySelectorAll('.md-img-wrap img').forEach(img => {
      img.addEventListener('click', function () {
        const wrap = (this as HTMLElement).closest('.md-img-wrap') as HTMLElement
        if (wrap) openLightbox(wrap.dataset.src || (this as HTMLImageElement).src)
      })
    })
    // Generate TOC from rendered headings
    const hs = document.querySelectorAll('.detail-content h1, .detail-content h2, .detail-content h3')
    headings.value = Array.from(hs).map((h, i) => {
      const id = `h-${i}`
      h.id = id
      return { id, text: h.textContent || '', level: parseInt(h.tagName[1]) }
    })
  }, 100)
}

function scrollToHeading(id: string) {
  activeHeading.value = id
  const el = document.getElementById(id)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// --- Scroll observer for active heading ---
const showBackTop = ref(false)
const mobileTocVisible = ref(false)
function onScroll() {
  showBackTop.value = window.scrollY > 400
  // Highlight current heading
  let current = ''
  for (const h of headings.value) {
    const el = document.getElementById(h.id)
    if (el && el.getBoundingClientRect().top < 120) current = h.id
  }
  activeHeading.value = current
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// --- Post ---
const loadPost = async () => {
  loading.value = true
  try {
    const res = await getPostDetail(postId)
    post.value = res.data
    updateRendered()
    if (userStore.isLoggedIn) {
      Promise.all([
        isLiked(postId, 'POST').then(r => { liked.value = r.data?.liked ?? false }),
        isFavorited(postId).then(r => { favorited.value = r.data?.favorited ?? false }),
      ]).catch(() => {})
    }
  } finally {
    loading.value = false
  }
}

const handleLike = async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  const res = await toggleLike(postId, 'POST')
  liked.value = res.data?.liked ?? false
  if (post.value) {
    const detailRes = await getPostDetail(postId)
    post.value.likeCount = detailRes.data?.likeCount ?? post.value.likeCount
  }
}

const handleFavorite = async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  const res = await toggleFavorite(postId)
  favorited.value = res.data?.favorited ?? false
}

const handleDeletePost = async () => {
  try {
    await ElMessageBox.confirm('确定删除此帖子？', '确认', { type: 'warning' })
    await deletePost(postId)
    ElMessage.success('已删除')
    router.push('/')
  } catch { /* cancelled */ }
}

const handleReport = async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入举报原因', '举报帖子', { confirmButtonText: '提交', inputType: 'textarea' })
    if (reason) {
      await request.post('/report/submit', null, { params: { targetId: postId, targetType: 'POST', reason } })
      ElMessage.success('举报已提交')
    }
  } catch { /* cancelled */ }
}

// --- Comments ---
const loadComments = async () => {
  commentLoading.value = true
  try {
    const res = await getCommentPage({ postId, current: commentPage.value, pageSize: 10, parentId: '0' })
    comments.value = res.data?.records ?? []
    commentTotal.value = res.data?.total ?? 0
  } finally { commentLoading.value = false }
}

const handleSubmitComment = async () => {
  const content = newComment.value.trim()
  if (!content) return
  submitting.value = true
  try {
    await createComment({ postId, content })
    newComment.value = ''
    commentPage.value = 1
    await loadComments()
    if (post.value) post.value.commentCount++
  } finally { submitting.value = false }
}

const handleDeleteComment = async (id: string) => {
  try { await deleteComment(id); await loadComments() } catch { /* */ }
}

const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN') + ' ' + new Date(t).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const goToUser = (id: string) => router.push(`/user/${id}`)
const goToCategory = (id: string) => router.push(`/category/${id}`)

onMounted(() => {
  loadPost()
  loadComments()
  window.addEventListener('scroll', onScroll, { passive: true })
})
onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<template>
  <div v-loading="loading" class="post-detail" element-loading-background="transparent">
    <template v-if="post">
      <!-- Draft Banner -->
      <el-alert
        v-if="post.status === 'DRAFT'"
        title="这是一篇草稿，仅作者可见。"
        type="info" show-icon :closable="false" style="margin-bottom:16px"
      >
        <template v-if="userStore.userInfo?.id === post.authorId">
          <el-button size="small" type="primary" style="margin-top:8px" @click="router.push(`/post/create?draft=${postId}`)">编辑草稿</el-button>
        </template>
      </el-alert>

      <!-- === Article === -->
      <article class="detail-card">
        <header class="detail-header">
          <h1 class="detail-title">{{ post.title }}</h1>
          <div class="detail-meta">
            <span class="dm-author" @click="goToUser(post.authorId)">
              <el-avatar :size="36" :src="post.authorAvatar" />
              <span class="dm-author-name">{{ post.authorName }}</span>
            </span>
            <span class="dm-sep">·</span>
            <span class="dm-cat" @click="goToCategory(post.categoryId)">{{ post.categoryName || '未分类' }}</span>
            <span class="dm-sep">·</span>
            <time class="dm-time">{{ formatTime(post.createTime) }}</time>
          </div>
          <div v-if="post.tags?.length" class="detail-tags">
            <el-tag v-for="tag in post.tags" :key="tag.id" size="small" effect="plain" round>{{ tag.name }}</el-tag>
          </div>
        </header>

        <!-- Toolbar: stats left, actions right -->
        <div class="detail-toolbar" v-if="post.status !== 'DRAFT'">
          <div class="dt-stats">
            <span class="dt-stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
            <span class="dt-stat"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
            <span class="dt-stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
          </div>
          <div class="dt-actions">
            <el-button :type="liked ? 'primary' : ''" size="small" round @click="handleLike">
              👍 {{ liked ? '已赞' : '点赞' }}
            </el-button>
            <el-button :type="favorited ? 'warning' : ''" size="small" round @click="handleFavorite">
              ⭐ {{ favorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button v-if="userStore.userInfo?.id === post.authorId" size="small" type="danger" plain round @click="handleDeletePost">删除</el-button>
            <el-button size="small" plain round @click="handleReport">举报</el-button>
          </div>
        </div>

        <el-divider style="margin:12px 0" />

        <!-- Body -->
        <div class="detail-content markdown-body" v-html="renderedHtml" />
      </article>

      <!-- === Comments === -->
      <section v-if="post.status !== 'DRAFT'" class="comments-section">
        <h3 class="comments-title">评论 ({{ post.commentCount }})</h3>

        <div v-if="userStore.isLoggedIn" class="comment-form">
          <el-input v-model="newComment" type="textarea" :rows="3" placeholder="写下你的评论..." maxlength="2000" show-word-limit resize="none" />
          <div class="cf-actions">
            <el-button type="primary" :loading="submitting" size="small" @click="handleSubmitComment">发布评论</el-button>
          </div>
        </div>
        <div v-else class="comment-tip">请 <router-link to="/login">登录</router-link> 后参与评论</div>

        <div v-loading="commentLoading" class="comment-list" element-loading-background="transparent">
          <template v-if="comments.length > 0">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="ci-header">
                <span class="ci-author" @click="goToUser(c.authorId)">
                  <el-avatar :size="28" :src="c.authorAvatar" />
                  <span class="ci-name">{{ c.authorName || '匿名用户' }}</span>
                </span>
                <span class="ci-time">{{ formatTime(c.createTime) }}</span>
              </div>
              <div class="ci-content">{{ c.content }}</div>
              <div class="ci-footer">
                <el-button v-if="userStore.userInfo?.id === c.authorId" text size="small" type="danger" @click="handleDeleteComment(c.id)">删除</el-button>
              </div>
            </div>
          </template>
          <el-empty v-else description="暂无评论，来坐沙发吧" :image-size="60" />
          <el-pagination
            v-if="commentTotal > 10" :current-page="commentPage" :page-size="10" :total="commentTotal"
            layout="prev, pager, next" size="small" background
            style="margin-top:20px; justify-content:center; display:flex"
            @current-change="(p: number) => { commentPage = p; loadComments() }"
          />
        </div>
      </section>
    </template>
    <el-empty v-else description="帖子不存在" :image-size="80" />
  </div>

  <!-- TOC Sidebar (desktop only) -->
  <aside v-if="headings.length > 1" class="toc-sidebar">
    <div class="toc-title">目录</div>
    <nav class="toc-nav">
      <a
        v-for="h in headings"
        :key="h.id"
        class="toc-link"
        :class="{ active: activeHeading === h.id, 'toc-h1': h.level === 1, 'toc-h2': h.level === 2, 'toc-h3': h.level === 3 }"
        @click.prevent="scrollToHeading(h.id)"
      >{{ h.text }}</a>
    </nav>
  </aside>

  <!-- Back to Top & Mobile TOC -->
  <Teleport to="body">
    <div class="fixed-actions">
      <button v-if="headings.length > 1" class="action-btn mobile-toc-btn show-on-mobile-flex" @click="mobileTocVisible = true" title="目录">
        <el-icon><Menu /></el-icon>
      </button>
      <button v-if="showBackTop" class="action-btn back-to-top" @click="scrollToTop" title="回到顶部">
        <el-icon><ArrowUp /></el-icon>
      </button>
    </div>
  </Teleport>

  <!-- Mobile TOC Drawer -->
  <el-drawer v-model="mobileTocVisible" title="文章目录" direction="btt" size="60%" :with-header="true" class="mobile-toc-drawer">
    <nav class="toc-nav">
      <a
        v-for="h in headings"
        :key="h.id"
        class="toc-link"
        :class="{ active: activeHeading === h.id, 'toc-h1': h.level === 1, 'toc-h2': h.level === 2, 'toc-h3': h.level === 3 }"
        @click.prevent="scrollToHeading(h.id); mobileTocVisible = false"
      >{{ h.text }}</a>
    </nav>
  </el-drawer>

  <!-- Image Lightbox -->
  <Teleport to="body">
    <div v-if="lightboxVisible" class="lightbox-overlay" @click="closeLightbox">
      <img :src="lightboxSrc" class="lightbox-img" @click.stop />
      <button class="lightbox-close" @click="closeLightbox">&times;</button>
    </div>
  </Teleport>
</template>

<style scoped>
.post-detail { max-width: 860px; margin: 0 auto; }

/* ===== TOC Sidebar ===== */
.toc-sidebar {
  position: fixed;
  right: calc((100vw - 860px) / 2 - 220px);
  top: 100px;
  width: 200px;
  max-height: calc(100vh - 160px);
  overflow-y: auto;
  z-index: 100;
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  font-size: 13px;
}
@media (max-width: 1340px) { .toc-sidebar { display: none; } }

.toc-title { font-weight: 600; color: #1a1a2e; margin-bottom: 10px; padding-bottom: 8px; border-bottom: 1px solid #eee; font-size: 14px; }

.toc-nav { display: flex; flex-direction: column; gap: 2px; }
.toc-link {
  display: block;
  padding: 4px 8px;
  color: #666;
  text-decoration: none;
  border-radius: 4px;
  cursor: pointer;
  line-height: 1.5;
  transition: all 0.15s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.toc-link:hover { color: var(--el-color-primary); background: var(--el-color-primary-light-9); }
.toc-link.active { color: var(--el-color-primary); font-weight: 500; background: var(--el-color-primary-light-9); }
.toc-h1 { padding-left: 8px; }
.toc-h2 { padding-left: 20px; font-size: 12px; }
.toc-h3 { padding-left: 32px; font-size: 12px; color: #999; }

/* ===== Back to Top & Mobile TOC ===== */
.fixed-actions {
  position: fixed;
  bottom: 80px; /* modified for bottom nav padding */
  right: 20px;
  z-index: 999;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.action-btn {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  border: none;
  background: var(--el-color-primary);
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}
.action-btn:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.2); }

@media (max-width: 768px) {
  .detail-card {
    padding: 20px 16px;
  }
  .detail-title {
    font-size: 22px;
  }
  .detail-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
  .dt-actions {
    margin-top: 8px;
    width: 100%;
    justify-content: space-between;
  }
  .dt-actions .el-button {
    flex: 1;
    padding: 8px 0;
  }
  .comment-form {
    padding: 12px;
  }
  .cf-actions {
    flex-direction: column;
    gap: 8px;
    align-items: flex-end;
  }
  .comment-item {
    padding: 12px;
  }
}

/* ===== Article Card ===== */
.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px 40px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.detail-header { margin-bottom: 4px; }

.detail-title {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.45;
  color: #1a1a2e;
  margin: 0 0 16px 0;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #999;
}
.dm-author {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #444;
  font-weight: 500;
}
.dm-author:hover { color: var(--el-color-primary); }
.dm-author-name { font-size: 14px; }
.dm-sep { color: #ddd; }
.dm-cat {
  color: var(--el-color-primary);
  cursor: pointer;
  font-size: 13px;
}
.dm-cat:hover { text-decoration: underline; }
.dm-time { font-size: 13px; color: #bbb; }

.detail-tags {
  margin-top: 12px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.detail-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 0;
  gap: 12px;
  flex-wrap: wrap;
}
.dt-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #999;
}
.dt-stat {
  display: flex;
  align-items: center;
  gap: 4px;
}
.dt-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* ===== Content / Markdown Body ===== */
.detail-content {
  padding: 4px 0;
  line-height: 1.9;
  font-size: 16px;
  color: #2c3e50;
  word-break: break-word;
}

/* ===== Comments ===== */
.comments-section {
  margin-top: 24px;
}
.comments-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 16px 0;
}

.comment-form {
  background: #fff;
  border-radius: 10px;
  padding: 16px 20px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.cf-actions { display: flex; align-items: center; justify-content: space-between; margin-top: 10px; }
.cf-tip { font-size: 12px; color: #bbb; }
.comment-tip { text-align: center; padding: 20px; color: #999; font-size: 14px; background: #fff; border-radius: 10px; margin-bottom: 16px; }

.comment-list { min-height: 100px; }
.comment-item {
  background: #fff;
  border-radius: 10px;
  padding: 16px 20px;
  margin-bottom: 10px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.ci-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.ci-author { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.ci-name { font-size: 14px; font-weight: 500; }
.ci-author:hover .ci-name { color: var(--el-color-primary); }
.ci-time { font-size: 12px; color: #bbb; }
.ci-content { font-size: 14px; line-height: 1.7; white-space: pre-wrap; word-break: break-word; color: #333; }
.ci-footer { margin-top: 8px; }

/* ===== Lightbox ===== */
.lightbox-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  background: rgba(0,0,0,0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: zoom-out;
}
.lightbox-img {
  max-width: 90vw;
  max-height: 90vh;
  object-fit: contain;
  border-radius: 4px;
  cursor: default;
}
.lightbox-close {
  position: fixed;
  top: 20px;
  right: 30px;
  background: none;
  border: none;
  color: #fff;
  font-size: 36px;
  cursor: pointer;
  opacity: 0.7;
}
.lightbox-close:hover { opacity: 1; }
</style>

<!-- Global (non-scoped) markdown typography -->
<style>
/* ===== Markdown Body Typography ===== */
.markdown-body {
  -ms-text-size-adjust: 100%;
  -webkit-text-size-adjust: 100%;
}

.markdown-body h1 { font-size: 1.6em; margin: 1.2em 0 0.6em; padding-bottom: 0.3em; border-bottom: 1px solid #eaecef; font-weight: 600; }
.markdown-body h2 { font-size: 1.4em; margin: 1.1em 0 0.5em; padding-bottom: 0.2em; border-bottom: 1px solid #eaecef; font-weight: 600; }
.markdown-body h3 { font-size: 1.2em; margin: 1em 0 0.4em; font-weight: 600; }
.markdown-body h4 { font-size: 1.05em; margin: 0.8em 0 0.3em; font-weight: 600; }

.markdown-body p { margin: 0.6em 0; }

.markdown-body a { color: var(--el-color-primary); text-decoration: none; }
.markdown-body a:hover { text-decoration: underline; }

.markdown-body ul, .markdown-body ol { padding-left: 2em; margin: 0.5em 0; }
.markdown-body li { margin: 0.25em 0; }
.markdown-body li > p { margin: 0; }

.markdown-body blockquote {
  margin: 0.8em 0;
  padding: 6px 16px;
  border-left: 4px solid var(--el-color-primary);
  background: #f6f8fa;
  color: #57606a;
  border-radius: 0 6px 6px 0;
}
.markdown-body blockquote p { margin: 0.3em 0; }

/* ===== Code ===== */
.markdown-body code {
  font-family: 'Fira Code', 'Cascadia Code', Consolas, Monaco, monospace;
  font-size: 0.88em;
  padding: 2px 6px;
  background: #f0f0f0;
  border-radius: 4px;
  color: #d63384;
}

.markdown-body pre {
  margin: 1em 0;
  padding: 16px 20px;
  background: #1e1e2e;
  border-radius: 8px;
  overflow-x: auto;
  line-height: 1.6;
}
.markdown-body pre code {
  padding: 0;
  background: transparent;
  color: #cdd6f4;
  font-size: 14px;
}

/* ===== Tables ===== */
.markdown-body table {
  width: 100%;
  border-collapse: collapse;
  margin: 1em 0;
  font-size: 14px;
}
.markdown-body th, .markdown-body td {
  border: 1px solid #dfe2e5;
  padding: 8px 14px;
  text-align: left;
}
.markdown-body th { background: #f6f8fa; font-weight: 600; }
.markdown-body tr:nth-child(even) { background: #fafbfc; }

/* ===== Images ===== */
.markdown-body .md-img-wrap {
  display: block;
  margin: 1em 0;
  text-align: center;
}
.markdown-body .md-img-wrap img {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
  cursor: zoom-in;
  transition: box-shadow 0.2s;
}
.markdown-body .md-img-wrap img:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.15);
}

/* ===== Horizontal Rule ===== */
.markdown-body hr {
  border: none;
  border-top: 1px solid #eaecef;
  margin: 1.5em 0;
}

/* ===== KaTeX ===== */
.markdown-body .katex-display { margin: 1em 0; overflow-x: auto; overflow-y: hidden; }
.markdown-body .katex { font-size: 1.1em; }
</style>
