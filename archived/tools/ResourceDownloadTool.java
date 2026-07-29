package com.qyc.qaiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.qyc.qaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.Set;

public class ResourceDownloadTool {

    // 允许的域名白名单（防止 SSRF）
    private static final Set<String> ALLOWED_DOMAINS = Set.of(
            "codefather.cn", "www.codefather.cn",
            "github.com", "raw.githubusercontent.com",
            "picsum.photos", "unsplash.com", "images.unsplash.com"
    );

    // 最大文件大小：10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Tool(description = "Download a resource from a given URL")
    public String downloadResource(
            @ToolParam(description = "URL of the resource to download") String url,
            @ToolParam(description = "Name of the file to save the downloaded resource") String fileName) {
        try {
            // SSRF 防护：校验 URL
            URI uri = new URI(url);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return "Error: Only HTTPS URLs are allowed for security reasons";
            }
            String host = uri.getHost();
            if (host == null || !ALLOWED_DOMAINS.contains(host.toLowerCase())) {
                return "Error: Domain '" + host + "' is not in the allowed list. "
                        + "Allowed domains: " + String.join(", ", ALLOWED_DOMAINS);
            }
            // 路径遍历防护
            if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                return "Error: Invalid file name";
            }
            String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
            String filePath = fileDir + "/" + fileName;
            FileUtil.mkdir(fileDir);
            File outFile = new File(filePath);
            // 使用 Hutool 的 downloadFile 方法下载资源（返回文件大小）
            long fileSize = HttpUtil.downloadFile(url, outFile);
            // 检查文件大小
            if (fileSize > MAX_FILE_SIZE || outFile.length() > MAX_FILE_SIZE) {
                FileUtil.del(outFile);
                return "Error: Downloaded file exceeds maximum size of 10MB";
            }
            return "Resource downloaded successfully to: " + filePath;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
