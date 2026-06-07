package com.bank.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class BankAiServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankAiServiceApplication.class, args);

    }

}
