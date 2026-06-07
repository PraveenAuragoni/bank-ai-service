package com.bank.ai.controller;

import com.bank.ai.model.RagRequest;
import com.bank.ai.model.RagResponse;
import com.bank.ai.service.DocumentIngestionService;
import com.bank.ai.service.RagQueryService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
@Slf4j
public class RagController {

    private final RagQueryService ragQueryService;
    private final DocumentIngestionService ingestionService;

    public RagController(RagQueryService ragQueryService, DocumentIngestionService ingestionService) {
        this.ragQueryService = ragQueryService;
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ask")
    public ResponseEntity<RagResponse> ask(@Valid @RequestBody RagRequest request) {
        log.info("POST /api/rag/ask | question='{}'", request.getQuestion());

        RagQueryService.RagAnswer result = ragQueryService.answer(request.getQuestion());

        RagResponse response = RagResponse.builder()
                .question(result.getQuestion())
                .answer(result.getAnswer())
                .sources(result.getSources())
                .confidence(result.getConfidence())
                .processingTimeMs(result.getProcessingTimeMs())
                .build();

        log.info("RAG response sent | confidence={} | time={}ms",
                response.getConfidence(), response.getProcessingTimeMs());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadPdf(@RequestParam("file") MultipartFile file) {
        log.info("PDF upload: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }
        if (!file.getOriginalFilename().endsWith("pdf")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Only PDF files allowed"));
        }
        try {
            DocumentIngestionService.IngestionResult result = ingestionService.ingest(file);
            log.info("Upload complete: {} | chunks={}", result.fileName(), result.chunksStored());

            return ResponseEntity.ok(Map.of(
                    "message", result.fileName() + " uploaded and indexed",
                    "filename", result.fileName(),
                    "pagesProcessed", result.pagesProcessed(),
                    "chunksStored", result.chunksStored(),
                    "processingMs", result.processingTimeMs()
            ));

        } catch (IOException e) {
            log.error("PDF upload failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status",  "healthy",
                "service", "RAG Query Service",
                "version", "1.0"
        ));
    }
}

