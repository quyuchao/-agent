package com.qyc.qaiagent.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

/**
 * 查询重写器，用于优化和改写用户的查询，提升 RAG 检索效果
 */
@Component
public class QueryRewriter {
    private final ChatClient chatClient;

    public QueryRewriter(ChatModel dashscopeChatModel) {
        this.chatClient = ChatClient.builder(dashscopeChatModel).build();
    }

    /**
     * 执行查询重写
     *
     * @param prompt 用户原始查询
     * @return 重写后的查询
     */
    public String doQueryRewrite(String prompt) {
        // 使用 ChatClient 直接进行查询重写
        String rewritten = chatClient.prompt()
                .user("请将以下用户查询改写为更精确的检索查询，直接返回改写后的查询内容，不要加任何解释：\n\n" + prompt)
                .call()
                .content();
        return rewritten != null ? rewritten.trim() : prompt;
    }
}
