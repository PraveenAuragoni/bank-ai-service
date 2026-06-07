package com.bank.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagQueryService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagQueryService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    public RagAnswer answer(String question) {
        long start = System.currentTimeMillis();
        log.info("RAG query: '{}'", question);

        // Step 1: Semantic search across ALL documents
        List<Document> relevantDocs = searchDocuments(question, 4);
        log.info("Retrieved {} relevant chunks", relevantDocs.size());

        if (relevantDocs.isEmpty()) {
            log.warn("No relevant documents found for: {}", question);
            return RagAnswer.builder()
                    .question(question)
                    .answer("No relevant information found in the documents.")
                    .sources(List.of())
                    .confidence("low")
                    .processingTimeMs(System.currentTimeMillis() - start)
                    .build();
        }

        // Step 2: Build context
        String context = buildContext(relevantDocs);
        log.debug("Context built: {} chars", context.length());
        log.info("context is {}", context);

        // Step 3: Build prompt + call Claude
        String ragPrompt = buildRagPrompt(question, context);
        String answer = chatClient
                .prompt()
                .user(ragPrompt)
                .call()
                .content();

        // Step 4: Sources + confidence
        List<String> sources = extractSources(relevantDocs);
        String confidence = relevantDocs.size() >= 3 ? "high"
                : relevantDocs.size() > 1 ? "medium"
                  : "low";

        long elapsed = System.currentTimeMillis() - start;
        log.info("RAG answer ready | confidence={} | sources={} | time={}ms",
                confidence, sources.size(), elapsed);

        return RagAnswer.builder()
                .question(question)
                .answer(answer)
                .sources(sources)
                .confidence(confidence)
                .processingTimeMs(elapsed)
                .build();
    }

    // ── Plain semantic search, no filter ──────────────────
    private List<Document> searchDocuments(String query, int topK) {
        try {
            SearchRequest request = SearchRequest.builder()
                    .query(query)
                    .topK(topK)
                    .similarityThreshold(0.5)
                    .build();
            return vectorStore.similaritySearch(request);

        } catch (Exception e) {
            log.error("Vector search failed: {}", e.getMessage(), e);
            return List.of();
        }
    }

    // ── Build context from retrieved docs ─────────────────
    private String buildContext(List<Document> docs) {
        return docs.stream()
                .map(doc -> {
                    String filename = (String) doc.getMetadata()
                            .getOrDefault("filename", "unknown");
                    Object page = doc.getMetadata().getOrDefault("page", "?");
                    return String.format("[%s | Page %s]%n%s",
                            filename, page, doc.getFormattedContent());
                })
                .collect(Collectors.joining("\n\n"));
    }

    // ── Extract source references ──────────────────────────
    private List<String> extractSources(List<Document> docs) {
        return docs.stream()
                .map(doc -> {
                    String filename = (String) doc.getMetadata()
                            .getOrDefault("filename", "unknown");
                    Object page = doc.getMetadata().getOrDefault("page", "?");
                    return filename + " pg." + page;
                })
                .distinct()
                .toList();
    }

    // ── Build RAG prompt ──────────────────────────────────
    private String buildRagPrompt(String question, String context) {
        return String.format("""
                You are a helpful assistant.
                Answer the question using ONLY the context below.
                If the answer is not in the context, say: 'Not found in available documents.'
                Always mention the document name and page number you used.
                
                CONTEXT:
                %s
                
                QUESTION: %s
                
                ANSWER:
                """, context, question);
    }


    @lombok.Builder
    @lombok.Data
    public static class RagAnswer {
        private String question;
        private String answer;
        private List<String> sources;
        private String confidence;
        private long processingTimeMs;
    }

}
