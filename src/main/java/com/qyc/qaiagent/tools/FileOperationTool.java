package com.qyc.qaiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.qyc.qaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;
import java.io.IOException;

public class FileOperationTool {

    private final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";

    /**
     * 校验文件名安全性，防止路径遍历攻击
     */
    private String safeFilePath(String fileName) throws IOException {
        if (fileName == null || fileName.isEmpty()) {
            throw new IOException("File name cannot be empty");
        }
        // 拒绝包含路径分隔符和上级目录的文件名
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            throw new IOException("Invalid file name: " + fileName);
        }
        // 构建并规范化路径
        String filePath = new File(FILE_DIR, fileName).getCanonicalPath();
        String basePath = new File(FILE_DIR).getCanonicalPath();
        // 确保最终路径在允许的目录内
        if (!filePath.startsWith(basePath + File.separator) && !filePath.equals(basePath)) {
            throw new IOException("Access denied: path traversal detected");
        }
        return filePath;
    }

    @Tool(description = "Read file from a file")
    public String readFile(@ToolParam(description = "Name of a file to read") String fileName) {
        try {
            String filePath = safeFilePath(fileName);
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "File not found: " + e.getMessage();
        }
    }

    @Tool(description = "Write content to a file")
    public String writeFile(@ToolParam(description = "Name of a file to write") String fileName,
                            @ToolParam(description = "Content to write to the file") String content) {
        try {
            String filePath = safeFilePath(fileName);
            FileUtil.mkdir(FILE_DIR);
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully";
        } catch (Exception e) {
            return "Failed to write file: " + e.getMessage();
        }
    }
}
