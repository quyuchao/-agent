export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface AISession {
  id: string
  chatId: string           // 后端对话记忆的 conversationId
  title: string            // 会话标题（取第一条用户消息前20字）
  messages: AIMessage[]
  createTime: string
  updateTime: string
  draftMessage?: string    // 草稿消息（切换会话时保留输入内容）
  pinned?: boolean         // 是否置顶
  category?: 'gaokao' | 'kaoyan' | 'general'  // 会话分类标签
}

/** 一次工具调用的记录 */
export interface ToolCallRecord {
  toolName: string
  toolParams?: string
  toolResult?: string
}

export interface AIMessage {
  id: string
  role: 'user' | 'assistant' | 'tool'
  content: string
  type?: 'text' | 'voice' | 'image'
  createTime: string
  toolName?: string       // 工具名称（role='tool' 时使用，旧格式兼容）
  toolParams?: string     // 工具调用参数 JSON（旧格式兼容）
  toolResult?: string     // 工具返回结果（旧格式兼容）
  toolCollapsed?: boolean // 工具调用气泡是否折叠（旧格式兼容）
  toolCalls?: ToolCallRecord[]  // ★ 新格式：内联工具调用记录（role='assistant' 时使用）
  copied?: boolean        // 是否已复制（UI 状态）
  allToolCallsCollapsed?: boolean // ★ 内联工具调用区域是否折叠
}

/** 推荐问题 */
export interface QuickQuestion {
  id: string
  text: string
  category: 'gaokao' | 'kaoyan'
}
