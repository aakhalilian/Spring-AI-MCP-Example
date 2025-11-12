package dev.fusionize;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class Controller {
    private final ToolCallbackProvider toolCallbackProvider;

    public Controller(ToolCallbackProvider toolCallbackProvider) {
        this.toolCallbackProvider = toolCallbackProvider;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        int toolCount = toolCallbackProvider.getToolCallbacks().length;
        List<String> toolNames = java.util.Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .map(tc -> tc.getToolDefinition().name())
                .toList();

        return Map.of(
                "status", "UP",
                "service", "MCP Weather Server",
                "version", "1.0.0",
                "toolCount", toolCount,
                "availableTools", toolNames
        );
    }
}
