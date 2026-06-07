package com.bank.ai.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentChunk {
    private String id;
    private String content;
    private String filename;
    private String docType;
    private int    pageNumber;
    private int    chunkIndex;

}
