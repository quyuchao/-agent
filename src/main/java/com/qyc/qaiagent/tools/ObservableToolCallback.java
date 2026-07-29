package com.qyc.qaiagent.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import reactor.core.publisher.Sinks;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 工具回调包装器，拦截工具调用并在调用前后发射 SSE 事件。
 * <p>
 * 每个请求创建新实例，通过 Sinks.Many 将工具调用事件推送到 SSE 流中，
 * 前端可以渲染工具调用的名称、参数和结果。
 * <p>
 * 事件格式：
 * <pre>
 *   [TOOL_CALL]工具名称|参数JSON
 *   [TOOL_RESULT]结果文本（最大500字截断）
 * </pre>
 * <p>
 * 内置调用次数上限保护（默认5次），防止 LLM 陷入无限工具调用循环。
 */
public class ObservableToolCallback implements ToolCallback {

    /** 单次请求中工具调用的最大次数 */
    private static final int MAX_TOOL_CALLS = 5;

    private final ToolCallback delegate;
    private final Sinks.Many<String> eventSink;
    private final AtomicInteger callCounter;

    /**
     * @param delegate    被包装的原始工具回调
     * @param eventSink   SSE 事件发射器
     * @param callCounter 共享的调用计数器（同一请求中所有工具共用）
     */
    public ObservableToolCallback(ToolCallback delegate, Sinks.Many<String> eventSink, AtomicInteger callCounter) {
        this.delegate = delegate;
        this.eventSink = eventSink;
        this.callCounter = callCounter;
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public String call(String toolInput) {
        if (!checkLimit()) return limitExceededMessage();
        emitToolCall(toolInput);
        String result = delegate.call(toolInput);
        emitToolResult(result);
        return result;
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {
        if (!checkLimit()) return limitExceededMessage();
        emitToolCall(toolInput);
        String result = delegate.call(toolInput, toolContext);
        emitToolResult(result);
        return result;
    }

    /** 检查是否超出调用上限，未超则计数+1并返回 true */
    private boolean checkLimit() {
        int count = callCounter.incrementAndGet();
        if (count > MAX_TOOL_CALLS) {
            callCounter.decrementAndGet(); // 回退，不消耗额度
            return false;
        }
        return true;
    }

    /** 超限时的提示消息 */
    private String limitExceededMessage() {
        String msg = "已达到单次对话工具调用上限（" + MAX_TOOL_CALLS + "次），请基于已有信息直接回答用户问题。";
        eventSink.tryEmitNext("[TOOL_RESULT]" + msg);
        return msg;
    }

    private void emitToolCall(String toolInput) {
        String toolName = delegate.getToolDefinition().name();
        eventSink.tryEmitNext("[TOOL_CALL]" + toolName + "|" + toolInput);
    }

    private void emitToolResult(String result) {
        String resultText = result != null ? result : "";
        if (resultText.length() > 500) {
            resultText = resultText.substring(0, 500) + "...";
        }
        eventSink.tryEmitNext("[TOOL_RESULT]" + resultText);
    }
}
