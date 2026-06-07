package com.bank.ai.service;

import com.bank.ai.util.PdfTextExtractor;
import com.bank.ai.util.TextChunker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DocumentIngestionService {

    private static final String UPLOAD_DIR = "bank_docs";

    private final VectorStore vectorStore;
    private final PdfTextExtractor pdfExtractor;
    private final TextChunker textChunker;

    public DocumentIngestionService(
            VectorStore vectorStore,
            PdfTextExtractor pdfExtractor,
            TextChunker textChunker) {
        this.vectorStore = vectorStore;
        this.pdfExtractor = pdfExtractor;
        this.textChunker = textChunker;
    }


    public IngestionResult ingest(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        String docType = filename.replace(".pdf", "").toLowerCase().replace(" ", "_");

        log.info("Ingesting PDF: {} | docType={}", filename, docType);
        long start = System.currentTimeMillis();

        // Save to disk
        Path uploadPath = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadPath);
        Path savedPath = uploadPath.resolve(filename);
        file.transferTo(savedPath);
        log.debug("PDF saved to: {}", savedPath);

        // Extract pages
        List<PdfTextExtractor.PageContent> pages = pdfExtractor.extractPages(
                Files.newInputStream(savedPath)
        );

        // Split into chunks and create Document objects
        List<Document> documents = new ArrayList<>();
        int totalChunks = 0;

        for (PdfTextExtractor.PageContent page : pages) {
            List<TextChunker.Chunk> chunks = textChunker.chunk(page.text());

            for (TextChunker.Chunk chunk : chunks) {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("filename", filename);
                metadata.put("doc_type", docType);
                metadata.put("page", page.pageNumber());
                metadata.put("chunk_index", chunk.chunkIndex());

                Document doc = new Document(chunk.text(), metadata);
                documents.add(doc);
                totalChunks++;
            }
        }

        // Store all chunks in PGVector
        // Spring AI handles embedding automatically
        vectorStore.add(documents);

        long elapsed = System.currentTimeMillis() - start;
        log.info("Ingestion complete: {} | pages={} | chunks={} | time={}ms",
                filename, pages.size(), totalChunks, elapsed);

        return new IngestionResult(filename, pages.size(), totalChunks, elapsed);
    }


    // ── Ingest all PDFs in bank_docs folder on startup ────
    public void ingestFolder() {
        Path folder = Paths.get(UPLOAD_DIR);
        if (!Files.exists(folder)) {
            log.warn("bank_docs/ folder not found — skipping startup ingestion");
            return;
        }

        try {
            List<Path> pdfs = Files.list(folder)
                    .filter(p -> p.toString().endsWith(".pdf"))
                    .toList();

            log.info("Found {} PDFs in bank_docs/", pdfs.size());

            for (Path pdf : pdfs) {
                try {
                    String filename = pdf.getFileName().toString();
                    String docType = filename.replace(".pdf", "")
                            .toLowerCase()
                            .replace(" ", "_");

                    List<PdfTextExtractor.PageContent> pages = pdfExtractor.extractPages(
                            Files.newInputStream(pdf)
                    );

                    List<Document> documents = new ArrayList<>();
                    for (PdfTextExtractor.PageContent page : pages) {
                        List<TextChunker.Chunk> chunks = textChunker.chunk(page.text());
                        for (TextChunker.Chunk chunk : chunks) {
                            Map<String, Object> metadata = new HashMap<>();
                            metadata.put("filename", filename);
                            metadata.put("doc_type", docType);
                            metadata.put("page", page.pageNumber());
                            documents.add(new Document(chunk.text(), metadata));
                        }
                    }

                    vectorStore.add(documents);
                    log.info("Startup indexed: {} ({} chunks)", filename, documents.size());

                } catch (Exception e) {
                    log.error("Failed to index: {} | error={}", pdf.getFileName(), e.getMessage());
                }
            }

        } catch (IOException e) {
            log.error("Failed to scan bank_docs/ folder: {}", e.getMessage());
        }
    }


    public record IngestionResult(String fileName, int pagesProcessed, int chunksStored, long processingTimeMs) {

    }
}
