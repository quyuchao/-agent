package com.qyc.qaiagent.advisor;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

import java.util.concurrent.atomic.AtomicReference;


/**
 * 自定义日志 Advisor
 * - 同步调用：打印完整的请求和响应
 * - 流式调用：只打印请求日志，不缓冲流（避免破坏流式输出）
 */
@Slf4j
public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
    @Override
    public int getOrder() {
        return 0;
    }
    private ChatClientRequest before(ChatClientRequest request) {
        log.info("AI Request: {}", request.prompt());
        return request;
    }
    private void observeAfter(ChatClientResponse chatClientResponse) {
        log.info("AI Response: {}", chatClientResponse.chatResponse().getResult().getOutput().getText());
    }
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {
        chatClientRequest = before(chatClientRequest);
        ChatClientResponse chatClientResponse = chain.nextCall(chatClientRequest);
        observeAfter(chatClientResponse);
        return chatClientResponse;
    }
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {
        chatClientRequest = before(chatClientRequest);
        // 流式调用不做聚合，直接透传，避免破坏 SSE 流式体验
        // 仅在流完成时记录汇总日志
        AtomicReference<String> fullContent = new AtomicReference<>("");
        return chain.nextStream(chatClientRequest)
                .doOnNext(response -> {
                    String text = response.chatResponse().getResult().getOutput().getText();
                    if (text != null) {
                        fullContent.updateAndGet(current -> current + text);
                    }
                })
                .doOnComplete(() -> {
                    log.info("AI Stream Response completed, total length: {} chars",
                            fullContent.get().length());
                })
                .doOnError(error -> {
                    log.error("AI Stream Response error: {}", error.getMessage());
                });
    }
}
