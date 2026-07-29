import request, { SseEmitter } from '@/utils/request'

export const AIApi = {
  chatStream(message: string, chatId?: string): SseEmitter {
    return request.sse('/ai/gk_app/chat_with_tools', {
      message,
      chatId: chatId || 'default'
    })
  }
}
