package com.bank.ai.service;
// service/ConversationService.java

import com.bank.ai.model.ConversationSession;
import com.bank.ai.model.ConversationSession.MessageRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationService.class);

    private final Map<String, ConversationSession> sessions = new ConcurrentHashMap<>();

    private final AnthropicChatModel chatModel;

    private static final String SYSTEM_PROMPT = """
            You are a professional banking assistant for Singapore National Bank.
            You remember the entire conversation context.
            Only answer banking and finance related questions.
            Be concise, accurate, and professional.
            Always refer back to earlier context when relevant.
            """;

    public ConversationService(AnthropicChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String chat(String sessionId, String userMessage) {
        log.info("Chat | sessionId={} | message='{}'", sessionId, userMessage);
        ConversationSession session = sessions.computeIfAbsent(sessionId, id -> {
            ConversationSession s = new ConversationSession();
            s.setSessionId(id);
            log.info("New session created: {}", id);
            return s;
        });
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));

        for (MessageRecord record : session.getMessages()) {
            if ("user".equals(record.getRole())) {
                messages.add(new UserMessage(record.getContent()));
            } else {
                messages.add(new AssistantMessage(record.getContent()));
            }
        }
        messages.add(new UserMessage(userMessage));

        long start = System.currentTimeMillis();
        Prompt prompt = new Prompt(messages);
        var result = chatModel.call(prompt);
        String reply = result.getResult().getOutput().getText();
        long elapsed = System.currentTimeMillis() - start;

        MessageRecord userRecord = new MessageRecord();
        userRecord.setRole("user");
        userRecord.setContent(userMessage);
        session.getMessages().add(userRecord);

        MessageRecord assistantRecord = new MessageRecord();
        assistantRecord.setRole("assistant");
        assistantRecord.setContent(reply);
        session.getMessages().add(assistantRecord);

        session.setLastActive(LocalDateTime.now());

        log.info("Reply generated | sessionId={} | messages={} | time={}ms",
                sessionId, session.getMessages().size(), elapsed);

        return reply;
    }


    public ConversationSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
        log.info("Session cleared: {}", sessionId);
    }

    public Map<String, Object> getStats() {
        return Map.of(
                "activeSessions", sessions.size(),
                "sessionIds", sessions.keySet()
        );
    }
}