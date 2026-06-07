package com.bank.ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RagRequest {

    @NotBlank(message = "Question cannot be empty")
    @Size(max = 2000, message = "Question too long. Max 2000 characters.")
    private String question;
}