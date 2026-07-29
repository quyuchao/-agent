package com.qyc.qaiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.net.InetAddress;
import java.net.URI;
import java.util.Set;

public class WebScrapingTool {

    /** 返回文本的最大字符数，避免 token 浪费 */
    private static final int MAX_TEXT_LENGTH = 3000;

    /** 禁止访问的内网 IP 前缀（IPv4） */
    private static final Set<String> BLOCKED_IP_PREFIXES = Set.of(
            "127.", "10.", "0.",
            "172.16.", "172.17.", "172.18.", "172.19.",
            "172.20.", "172.21.", "172.22.", "172.23.",
            "172.24.", "172.25.", "172.26.", "172.27.",
            "172.28.", "172.29.", "172.30.", "172.31.",
            "192.168.",
            "169.254."    // 云元数据地址
    );

    /** 禁止的域名（含后缀匹配） */
    private static final Set<String> BLOCKED_HOST_SUFFIXES = Set.of(
            "localhost",
            ".local",
            ".internal"
    );

    @Tool(description = "抓取网页内容，返回清洗后的文本摘要（不含HTML标签），用于获取院校招生章程、专业介绍等详细信息")
    public String scrapeWebPage(@ToolParam(description = "要抓取的网页URL") String url) {
        // ★ 安全校验
        String validateError = validateUrl(url);
        if (validateError != null) {
            return validateError;
        }

        try {
            Document document = Jsoup.connect(url)
                    .timeout(8000)
                    .maxBodySize(1024 * 1024)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .followRedirects(true)
                    .get();
            // 只提取 body 中的纯文本，去掉所有 HTML 标签和脚本
            String text = document.body().text();
            // 合并多余空白
            text = text.replaceAll("\\s+", " ").trim();
            // 截断，避免 token 爆炸
            if (text.length() > MAX_TEXT_LENGTH) {
                text = text.substring(0, MAX_TEXT_LENGTH) + "...（内容已截断）";
            }
            return "网页标题：" + document.title() + "\n网页内容摘要：" + text;
        } catch (Exception e) {
            return "网页抓取失败：" + e.getMessage();
        }
    }

    /**
     * 校验 URL 安全性，防止 SSRF 攻击。
     * @return null 表示合法，非 null 为错误描述
     */
    private String validateUrl(String url) {
        if (url == null || url.isBlank()) {
            return "错误：URL 不能为空";
        }

        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException e) {
            return "错误：URL 格式不合法";
        }

        // 1. 只允许 http/https 协议
        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            return "错误：仅支持 http/https 协议的 URL";
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            return "错误：URL 缺少主机名";
        }

        // 2. 禁止访问内网域名
        String hostLower = host.toLowerCase();
        for (String suffix : BLOCKED_HOST_SUFFIXES) {
            if (hostLower.equals(suffix) || hostLower.endsWith(suffix)) {
                return "错误：禁止访问内部地址";
            }
        }

        // 3. DNS 解析并检查是否为内网 IP
        try {
            InetAddress addr = InetAddress.getByName(host);
            String ip = addr.getHostAddress();
            for (String prefix : BLOCKED_IP_PREFIXES) {
                if (ip.startsWith(prefix)) {
                    return "错误：禁止访问内网地址（" + ip + "）";
                }
            }
            // 禁止 IPv6 回环地址
            if (ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1")) {
                return "错误：禁止访问内部地址";
            }
        } catch (Exception e) {
            return "错误：无法解析域名（" + e.getMessage() + "）";
        }

        return null; // 校验通过
    }
}
