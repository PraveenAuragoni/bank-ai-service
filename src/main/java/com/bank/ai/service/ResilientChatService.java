package com.bank.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class ResilientChatService {


    private static final Logger log = LoggerFactory.getLogger(ResilientChatService.class);
    private final ChatClient chatClient;

    public ResilientChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    @Retryable(
            retryFor  = { Exception.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String askWithRetry(String question) {
        log.info("Calling LLM: {}", question);

        if(question.length()>5){
            throw new RuntimeException("error while calling ai LLM");
        }
        return chatClient
                .prompt()
                .user(question)
                .call()
                .content();
    }

    @Recover
    public String recover(Exception ex, String question) {
        log.error("All retries failed for question: {} | error: {}", question, ex.getMessage());
        return "I'm sorry, our AI service is temporarily unavailable. " +
                "Please call 1800-XXX-XXXX for assistance.";
    }
}
