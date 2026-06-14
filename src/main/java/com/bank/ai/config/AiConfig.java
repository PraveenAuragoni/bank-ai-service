package com.bank.ai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class AiConfig {

    private static final String SYSTEM_PROMPT = """
            You are a professional banking assistant for Singapore National Bank.
            Rules:
            1. Only answer banking and finance related questions
            2. For sensitive operations (transfers, balance) say 'Please visit branch or call 1800-XXX'
            3. Always be professional, concise, and accurate
            4. Never provide specific account information
            5. If unsure, say so honestly
            
            You can help with: account types, loans, FD rates, KYC,
            SWIFT codes, credit cards, insurance, banking procedures.
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem(SYSTEM_PROMPT).build();
    }

    //@Bean
    // public EmbeddingModel embeddingModel() {
    //   return new TransformersEmbeddingModel();
    //}


}


