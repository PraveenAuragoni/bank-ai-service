package com.bank.ai.controller;

import com.bank.ai.model.ChatRequest;
import com.bank.ai.model.ChatResponse;
import com.bank.ai.service.ChatService;
import com.bank.ai.service.ResilientChatService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final ChatService chatService;
    private final ResilientChatService resilientChatService;
    private final EmbeddingModel embeddingModel;
    public ChatController(ChatService chatService, ResilientChatService resilientChatService,EmbeddingModel embeddingModel) {
        this.chatService = chatService;
        this.resilientChatService = resilientChatService;
        this.embeddingModel=embeddingModel;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> ask(@Valid @RequestBody ChatRequest chatRequest) {
        log.info("question received {}", chatRequest.getQuestion());
        ChatResponse response = chatService.answer(chatRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/retry")
    public ResponseEntity<String> retryChat(@RequestParam String question) {
       String reply=resilientChatService.askWithRetry(question);
       return ResponseEntity.ok(reply);
    }

    @GetMapping("/test-embed")
    public String testEmbed() {
        float[] vector = embeddingModel.embed("What is KYC?");
        return "Embedding size: " + vector.length;
    }

}


