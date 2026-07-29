package com.qyc.qaiagent.controller;

import com.qyc.qaiagent.app.GKApp;
import jakarta.annotation.Resource;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private GKApp gKApp;

    /**
     * SSE 流式调用 AI 高考志愿应用（基础版，不调用工具）- GET 方法
     * 标准 SSE 格式，支持浏览器原生 EventSource 支持
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/gk_app/chat", produces = "text/event-stream")
    public Flux<ServerSentEvent<String>> doChatWithGKAppGet(@RequestParam String message,
                                                            @RequestParam(required = false, defaultValue = "default") String chatId) {
        return gKApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 高考志愿应用（支持工具调用，推荐）- GET 方法
     * 支持联网搜索、文件操作等工具能力
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/gk_app/chat_with_tools", produces = "text/event-stream")
    public Flux<ServerSentEvent<String>> doChatWithGKAppWithToolsGet(@RequestParam String message,
                                                                    @RequestParam(required = false, defaultValue = "default") String chatId) {
        return gKApp.doChatWithToolsByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 高考志愿应用（支持工具调用，推荐）- POST 方法
     *
     * @param body
     * @return
     */
    @PostMapping(value = "/gk_app/chat_with_tools", produces = "text/event-stream")
    public Flux<ServerSentEvent<String>> doChatWithGKAppWithToolsPost(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        String chatId = body.getOrDefault("chatId", "default");
        return gKApp.doChatWithToolsByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 高考志愿应用（推荐）- POST 方法
     *
     * @param body
     * @return
     */
    @PostMapping(value = "/gk_app/chat", produces = "text/event-stream")
    public Flux<ServerSentEvent<String>> doChatWithGKAppPost(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        String chatId = body.getOrDefault("chatId", "default");
        return gKApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

}
