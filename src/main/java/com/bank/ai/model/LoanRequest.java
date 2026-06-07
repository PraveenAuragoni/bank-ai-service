package com.bank.ai.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class LoanRequest {
    @NotNull
    @Min(value =1 ,message = "salary must be positive")
    private Double monthlySalary;
     @Min(300)@Max(value = 900)
    private Integer creditScore;

    @NotNull
    @Min(1)
    private Double loanAmount;

    @NotNull
    @Min(1) @Max(30)
    private Integer tenureYears;

}
