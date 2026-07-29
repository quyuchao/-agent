package com.qyc.qaiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class WebSearchTool {
    // SearchAPI 的搜索接口地址
    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    private final String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    @Tool(description = "通过百度搜索引擎搜索信息，用于查询院校分数线、专业就业率、招生政策等最新数据")
    public String searchWeb(
            @ToolParam(description = "搜索关键词，建议包含年份和具体院校/专业名称") String query) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("q", query);
        paramMap.put("api_key", apiKey);
        paramMap.put("engine", "baidu");
        try {
            // 显式超时 10s，避免长时间阻塞
            String response = HttpUtil.createGet(SEARCH_API_URL)
                    .form(paramMap)
                    .timeout(10000)
                    .execute()
                    .body();
            JSONObject jsonObject = JSONUtil.parseObj(response);
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            if (organicResults == null || organicResults.isEmpty()) {
                return "未找到相关搜索结果";
            }
            // 只取前 5 条，且只保留 title + snippet + link，大幅减少 token 消耗
            int limit = Math.min(organicResults.size(), 5);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < limit; i++) {
                JSONObject item = organicResults.getJSONObject(i);
                sb.append("【").append(i + 1).append("】");
                sb.append(item.getStr("title", "无标题")).append("\n");
                sb.append("摘要：").append(item.getStr("snippet", "无摘要")).append("\n");
                sb.append("链接：").append(item.getStr("link", "无链接")).append("\n\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return "百度搜索出错：" + e.getMessage();
        }
    }
}
