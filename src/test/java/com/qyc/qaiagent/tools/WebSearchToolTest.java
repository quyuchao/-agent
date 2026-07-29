package com.qyc.qaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class WebSearchToolTest {

    private static final String API_KEY = System.getenv().getOrDefault("SEARCH_API_KEY", "your-searchapi-key");

    @Test
    void searchWeb() {
        WebSearchTool webSearchTool = new WebSearchTool(API_KEY);
        String text = "毛泽东教员";
        String searchWeb = webSearchTool.searchWeb(text);
        Assertions.assertNotNull(searchWeb);
        System.out.println(searchWeb);
    }
}