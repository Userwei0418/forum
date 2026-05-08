<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { marked } from 'marked'
import { createPost, updatePost, getPostDetail } from '@/api/post'
import { getCategoryTree } from '@/api/category'
import { getTagList, resolveTags } from '@/api/tag'
import request from '@/api/client'
import type { CategoryTreeNode, TagVO } from '@/api/types'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const draftId = route.query.draft as string | undefined
const isEdit = !!draftId
const editId = draftId || ''

const categories = ref<CategoryTreeNode[]>([])
const tags = ref<TagVO[]>([])

const form = ref({
  categoryId: null as string | null,
  title: '',
  content: '',
  postType: 'NORMAL',
  isAnonymous: 0,
  tagNames: [] as string[],
})

const submitting = ref(false)
const savingDraft = ref(false)
const textareaRef = ref<InstanceType<typeof HTMLTextAreaElement> | null>(null)
const fileInputRef = ref<InstanceType<typeof HTMLInputElement> | null>(null)
const mobileTab = ref('edit')

const postTypeOptions = [
  { label: '普通', value: 'NORMAL' },
  { label: '资源', value: 'RESOURCE' },
  { label: '求职', value: 'JOB' },
  { label: '问答', value: 'QUESTION' },
]

const toolbarItems = [
  { label: 'B', title: '加粗', action: () => wrapSelection('**', '**') },
  { label: 'I', title: '斜体', action: () => wrapSelection('*', '*') },
  { label: 'H2', title: '二级标题', action: () => prefixLine('## ') },
  { label: 'H3', title: '三级标题', action: () => prefixLine('### ') },
  { label: '`', title: '行内代码', action: () => wrapSelection('`', '`') },
  { label: '</>', title: '代码块', action: () => surroundSelection('\n```\n', '\n```\n') },
  { label: '🔗', title: '链接', action: () => surroundSelection('[', '](url)') },
  { label: '🖼', title: '图片', action: () => surroundSelection('![alt](', ')') },
  { label: '"', title: '引用', action: () => prefixLine('> ') },
  { label: '•', title: '无序列表', action: () => prefixLine('- ') },
  { label: '1.', title: '有序列表', action: () => prefixLine('1. ') },
  { label: '▦', title: '表格', action: insertTable },
]

// --- Markdown ---
marked.setOptions({ breaks: true, gfm: true })
const renderMarkdown = (md: string) => {
  if (!md) return ''
  return marked.parse(md, { async: false }) as string
}

// --- Textarea helpers ---
function getTA(): HTMLTextAreaElement | null { return textareaRef.value }
function sel() {
  const el = getTA(); if (!el) return { s: 0, e: 0, t: '' }
  return { s: el.selectionStart, e: el.selectionEnd, t: el.value.substring(el.selectionStart, el.selectionEnd) }
}
function focusAt(pos: number) {
  nextTick(() => { const el = getTA(); if (el) { el.focus(); el.setSelectionRange(pos, pos) } })
}
function surroundSelection(before: string, after: string) {
  const el = getTA(); if (!el) return
  const { s, e, t } = sel()
  el.value = el.value.substring(0, s) + before + t + after + el.value.substring(e)
  el.focus()
  const pos = t ? s + before.length + t.length + after.length : s + before.length
  focusAt(pos)
}
function wrapSelection(before: string, after: string) { surroundSelection(before, after) }
function prefixLine(prefix: string) {
  const el = getTA(); if (!el) return
  const { s } = sel()
  const lineStart = el.value.lastIndexOf('\n', s - 1) + 1
  el.value = el.value.substring(0, lineStart) + prefix + el.value.substring(lineStart)
  el.focus()
  focusAt(lineStart + prefix.length + (s - lineStart))
}
function insertTable() {
  surroundSelection('\n| 列1 | 列2 | 列3 |\n| --- | --- | --- |\n|     |     |     |\n', '')
}

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Tab') { e.preventDefault(); surroundSelection('  ', '') }
}

// --- File import ---
function triggerImport() { fileInputRef.value?.click() }
function handleFileImport(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  if (!file.name.match(/\.(md|markdown|txt)$/i)) { ElMessage.warning('仅支持 .md / .markdown / .txt'); return }
  const reader = new FileReader()
  reader.onload = () => {
    const text = reader.result as string
    const el = getTA()
    if (el) { const { s } = sel(); el.value = el.value.substring(0, s) + text + el.value.substring(s); form.value.content = el.value; ElMessage.success('已导入') }
    else { form.value.content += text }
  }
  reader.readAsText(file)
  input.value = ''
}

// --- Submit ---
async function handleSubmit(draft: boolean) {
  if (!form.value.categoryId) { ElMessage.warning('请选择板块'); return }
  if (!form.value.title.trim()) { ElMessage.warning('请输入标题'); return }
  if (!form.value.content.trim()) { ElMessage.warning('请输入内容'); return }
  if (draft) { savingDraft.value = true } else { submitting.value = true }
  try {
    const contentHtml = renderMarkdown(form.value.content)
    let tagIds: string[] | undefined
    if (form.value.tagNames.length > 0) {
      const resolved = await resolveTags(form.value.tagNames)
      tagIds = resolved.data?.map((t: any) => t.id) ?? []
    }
    if (isEdit) {
      await updatePost({ id: editId, title: form.value.title.trim(), content: form.value.content, contentHtml, postType: form.value.postType, isAnonymous: form.value.isAnonymous, tagIds: tagIds?.length ? tagIds : undefined })
      if (!draft) await request.post(`/post/publish/${editId}`)
      ElMessage.success(draft ? '草稿已保存' : '发布成功')
      router.push('/drafts')
    } else {
      const res = await createPost({ categoryId: form.value.categoryId!, title: form.value.title.trim(), content: form.value.content, contentHtml, postType: form.value.postType, isAnonymous: form.value.isAnonymous, tagIds: tagIds?.length ? tagIds : undefined, isDraft: draft ? 1 : 0 })
      ElMessage.success(draft ? '草稿已保存' : '发布成功')
      router.push(res.data ? `/post/${res.data}` : '/')
    }
  } finally { submitting.value = false; savingDraft.value = false }
}

// --- Categories ---
function flatCategories() {
  const result: { label: string; value: string; children?: { label: string; value: string }[] }[] = []
  for (const cat of categories.value) {
    if (cat.children?.length) result.push({ label: cat.name, value: '0', children: cat.children.map(c => ({ label: c.name, value: c.id })) })
    else result.push({ label: cat.name, value: cat.id, children: [] })
  }
  return result
}

onMounted(async () => {
  try {
    const [catRes, tagRes] = await Promise.all([getCategoryTree(), getTagList()])
    categories.value = catRes.data ?? []
    tags.value = tagRes.data ?? []
  } catch { /* */ }
  if (draftId) {
    try {
      const res = await getPostDetail(draftId)
      const p = res.data
      if (p) {
        form.value.categoryId = p.categoryId
        form.value.title = p.title || ''
        form.value.content = p.content || ''
        form.value.postType = p.postType || 'NORMAL'
        form.value.isAnonymous = p.isAnonymous || 0
        if (p.tags) form.value.tagNames = p.tags.map(t => t.name)
      }
    } catch { /* */ }
  }
})
</script>

<template>
  <div class="post-create">
    <el-page-header @back="router.back()" :content="isEdit ? '编辑帖子' : '发布帖子'" style="margin-bottom:20px" />

    <div class="create-form">
      <!-- Meta -->
      <div class="form-top">
        <el-input v-model="form.title" placeholder="输入标题..." maxlength="128" show-word-limit class="title-input" size="large" />
        <div class="form-meta">
          <el-select v-model="form.categoryId" placeholder="选择板块" style="width:160px">
            <template v-for="cat in flatCategories()" :key="cat.label">
              <el-option-group v-if="cat.children?.length" :label="cat.label">
                <el-option v-for="child in cat.children" :key="child.value" :label="child.label" :value="child.value" />
              </el-option-group>
              <el-option v-else :label="cat.label" :value="cat.value" />
            </template>
          </el-select>
          <el-select v-model="form.tagNames" placeholder="标签（可输入新建）" multiple filterable allow-create clearable style="width:220px" :multiple-limit="5" :reserve-keyword="false">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.name" />
          </el-select>
          <el-radio-group v-model="form.postType" size="small">
            <el-radio-button v-for="opt in postTypeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio-button>
          </el-radio-group>
          <el-checkbox v-model="form.isAnonymous" :true-value="1" :false-value="0" style="margin-left:auto">匿名</el-checkbox>
        </div>
      </div>

      <!-- Toolbar -->
      <div class="editor-toolbar">
        <button v-for="t in toolbarItems" :key="t.label" :title="t.title" class="tb-btn" type="button" @click="t.action">{{ t.label }}</button>
        <span class="tb-sep">|</span>
        <button class="tb-btn tb-import" type="button" @click="triggerImport">📥 导入 MD</button>
        <input ref="fileInputRef" type="file" accept=".md,.markdown,.txt" style="display:none" @change="handleFileImport" />
      </div>

      <!-- Mobile Tabs for Editor/Preview -->
      <div class="mobile-editor-tabs show-on-mobile-flex">
        <div class="m-tab" :class="{ active: mobileTab === 'edit' }" @click="mobileTab = 'edit'">编辑</div>
        <div class="m-tab" :class="{ active: mobileTab === 'preview' }" @click="mobileTab = 'preview'">预览</div>
      </div>

      <!-- Editor -->
      <div class="editor-container" :class="'mobile-view-' + mobileTab">
        <div class="editor-pane">
          <div class="pane-header hide-on-mobile">Markdown</div>
          <textarea
            ref="textareaRef"
            v-model="form.content"
            class="editor-textarea"
            placeholder="支持 Markdown 语法，使用上方工具栏快速插入格式&#10;&#10;## 标题  |  **加粗**  |  *斜体*  |  `代码`&#10;> 引用  |  - 列表  |  [链接](url)  |  ![图片](url)&#10;&#10;```语言&#10;代码块&#10;```&#10;&#10;$$&#10;数学公式&#10;$$"
            @keydown="handleKeydown"
            spellcheck="false"
          />
        </div>
        <div class="preview-pane">
          <div class="pane-header">预览</div>
          <div class="preview-content markdown-body" v-html="renderMarkdown(form.content)" />
        </div>
      </div>

      <!-- Submit -->
      <div class="form-actions">
        <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit(false)">发布帖子</el-button>
        <el-button size="large" :loading="savingDraft" @click="handleSubmit(true)">保存草稿</el-button>
        <span style="flex:1" />
        <span class="editor-hint">Markdown · LaTeX 公式 · 代码高亮</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.post-create { max-width: 1060px; margin: 0 auto; }
.create-form { display: flex; flex-direction: column; gap: 12px; }

.form-top { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); display: flex; flex-direction: column; gap: 14px; }
.title-input :deep(.el-input__inner) { font-size: 18px; font-weight: 600; }
.form-meta { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }

/* Toolbar */
.editor-toolbar { display: flex; align-items: center; gap: 2px; background: #fff; border-radius: 10px; padding: 6px 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); flex-wrap: wrap; }
.tb-btn { min-width: 30px; height: 30px; font-size: 13px; font-weight: 600; color: #555; background: none; border: none; border-radius: 6px; cursor: pointer; display: inline-flex; align-items: center; justify-content: center; }
.tb-btn:hover { background: var(--el-color-primary-light-9); color: var(--el-color-primary); }
.tb-sep { color: #ddd; margin: 0 4px; font-size: 14px; }
.tb-import { font-size: 12px; min-width: auto; padding: 0 8px; color: var(--el-color-primary); font-weight: 500; }

/* Editor */
.editor-container { display: flex; border-radius: 12px; overflow: hidden; box-shadow: 0 1px 3px rgba(0,0,0,0.04); height: 560px; }
.editor-pane { flex: 1; min-width: 0; background: #fff; display: flex; flex-direction: column; }
.preview-pane { flex: 1; min-width: 0; border-left: 1px solid #eee; background: #fafafa; display: flex; flex-direction: column; }
.pane-header { padding: 10px 18px; font-size: 13px; font-weight: 600; color: #666; border-bottom: 1px solid #eee; background: #f8f8f8; flex-shrink: 0; }
.editor-textarea { flex: 1; border: none; outline: none; resize: none; padding: 18px; font-family: 'Fira Code','Cascadia Code','Consolas','Monaco',monospace; font-size: 14px; line-height: 1.8; color: #2c3e50; tab-size: 2; }
.editor-textarea::placeholder { color: #c0c4cc; }
.preview-content { padding: 18px; flex: 1; overflow-y: auto; line-height: 1.8; font-size: 15px; word-break: break-word; }

.form-actions { display: flex; align-items: center; gap: 12px; padding-top: 4px; }
.editor-hint { font-size: 12px; color: #bbb; }

/* Mobile Tabs */
.mobile-editor-tabs {
  display: none;
}

@media (max-width: 768px) {
  .post-create {
    padding: 0;
  }
  .form-top {
    padding: 16px;
    gap: 12px;
  }
  .form-meta {
    flex-direction: column;
    align-items: stretch;
  }
  .form-meta .el-select, .form-meta .el-checkbox {
    width: 100% !important;
  }
  .editor-toolbar {
    overflow-x: auto;
    flex-wrap: nowrap;
    padding: 8px 12px;
  }

  .mobile-editor-tabs {
    display: flex;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 1px 3px rgba(0,0,0,0.04);
    margin-bottom: 8px;
    padding: 4px;
    gap: 4px;
  }
  .m-tab {
    flex: 1;
    text-align: center;
    padding: 8px 0;
    font-size: 14px;
    color: var(--text-secondary);
    border-radius: 6px;
    transition: all 0.2s;
  }
  .m-tab.active {
    background: var(--brand-color, var(--el-color-primary));
    color: #fff;
    font-weight: 500;
  }

  .editor-container {
    height: 400px;
  }
  .mobile-view-edit .preview-pane {
    display: none;
  }
  .mobile-view-edit .editor-pane {
    border-right: none;
  }
  .mobile-view-preview .editor-pane {
    display: none;
  }

  .form-actions {
    flex-direction: column;
    gap: 8px;
    margin-top: 12px;
  }
  .form-actions .el-button {
    width: 100%;
    margin-left: 0 !important;
  }
  .editor-hint {
    text-align: center;
    margin-top: 8px;
  }
}
</style>

<style>
.preview-content h1 { font-size: 1.5em; margin: 0.6em 0 0.3em; padding-bottom: 0.2em; border-bottom: 1px solid #eaecef; }
.preview-content h2 { font-size: 1.3em; margin: 0.5em 0 0.2em; padding-bottom: 0.2em; border-bottom: 1px solid #eaecef; }
.preview-content h3 { font-size: 1.1em; margin: 0.4em 0 0.2em; }
.preview-content p { margin: 0.4em 0; }
.preview-content pre { margin: 0.6em 0; padding: 14px 18px; background: #1e1e2e; border-radius: 8px; overflow-x: auto; }
.preview-content pre code { background: transparent; padding: 0; color: #cdd6f4; font-size: 13px; }
.preview-content code { font-family: 'Fira Code','Cascadia Code',Consolas,monospace; font-size: 0.88em; padding: 2px 6px; background: #f0f0f0; border-radius: 4px; }
.preview-content blockquote { border-left: 4px solid var(--el-color-primary); padding: 4px 14px; margin: 0.6em 0; background: #f6f8fa; border-radius: 0 6px 6px 0; color: #57606a; }
.preview-content table { border-collapse: collapse; width: 100%; margin: 0.6em 0; }
.preview-content th, .preview-content td { border: 1px solid #dfe2e5; padding: 6px 12px; text-align: left; }
.preview-content th { background: #f6f8fa; }
.preview-content img { max-width: 100%; border-radius: 6px; }
.preview-content ul, .preview-content ol { padding-left: 2em; }
.preview-content blockquote p { margin: 0.3em 0; }
</style>
