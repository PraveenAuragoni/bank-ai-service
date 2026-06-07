package com.bank.ai.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {

    private static final int CHUNK_SIZE    = 500;   // characters
    private static final int CHUNK_OVERLAP = 50;    // characters

    public record Chunk(String text, int chunkIndex) {}

    public List<Chunk> chunk(String text) {
        List<Chunk> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) return chunks;

        // Split on double newline first (paragraph boundaries)
        String[] paragraphs = text.split("\n\n");
        StringBuilder current = new StringBuilder();
        int chunkIndex = 0;

        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) continue;

            // If adding this paragraph exceeds chunk size, save current and start new
            if (current.length() + paragraph.length() > CHUNK_SIZE && !current.isEmpty()) {
                chunks.add(new Chunk(current.toString().trim(), chunkIndex++));

                // Keep last CHUNK_OVERLAP chars for context continuity
                String overlap = current.length() > CHUNK_OVERLAP
                        ? current.substring(current.length() - CHUNK_OVERLAP)
                        : current.toString();
                current = new StringBuilder(overlap).append(" ");
            }

            current.append(paragraph).append("\n\n");
        }

        // Add remaining text
        if (!current.isEmpty()) {
            chunks.add(new Chunk(current.toString().trim(), chunkIndex));
        }
        return chunks;
    }
}