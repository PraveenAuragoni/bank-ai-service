package com.bank.ai.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RagResponse {
    private String       question;
    private String       answer;
    private List<String> sources;
    private String       routedTo;
    private String       confidence;
    private long         processingTimeMs;
}
