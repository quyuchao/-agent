class Request {
  private baseURL: string = import.meta.env.VITE_API_BASE_URL as string || 'https://q-ai-agent-gk-241564-8-1353927041.sh.run.tcloudbase.com/api'
  private timeout: number = 30000

  private getHeader(): Record<string, string> {
    const header: Record<string, string> = {
      'Content-Type': 'application/json'
    }
    
    const token = uni.getStorageSync('token')
    if (token) {
      header['Authorization'] = `Bearer ${token}`
    }
    
    return header
  }

  async request<T = any>(options: any): Promise<T> {
    const { url, method = 'GET', data, header = {}, loading = true, loadingText = '加载中...' } = options

    if (loading) {
      uni.showLoading({ title: loadingText, mask: true })
    }

    try {
      const result: any = await uni.request({
        url: `${this.baseURL}${url}`,
        method,
        data,
        header: {
          ...this.getHeader(),
          ...header
        },
        timeout: this.timeout
      })

      if (loading) {
        uni.hideLoading()
      }

      if (result.statusCode >= 200 && result.statusCode < 300) {
        return result.data as T
      } else {
        if (result.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.reLaunch({ url: '/pages/login/index' })
          throw new Error('登录已过期，请重新登录')
        }
        throw new Error('请求失败')
      }
    } catch (error: any) {
      if (loading) {
        uni.hideLoading()
      }
      throw error
    }
  }

  get<T = any>(url: string, data?: any, options?: any): Promise<T> {
    return this.request<T>({
      url,
      method: 'GET',
      data,
      ...options
    })
  }

  post<T = any>(url: string, data?: any, options?: any): Promise<T> {
    return this.request<T>({
      url,
      method: 'POST',
      data,
      ...options
    })
  }

  put<T = any>(url: string, data?: any, options?: any): Promise<T> {
    return this.request<T>({
      url,
      method: 'PUT',
      data,
      ...options
    })
  }

  delete<T = any>(url: string, data?: any, options?: any): Promise<T> {
    return this.request<T>({
      url,
      method: 'DELETE',
      data,
      ...options
    })
  }

  sse(url: string, data: Record<string, any>): SseEmitter {
    const emitter = new SseEmitter()
    const fullUrl = `${this.baseURL}${url}`

    this.fetchSSE(fullUrl, data, emitter, emitter.getSignal())

    return emitter
  }

  private async fetchSSE(url: string, data: Record<string, any>, emitter: SseEmitter, signal?: AbortSignal) {
    console.log('[SSE] 开始连接:', url)

    try {
      // 使用 POST + JSON body，避免消息内容暴露在 URL 中
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          ...this.getHeader(),
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(data),
        signal
      })

      if (!response.ok) {
        console.error('[SSE] HTTP 错误:', response.status)
        emitter.emit('error', new Error(`HTTP ${response.status}`))
        emitter.close()
        return
      }

      const reader = response.body!.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      let totalReceived = 0

      while (true) {
        const { done, value } = await reader.read()
        if (done) {
          if (buffer.trim()) {
            this.processSSEBuffer(buffer, emitter)
          }
          console.log('[SSE] 连接完成，总共接收:', totalReceived, '字符')
          emitter.emit('done')
          emitter.close()
          break
        }

        buffer += decoder.decode(value, { stream: true })
        totalReceived += value?.length || 0
        
        const events = buffer.split(/\n\n/)
        if (events.length > 1) {
          for (let i = 0; i < events.length - 1; i++) {
            this.processSingleEvent(events[i], emitter)
          }
          buffer = events[events.length - 1]
        }
      }
    } catch (error: any) {
      // ★ 用户主动中止 → 不触发 error，静默清理
      if (emitter.isAborted || error?.name === 'AbortError') {
        console.log('[SSE] 用户主动中止连接')
        emitter.close()
        return
      }
      console.error('[SSE] 错误:', error)
      emitter.emit('error', error)
      emitter.close()
    }
  }

  private processSingleEvent(event: string, emitter: SseEmitter) {
    if (!event.trim()) return

    const lines = event.split('\n')
    let data = ''
    let eventType = ''

    for (const line of lines) {
      // 解析 event: 字段（SSE 命名事件）
      if (line.startsWith('event:')) {
        eventType = line.substring(6).trim()
        continue
      }
      // 解析 data: 字段 — 兼容 "data:" 和 "data: " 两种格式
      if (line.startsWith('data:')) {
        // 去掉 "data:" 前缀，再处理可能的前导空格
        const value = line.substring(5).replace(/^\s/, '')
        data += value
      }
    }

    data = data.trim()
    if (!data) return

    // 处理 [DONE] 标记
    if (data.startsWith('[DONE]')) {
      return // 流结束信号，不向下游传递
    }

    // 防御性 JSON 解析：如果数据被包裹成 JSON 字符串则解包
    try {
      const parsed = JSON.parse(data)
      if (typeof parsed === 'string') {
        data = parsed
      }
    } catch (_e) {
      // 不是 JSON，保持原始数据
    }

    // 如果有 event 类型，附加到数据上供前端区分
    if (eventType) {
      emitter.emit('data', { type: eventType, content: data })
    } else {
      emitter.emit('data', data)
    }
  }

  private processSSEBuffer(buffer: string, emitter: SseEmitter) {
    const events = buffer.split(/\n\n/)
    for (const event of events) {
      this.processSingleEvent(event, emitter)
    }
  }
}

export class SseEmitter {
  private listeners: Record<string, ((data: any) => void)[]> = {}
  private closed = false
  private aborted = false       // ★ 用户主动中止 vs 正常结束
  private abortController: AbortController

  constructor() {
    this.abortController = new AbortController()
  }

  getSignal(): AbortSignal {
    return this.abortController.signal
  }

  /** 是否已被用户主动中止 */
  get isAborted(): boolean {
    return this.aborted
  }

  on(event: 'data', listener: (data: any) => void): this
  on(event: 'error', listener: (error: any) => void): this
  on(event: 'done', listener: () => void): this
  on(event: 'aborted', listener: () => void): this
  on(event: string, listener: (...args: any[]) => void): this {
    if (!this.listeners[event]) {
      this.listeners[event] = []
    }
    this.listeners[event].push(listener)
    return this
  }

  emit(event: string, data?: any) {
    if (this.closed) return
    if (this.listeners[event]) {
      for (const listener of this.listeners[event]) {
        listener(data)
      }
    }
  }

  /** 用户主动中止（停止生成） */
  abort() {
    if (this.closed) return
    this.aborted = true
    this.closed = true
    this.abortController.abort()
    this.emit('aborted')
    this.listeners = {}
  }

  /** 正常关闭 */
  close() {
    if (this.closed) return
    this.closed = true
    this.listeners = {}
    this.abortController.abort()
  }
}

export default new Request()
