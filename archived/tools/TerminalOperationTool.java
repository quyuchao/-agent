package com.qyc.qaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Set;

/**
 * 终端操作工具（仅允许安全的白名单命令）
 */
public class TerminalOperationTool {

    // 白名单：仅允许这些安全命令
    private static final Set<String> ALLOWED_COMMANDS = Set.of(
            "dir", "echo", "date", "time", "ver", "whoami", "hostname",
            "python --version", "python3 --version", "java --version",
            "pip list", "pip show", "systeminfo"
    );

    @Tool(description = "Execute a safe command in the terminal (whitelist only)")
    public String executeTerminalCommand(@ToolParam(description = "Command to execute") String command) {
        if (command == null || command.trim().isEmpty()) {
            return "Error: Command cannot be empty";
        }
        String trimmedCommand = command.trim().toLowerCase();
        if (!ALLOWED_COMMANDS.contains(trimmedCommand)) {
            return "Error: Command '" + command + "' is not in the allowed whitelist. "
                    + "Allowed commands: " + String.join(", ", ALLOWED_COMMANDS);
        }
        StringBuilder output = new StringBuilder();
        try {
            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", trimmedCommand);
            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                output.append("Command failed with exit code: ").append(exitCode);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            output.append("Error executing command: ").append(e.getMessage());
        }
        return output.toString();
    }
}
