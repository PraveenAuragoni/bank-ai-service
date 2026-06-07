package com.bank.ai.controller;

import com.bank.ai.model.LoanAnalysis;
import com.bank.ai.model.LoanRequest;
import com.bank.ai.service.LoanService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/loan")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanAnalysis> loanAnalyze(@Valid @RequestBody LoanRequest request) {
        log.info("POST /api/loan/analyze");
        LoanAnalysis loanAnalysis = loanService.analyzeLoan(request);
        return ResponseEntity.ok(loanAnalysis);
    }
}
