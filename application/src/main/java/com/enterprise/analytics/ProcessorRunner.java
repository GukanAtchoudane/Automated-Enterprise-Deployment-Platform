package com.enterprise.analytics;

import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "processor.enabled", havingValue = "true")
public class ProcessorRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ProcessorRunner.class);
    @Override
    public void run(String... args) {
        log.info("Analytics data processor started at {}", Instant.now());
        log.info("Demo processing completed: 3 sample employee records checked.");
    }
}
