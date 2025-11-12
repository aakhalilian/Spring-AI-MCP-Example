package dev.fusionize;

import org.springframework.web.bind.annotation.*;

import java.util.List;

record ChatRequest(String message) {}
record ChatResponse(String response, boolean success) {}
record ToolsResponse(List<String> tools, int count) {}

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chat")
    public ChatResponse chat(@RequestParam String message) {
        try {
            String response = chatService.chat(message);
            return new ChatResponse(response, true);
        } catch (Exception e) {
            e.printStackTrace();
            return new ChatResponse("Error: " + e.getMessage(), false);
        }
    }

    @GetMapping("/tools")
    public ToolsResponse getTools() {
        List<String> tools = chatService.getAvailableTools();
        return new ToolsResponse(tools, tools.size());
    }
}
