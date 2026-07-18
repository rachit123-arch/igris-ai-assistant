package com.igris;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class IgrisController {

    private final CommandParser brain = new CommandParser();
    private final ActionExecutor executor = new ActionExecutor();
    private final OllamaBrain ollamaBrain = new OllamaBrain();

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/api/command")
    public Map<String, String> handleCommand(@RequestBody Map<String, String> body) {
        try {
            String userText = body.get("text");
            String intent = brain.parse(userText);
            String response = intent.equals("UNKNOWN")
                    ? ollamaBrain.askOllama(userText)
                    : executor.execute(intent, userText);
            return Map.of("response", response);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("response", "Error: " + e.getMessage());
        }
    }
}