package dev.fusionize;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final List<McpSyncClient> mcpClients;

    public ChatService(ChatClient chatClient, List<McpSyncClient> mcpClients) {
        this.chatClient = chatClient;
        this.mcpClients = mcpClients;
    }

    public String chat(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }

    public List<String> getAvailableTools() {
        return mcpClients.stream()
                .flatMap(client -> client.listTools().tools().stream())
                .map(tool -> tool.name() + ": " + tool.description())
                .collect(Collectors.toList());
    }

    public List<Map<String, String>> getServerInfo() {
        return mcpClients.stream()
                .map(client -> Map.of(
                        "name", client.getServerInfo().name(),
                        "version", client.getServerInfo().version()
                ))
                .collect(Collectors.toList());
    }
}
