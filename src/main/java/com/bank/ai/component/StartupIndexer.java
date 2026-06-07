package com.bank.ai.component;

import com.bank.ai.service.DocumentIngestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StartupIndexer implements ApplicationRunner {
    private final DocumentIngestionService ingestionService;
    private final JdbcTemplate  jdbcTemplate;

    public StartupIndexer(DocumentIngestionService ingestionService, JdbcTemplate jdbcTemplate) {
        this.ingestionService = ingestionService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
       Long count= jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vector_store", Long.class);
        if(count>0){
            log.info("Vector store already has {} rows, skipping ingestion", count);
            return;
        }
        log.info("Startup indexer running...");
        ingestionService.ingestFolder();
        log.info("Startup indexer complete");
    }
}
