package com.javatechie.spring.batch.scheduled;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BatchJobQuartzJob implements Job {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobQuartzJob.class);

    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private org.springframework.batch.core.Job runJob;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Starting scheduled batch job execution via Quartz");

        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .toJobParameters();
        
        try {
            JobExecution jobExecution = jobLauncher.run(runJob, jobParameters);
            
            logger.info("Bank statistics calculation job started successfully. " +
                    "Job ID: {} , Status: {}", 
                    jobExecution.getId(), 
                    jobExecution.getStatus());

        } catch (JobExecutionAlreadyRunningException e) {
            logger.warn("Job is already running. Please wait for completion.", e);
            throw new JobExecutionException("Job is already running", e);
        } catch (JobRestartException e) {
            logger.error("Job restart failed: {}", e.getMessage(), e);
            throw new JobExecutionException("Job restart failed", e);
        } catch (JobInstanceAlreadyCompleteException e) {
            logger.warn("Job instance already completed. Use different parameters to restart.", e);
            throw new JobExecutionException("Job instance already completed", e);
        } catch (JobParametersInvalidException e) {
            logger.error("Invalid job parameters: {}", e.getMessage(), e);
            throw new JobExecutionException("Invalid job parameters", e);
        } catch (Exception e) {
            logger.error("Unexpected error occurred: {}", e.getMessage(), e);
            throw new JobExecutionException("Unexpected error occurred", e);
        }
    }
}