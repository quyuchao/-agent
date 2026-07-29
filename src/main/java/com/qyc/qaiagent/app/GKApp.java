package com.qyc.qaiagent.app;

import com.qyc.qaiagent.advisor.MyLoggerAdvisor;
import com.qyc.qaiagent.chatmemory.FileBasedChatMemory;
import com.qyc.qaiagent.config.SystemPrompt;
import com.qyc.qaiagent.rag.QueryRewriter;
import com.qyc.qaiagent.tools.ObservableToolCallback;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class GKApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = SystemPrompt.SYSTEM_PROMPT;

    /**
     * 初始化 ChatClient
     *
     * @param dashscopeChatModel
     */
    public GKApp(ChatModel dashscopeChatModel) {
        // 初始化基于文件持久化的对话记忆（服务重启不丢失）
        // FileBasedChatMemory 使用 Kryo 序列化到磁盘，每个 conversationId 一个文件
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 自定义日志 Advisor，可按需开启
                        new MyLoggerAdvisor()
//                        // 自定义推理增强 Advisor，可按需开启
//                       ,new ReReadingAdvisor()
                )
                .build();
    }

    /**
     * AI 基础对话（支持多轮对话记忆）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    /**
     * AI 基础对话（支持多轮对话记忆，SSE 流式传输）
     *
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }

    record GKReport(String title, List<String> suggestions) {

    }

    /**
     * AI 高考报告功能（实战结构化输出）
     *
     * @param message
     * @param chatId
     * @return
     */
    public GKReport doChatWithReport(String message, String chatId) {
        try {
            GKReport gKReport = chatClient
                    .prompt()
                    .system(SYSTEM_PROMPT + "\n\n请严格按照JSON格式返回结果，格式必须如下：\n{\n  \"title\": \"报告标题\",\n  \"suggestions\": [\"建议1\", \"建议2\", \"建议3\"]\n}\n请确保返回的内容可以被解析为JSON。")
                    .user(message)
                    .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                    .call()
                    .entity(GKReport.class);
            log.info("gKReport: {}", gKReport);
            return gKReport;
        } catch (Exception e) {
            log.error("解析结构化输出失败: ", e);
            // 返回默认值或处理错误情况
            return new GKReport("报告生成失败", List.of("很抱歉，暂时无法生成详细报告"));
        }
    }

    // AI 高考知识库问答功能

    @Resource
    private VectorStore gKAppVectorStore;

    // @Resource
    // private Advisor gKAppRagCloudAdvisor;

    // @Resource
    // private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    /**
     * 和 RAG 知识库进行对话
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse chatResponse = chatClient
                .prompt()
                // 使用改写后的查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 应用 RAG 知识库问答
                .advisors(QuestionAnswerAdvisor.builder(gKAppVectorStore).build())
                // 应用 RAG 检索增强服务（基于云知识库服务）- 已禁用
//                .advisors(gKAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务（基于 PgVector 向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务（文档查询器 + 上下文增强器）
//                .advisors(
//                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
//                                loveAppVectorStore, "单身"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    // AI 调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * AI 高考报告功能（支持调用工具）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    /**
     * AI 高考助手功能（融合 RAG 知识库 + 工具调用 + 流式输出）
     *
     * 流程：
     *   1. 发送真实状态事件（告知前端 AI 正在做什么）
     *   2. RAG 知识库检索（高考政策、院校信息等固化知识）
     *   3. 工具调用（联网搜索最新数据、抓取网页详情）
     *   4. 流式输出 AI 回答
     *
     * 前端通过 [STATUS] 和 [THINKING_END] 标记区分状态与内容:
     *   [STATUS]xxx     → 更新思考状态文字
     *   [THINKING_END]  → 思考结束，后续为正式回答内容
     *
     * @param message 用户消息
     * @param chatId  会话ID（用于多轮对话记忆）
     * @return 合并后的流式 Flux
     */
    public Flux<String> doChatWithToolsByStream(String message, String chatId) {
        // 状态1：分析问题 — 告知用户 AI 收到了问题
        Flux<String> statusAnalyzing = Flux.just(
                "[STATUS]收到，让我看看你的问题...\n"
        );

        // 状态2：AI 正在思考和分析
        Flux<String> statusThinking = Flux.just(
                "[STATUS]正在分析你的情况...\n"
        );

        // 状态3：启用联网搜索，获取最新信息
        Flux<String> statusWebSearching = Flux.just(
                "[STATUS]正在搜索最新招生和就业信息...\n"
        );

        // 分隔标记：思考阶段结束，接下来是正式回答
        Flux<String> thinkingEnd = Flux.just("[THINKING_END]\n");

        // ★ 创建 per-request 的工具事件发射器
        // directBestEffort：多播模式，直接发送不缓冲，适合 SSE 场景
        Sinks.Many<String> toolEventSink = Sinks.many().multicast().directBestEffort();

        // ★ 共享调用计数器：同一请求中所有工具共用一个计数器，防止无限循环
        AtomicInteger sharedCounter = new AtomicInteger(0);

        // ★ 包装工具回调 → 每次工具调用时拦截并发射 [TOOL_CALL]/[TOOL_RESULT] 事件
        ToolCallback[] wrappedTools = Arrays.stream(allTools)
                .map(tc -> new ObservableToolCallback(tc, toolEventSink, sharedCounter))
                .toArray(ToolCallback[]::new);

        // AI 正式回答：使用包装后的工具 → 工具事件通过 toolEventSink 旁路输出
        Flux<String> aiResponseFlux = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(wrappedTools)
                .stream()
                .content()
                // ★ 修复：AI 流结束时关闭 toolEventSink，防止 Flux.merge 永不终止
                .doFinally(signalType -> {
                    log.info("AI 流结束 (signal={}), 关闭 toolEventSink", signalType);
                    toolEventSink.tryEmitComplete();
                });

        // 工具事件流
        Flux<String> toolEventsFlux = toolEventSink.asFlux();

        // ★ 合并流：状态事件 → 分隔标记 → [工具事件 + AI回答 交错输出]
        // Flux.merge 保证工具调用和AI回答按实际发生时间顺序到达前端
        // doFinally 确保 AI 流结束后 toolEventsFlux 也被完成，merge 得以正常终止
        return Flux.concat(
                statusAnalyzing,
                statusThinking,
                statusWebSearching,
                thinkingEnd,
                Flux.merge(toolEventsFlux, aiResponseFlux)
        );
    }

    // AI 调用 MCP 服务 - 已禁用

    // @Resource
    // private ToolCallbackProvider toolCallbackProvider;

    /**
     * AI 高考报告功能（调用 MCP 服务）- 已禁用
     *
     * @param message
     * @param chatId
     * @return
     */
//    public String doChatWithMcp(String message, String chatId) {
//        ChatResponse chatResponse = chatClient
//                .prompt()
//                .user(message)
//                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
//                // 开启日志，便于观察效果
//                .advisors(new MyLoggerAdvisor())
//                .toolCallbacks(toolCallbackProvider)
//                .call()
//                .chatResponse();
//        String content = chatResponse.getResult().getOutput().getText();
//        log.info("content: {}", content);
//        return content;
//    }
}