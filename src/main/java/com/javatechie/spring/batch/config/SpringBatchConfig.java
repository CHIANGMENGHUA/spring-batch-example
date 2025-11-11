package com.javatechie.spring.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.javatechie.spring.batch.service.BankTransactionService;
import com.javatechie.spring.batch.service.ShopTransactionService;

@Configuration
public class SpringBatchConfig {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;

    @Autowired
    private BankTransactionService bankTransactionService;

    @Autowired
    private ShopTransactionService shopTransactionService;

    @Bean
    public Job runJob() {
        return new JobBuilder("calculateStats", jobRepository)
                .start(step1())
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor asyncTaskExecutor = new SimpleAsyncTaskExecutor();
        asyncTaskExecutor.setConcurrencyLimit(10);
        return asyncTaskExecutor;
    }

    /* Unified Step */
    // https://docs.spring.io/spring-batch/reference/step/tasklet.html
    @Bean
    public Step step1() {
        return new StepBuilder("unified-stats-step-1", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    bankTransactionService.processBankTransactions();
                    shopTransactionService.processShopTransactions();
                    return RepeatStatus.FINISHED;
                }, platformTransactionManager)
                .build();
    }
}
