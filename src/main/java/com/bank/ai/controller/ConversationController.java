package com.bank.ai.controller;

import com.bank.ai.model.ConversationSession;
import com.bank.ai.service.ConversationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("api/conversation")
@Slf4j
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startSession() {
        String sessionId = UUID.randomUUID().toString();
        log.info("New session started: {}", sessionId);

        return ResponseEntity.ok(Map.of("sessionId", sessionId,
                "message", "Session started. Send messages to /api/conversation/{sessionId}/chat"
        ));
    }

    @PostMapping("{sessionId}/chat")
    public ResponseEntity<Map<String, String>> chat(@PathVariable String sessionId, @RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message is required"));
        }
        String answer = conversationService.chat(sessionId, message);
        return ResponseEntity.ok(Map.of("sessionId", sessionId, "reply", answer));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ConversationSession> getSession(@PathVariable String sessionId) {
        ConversationSession session = conversationService.getSession(sessionId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> clearSession(@PathVariable String sessionId) {
        conversationService.clearSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(conversationService.getStats());
    }
}
