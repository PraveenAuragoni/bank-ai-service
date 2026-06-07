package com.bank.ai.service;

import com.bank.ai.model.LoanAnalysis;
import com.bank.ai.model.LoanRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoanService {
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public LoanService(ChatClient chatClient, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
    }

    public LoanAnalysis analyzeLoan(LoanRequest request) {
        log.info("Analyzing loan | salary={} | creditScore={} | amount={}",
                request.getMonthlySalary(),
                request.getCreditScore(),
                request.getLoanAmount()
        );
        String prompt = buildLoanPrompt(request);
        String rawJson = chatClient
                .prompt()
                .system("You are a banking credit analyst. Return ONLY valid JSON. No markdown, no explanation.")
                .user(prompt)
                .call()
                .content();

        log.debug("Raw LLM response: {}", rawJson);

        assert rawJson != null;
        String cleanJson = rawJson.replace("```json", "").replace("```", "").trim();
        LoanAnalysis loanAnalysis;
        try {
            loanAnalysis = objectMapper.readValue(cleanJson, LoanAnalysis.class);
            log.info("Loan analysis complete | eligible={} | risk={}",
                    loanAnalysis.isEligible(), loanAnalysis.getRiskLevel());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return loanAnalysis;
    }

    private String buildLoanPrompt(LoanRequest req) {
        return String.format("""
                        Analyze this loan application and return ONLY valid JSON.
                        
                        Customer details:
                        - Monthly Salary: INR %.0f
                        - Credit Score: %d
                        - Requested Loan: INR %.0f
                        - Tenure: %d years
                        
                        Return EXACTLY this JSON structure:
                        {
                            "eligible": true or false,
                            "riskLevel": "LOW" or "MEDIUM" or "HIGH",
                            "maxEligibleAmount": number,
                            "estimatedEmi": number,
                            "reason": "one sentence explanation",
                            "requiredDocuments": ["doc1", "doc2", "doc3"]
                        }
                        """,
                req.getMonthlySalary(),
                req.getCreditScore(),
                req.getLoanAmount(),
                req.getTenureYears()
        );
    }
}
