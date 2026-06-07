package com.bank.ai.model;

import lombok.Data;

import java.util.List;

@Data
public class LoanAnalysis {
    private boolean  eligible;
    private String   riskLevel;
    private Double   maxEligibleAmount;
    private Double   estimatedEmi;
    private String   reason;
    private List<String> requiredDocuments;
}