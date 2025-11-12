package dev.fusionize;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class Config {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, List<McpSyncClient> mcpClients) {
        // Create tool callback provider from MCP clients
        SyncMcpToolCallbackProvider toolProvider = new SyncMcpToolCallbackProvider(mcpClients);

        // Log available tools
        System.out.println("=== MCP Tools Registered ===");
        Arrays.stream(toolProvider.getToolCallbacks())
                .forEach(tool -> System.out.println("- " + tool.getToolDefinition().name() + ": " + tool.getToolDefinition().description()));
        System.out.println("============================");

        return builder
                .defaultToolCallbacks(toolProvider)
                .build();
    }
}
