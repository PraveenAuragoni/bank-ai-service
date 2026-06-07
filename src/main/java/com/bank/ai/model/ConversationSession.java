package com.bank.ai.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ConversationSession {
    private String              sessionId;
    private List<MessageRecord> messages   = new ArrayList<>();
    private LocalDateTime       createdAt  = LocalDateTime.now();
    private LocalDateTime       lastActive = LocalDateTime.now();
    private int                 totalTokensUsed;
    @Data
    public static class MessageRecord {
        private String role;     // "user" or "assistant"
        private String content;
        private LocalDateTime timestamp = LocalDateTime.now();
    }
}
