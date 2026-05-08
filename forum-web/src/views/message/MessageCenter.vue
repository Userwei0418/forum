<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getNotifications, markRead, markAllRead } from '@/api/notification'
import { markConversationRead, sendMessage as sendMsgApi, getContacts, getConversation } from '@/api/message'
import type { NotificationItem } from '@/api/notification'
import type { Contact, MessageItem } from '@/api/message'

const router = useRouter()
const route = useRoute()
const activeTab = ref('notifications')
const loading = ref(false)

// --- Notifications ---
const notifications = ref<NotificationItem[]>([])
const notifPage = ref(1)
const notifTotal = ref(0)

const loadNotifications = async () => {
  loading.value = true
  try {
    const res = await getNotifications(notifPage.value, 20)
    notifications.value = res.data?.records ?? []
    notifTotal.value = res.data?.total ?? 0
  } finally { loading.value = false }
}

const handleNotifClick = async (n: NotificationItem) => {
  if (n.isRead === 0) { await markRead(n.id); n.isRead = 1 }
  if (n.type === 'MESSAGE' && n.senderId) {
    activeTab.value = 'messages'
    loadContacts()
    setTimeout(() => openConversation(n.senderId), 300)
    return
  }
  if (n.targetType === 'POST' && n.targetId) router.push(`/post/${n.targetId}`)
  else if (n.targetType === 'USER' && n.senderId) router.push(`/user/${n.senderId}`)
}

const handleMarkAllRead = async () => {
  await markAllRead()
  notifications.value.forEach(n => { n.isRead = 1 })
}

const typeLabel = (t: string) => ({ REPLY: '回复', LIKE: '点赞', FOLLOW: '关注', SYSTEM: '系统', MESSAGE: '私信' } as any)[t] || t
const formatTime = (t: string) => t ? new Date(t).toLocaleString() : ''

// --- Private Messages ---
const contacts = ref<Contact[]>([])
const convUserId = ref<string | null>(null)
const messages = ref<MessageItem[]>([])
const msgText = ref('')
const msgLoading = ref(false)
const showMobileConversation = ref(false)

const loadContacts = async () => {
  try {
    const res = await getContacts()
    contacts.value = res.data ?? []
  } catch { /* */ }
}

const openConversation = async (uid: string) => {
  convUserId.value = uid
  msgLoading.value = true
  showMobileConversation.value = true
  try {
    await markConversationRead(uid)
    const res = await getConversation(uid)
    messages.value = (res.data?.records ?? []).reverse()
  } finally {
    msgLoading.value = false
  }
}

const closeMobileConversation = () => {
  showMobileConversation.value = false
}

const sendMessage = async () => {
  if (!msgText.value.trim() || !convUserId.value) return
  await sendMsgApi(convUserId.value, msgText.value)
  msgText.value = ''
  await openConversation(convUserId.value)
  await loadContacts()
}

const loadTab = () => {
  if (activeTab.value === 'notifications') loadNotifications()
  else loadContacts()
}

onMounted(() => {
  loadNotifications()
  if (route.query.to) {
    activeTab.value = 'messages'
    loadContacts()
    setTimeout(() => openConversation(route.query.to as string), 300)
  }
})
</script>

<template>
  <div class="message-center">
    <el-page-header @back="router.back()" content="消息中心" style="margin-bottom:16px" />

    <el-tabs v-model="activeTab" @tab-change="loadTab">
      <el-tab-pane label="通知" name="notifications" />
      <el-tab-pane label="私信" name="messages" />
    </el-tabs>

    <!-- ===== 通知 ===== -->
    <div v-if="activeTab === 'notifications'" v-loading="loading">
      <el-button v-if="notifications.length > 0" text size="small" style="margin-bottom:8px" @click="handleMarkAllRead">全部已读</el-button>
      <template v-if="notifications.length > 0">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notify-item"
          :class="{ unread: n.isRead === 0 }"
          @click="handleNotifClick(n)"
        >
          <el-badge :hidden="n.isRead === 1" is-dot style="margin-right:8px" />
          <el-tag size="small" :type="n.type === 'MESSAGE' ? 'success' : n.isRead === 0 ? 'primary' : 'info'" style="margin-right:8px">
            {{ typeLabel(n.type) }}
          </el-tag>
          <span class="nc">{{ n.content }}</span>
          <span class="nt">{{ formatTime(n.createTime) }}</span>
        </div>
        <el-pagination
          v-if="notifTotal > 20"
          :current-page="notifPage"
          :page-size="20"
          :total="notifTotal"
          layout="prev, pager, next"
          size="small"
          style="margin-top:16px; justify-content:center; display:flex"
          @current-change="(p: number) => { notifPage = p; loadNotifications() }"
        />
      </template>
      <el-empty v-else description="暂无通知" />
    </div>

    <!-- ===== 私信 ===== -->
    <div v-if="activeTab === 'messages'" class="msg-layout" :class="{ 'show-conversation': showMobileConversation }">
      <div class="contact-list">
        <div
          v-for="c in contacts"
          :key="c.id"
          class="contact-item"
          :class="{ active: convUserId === c.id }"
          @click="openConversation(c.id)"
        >
          <el-avatar :size="28" :src="c.userAvatar" style="margin-right:8px;flex-shrink:0" />
          <span class="contact-name">{{ c.userName || '用户' + c.id }}</span>
        </div>
        <el-empty v-if="contacts.length === 0" description="暂无联系人" :image-size="40">
          <template v-if="route.query.to">
            <span style="font-size:12px;color:#999">正在加载对话...</span>
          </template>
        </el-empty>
      </div>
      <div class="conversation">
        <template v-if="convUserId">
          <div class="conv-header show-on-mobile-flex">
            <el-icon @click="closeMobileConversation" style="margin-right: 8px; font-size: 20px;"><ArrowLeft /></el-icon>
            返回记录
          </div>
          <div class="conv-messages" v-loading="msgLoading">
            <div
              v-for="m in messages"
              :key="m.id"
              class="msg-bubble"
              :class="{ mine: m.senderId !== convUserId }"
            >
              <div class="msg-content">{{ m.content }}</div>
              <div class="msg-time">{{ formatTime(m.createTime) }}</div>
            </div>
            <el-empty v-if="!msgLoading && messages.length === 0" description="暂无消息，发送第一条吧" :image-size="40" />
          </div>
          <div class="msg-input">
            <el-input
              v-model="msgText"
              placeholder="输入消息..."
              @keyup.enter="sendMessage"
              resize="none"
            />
            <el-button type="primary" size="small" style="margin-left:8px" @click="sendMessage">发送</el-button>
          </div>
        </template>
        <el-empty v-else description="选择一个联系人开始聊天" :image-size="60" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.message-center { max-width: 860px; margin: 0 auto; }
.notify-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--el-border-color-light);
  cursor: pointer;
  border-radius: 6px;
  padding: 10px 8px;
}
.notify-item.unread { background: var(--el-color-primary-light-9); }
.notify-item:hover { background: var(--el-fill-color-light); }
.nc { flex: 1; font-size: 14px; }
.nt { font-size: 12px; color: var(--el-text-color-placeholder); flex-shrink: 0; }

.msg-layout { display: flex; gap: 16px; height: 520px; background: #fff; border-radius: 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); overflow: hidden; }
.contact-list {
  width: 190px;
  border-right: 1px solid var(--el-border-color-light);
  overflow-y: auto;
  background: #fafafa;
  flex-shrink: 0;
}
.contact-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  cursor: pointer;
  font-size: 14px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  transition: background 0.15s;
}
.contact-item:hover, .contact-item.active { background: #fff; }
.contact-item.active { border-right: 3px solid var(--el-color-primary); }
.contact-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.conversation { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.conv-messages { flex: 1; overflow-y: auto; padding: 12px 16px; }
.msg-bubble { margin-bottom: 12px; }
.msg-bubble.mine { text-align: right; }
.msg-content {
  display: inline-block;
  padding: 8px 14px;
  border-radius: 14px;
  font-size: 14px;
  max-width: 70%;
  word-break: break-word;
  line-height: 1.5;
}
.msg-bubble:not(.mine) .msg-content { background: #f0f0f0; border-bottom-left-radius: 4px; }
.msg-bubble.mine .msg-content { background: var(--el-color-primary-light-7); color: #fff; border-bottom-right-radius: 4px; }
.msg-time { font-size: 11px; color: #bbb; margin-top: 3px; padding: 0 4px; }
.msg-input {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border-top: 1px solid var(--el-border-color-light);
  background: #fafafa;
}

.conv-header {
  display: none;
}

@media (max-width: 768px) {
  .message-center {
    padding: 0;
  }
  .msg-layout {
    height: calc(100vh - 180px); /* 适应移动端屏幕高度 */
    flex-direction: column;
    border-radius: 0;
    box-shadow: none;
  }

  /* 默认只显示联系人列表 */
  .contact-list {
    width: 100%;
    border-right: none;
    display: block;
  }
  /* 默认隐藏聊天区域 */
  .conversation {
    display: none;
  }

  /* 当选中联系人进入聊天时：隐藏列表，全屏显示聊天 */
  .msg-layout.show-conversation .contact-list {
    display: none;
  }
  .msg-layout.show-conversation .conversation {
    display: flex;
    width: 100%;
    height: 100%;
  }

  .conv-header {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background: #fff;
    border-bottom: 1px solid var(--el-border-color-light);
    font-weight: 600;
    color: var(--text-primary);
  }
}
</style>
