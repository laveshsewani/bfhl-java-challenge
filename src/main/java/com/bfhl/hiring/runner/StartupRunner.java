package com.bfhl.hiring.runner;

import com.bfhl.hiring.service.HiringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class StartupRunner implements CommandLineRunner {

    private final HiringService hiringService;

    @Override
    public void run(String... args) throws Exception {
        log.info("Application started. Triggering the BFHL Hiring Challenge process...");
        hiringService.processChallenge();
        log.info("Process completed. The application will stay alive to handle health checks.");
    }
}
