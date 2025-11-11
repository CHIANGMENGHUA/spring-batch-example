package com.javatechie.spring.batch.config;

import java.sql.Time;
import java.time.LocalTime;
import java.util.Optional;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

import com.javatechie.spring.batch.entity.QuartzSchedule;
import com.javatechie.spring.batch.repository.QuartzScheduleRepository;
import com.javatechie.spring.batch.scheduled.BatchJobQuartzJob;

@Configuration
public class QuartzConfig {

    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private QuartzScheduleRepository quartzScheduleRepository;
    
    @Bean
    public SpringBeanJobFactory springBeanJobFactory() {
        SpringBeanJobFactory jobFactory = new SpringBeanJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        return jobFactory;
    }

    @Bean
    public JobDetail batchJobDetail() throws InterruptedException {
        return JobBuilder.newJob(BatchJobQuartzJob.class)
                .withIdentity("batchJob", "batchGroup")
                .withDescription("Spring Batch Job execution via Quartz")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger batchJobTrigger() throws InterruptedException {
        // 從資料庫獲取時間配置
        String cronExpression = getCronExpressionFromDatabase();
        
        return TriggerBuilder.newTrigger()
                .forJob(batchJobDetail())
                .withIdentity("batchJobTrigger", "batchGroup")
                .withDescription("Trigger for batch job execution")
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }
    
    private String getCronExpressionFromDatabase() {
        Optional<QuartzSchedule> scheduleOpt = quartzScheduleRepository.findByQuartzScheduleName("demoBatch");
        
        if (scheduleOpt.isPresent()) {
            Time scheduleTime = scheduleOpt.get().getQuartzScheduleTime();
            LocalTime localTime = scheduleTime.toLocalTime();
            int hour = localTime.getHour();
            int minute = localTime.getMinute();
            // 生成 cron 表達式：秒 分 時 日 月 週
            return String.format("0 %d %d * * ?", minute, hour);
        } else {
            // 如果資料庫中沒有找到配置，使用預設值
            return "0 00 09 * * ?"; // 預設每天 09:00
        }
    }
}