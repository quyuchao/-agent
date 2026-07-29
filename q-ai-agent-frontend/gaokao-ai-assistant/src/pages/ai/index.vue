<template>
  <view class="ai-chat-container">
    <!-- ====== 网络状态提示条 ====== -->
    <view class="network-status-bar" v-if="!isOnline">
      <text class="ri-wifi-off-line status-icon"></text>
      <text class="status-label">网络连接已断开，请检查网络</text>
    </view>

    <!-- ====== 历史会话侧边栏 ====== -->
    <view class="sessions-sidebar" v-if="showSessions">
      <view class="sidebar-header">
        <text class="sidebar-title">会话记录</text>
        <view class="close-btn" @click="showSessions = false"><text class="ri-close-line"></text></view>
      </view>
      <!-- 会话搜索 -->
      <view class="sidebar-search">
        <text class="ri-search-line search-icon"></text>
        <input v-model="sessionSearchKey" type="text" placeholder="搜索会话..." class="search-input" />
      </view>
      <scroll-view scroll-y class="sessions-list">
        <view
          class="session-item"
          :class="{ active: store.currentSession?.id === session.id }"
          v-for="session in filteredSessions"
          :key="session.id"
          @click="switchSession(session.id)"
          @longpress="showSessionMenu(session)"
        >
          <view class="session-top">
            <text class="session-pin" v-if="session.pinned"><text class="ri-pushpin-line"></text></text>
            <text class="session-title ellipsis">{{ session.title }}</text>
            <text class="session-category" v-if="session.category === 'gaokao'">🎓</text>
            <text class="session-category" v-else-if="session.category === 'kaoyan'">📚</text>
          </view>
          <text class="session-preview ellipsis">{{ store.getLastMessagePreview(session) }}</text>
          <view class="session-bottom">
            <text class="session-time">{{ formatTimeAgo(session.updateTime) }}</text>
            <text class="session-count" v-if="session.messages.length > 0">{{ session.messages.length }}条消息</text>
          </view>
        </view>
        <!-- 空状态 -->
        <view class="sessions-empty" v-if="filteredSessions.length === 0">
          <text class="empty-text">没有找到匹配的会话</text>
        </view>
      </scroll-view>
      <view class="sidebar-footer">
        <view class="new-session-btn" @click="createNewSession">
          <text class="ri-add-circle-line new-session-icon"></text><text>新建会话</text>
        </view>
        <view class="clear-all-btn" @click="handleClearAll" v-if="store.sessions.length > 1">
          <text class="ri-delete-bin-line"></text><text>清空全部</text>
        </view>
      </view>
    </view>

    <!-- ====== 会话操作菜单弹层 ====== -->
    <view class="menu-overlay" v-if="sessionMenuTarget" @click="sessionMenuTarget = null">
      <view class="session-menu" :style="sessionMenuStyle">
        <view class="menu-item" @click="handleRenameSession">
          <text class="ri-edit-line"></text><text>重命名</text>
        </view>
        <view class="menu-item" @click="handleTogglePin">
          <text :class="sessionMenuTarget.pinned ? 'ri-unpin-line' : 'ri-pushpin-line'"></text>
          <text>{{ sessionMenuTarget.pinned ? '取消置顶' : '置顶' }}</text>
        </view>
        <view class="menu-item danger" @click="handleDeleteSession">
          <text class="ri-delete-bin-line"></text><text>删除</text>
        </view>
      </view>
    </view>

    <!-- ====== 聊天主区域 ====== -->
    <view class="chat-main">
      <!-- 顶部栏 -->
      <view class="chat-header">
        <view class="header-left" @click="showSessions = true">
          <text class="ri-menu-line menu-icon"></text>
          <view class="header-badge" v-if="store.sessions.length > 1">{{ store.sessions.length }}</view>
        </view>
        <text class="header-title">劳峰·升学规划</text>
        <view class="header-right" @click="createNewSession">
          <text class="ri-edit-line history-icon"></text>
        </view>
      </view>

      <!-- 消息列表 -->
      <scroll-view
        scroll-y
        class="message-list"
        :scroll-top="scrollTop"
        scroll-with-animation
        :scroll-into-view="scrollIntoView"
        @scroll="onScroll"
      >
        <view class="messages">
          <!-- ★ 欢迎消息（含时间段问候 + 快捷问题） -->
          <view class="welcome-message" v-if="messages.length === 0">
            <view class="welcome-avatar-wrap">
              <text class="welcome-avatar ri-user-star-line"></text>
            </view>
            <text class="welcome-title">劳峰</text>
            <text class="welcome-quote">{{ greetingQuote }}</text>
            <text class="welcome-desc">
              高考志愿 · 考研规划 · 就业分析 —— 帮普通家庭的孩子做最务实的决定
            </text>

            <view class="quick-section">
              <view class="quick-category-tabs">
                <view
                  class="category-tab"
                  :class="{ active: quickCategory === 'gaokao' }"
                  @click="quickCategory = 'gaokao'"
                >
                  <text class="ri-graduation-cap-line tab-icon"></text><text>高考志愿</text>
                </view>
                <view
                  class="category-tab"
                  :class="{ active: quickCategory === 'kaoyan' }"
                  @click="quickCategory = 'kaoyan'"
                >
                  <text class="ri-book-open-line tab-icon"></text><text>考研规划</text>
                </view>
              </view>
              <view class="quick-questions">
                <template v-if="quickCategory === 'gaokao'">
                  <view class="quick-item" @click="askQuestion('580分河南理科能上什么学校？')">
                    "580分河南理科能上什么学校？"
                  </view>
                  <view class="quick-item" @click="askQuestion('生化环材真的不能碰吗？给个实话')">
                    "生化环材真的不能碰吗？给个实话"
                  </view>
                  <view class="quick-item" @click="askQuestion('计算机和电子信息，选哪个更有前途？')">
                    "计算机和电子信息，选哪个更有前途？"
                  </view>
                </template>
                <template v-if="quickCategory === 'kaoyan'">
                  <view class="quick-item" @click="askQuestion('双非本科考研能逆袭985吗？')">
                    "双非本科考研能逆袭985吗？"
                  </view>
                  <view class="quick-item" @click="askQuestion('法学考研究竟值不值得？')">
                    "法学考研究竟值不值得？"
                  </view>
                  <view class="quick-item" @click="askQuestion('跨专业考研怎么选方向？给个建议')">
                    "跨专业考研怎么选方向？给个建议"
                  </view>
                </template>
              </view>
            </view>
          </view>

          <!-- ====== 消息列表 ====== -->
          <template v-for="(message, idx) in messages" :key="message.id || idx">
            <!-- 时间分隔线 -->
            <view class="time-separator" v-if="shouldShowTimeSeparator(idx)">
              <text>{{ getTimeSeparatorLabel(idx) }}</text>
            </view>

            <view
              class="message-item"
              :class="[
                message.role,
                message.role === 'tool' ? 'tool-message' : '',
                isGroupedWithPrev(idx) ? 'grouped' : '',
                !isGroupedWithPrev(idx) ? 'first-in-group' : ''
              ]"
              :id="'msg-' + idx"
            >
              <!-- 头像（分组消息中仅首条显示） -->
              <view class="message-avatar" v-if="!isGroupedWithPrev(idx)">
                <view class="avatar-inner" :class="message.role === 'user' ? 'avatar-user' : message.role === 'tool' ? 'avatar-tool' : 'avatar-ai'">
                  <text :class="message.role === 'user' ? 'ri-user-line' : message.role === 'tool' ? 'ri-tools-line' : 'ri-robot-line'"></text>
                </view>
              </view>
              <!-- 分组消息占位（保持对齐） -->
              <view class="message-avatar avatar-placeholder" v-else></view>

              <view class="message-content" :class="getBubbleClass(idx)">
                <!-- ★ 工具调用消息：可折叠 -->
                <view v-if="message.role === 'tool'" class="tool-call-container">
                  <view class="tool-call-header" @click="toggleToolCollapse(idx)">
                    <text class="tool-call-label">
                      <text :class="message.toolCollapsed ? 'ri-arrow-right-s-line' : 'ri-arrow-down-s-line'"></text>
                      <text class="ri-search-line"></text> 调用工具：{{ message.toolName }}
                    </text>
                    <text class="tool-call-status" v-if="!message.toolResult"><text class="ri-loader-line spinning"></text> 执行中...</text>
                    <text class="tool-call-status done" v-else><text class="ri-checkbox-circle-line"></text> 完成</text>
                  </view>
                  <view class="tool-call-body" v-if="!message.toolCollapsed">
                    <view class="tool-call-params" v-if="message.toolParams">
                      <text class="tool-params-label">参数：</text>
                      <text class="tool-params-value">{{ message.toolParams }}</text>
                    </view>
                    <view class="tool-call-result" v-if="message.toolResult">
                      <text class="tool-result-label">结果：</text>
                      <text class="tool-result-value">{{ message.toolResult }}</text>
                    </view>
                  </view>
                </view>

                <!-- ★ AI 消息：Markdown 渲染 + 操作按钮 -->
                <view v-else-if="message.role === 'assistant'" class="assistant-message-wrap">
                  <!-- ★ 内联工具调用指示器（新格式：toolCalls 挂载在 AI 消息上） -->
                  <view class="inline-tool-calls" v-if="message.toolCalls && message.toolCalls.length > 0">
                    <view class="inline-tool-summary" @click="message.allToolCallsCollapsed = !message.allToolCallsCollapsed">
                      <text class="ri-search-line inline-tool-icon"></text>
                      <text class="inline-tool-label">调用了 {{ message.toolCalls.length }} 个工具</text>
                      <text class="inline-tool-count">
                        <text v-for="(tc, tci) in message.toolCalls" :key="tci" class="inline-tool-badge">{{ tc.toolName }}</text>
                      </text>
                      <text :class="message.allToolCallsCollapsed ? 'ri-arrow-down-s-line' : 'ri-arrow-up-s-line'" class="inline-tool-arrow"></text>
                    </view>
                    <view class="inline-tool-list" v-if="!message.allToolCallsCollapsed">
                      <view class="inline-tool-item" v-for="(tc, tci) in message.toolCalls" :key="tci">
                        <view class="inline-tool-item-header">
                          <text class="ri-search-line"></text>
                          <text class="inline-tool-name">{{ tc.toolName }}</text>
                          <text class="inline-tool-status done" v-if="tc.toolResult"><text class="ri-checkbox-circle-line"></text> 完成</text>
                          <text class="inline-tool-status pending" v-else><text class="ri-loader-line spinning"></text> 执行中</text>
                        </view>
                        <view class="inline-tool-detail" v-if="tc.toolParams">
                          <text class="inline-tool-detail-label">参数：</text>
                          <text class="inline-tool-detail-value">{{ tc.toolParams.substring(0, 120) }}{{ tc.toolParams.length > 120 ? '...' : '' }}</text>
                        </view>
                        <view class="inline-tool-detail" v-if="tc.toolResult">
                          <text class="inline-tool-detail-label">结果：</text>
                          <text class="inline-tool-detail-value">{{ tc.toolResult.substring(0, 200) }}{{ tc.toolResult.length > 200 ? '...' : '' }}</text>
                        </view>
                      </view>
                    </view>
                  </view>
                  <view class="message-text" v-html="renderMessage(message.content)"></view>
                  <!-- 操作按钮栏 -->
                  <view class="message-actions" v-if="message.content && message.content.length > 0">
                    <view class="action-btn" @click="copyMessage(message)" :class="{ copied: message.copied }">
                      <text :class="message.copied ? 'ri-check-line' : 'ri-file-copy-line'"></text>
                      <text>{{ message.copied ? '已复制' : '复制' }}</text>
                    </view>
                    <view class="action-btn" @click="regenerateMessage(idx)" v-if="chatPhase === 'idle'">
                      <text class="ri-refresh-line"></text>
                      <text>重新生成</text>
                    </view>
                  </view>
                  <text class="message-time">{{ formatTime(message.createTime) }}</text>
                </view>

                <!-- ★ 用户消息：可编辑 + 已发送状态 -->
                <view v-else class="user-message-wrap" @longpress="editUserMessage(message)">
                  <view class="message-text">{{ message.content }}</view>
                  <view class="user-msg-footer">
                    <text class="msg-status"><text class="ri-check-double-line"></text></text>
                    <text class="message-time">{{ formatTime(message.createTime) }}</text>
                  </view>
                </view>
              </view>
            </view>
          </template>

          <!-- ====== AI 状态指示器 ====== -->
          <view class="ai-status" v-if="chatPhase !== 'idle'">
            <view class="status-thinking" v-if="chatPhase === 'thinking'">
              <view class="ai-avatar-pulse">
                <view class="avatar-inner avatar-ai-sm">
                  <text class="ri-robot-line"></text>
                </view>
              </view>
              <view class="status-bubble">
                <view class="thinking-dots">
                  <view class="dot"></view>
                  <view class="dot"></view>
                  <view class="dot"></view>
                </view>
                <text class="status-text">{{ currentThinkingStep }}</text>
              </view>
            </view>
            <view class="status-typing" v-if="chatPhase === 'typing'">
              <view class="ai-avatar-pulse">
                <view class="avatar-inner avatar-ai-sm">
                  <text class="ri-robot-line"></text>
                </view>
              </view>
              <view class="status-bubble">
                <text class="status-text">劳峰正在回复</text>
                <text class="typing-cursor">▍</text>
              </view>
            </view>
          </view>
        </view>
      </scroll-view>

      <!-- ====== 推荐问题 Chips（消息 > 0 时也显示） ====== -->
      <view class="quick-chips" v-if="messages.length > 0 && chatPhase === 'idle'">
        <scroll-view scroll-x class="chips-scroll">
          <view class="chips-row">
            <view
              class="chip-item"
              v-for="chip in contextChips"
              :key="chip"
              @click="askQuestion(chip)"
            >
              {{ chip }}
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- ====== 输入区域 ====== -->
      <view class="input-area">
        <view class="input-container">
          <textarea
            v-model="inputMessage"
            class="message-input"
            :placeholder="inputPlaceholder"
            :auto-height="true"
            :maxlength="2000"
            confirm-type="send"
            :disabled="chatPhase !== 'idle'"
            @confirm="sendMessage"
            @linechange="onLineChange"
          />
          <!-- 停止生成按钮（生成中） -->
          <view class="stop-btn" v-if="chatPhase !== 'idle'" @click="stopGeneration">
            <text class="ri-stop-circle-fill"></text>
          </view>
          <!-- 发送按钮（空闲时） -->
          <view class="send-btn" v-else @click="sendMessage" :class="{ disabled: !inputMessage.trim() }">
            <text class="ri-send-plane-fill"></text>
          </view>
        </view>
        <!-- 字符计数 -->
        <view class="input-footer" v-if="inputMessage.length > 1500">
          <text class="char-count" :class="{ warn: inputMessage.length > 1800, danger: inputMessage.length >= 1990 }">
            {{ inputMessage.length }}/2000
          </text>
        </view>
      </view>

      <!-- ====== 滚动到底部 FAB ====== -->
      <view class="scroll-fab" v-if="showScrollFab" @click="scrollToBottomNow">
        <text class="ri-arrow-down-line"></text>
        <view class="scroll-fab-badge" v-if="newMsgCount > 0">{{ newMsgCount }}</view>
      </view>

      <!-- ====== 重命名弹框 ====== -->
      <view class="rename-overlay" v-if="renameTarget" @click="cancelRename">
        <view class="rename-dialog" @click.stop>
          <text class="rename-title">重命名会话</text>
          <input v-model="renameValue" class="rename-input" :maxlength="50" placeholder="输入新名称" @confirm="confirmRename" />
          <view class="rename-actions">
            <view class="rename-btn cancel" @click="cancelRename">取消</view>
            <view class="rename-btn confirm" @click="confirmRename">确定</view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onUnmounted, onMounted, watch } from 'vue'
import { AIApi } from '@/services/api'
import { useAISessionStore } from '@/stores/aiSession'
import type { AIMessage, AISession } from '@/types'
import { marked } from 'marked'
import { formatTimeAgo } from '@/utils/format'

// ==================== marked 配置 ====================

marked.setOptions({
  breaks: true,
  gfm: true
})

// ==================== Store ====================

const store = useAISessionStore()
const messages = computed(() => store.currentSession?.messages ?? [] as AIMessage[])

onMounted(() => {
  store.loadSessions()
  // 监听网络状态
  uni.onNetworkStatusChange((res) => {
    isOnline.value = res.isConnected
  })
  // 获取初始网络状态
  uni.getNetworkType().then(res => {
    isOnline.value = res.networkType !== 'none'
  }).catch(() => {})
})

// ==================== 响应式状态 ====================

const showSessions = ref(false)
const inputMessage = ref('')
const chatPhase = ref<'idle' | 'thinking' | 'typing'>('idle')
const thinkingSteps = ref<string[]>([])
const scrollTop = ref(0)
const scrollIntoView = ref('')
const showScrollFab = ref(false)
const newMsgCount = ref(0)         // FAB 上未读消息计数
const isOnline = ref(true)         // 网络状态
const quickCategory = ref<'gaokao' | 'kaoyan'>('gaokao')
const sessionSearchKey = ref('')   // 会话搜索关键词
const sessionMenuTarget = ref<AISession | null>(null)
const sessionMenuStyle = ref('')
const renameTarget = ref<AISession | null>(null)
const renameValue = ref('')
const chatId = computed(() => store.currentSession?.chatId ?? 'chat-default')
const lastUserScrollTop = ref(0)   // 用户上次滚动位置
const userManuallyScrolled = ref(false)

// SSE 连接引用
let currentEmitter: ReturnType<typeof AIApi.chatStream> | null = null

// ==================== 计算属性 ====================

/** 过滤后的会话列表 */
const filteredSessions = computed(() => {
  if (!sessionSearchKey.value.trim()) return store.sessions
  const key = sessionSearchKey.value.trim().toLowerCase()
  return store.sessions.filter(s => s.title.toLowerCase().includes(key))
})

/** 根据时间段返回不同的欢迎语 */
const greetingQuote = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '"熬夜看志愿呢？我跟你说..."'
  if (hour < 9) return '"早上好！新的一天，新的选择。"'
  if (hour < 12) return '"上午好！正是一天头脑最清醒的时候。"'
  if (hour < 14) return '"中午好！吃完饭咱来聊聊正事。"'
  if (hour < 18) return '"下午好！距离高考还有时间，别焦虑。"'
  if (hour < 22) return '"晚上好！坐下来，我给你分析分析。"'
  return '"这么晚了还在想志愿的事？辛苦了。"'
})

/** 当前思考步骤文字 */
const currentThinkingStep = computed(() => {
  if (thinkingSteps.value.length > 0) {
    return thinkingSteps.value[thinkingSteps.value.length - 1]
  }
  return '劳峰正在思考...'
})

/** 输入框占位文字 */
const inputPlaceholder = computed(() => {
  if (chatPhase.value !== 'idle') return '劳峰正在回答中...'
  return '说说省份、分数、文理科，我给你分析…'
})

/** 上下文相关的推荐问题 */
const contextChips = computed(() => {
  const lastMsg = messages.value.filter(m => m.role === 'assistant').pop()
  if (lastMsg && lastMsg.content.includes('考研')) {
    return ['考研选学硕还是专硕？', '跨考需要注意什么？', '考研什么时候开始准备？']
  }
  if (lastMsg && lastMsg.content.includes('计算机')) {
    return ['计算机就业前景如何？', '双非计算机有出路吗？', '计算机vs软件工程？']
  }
  return ['这个专业出来能干嘛？', '有没有类似的推荐？', '学费大概多少？']
})

// ==================== 输入处理 ====================

const onLineChange = (e: any) => {
  // textarea 行数变化时自动滚到底部
  if (e.detail && e.detail.heightRpx) {
    scrollToBottom()
  }
}

// ==================== 消息发送 ====================

const sendMessage = async () => {
  if (!inputMessage.value.trim() || chatPhase.value !== 'idle') return

  const userMsg = inputMessage.value.trim()
  inputMessage.value = ''
  // 清除草稿
  store.saveDraft('')

  // 添加用户消息
  store.addMessage({
    id: 'user-' + Date.now(),
    role: 'user',
    content: userMsg,
    createTime: new Date().toISOString()
  })

  // 添加空的 AI 响应消息（含内联工具调用槽位）
  const aiMessageId = 'ai-' + Date.now()
  store.addMessage({
    id: aiMessageId,
    role: 'assistant' as const,
    content: '',
    createTime: new Date().toISOString(),
    toolCalls: [],
    allToolCallsCollapsed: true
  })
  const aiMsgIndex = messages.value.length - 1

  await scrollToBottomNow()
  chatPhase.value = 'thinking'
  thinkingSteps.value = []
  userManuallyScrolled.value = false
  newMsgCount.value = 0

  // ★ 声明在 try 外，catch 块也能访问
  let silenceTimer: ReturnType<typeof setTimeout> | null = null
  let pendingToolCalls: Array<{ toolName: string; toolParams?: string; toolResult?: string }> = []

  try {
    // 取消上一个请求
    if (currentEmitter) currentEmitter.abort()
    currentEmitter = AIApi.chatStream(userMsg, chatId.value)
    const emitter = currentEmitter

    let contentBuffer = ''
    let typeTimer: ReturnType<typeof setTimeout> | null = null
    let thinkingDone = false
    let streamingDone = false

    // ★ 内联工具调用暂存（重置数组，变量声明在 try 外）
    pendingToolCalls.length = 0

    // ★ 静默超时守卫：如果连接存活但 20 秒无任何数据，强制切回 idle
    const SILENCE_TIMEOUT_MS = 20_000
    const resetSilenceGuard = () => {
      if (silenceTimer) clearTimeout(silenceTimer)
      silenceTimer = setTimeout(() => {
        if (chatPhase.value === 'idle') return
        console.warn('[静默超时] 20秒无数据，强制结束')
        thinkingDone = true
        streamingDone = true
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        if (contentBuffer.length > 0) {
          messages.value[aiMsgIndex].content += contentBuffer
          contentBuffer = ''
        }
        // ★ 挂载内联工具调用
        if (pendingToolCalls.length > 0) {
          messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
        }
        chatPhase.value = 'idle'
        store.persistAfterStream()
        if (currentEmitter) {
          currentEmitter.abort()
          currentEmitter = null
        }
        uni.showToast({ title: '响应超时，已自动结束', icon: 'none' })
      }, SILENCE_TIMEOUT_MS)
    }
    // 启动第一次静默守卫
    resetSilenceGuard()

    // 流式打字机
    const CHARS_PER_FRAME = 4
    const IDLE_POLL_MS = 40
    let rafId: number | null = null

    const typeNextChar = () => {
      if (contentBuffer.length > 0) {
        const chunk = contentBuffer.slice(0, CHARS_PER_FRAME)
        contentBuffer = contentBuffer.slice(CHARS_PER_FRAME)
        messages.value[aiMsgIndex].content += chunk
        autoScrollToBottom()
        rafId = requestAnimationFrame(typeNextChar)
      } else if (!thinkingDone) {
        typeTimer = setTimeout(() => {
          rafId = requestAnimationFrame(typeNextChar)
        }, IDLE_POLL_MS) as unknown as ReturnType<typeof setTimeout>
      } else if (streamingDone) {
        chatPhase.value = 'idle'
        typeTimer = null
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
      } else {
        typeTimer = setTimeout(() => {
          rafId = requestAnimationFrame(typeNextChar)
        }, IDLE_POLL_MS) as unknown as ReturnType<typeof setTimeout>
      }
    }

    emitter
      .on('data', (chunk: string) => {
        // ★ 每次收到数据重置静默超时守卫
        resetSilenceGuard()

        // [TOOL_CALL] 工具调用事件 → 暂存到内联数组
        if (chunk.startsWith('[TOOL_CALL]')) {
          const content = chunk.replace('[TOOL_CALL]', '')
          const sepIndex = content.indexOf('|')
          const toolName = sepIndex > -1 ? content.substring(0, sepIndex) : content
          // ★ 过滤 TerminateTool：内部收工信号，不对用户展示
          if (toolName === 'Terminate') return
          const toolParams = sepIndex > -1 ? content.substring(sepIndex + 1) : ''
          pendingToolCalls.push({
            toolName,
            toolParams: toolParams || undefined
          })
          return
        }

        // [TOOL_RESULT] 工具结果事件 → 回填到最后一条暂存记录
        if (chunk.startsWith('[TOOL_RESULT]')) {
          const result = chunk.replace('[TOOL_RESULT]', '')
          for (let i = pendingToolCalls.length - 1; i >= 0; i--) {
            if (!pendingToolCalls[i].toolResult) {
              pendingToolCalls[i].toolResult = result
              break
            }
          }
          return
        }

        // [STATUS] 状态事件
        if (!thinkingDone && chunk.startsWith('[STATUS]')) {
          const statusText = chunk.replace('[STATUS]', '').trim()
          if (statusText) {
            thinkingSteps.value.push(statusText)
            chatPhase.value = 'thinking'
            autoScrollToBottom()
          }
          return
        }

        // [THINKING_END] 分隔标记
        if (!thinkingDone && chunk.includes('[THINKING_END]')) {
          thinkingDone = true
          chatPhase.value = 'typing'
          const textPart = chunk.replace('[THINKING_END]', '')
          if (textPart.trim()) {
            contentBuffer += textPart
          }
          if (!typeTimer) typeNextChar()
          return
        }

        if (!thinkingDone) {
          const step = chunk.trim()
          if (step) thinkingSteps.value.push(step)
          autoScrollToBottom()
        } else {
          contentBuffer += chunk
          if (!typeTimer) typeNextChar()
        }
      })
      .on('error', (err: Error) => {
        streamingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        chatPhase.value = 'idle'
        thinkingDone = true
        contentBuffer = ''
        if (pendingToolCalls.length > 0) {
          messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
        }
        if (!messages.value[aiMsgIndex].content && !messages.value[aiMsgIndex].toolCalls?.length) {
          messages.value[aiMsgIndex].content = '抱歉，网络出了点问题，请重试'
        }
        store.persistAfterStream()
        uni.showToast({ title: '请求失败，请重试', icon: 'none' })
      })
      .on('aborted', () => {
        // ★ 用户主动停止：刷新缓冲区 → 保持已有内容
        streamingDone = true
        thinkingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        // 立即刷新缓冲区所有剩余内容
        if (contentBuffer.length > 0) {
          messages.value[aiMsgIndex].content += contentBuffer
          contentBuffer = ''
        }
        // ★ 挂载内联工具调用
        if (pendingToolCalls.length > 0) {
          messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
        }
        chatPhase.value = 'idle'
        store.persistAfterStream()
        uni.showToast({ title: '已停止生成', icon: 'none' })
      })
      .on('done', () => {
        // ★ 立即标记流结束，让 typeNextChar 自然收敛到 idle
        thinkingDone = true
        streamingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        // ★ 挂载内联工具调用到 AI 消息
        if (pendingToolCalls.length > 0) {
          messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
        }
        // 如果打字机已停止（buffer 已空），直接切 idle
        if (contentBuffer.length === 0 && !typeTimer && !rafId) {
          chatPhase.value = 'idle'
        }
        // 否则等待 typeNextChar 消化完缓冲区后自行切 idle
        // 加一个兜底超时：最多再等 2 秒强制切 idle
        setTimeout(() => {
          if (chatPhase.value !== 'idle') {
            if (contentBuffer.length > 0) {
              messages.value[aiMsgIndex].content += contentBuffer
              contentBuffer = ''
            }
            if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
            if (rafId) { cancelAnimationFrame(rafId); rafId = null }
            chatPhase.value = 'idle'
          }
          store.persistAfterStream()
        }, 800)
      })
  } catch (err) {
    if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
    if (pendingToolCalls.length > 0) {
      messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
    }
    chatPhase.value = 'idle'
    if (!messages.value[aiMsgIndex].content && !messages.value[aiMsgIndex].toolCalls?.length) {
      messages.value[aiMsgIndex].content = '网络连接失败，请检查网络后重试'
    }
    store.persistAfterStream()
  }
}

/** 停止生成 */
const stopGeneration = () => {
  if (currentEmitter) {
    currentEmitter.abort()
    currentEmitter = null
  }
}

// ==================== 消息交互 ====================

/** 复制消息 */
const copyMessage = (message: AIMessage) => {
  uni.setClipboardData({
    data: message.content,
    success: () => {
      message.copied = true
      uni.showToast({ title: '已复制', icon: 'success', duration: 1500 })
      // 2秒后恢复图标
      setTimeout(() => { message.copied = false }, 2000)
    }
  })
}

/** 重新生成 AI 回答 */
const regenerateMessage = (aiMsgIndex: number) => {
  if (chatPhase.value !== 'idle') return
  const msgs = messages.value

  // 只允许重新生成最后一条 AI 消息（避免消息顺序错乱）
  const lastAiIndex = msgs.map((m, i) => ({ role: m.role, i })).filter(x => x.role === 'assistant').pop()?.i
  if (aiMsgIndex !== lastAiIndex) {
    uni.showToast({ title: '只能重新生成最新的回答', icon: 'none', duration: 1500 })
    return
  }

  // 找到该 AI 消息之前的最后一条用户消息
  let lastUserMsg = ''
  for (let i = aiMsgIndex - 1; i >= 0; i--) {
    if (msgs[i].role === 'user') {
      lastUserMsg = msgs[i].content
      break
    }
  }
  if (!lastUserMsg) return

  // 删除该 AI 消息及关联的 tool 消息
  store.removeLastAssistantMessage()

  // 重新发送
  const msg = lastUserMsg
  inputMessage.value = ''
  store.addMessage({
    id: 'user-' + Date.now(),
    role: 'user',
    content: msg,
    createTime: new Date().toISOString()
  })
  // 触发发送
  triggerResend(msg)
}

/** 编辑用户消息 */
const editUserMessage = (message: AIMessage) => {
  if (message.role !== 'user' || chatPhase.value !== 'idle') return
  inputMessage.value = message.content
  // 聚焦输入框（uni-app textarea 通过 ref 聚焦）
  uni.showToast({ title: '已复制到输入框，修改后发送', icon: 'none', duration: 1500 })
}

/** 内部重发方法 */
const triggerResend = async (userMsg: string) => {
  const aiMessageId = 'ai-' + Date.now()
  store.addMessage({
    id: aiMessageId,
    role: 'assistant' as const,
    content: '',
    createTime: new Date().toISOString(),
    toolCalls: [],
    allToolCallsCollapsed: true
  })
  const aiMsgIndex = messages.value.length - 1

  await scrollToBottomNow()
  chatPhase.value = 'thinking'
  thinkingSteps.value = []
  userManuallyScrolled.value = false
  newMsgCount.value = 0

  // ★ 声明在 try 外，catch 块也能访问
  let silenceTimer: ReturnType<typeof setTimeout> | null = null
  let pendingToolCalls: Array<{ toolName: string; toolParams?: string; toolResult?: string }> = []

  try {
    if (currentEmitter) currentEmitter.abort()
    currentEmitter = AIApi.chatStream(userMsg, chatId.value)
    const emitter = currentEmitter

    let contentBuffer = ''
    let typeTimer: ReturnType<typeof setTimeout> | null = null
    let thinkingDone = false
    let streamingDone = false

    // ★ 内联工具调用暂存（重置数组，变量声明在 try 外）
    pendingToolCalls.length = 0

    // ★ 静默超时守卫：如果连接存活但 20 秒无任何数据，强制切回 idle
    const SILENCE_TIMEOUT_MS = 20_000
    const resetSilenceGuard = () => {
      if (silenceTimer) clearTimeout(silenceTimer)
      silenceTimer = setTimeout(() => {
        if (chatPhase.value === 'idle') return
        console.warn('[静默超时] 20秒无数据，强制结束')
        thinkingDone = true
        streamingDone = true
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        if (contentBuffer.length > 0) {
          messages.value[aiMsgIndex].content += contentBuffer
          contentBuffer = ''
        }
        // ★ 挂载内联工具调用
        if (pendingToolCalls.length > 0) {
          messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
        }
        chatPhase.value = 'idle'
        store.persistAfterStream()
        if (currentEmitter) {
          currentEmitter.abort()
          currentEmitter = null
        }
        uni.showToast({ title: '响应超时，已自动结束', icon: 'none' })
      }, SILENCE_TIMEOUT_MS)
    }
    // 启动第一次静默守卫
    resetSilenceGuard()
    const CHARS_PER_FRAME = 4
    const IDLE_POLL_MS = 40
    let rafId: number | null = null

    const typeNextChar = () => {
      if (contentBuffer.length > 0) {
        const chunk = contentBuffer.slice(0, CHARS_PER_FRAME)
        contentBuffer = contentBuffer.slice(CHARS_PER_FRAME)
        messages.value[aiMsgIndex].content += chunk
        autoScrollToBottom()
        rafId = requestAnimationFrame(typeNextChar)
      } else if (!thinkingDone) {
        typeTimer = setTimeout(() => { rafId = requestAnimationFrame(typeNextChar) }, IDLE_POLL_MS) as unknown as ReturnType<typeof setTimeout>
      } else if (streamingDone) {
        chatPhase.value = 'idle'
        typeTimer = null
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
      } else {
        typeTimer = setTimeout(() => { rafId = requestAnimationFrame(typeNextChar) }, IDLE_POLL_MS) as unknown as ReturnType<typeof setTimeout>
      }
    }

    emitter
      .on('data', (chunk: string) => {
        // ★ 每次收到数据重置静默超时守卫
        resetSilenceGuard()

        if (chunk.startsWith('[TOOL_CALL]')) {
          const content = chunk.replace('[TOOL_CALL]', '')
          const sepIndex = content.indexOf('|')
          const toolName = sepIndex > -1 ? content.substring(0, sepIndex) : content
          // ★ 过滤 TerminateTool：内部收工信号，不对用户展示
          if (toolName === 'Terminate') return
          const toolParams = sepIndex > -1 ? content.substring(sepIndex + 1) : ''
          pendingToolCalls.push({
            toolName,
            toolParams: toolParams || undefined
          })
          return
        }
        if (chunk.startsWith('[TOOL_RESULT]')) {
          const result = chunk.replace('[TOOL_RESULT]', '')
          for (let i = pendingToolCalls.length - 1; i >= 0; i--) {
            if (!pendingToolCalls[i].toolResult) {
              pendingToolCalls[i].toolResult = result
              break
            }
          }
          return
        }
        if (!thinkingDone && chunk.startsWith('[STATUS]')) {
          const statusText = chunk.replace('[STATUS]', '').trim()
          if (statusText) { thinkingSteps.value.push(statusText); chatPhase.value = 'thinking'; autoScrollToBottom() }
          return
        }
        if (!thinkingDone && chunk.includes('[THINKING_END]')) {
          thinkingDone = true
          chatPhase.value = 'typing'
          const textPart = chunk.replace('[THINKING_END]', '')
          if (textPart.trim()) contentBuffer += textPart
          if (!typeTimer) typeNextChar()
          return
        }
        if (!thinkingDone) {
          const step = chunk.trim()
          if (step) thinkingSteps.value.push(step)
          autoScrollToBottom()
        } else {
          contentBuffer += chunk
          if (!typeTimer) typeNextChar()
        }
      })
      .on('error', (err: Error) => {
        streamingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        chatPhase.value = 'idle'
        thinkingDone = true
        contentBuffer = ''
        if (!messages.value[aiMsgIndex].content) {
          messages.value[aiMsgIndex].content = '抱歉，网络出了点问题，请重试'
        }
        store.persistAfterStream()
      })
      .on('aborted', () => {
        streamingDone = true; thinkingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
        if (rafId) { cancelAnimationFrame(rafId); rafId = null }
        if (contentBuffer.length > 0) { messages.value[aiMsgIndex].content += contentBuffer; contentBuffer = '' }
        chatPhase.value = 'idle'
        store.persistAfterStream()
      })
      .on('done', () => {
        thinkingDone = true; streamingDone = true
        if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
        if (contentBuffer.length === 0 && !typeTimer && !rafId) {
          chatPhase.value = 'idle'
        }
        setTimeout(() => {
          if (chatPhase.value !== 'idle') {
            if (contentBuffer.length > 0) { messages.value[aiMsgIndex].content += contentBuffer; contentBuffer = '' }
            if (typeTimer) { clearTimeout(typeTimer); typeTimer = null }
            if (rafId) { cancelAnimationFrame(rafId); rafId = null }
            chatPhase.value = 'idle'
          }
          store.persistAfterStream()
        }, 800)
      })
  } catch (err) {
    if (silenceTimer) { clearTimeout(silenceTimer); silenceTimer = null }
    if (pendingToolCalls.length > 0) {
      messages.value[aiMsgIndex].toolCalls = [...pendingToolCalls]
    }
    chatPhase.value = 'idle'
    if (!messages.value[aiMsgIndex].content && !messages.value[aiMsgIndex].toolCalls?.length) {
      messages.value[aiMsgIndex].content = '网络连接失败，请检查网络后重试'
    }
    store.persistAfterStream()
  }
}

// ==================== 滚动控制 ====================

/** 滚动事件：检测用户是否手动上滑 */
const onScroll = (e: any) => {
  if (!e.detail) return
  const { scrollTop: st, scrollHeight: sh } = e.detail
  // 获取可视高度（uni-app scroll-view 不直接提供，用估算）
  const clientHeight = 500 // 近似值，H5 端实际由 CSS 决定
  const distanceToBottom = sh - st - clientHeight
  // 距底部超过 80px 认为用户手动上滑
  userManuallyScrolled.value = distanceToBottom > 80
  lastUserScrollTop.value = st

  // 更新 FAB 显示
  showScrollFab.value = userManuallyScrolled.value && messages.value.length > 0
  if (!userManuallyScrolled.value) {
    newMsgCount.value = 0
  }
}

/** 自动滚到底部（仅在用户未手动上滑时） */
const autoScrollToBottom = () => {
  if (userManuallyScrolled.value) {
    newMsgCount.value++
    showScrollFab.value = true
    return
  }
  scrollToBottomNow()
}

/** 强制滚到底部 */
const scrollToBottomNow = async () => {
  userManuallyScrolled.value = false
  newMsgCount.value = 0
  showScrollFab.value = false
  await nextTick()
  if (messages.value.length > 0) {
    scrollIntoView.value = 'msg-' + (messages.value.length - 1)
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messages.value.length > 0) {
    scrollIntoView.value = 'msg-' + (messages.value.length - 1)
  } else if (chatPhase.value !== 'idle') {
    scrollIntoView.value = 'msg-' + (messages.value.length - 1)
  }
}

// ==================== 工具气泡折叠 ====================

const toggleToolCollapse = (index: number) => {
  const msg = messages.value[index]
  if (msg && msg.role === 'tool') {
    msg.toolCollapsed = !msg.toolCollapsed
  }
}

// ==================== 会话管理 ====================

const switchSession = (sessionId: string) => {
  // 切换前保存当前会话草稿
  if (store.currentSession) {
    store.saveDraft(inputMessage.value)
  }
  store.switchSession(sessionId)
  showSessions.value = false
  // 恢复新会话的草稿
  inputMessage.value = store.currentSession?.draftMessage || ''
  chatPhase.value = 'idle'
  thinkingSteps.value = []
  userManuallyScrolled.value = false
  showScrollFab.value = false
  scrollToBottomNow()
}

const createNewSession = () => {
  // 保存当前草稿
  if (store.currentSession) {
    store.saveDraft(inputMessage.value)
  }
  store.createSession()
  showSessions.value = false
  inputMessage.value = ''
  chatPhase.value = 'idle'
}

const askQuestion = (question: string) => {
  inputMessage.value = question
  sendMessage()
}

// ==================== 会话菜单 ====================

const showSessionMenu = (session: AISession) => {
  sessionMenuTarget.value = session
}

const handleRenameSession = () => {
  if (!sessionMenuTarget.value) return
  renameTarget.value = sessionMenuTarget.value
  renameValue.value = sessionMenuTarget.value.title
  sessionMenuTarget.value = null
}

const confirmRename = () => {
  if (renameTarget.value && renameValue.value.trim()) {
    store.renameSession(renameTarget.value.id, renameValue.value.trim())
  }
  renameTarget.value = null
  renameValue.value = ''
}

const cancelRename = () => {
  renameTarget.value = null
  renameValue.value = ''
}

const handleTogglePin = () => {
  if (!sessionMenuTarget.value) return
  store.togglePinSession(sessionMenuTarget.value.id)
  sessionMenuTarget.value = null
}

const handleDeleteSession = () => {
  if (!sessionMenuTarget.value) return
  const sessionId = sessionMenuTarget.value.id
  sessionMenuTarget.value = null
  uni.showModal({
    title: '删除会话',
    content: '确定要删除这个会话吗？此操作不可恢复。',
    success: (res: any) => {
      if (res.confirm) {
        store.deleteSession(sessionId)
      }
    }
  })
}

const handleClearAll = () => {
  uni.showModal({
    title: '清空全部会话',
    content: '确定要清空所有会话记录吗？此操作不可恢复。',
    success: (res: any) => {
      if (res.confirm) {
        store.clearAllSessions()
        inputMessage.value = ''
        chatPhase.value = 'idle'
      }
    }
  })
}

// ==================== 格式化与渲染 ====================

/** 是否显示时间分隔线（两条消息间隔 > 3分钟时显示） */
const shouldShowTimeSeparator = (idx: number): boolean => {
  if (idx === 0) return true  // 第一条消息始终显示时间
  const prev = messages.value[idx - 1]
  const curr = messages.value[idx]
  if (!prev || !curr) return false
  const gap = new Date(curr.createTime).getTime() - new Date(prev.createTime).getTime()
  return gap > 3 * 60 * 1000  // 3分钟
}

/** 时间分隔线文字 */
const getTimeSeparatorLabel = (idx: number): string => {
  const msg = messages.value[idx]
  if (!msg) return ''
  const d = new Date(msg.createTime)
  const now = new Date()
  const diffMs = now.getTime() - d.getTime()
  const diffMin = Math.floor(diffMs / 60000)
  const diffHour = Math.floor(diffMs / 3600000)

  if (diffMin < 1) return '刚刚'
  if (diffMin < 60) return `${diffMin}分钟前`
  if (diffHour < 6) return `${diffHour}小时前`

  const time = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const msgDay = new Date(d.getFullYear(), d.getMonth(), d.getDate())
  const dayDiff = Math.floor((today.getTime() - msgDay.getTime()) / 86400000)

  if (dayDiff === 0) return `今天 ${time}`
  if (dayDiff === 1) return `昨天 ${time}`
  return `${d.getMonth() + 1}/${d.getDate()} ${time}`
}

/** 是否与前一条消息属于同一组（同角色 + 间隔 < 2分钟） */
const isGroupedWithPrev = (idx: number): boolean => {
  if (idx === 0) return false
  const prev = messages.value[idx - 1]
  const curr = messages.value[idx]
  if (!prev || !curr) return false
  if (prev.role !== curr.role) return false
  // tool 消息不参与分组（每条独立显示）
  if (curr.role === 'tool') return false
  const gap = new Date(curr.createTime).getTime() - new Date(prev.createTime).getTime()
  return gap < 2 * 60 * 1000  // 2分钟内
}

/** 气泡圆角样式（根据在分组中的位置调整） */
const getBubbleClass = (idx: number): string => {
  const groupedPrev = isGroupedWithPrev(idx)
  const groupedNext = idx < messages.value.length - 1 && isGroupedWithPrev(idx + 1)
  const role = messages.value[idx]?.role || ''
  if (!groupedPrev && !groupedNext) return 'bubble-single'
  if (!groupedPrev && groupedNext) return role === 'user' ? 'bubble-first-user' : 'bubble-first-ai'
  if (groupedPrev && groupedNext) return 'bubble-middle'
  return role === 'user' ? 'bubble-last-user' : 'bubble-last-ai'
}

const formatTime = (time: string) => {
  const date = new Date(time)
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const renderMessage = (content: string): string => {
  if (!content) return '<text style="color: #999;">等待回复中...</text>'

  let cleaned = content
    .replace(/\[STATUS\][^\n]*\n?/g, '')
    .replace(/\[THINKING_END\]\n?/g, '')

  cleaned = cleaned.trim()
  if (!cleaned) return '<text style="color: #999;">暂无可用信息</text>'

  return marked.parse(cleaned) as string
}

// ==================== 组件卸载清理 ====================

onUnmounted(() => {
  // 保存草稿
  if (store.currentSession) {
    store.saveDraft(inputMessage.value)
  }
  if (currentEmitter) {
    currentEmitter.abort()
    currentEmitter = null
  }
})
</script>

<style lang="scss" scoped>
// ==================== 网络状态提示条 ====================

.network-status-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 12rpx 32rpx;
  background: #FFF1F0;
  border-bottom: 1px solid #FFCCC7;
  .status-icon { font-size: 28rpx; color: $error-color; }
  .status-label { font-size: 24rpx; color: $error-color; }
}

// ==================== 会话侧边栏 ====================

.ai-chat-container {
  display: flex;
  height: 100vh;
  background: $bg-color;
}

.sessions-sidebar {
  width: 600rpx;
  background: $bg-white;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx;
  border-bottom: 1px solid $bg-color;
}

.sidebar-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.sidebar-search {
  display: flex;
  align-items: center;
  margin: 16rpx 20rpx;
  padding: 12rpx 20rpx;
  background: $bg-color;
  border-radius: $radius-md;
  .search-icon { font-size: 28rpx; color: $text-tertiary; margin-right: 8rpx; }
  .search-input { flex: 1; font-size: 26rpx; color: $text-primary; background: transparent; height: 48rpx; }
}

.sessions-list {
  flex: 1;
  padding: 8rpx 20rpx;
}

.session-item {
  padding: 20rpx 24rpx;
  border-radius: 12rpx;
  margin-bottom: 10rpx;
  background: $bg-color;
  transition: all 0.2s;

  &.active {
    background: rgba(22, 119, 255, 0.08);
    border-left: 4rpx solid $primary-color;
  }
}

.session-top {
  display: flex;
  align-items: center;
  gap: 6rpx;
  margin-bottom: 6rpx;
}

.session-pin { font-size: 24rpx; color: $warning-color; }

.session-title {
  flex: 1;
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
}

.session-category {
  font-size: 24rpx;
  flex-shrink: 0;
}

.session-preview {
  display: block;
  font-size: 24rpx;
  color: $text-tertiary;
  margin-bottom: 6rpx;
}

.session-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-time {
  font-size: 22rpx;
  color: $text-placeholder;
}

.session-count {
  font-size: 20rpx;
  color: $text-placeholder;
  background: $bg-grey;
  padding: 2rpx 10rpx;
  border-radius: 8rpx;
}

.sessions-empty {
  padding: 80rpx 20rpx;
  text-align: center;
  .empty-text { font-size: 26rpx; color: $text-tertiary; }
}

.sidebar-footer {
  display: flex;
  border-top: 1px solid $bg-color;
}

.new-session-btn {
  flex: 1;
  padding: 28rpx;
  text-align: center;
  font-size: 28rpx;
  color: $primary-color;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
}

.clear-all-btn {
  padding: 28rpx 24rpx;
  text-align: center;
  font-size: 24rpx;
  color: $text-tertiary;
  display: flex;
  align-items: center;
  gap: 4rpx;
  border-left: 1px solid $bg-color;
}

.new-session-icon {
  font-size: 28rpx;
  margin-right: 6rpx;
}

// ==================== 会话操作菜单弹层 ====================

.menu-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.session-menu {
  background: $bg-white;
  border-radius: $radius-lg;
  padding: 16rpx 0;
  min-width: 360rpx;
  box-shadow: $shadow-lg;
  .menu-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 24rpx 40rpx;
    font-size: 28rpx;
    color: $text-primary;
    transition: background 0.2s;
    &:active { background: $bg-color; }
    &.danger { color: $error-color; }
  }
}

// ==================== 聊天主区域 ====================

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 32rpx;
  background: $bg-white;
  box-shadow: $shadow-xs;
}

.header-left {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.header-badge {
  position: absolute;
  top: 6rpx;
  right: 4rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: $error-color;
  color: #fff;
  font-size: 20rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.header-right {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.message-list {
  flex: 1;
  padding: 24rpx;
}

// ==================== 欢迎消息 ====================

.welcome-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 32rpx 60rpx;
  text-align: center;
}

.welcome-avatar-wrap {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.25);
}

.welcome-avatar {
  font-size: 64rpx;
  line-height: 1;
  color: #fff;
}

.welcome-title {
  font-size: 42rpx;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 8rpx;
}

.welcome-quote {
  font-size: 28rpx;
  color: #FF6B35;
  font-weight: 600;
  margin-bottom: 12rpx;
  font-style: italic;
  transition: all 0.4s;
}

.welcome-desc {
  font-size: 24rpx;
  color: $text-tertiary;
  line-height: 1.6;
  margin-bottom: 36rpx;
}

// ==================== 分类标签 ====================

.quick-section {
  width: 100%;
}

.quick-category-tabs {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
  justify-content: center;
}

.category-tab {
  padding: 12rpx 32rpx;
  border-radius: 40rpx;
  background: $bg-color;
  font-size: 26rpx;
  color: $text-secondary;
  transition: all 0.25s;

  &.active {
    background: linear-gradient(135deg, #FF6B35, #FF8C5A);
    color: #fff;
    box-shadow: 0 4rpx 12rpx rgba(255, 107, 53, 0.3);
  }
}

.quick-questions {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.quick-item {
  padding: 26rpx 28rpx;
  background: $bg-white;
  border-radius: 16rpx;
  font-size: 27rpx;
  color: $text-secondary;
  box-shadow: $shadow-xs;
  border-left: 6rpx solid #FF6B35;
  transition: all 0.2s;

  &:active {
    background: #FFF5F0;
    transform: scale(0.98);
  }
}

// ==================== 消息气泡系统 ====================

// ★ 时间分隔线
.time-separator {
  display: flex;
  justify-content: center;
  padding: 20rpx 0 16rpx;
  text {
    font-size: 22rpx;
    color: $text-placeholder;
    background: $bg-color;
    padding: 6rpx 24rpx;
    border-radius: 24rpx;
    letter-spacing: 1rpx;
  }
}

// ★ 消息条目 — 进入动画
.message-item {
  display: flex;
  margin-bottom: 6rpx;
  animation: msgSlideIn 0.35s cubic-bezier(0.21, 1.02, 0.73, 1) forwards;
  opacity: 0;

  // 分组消息间距更紧凑
  &.grouped { margin-bottom: 2rpx; }
  // 组间增加间距
  &.first-in-group:not(:first-child) { margin-top: 14rpx; }

  // 发送者方向
  &.user { flex-direction: row-reverse; }
}

@keyframes msgSlideIn {
  from { opacity: 0; transform: translateY(18rpx); }
  to   { opacity: 1; transform: translateY(0); }
}

// ★ 头像系统
.message-avatar {
  width: 76rpx;
  height: 76rpx;
  margin: 0 14rpx;
  flex-shrink: 0;
  &.avatar-placeholder { visibility: hidden; }
}

.avatar-inner {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
  text { line-height: 1; }
  &.avatar-user { background: linear-gradient(135deg, #1677FF, #4096FF); }
  &.avatar-ai    { background: linear-gradient(135deg, #FF6B35, #FF8C5A); }
  &.avatar-tool  { background: linear-gradient(135deg, #722ED1, #9254DE); }
}

// ★ 气泡主体
.message-content {
  max-width: 72%;
  padding: 20rpx 26rpx;
  position: relative;
  word-break: break-word;

  // 单独一条气泡 — 圆润对称
  &.bubble-single {
    border-radius: 28rpx;
  }
  // 用户组首气泡
  &.bubble-first-user {
    border-radius: 28rpx 28rpx 8rpx 28rpx;
  }
  // AI 组首气泡
  &.bubble-first-ai {
    border-radius: 28rpx 28rpx 28rpx 8rpx;
  }
  // 中间气泡 — 两侧直角
  &.bubble-middle {
    border-radius: 8rpx 28rpx 28rpx 8rpx;
  }
  // 用户组尾气泡
  &.bubble-last-user {
    border-radius: 28rpx 8rpx 28rpx 28rpx;
  }
  // AI 组尾气泡
  &.bubble-last-ai {
    border-radius: 8rpx 28rpx 28rpx 28rpx;
  }
}

// 用户气泡 → 蓝色渐变
.message-item.user .message-content {
  background: linear-gradient(155deg, #1677FF 0%, #4096FF 80%);
  color: #fff;
  box-shadow: 0 2rpx 14rpx rgba(22, 119, 255, 0.22);
}

// AI 气泡 → 白底 + 微边框
.message-item.assistant .message-content {
  background: #fff;
  color: $text-primary;
  box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.03);
}

// 工具消息 → 紫色调卡片
.message-item.tool-message .message-content {
  max-width: 88%;
  background: linear-gradient(155deg, #faf9ff 0%, #f6f2ff 100%);
  border: 1px solid rgba(114, 46, 209, 0.1);
  border-radius: 20rpx !important;
  box-shadow: 0 1rpx 4rpx rgba(114, 46, 209, 0.06);
}

// ==================== 用户消息 ====================

.user-message-wrap {
  .message-text {
    font-size: 28rpx;
    line-height: 1.7;
    white-space: pre-wrap;
    word-wrap: break-word;
  }
}

.user-msg-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6rpx;
  margin-top: 6rpx;
  .msg-status {
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.65);
    display: flex;
    align-items: center;
  }
  .message-time {
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.65);
  }
}

// ==================== AI 消息 ====================

.assistant-message-wrap {
  .message-text {
    font-size: 28rpx;
    line-height: 1.8;
    white-space: pre-wrap;
    word-wrap: break-word;
    margin-bottom: 10rpx;
    color: $text-primary;
  }
}

.message-actions {
  display: flex;
  gap: 12rpx;
  margin-bottom: 6rpx;
  padding-top: 8rpx;
  border-top: 1px solid $border-light;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 6rpx 14rpx;
  border-radius: 6rpx;
  font-size: 20rpx;
  color: $text-tertiary;
  background: $bg-color;
  transition: all 0.15s;

  &:active { background: $bg-grey; color: $text-secondary; }
  &.copied { color: $success-color; background: $success-light; }
}

.message-time {
  font-size: 20rpx;
  color: $text-tertiary;
}

// ==================== 内联工具调用（AI 气泡内） ====================

.inline-tool-calls {
  margin-bottom: 16rpx;
  border-radius: 12rpx;
  overflow: hidden;
  background: rgba(114, 46, 209, 0.04);
  border: 1px solid rgba(114, 46, 209, 0.08);
}

.inline-tool-summary {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 14rpx 18rpx;
  cursor: pointer;
  user-select: none;
  transition: background 0.15s;

  &:active { background: rgba(114, 46, 209, 0.06); }
}

.inline-tool-icon {
  font-size: 24rpx;
  color: #722ED1;
  flex-shrink: 0;
}

.inline-tool-label {
  font-size: 22rpx;
  color: #722ED1;
  font-weight: 500;
  flex-shrink: 0;
}

.inline-tool-count {
  display: flex;
  gap: 6rpx;
  flex: 1;
  overflow: hidden;
}

.inline-tool-badge {
  font-size: 18rpx;
  color: #9254DE;
  background: rgba(114, 46, 209, 0.08);
  padding: 2rpx 10rpx;
  border-radius: 6rpx;
  white-space: nowrap;
}

.inline-tool-arrow {
  font-size: 22rpx;
  color: #999;
  flex-shrink: 0;
  margin-left: auto;
}

.inline-tool-list {
  border-top: 1px solid rgba(114, 46, 209, 0.06);
  padding: 8rpx 18rpx 12rpx;
}

.inline-tool-item {
  padding: 10rpx 0;
  border-bottom: 1px dashed rgba(114, 46, 209, 0.06);

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.inline-tool-item-header {
  display: flex;
  align-items: center;
  gap: 6rpx;
  margin-bottom: 4rpx;

  text { font-size: 20rpx; }
  .ri-search-line { color: #722ED1; font-size: 20rpx; }
}

.inline-tool-name {
  font-weight: 600;
  color: #531DAB;
}

.inline-tool-status {
  font-size: 18rpx;
  margin-left: auto;

  &.done { color: $success-color; }
  &.pending { color: #FAAD14; }
}

.inline-tool-detail {
  margin-top: 4rpx;
  padding: 6rpx 10rpx;
  background: rgba(0, 0, 0, 0.02);
  border-radius: 6rpx;
  border-left: 2rpx solid rgba(114, 46, 209, 0.15);
}

.inline-tool-detail-label {
  font-size: 18rpx;
  color: #999;
  display: block;
  margin-bottom: 2rpx;
}

.inline-tool-detail-value {
  font-size: 20rpx;
  color: #555;
  line-height: 1.4;
  word-break: break-all;
}

// ==================== 工具消息（旧格式兼容） ====================

.tool-call-container { margin-bottom: 2rpx; }

.tool-call-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  user-select: none;
}

.tool-call-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #722ed1;
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.tool-call-status {
  font-size: 22rpx;
  color: #faad14;
  animation: toolPulse 1.5s ease-in-out infinite;
  display: flex;
  align-items: center;
  gap: 4rpx;
  &.done { color: $success-color; animation: none; }
}

@keyframes toolPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.tool-call-body { margin-top: 10rpx; }

.tool-call-params {
  background: rgba(114, 46, 209, 0.05);
  border-radius: 8rpx;
  padding: 12rpx 16rpx;
  margin-bottom: 6rpx;
  border-left: 3rpx solid rgba(114, 46, 209, 0.25);
}

.tool-params-label {
  font-size: 20rpx;
  color: #999;
  display: block;
  margin-bottom: 2rpx;
}

.tool-params-value {
  font-size: 24rpx;
  color: #333;
  line-height: 1.5;
  word-break: break-all;
  white-space: pre-wrap;
}

.tool-call-result {
  background: rgba(82, 196, 26, 0.05);
  border-radius: 8rpx;
  padding: 12rpx 16rpx;
  margin-top: 6rpx;
  border-left: 3rpx solid rgba(82, 196, 26, 0.3);
}

.tool-result-label {
  font-size: 20rpx;
  color: $success-color;
  display: block;
  margin-bottom: 2rpx;
}

.tool-result-value {
  font-size: 24rpx;
  color: #555;
  line-height: 1.6;
  word-break: break-all;
  white-space: pre-wrap;
}

// ==================== AI 状态指示器（思考中 / 打字中） ====================

.ai-status {
  display: flex;
  align-items: flex-start;
  padding: 8rpx 0 24rpx;
}

.status-thinking,
.status-typing {
  display: flex;
  align-items: flex-end;
  gap: 12rpx;
}

// 小号头像 + 脉冲光环
.ai-avatar-pulse {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: avatarGlow 2s ease-in-out infinite;
  flex-shrink: 0;
}

@keyframes avatarGlow {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 107, 53, 0.3); }
  50% { box-shadow: 0 0 0 12rpx rgba(255, 107, 53, 0); }
}

.avatar-ai-sm {
  width: 56rpx;
  height: 56rpx;
  font-size: 28rpx;
}

// 状态气泡
.status-bubble {
  background: #fff;
  border-radius: 20rpx 20rpx 20rpx 6rpx;
  padding: 14rpx 22rpx;
  box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.03);
  display: flex;
  align-items: center;
  gap: 10rpx;
  max-width: 70%;
}

.thinking-dots {
  display: flex;
  gap: 6rpx;
  align-items: center;
}

.thinking-dots .dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: $primary-color;
  animation: dotBounce 1.4s ease-in-out infinite both;
  &:nth-child(1) { animation-delay: 0s; }
  &:nth-child(2) { animation-delay: 0.2s; }
  &:nth-child(3) { animation-delay: 0.4s; }
}

@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0.5); opacity: 0.3; }
  40% { transform: scale(1); opacity: 1; }
}

.status-text {
  font-size: 26rpx;
  color: $text-tertiary;
  max-width: 400rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.typing-cursor {
  font-size: 26rpx;
  color: $primary-color;
  animation: cursorBlink 0.8s step-end infinite;
}

@keyframes cursorBlink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

// ==================== Markdown 渲染 ====================

// ==================== 推荐问题 Chips ====================

.quick-chips {
  padding: 12rpx 0;
  background: $bg-white;
  border-top: 1px solid $border-light;
}

.chips-scroll {
  white-space: nowrap;
}

.chips-row {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 32rpx;
}

.chip-item {
  display: inline-block;
  padding: 12rpx 24rpx;
  background: rgba(255, 107, 53, 0.08);
  color: #FF6B35;
  border-radius: 40rpx;
  font-size: 24rpx;
  white-space: nowrap;
  transition: all 0.2s;
  flex-shrink: 0;

  &:active {
    background: rgba(255, 107, 53, 0.18);
    transform: scale(0.96);
  }
}

// ==================== 输入区域 ====================

.input-area {
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: $bg-white;
  box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.input-container {
  display: flex;
  align-items: flex-end;
  gap: 12rpx;
}

.message-input {
  flex: 1;
  min-height: 72rpx;
  max-height: 240rpx;
  background: $bg-color;
  border-radius: 20rpx;
  padding: 14rpx 24rpx;
  font-size: 28rpx;
  line-height: 1.5;
  color: $text-primary;
  transition: all 0.2s;

  &:focus {
    background: #fff;
    box-shadow: 0 0 0 4rpx rgba(22, 119, 255, 0.12);
  }

  &:disabled {
    background: $bg-light;
    color: $text-placeholder;
  }
}

.input-footer {
  display: flex;
  justify-content: flex-end;
  padding: 4rpx 8rpx 0;
}

.char-count {
  font-size: 20rpx;
  color: $text-placeholder;
  &.warn { color: $warning-color; }
  &.danger { color: $error-color; }
}

.send-btn {
  width: 80rpx;
  height: 80rpx;
  background: linear-gradient(135deg, #FF6B35, #FF8C5A);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.3);
  transition: all 0.2s;
  flex-shrink: 0;

  text {
    font-size: 36rpx;
    color: #fff;
  }

  &:active {
    transform: scale(0.95);
  }

  &.disabled {
    opacity: 0.4;
    box-shadow: none;
  }
}

.stop-btn {
  width: 80rpx;
  height: 80rpx;
  background: $error-color;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(245, 63, 63, 0.3);
  flex-shrink: 0;
  animation: stopPulse 1.5s ease-in-out infinite;

  text {
    font-size: 40rpx;
    color: #fff;
  }

  &:active {
    transform: scale(0.95);
  }
}

@keyframes stopPulse {
  0%, 100% { box-shadow: 0 4rpx 16rpx rgba(245, 63, 63, 0.3); }
  50% { box-shadow: 0 4rpx 24rpx rgba(245, 63, 63, 0.5); }
}

// ==================== 滚动到底部 FAB ====================

.scroll-fab {
  position: fixed;
  right: 40rpx;
  bottom: 260rpx;
  width: 80rpx;
  height: 80rpx;
  background: $bg-white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: $shadow-md;
  z-index: 100;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fabIn 0.3s ease-out;

  text {
    font-size: 36rpx;
    color: $text-secondary;
  }

  &:active {
    transform: scale(0.9);
    box-shadow: $shadow-sm;
  }
}

.scroll-fab-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  min-width: 36rpx;
  height: 36rpx;
  background: $error-color;
  color: #fff;
  font-size: 20rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

@keyframes fabIn {
  from { opacity: 0; transform: scale(0.8) translateY(20rpx); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}

// ==================== 重命名弹框 ====================

.rename-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.rename-dialog {
  background: $bg-white;
  border-radius: $radius-xl;
  padding: 40rpx;
  width: 560rpx;
  box-shadow: $shadow-lg;
}

.rename-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 24rpx;
  text-align: center;
}

.rename-input {
  width: 100%;
  height: 80rpx;
  background: $bg-color;
  border-radius: $radius-md;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: $text-primary;
  margin-bottom: 32rpx;
}

.rename-actions {
  display: flex;
  gap: 16rpx;
}

.rename-btn {
  flex: 1;
  height: 80rpx;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 500;
  transition: all 0.2s;

  &.cancel {
    background: $bg-color;
    color: $text-secondary;
    &:active { background: $bg-grey; }
  }

  &.confirm {
    background: $primary-color;
    color: #fff;
    &:active { opacity: 0.85; }
  }
}

// ==================== Remix Icon 适配 ====================

// 头像内图标已是白色，不覆盖
.avatar-inner text[class*="ri-"] {
  font-size: 36rpx;
  color: #fff;
}

.tab-icon {
  font-size: 28rpx;
  margin-right: 6rpx;
  vertical-align: middle;
}

.new-session-icon {
  font-size: 28rpx;
  margin-right: 6rpx;
}

.voice-btn text,
.send-btn text {
  font-size: 36rpx;
}

.menu-icon,
.history-icon {
  font-size: 44rpx !important;
  color: $text-primary;
}

.close-btn text {
  font-size: 44rpx;
  color: $text-placeholder;
}

.spinning {
  display: inline-block;
  animation: iconSpin 1s linear infinite;
}

@keyframes iconSpin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

// ==================== Markdown 内容样式（全局透传） ====================

.message-text {
  :deep(h1) {
    font-size: 36rpx;
    font-weight: 700;
    color: $text-primary;
    margin: 16rpx 0 10rpx;
    padding-bottom: 8rpx;
    border-bottom: 2rpx solid $border-color;
  }
  :deep(h2) {
    font-size: 32rpx;
    font-weight: 600;
    color: $text-primary;
    margin: 14rpx 0 8rpx;
  }
  :deep(h3) {
    font-size: 28rpx;
    font-weight: 600;
    color: $text-secondary;
    margin: 10rpx 0 6rpx;
  }
  :deep(strong) {
    font-weight: 600;
    color: $text-primary;
  }
  :deep(em) {
    font-style: italic;
    color: $text-tertiary;
  }
  :deep(a) {
    color: $primary-color;
    text-decoration: underline;
    word-break: break-all;
  }
  :deep(p) {
    margin: 6rpx 0;
    line-height: 1.8;
  }

  // ★ 代码块 — 暗色主题
  :deep(pre) {
    background: #1e1e2e;
    color: #cdd6f4;
    padding: 24rpx;
    border-radius: 16rpx;
    overflow-x: auto;
    margin: 16rpx 0;
    font-family: 'Cascadia Code', 'Fira Code', 'Monaco', 'Menlo', monospace;
    font-size: 23rpx;
    line-height: 1.7;
    position: relative;

    code {
      background: transparent;
      color: inherit;
      padding: 0;
      font-size: inherit;
    }
  }

  // 行内代码
  :deep(code) {
    background: rgba(0, 0, 0, 0.06);
    color: #dc2626;
    padding: 3rpx 10rpx;
    border-radius: 6rpx;
    font-family: 'Cascadia Code', 'Fira Code', 'Monaco', 'Menlo', monospace;
    font-size: 24rpx;
  }

  // ★ 表格
  :deep(table) {
    width: 100%;
    border-collapse: collapse;
    margin: 16rpx 0;
    font-size: 24rpx;
    border-radius: 12rpx;
    overflow: hidden;
    border: 1px solid $border-color;

    thead { background: $primary-light; }
    th {
      color: $text-primary;
      font-weight: 600;
      padding: 14rpx 18rpx;
      border-bottom: 2rpx solid $border-color;
      text-align: left;
      font-size: 24rpx;
    }
    td {
      padding: 14rpx 18rpx;
      border-bottom: 1px solid $border-light;
      color: $text-secondary;
    }
    tr:last-child td { border-bottom: none; }
    tbody tr:nth-child(even) td { background: $bg-color; }
  }

  // 列表
  :deep(ul), :deep(ol) {
    padding-left: 36rpx;
    margin: 10rpx 0;
  }
  :deep(li) {
    margin: 6rpx 0;
    line-height: 1.7;
    &::marker { color: $primary-color; }
  }

  // 分割线
  :deep(hr) {
    border: none;
    border-top: 2rpx solid $border-color;
    margin: 24rpx 0;
  }

  // ★ 引用块
  :deep(blockquote) {
    border-left: 5rpx solid #FF6B35;
    background: rgba(255, 107, 53, 0.04);
    padding: 14rpx 22rpx;
    margin: 14rpx 0;
    border-radius: 0 10rpx 10rpx 0;
    color: $text-secondary;
    p { margin: 4rpx 0; }
  }
}

// 用户消息中的代码块需要适配深色气泡
.message-item.user .message-text {
  :deep(pre) { background: rgba(0, 0, 0, 0.25); color: rgba(255,255,255,0.9); }
  :deep(code) { background: rgba(0, 0, 0, 0.15); color: rgba(255,255,255,0.9); }
  :deep(table) { border-color: rgba(255,255,255,0.15); }
  :deep(th) { color: #fff; border-color: rgba(255,255,255,0.15); background: rgba(255,255,255,0.1); }
  :deep(td) { color: rgba(255,255,255,0.85); border-color: rgba(255,255,255,0.1); }
  :deep(blockquote) { border-color: rgba(255,255,255,0.3); background: rgba(255,255,255,0.08); color: rgba(255,255,255,0.8); }
  :deep(a) { color: #fff; }
}

// ==================== 通用工具类 ====================

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
