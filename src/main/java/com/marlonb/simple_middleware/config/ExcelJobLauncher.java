package com.marlonb.simple_middleware.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ExcelJobLauncher implements CommandLineRunner {

    private final JobLauncher jobLauncher; // ✅ injected correctly
    private final Job simpleEtlJob;

    @Override
    public void run(String... args) throws Exception {

        JobParameters jobParameters =
                new JobParametersBuilder().addLong("startTime", System.currentTimeMillis())
                                          .toJobParameters();

        JobExecution execution = jobLauncher.run(simpleEtlJob, jobParameters);
        log.info("Job Exit Status: {}", execution.getStatus());
    }
}
