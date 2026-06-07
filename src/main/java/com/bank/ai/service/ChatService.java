package com.bank.ai.service;

import com.bank.ai.model.ChatRequest;
import com.bank.ai.model.ChatResponse;
import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private ChatClient chatClient;


    public ChatService(ChatClient chatClient, ResilientChatService resilientChatService) {
        this.chatClient = chatClient;
    }

    public ChatResponse answer(ChatRequest request) {
        log.info("Processing question {}", request.getQuestion());
        long start = System.currentTimeMillis();
        String answer = chatClient.prompt().user(request.getQuestion()).call().content();
        long elapsed = System.currentTimeMillis() - start;
        log.info("answer generated | time={}ms", elapsed);
        return ChatResponse.builder().
                question(request.getQuestion()).
                sessionId(request.getSessionId()).
                answer(answer).
                processingTime(elapsed)
                .build();
    }

}
