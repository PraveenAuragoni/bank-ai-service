package com.bank.ai.model;

import jakarta.validation.constraints.Size;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
@Data
public class ChatRequest {

    @NotBlank(message="question cannot be empty")
    @Size(max = 2000, message = "message size is too long")
    private String question;

    private String sessionId;



}
