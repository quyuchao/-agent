import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { AISession, AIMessage } from '@/types'

export const useAISessionStore = defineStore('aiSession', () => {
  const currentSession = ref<AISession | null>(null)
  const sessions = ref<AISession[]>([])

  // ==================== 持久化 ====================

  const loadSessions = () => {
    const saved = uni.getStorageSync('aiSessions')
    if (saved) {
      try {
        sessions.value = JSON.parse(saved)
        // 恢复时按 pinned > updateTime 排序，默认选中最近一条
        sessions.value.sort((a, b) => {
          if (a.pinned && !b.pinned) return -1
          if (!a.pinned && b.pinned) return 1
          return new Date(b.updateTime).getTime() - new Date(a.updateTime).getTime()
        })
        if (sessions.value.length > 0) {
          currentSession.value = sessions.value[0]
        }
      } catch (e) {
        console.error('Failed to parse sessions:', e)
      }
    }
    // 没有任何会话则自动创建一个
    if (sessions.value.length === 0) {
      createSession()
    }
  }

  // 全量持久化（仅在关键节点调用，流式过程中不调用）
  const persist = () => {
    uni.setStorageSync('aiSessions', JSON.stringify(sessions.value))
  }

  // ==================== 会话 CRUD ====================

  const createSession = (): AISession => {
    const session: AISession = {
      id: `session_${Date.now()}`,
      chatId: `chat-${Date.now()}`,  // 后端 FileBasedChatMemory 按此 key 存储
      title: '新会话',
      messages: [],
      createTime: new Date().toISOString(),
      updateTime: new Date().toISOString()
    }
    sessions.value.unshift(session)
    currentSession.value = session
    persist()
    return session
  }

  const switchSession = (sessionId: string) => {
    const session = sessions.value.find(s => s.id === sessionId)
    if (session) {
      // 切换前保存当前会话草稿
      currentSession.value = session
    }
  }

  const deleteSession = (sessionId: string) => {
    // ★ 不允许删除最后一个会话
    if (sessions.value.length <= 1) {
      return
    }
    sessions.value = sessions.value.filter(s => s.id !== sessionId)
    if (currentSession.value?.id === sessionId) {
      currentSession.value = sessions.value[0] || null
    }
    persist()
  }

  const renameSession = (sessionId: string, newTitle: string) => {
    const session = sessions.value.find(s => s.id === sessionId)
    if (session && newTitle.trim()) {
      session.title = newTitle.trim().substring(0, 50)
      session.updateTime = new Date().toISOString()
      persist()
    }
  }

  const togglePinSession = (sessionId: string) => {
    const session = sessions.value.find(s => s.id === sessionId)
    if (session) {
      session.pinned = !session.pinned
      // 重新排序：置顶在前
      sessions.value.sort((a, b) => {
        if (a.pinned && !b.pinned) return -1
        if (!a.pinned && b.pinned) return 1
        return new Date(b.updateTime).getTime() - new Date(a.updateTime).getTime()
      })
      persist()
    }
  }

  /** 获取会话最后一条消息的预览文本 */
  const getLastMessagePreview = (session: AISession): string => {
    if (session.messages.length === 0) return '暂无消息'
    const lastMsg = session.messages[session.messages.length - 1]
    if (lastMsg.role === 'tool') return '[工具调用]'
    const text = lastMsg.content.trim()
    return text.length > 30 ? text.substring(0, 30) + '...' : text
  }

  // ==================== 消息操作 ====================

  /** 追加一条消息（用户消息 / AI 占位消息） */
  const addMessage = (message: AIMessage) => {
    if (!currentSession.value) return
    currentSession.value.messages.push(message)
    currentSession.value.updateTime = new Date().toISOString()

    // 用第一条用户消息前20字作为会话标题
    if (message.role === 'user' && currentSession.value.title === '新会话') {
      const title = message.content.trim().substring(0, 20)
      currentSession.value.title = title + (message.content.trim().length > 20 ? '...' : '')
    }

    // 自动分类标签
    if (message.role === 'user' && !currentSession.value.category) {
      const content = message.content.toLowerCase()
      if (content.includes('考研') || content.includes('读研') || content.includes('硕士') || content.includes('跨考')) {
        currentSession.value.category = 'kaoyan'
      } else if (content.includes('高考') || content.includes('志愿') || content.includes('分数') || content.includes('专业') || content.includes('学校')) {
        currentSession.value.category = 'gaokao'
      }
    }

    persist()
  }

  /** 流式过程中更新最后一条 assistant 消息内容（触发响应式，不写磁盘） */
  const appendStreamContent = (messageId: string, chunk: string) => {
    if (!currentSession.value) return
    const msg = currentSession.value.messages.find(m => m.id === messageId)
    if (msg && msg.role === 'assistant') {
      msg.content += chunk
      currentSession.value.updateTime = new Date().toISOString()
      // 不调 persist()，避免流式过程中频繁写磁盘
    }
  }

  /** 流式结束后同步到磁盘 */
  const persistAfterStream = () => {
    persist()
  }

  /** 为 tool 消息补上返回结果 */
  const updateLastToolResult = (result: string) => {
    if (!currentSession.value) return
    for (let i = currentSession.value.messages.length - 1; i >= 0; i--) {
      const msg = currentSession.value.messages[i]
      if (msg.role === 'tool' && !msg.toolResult) {
        msg.toolResult = result
        break
      }
    }
  }

  /** 删除最后一条 AI 消息及其关联的 tool 消息（用于重新生成） */
  const removeLastAssistantMessage = () => {
    if (!currentSession.value) return null
    const msgs = currentSession.value.messages
    // 从尾部删除 AI 消息及之前的所有 tool 消息
    const removed: AIMessage[] = []
    while (msgs.length > 0) {
      const last = msgs[msgs.length - 1]
      if (last.role === 'assistant' || last.role === 'tool') {
        removed.unshift(msgs.pop()!)
      } else {
        break
      }
    }
    // 返回被删除之前的最后一条 user 消息内容
    const lastUserMsg = msgs.filter(m => m.role === 'user').pop()
    persist()
    return lastUserMsg?.content || null
  }

  /** 批量删除会话 */
  const clearAllSessions = () => {
    sessions.value = []
    createSession()
  }

  // ==================== 草稿管理 ====================

  /** 保存当前会话的输入草稿 */
  const saveDraft = (draft: string) => {
    if (!currentSession.value) return
    currentSession.value.draftMessage = draft || undefined
    // 草稿不触发全量持久化，仅在会话切换前显式调用
  }

  // ==================== 导出 ====================

  return {
    currentSession,
    sessions,
    loadSessions,
    persist,
    createSession,
    switchSession,
    deleteSession,
    renameSession,
    togglePinSession,
    getLastMessagePreview,
    addMessage,
    appendStreamContent,
    persistAfterStream,
    updateLastToolResult,
    removeLastAssistantMessage,
    clearAllSessions,
    saveDraft
  }
})
