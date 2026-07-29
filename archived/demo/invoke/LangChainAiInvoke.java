package com.qyc.qaiagent.demo.invoke;


import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatLanguageModel;


public class LangChainAiInvoke {
    public static void main(String[] args) {
        ChatLanguageModel qwenChatModel = QwenChatModel.builder()
                .apiKey(TestApiKey.Apikey)
                .modelName("qwen-plus")
                .build();
        String answer = qwenChatModel.chat("你好，我是程序员Seven，正在做项目");
        System.out.println(answer);
    }
}
