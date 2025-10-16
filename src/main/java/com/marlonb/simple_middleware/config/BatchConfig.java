package com.marlonb.simple_middleware.config;

import com.marlonb.simple_middleware.elements.ExcelItemProcessor;
import com.marlonb.simple_middleware.elements.ExcelItemReader;
import com.marlonb.simple_middleware.elements.ExcelItemWriter;
import com.marlonb.simple_middleware.model.ProcessedData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Objects;

@Configuration
@EnableBatchProcessing
@Slf4j
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ExcelItemProcessor excelProcessor;
    private final ExcelItemWriter excelWriter;

    @Value("${etl.file.path:src/main/resources/Marketshared.xlsx}")
    private String excelFilePath;

    public BatchConfig(JobRepository jobRepository,
                       PlatformTransactionManager transactionManager,
                       ExcelItemProcessor excelProcessor,
                       ExcelItemWriter excelWriter) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.excelProcessor = excelProcessor;
        this.excelWriter = excelWriter;
    }

    // Initializing Step
    @Bean
    public Step simpleEtlStep() {

        // Initializing Step: Read → Process → Write
        return new StepBuilder("simpleEtlStep", jobRepository)
                .<ProcessedData, ProcessedData>chunk(10, transactionManager)
                .reader(excelReader())
                .processor(excelProcessor)
                .writer(excelWriter)
                .build();
    }

    // Initializing Job
    @Bean
    public Job simpleEtlJob() {

        // Initialize Job: Execute Step(Start)
        return new JobBuilder("simpleEtlJob", jobRepository)
                .start(simpleEtlStep())
                .listener(jobExecutionListener())
                .build();
    }

    @Bean
    public ExcelItemReader excelReader () {
        return new ExcelItemReader(excelFilePath);
    }


    @Bean
    public JobExecutionListener jobExecutionListener () {

        // Execute display message to inform
        return new JobExecutionListener() {
            @Override
            public void beforeJob(JobExecution jobExecution) {
                log.info("=== JOB HAS STARTED ===");
            }

            @Override
            public void afterJob(JobExecution jobExecution) {
                log.info("=== JOB HAS COMPLETED ===");
                log.info("Status: {}", jobExecution.getStatus());
                log.info("Duration: {} ms", Objects.requireNonNull(jobExecution.getEndTime()).getMinute() -
                                                                   jobExecution.getEndTime().getMinute());
            }
        };
    }
}
