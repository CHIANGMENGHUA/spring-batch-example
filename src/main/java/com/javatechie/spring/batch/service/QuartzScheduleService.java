package com.javatechie.spring.batch.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.javatechie.spring.batch.entity.QuartzSchedule;
import com.javatechie.spring.batch.repository.QuartzScheduleRepository;

@Service
public class QuartzScheduleService {
    
    private static final Logger logger = LoggerFactory.getLogger(QuartzScheduleService.class);
    
    @Autowired
    private QuartzScheduleRepository quartzScheduleRepository;
    
    @Autowired
    private Scheduler scheduler;
    
    private static final String JOB_NAME = "batchJob";
    private static final String JOB_GROUP = "batchGroup";
    private static final String TRIGGER_NAME = "batchJobTrigger";
    private static final String TRIGGER_GROUP = "batchGroup";
    
    /**
     * 更新排程時間
     * @param quartzScheduleName 排程名稱
     * @return 是否更新成功
     */
    public boolean updateScheduleTime(String quartzScheduleName) {
        try {
            // 從資料庫獲取新的時間配置
            Optional<QuartzSchedule> scheduleOpt = quartzScheduleRepository.findByQuartzScheduleName(quartzScheduleName);
            
            if (scheduleOpt.isPresent()) {
                String newCronExpression = convertTimeToCron(scheduleOpt.get().getQuartzScheduleTime());
                
                // 更新 Trigger
                return rescheduleJob(newCronExpression);
            } else {
                logger.warn("找不到排程配置：{}", quartzScheduleName);
                return false;
            }
        } catch (SchedulerException e) {
            logger.error("更新排程時間時發生錯誤", e);
            return false;
        }
    }
    
    /**
     * 重新排程作業
     */
    private boolean rescheduleJob(String newCronExpression) throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        JobKey jobKey = JobKey.jobKey(JOB_NAME, JOB_GROUP);
        
        // 建立新的 Trigger
        Trigger newTrigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKey)
                .forJob(jobKey)
                .withDescription("動態更新的批次作業觸發器")
                .withSchedule(CronScheduleBuilder.cronSchedule(newCronExpression))
                .build();
        
        // 重新排程
        scheduler.rescheduleJob(triggerKey, newTrigger);
        
        logger.info("成功更新排程時間，新的 cron 表達式：{}", newCronExpression);
        return true;
    }
    
    /**
     * 將 Time 轉換為 cron 表達式
     */
    private String convertTimeToCron(Time time) {
        LocalTime localTime = time.toLocalTime();
        int hour = localTime.getHour();
        int minute = localTime.getMinute();
        return String.format("0 %d %d * * ?", minute, hour);
    }
    
    /**
     * 獲取當前排程時間
     */
    public String getCurrentScheduleTime() {
        try {
            TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
            Trigger trigger = scheduler.getTrigger(triggerKey);
            if (trigger != null) {
                return trigger.toString();
            }
        } catch (SchedulerException e) {
            logger.error("獲取當前排程時間時發生錯誤", e);
        }
        return "無法獲取排程時間";
    }
    
    /**
     * 手動執行排程作業
     * @return 執行結果詳細信息
     * @throws InterruptedException
     */
    public Map<String, Object> executeJobManually() {
        Map<String, Object> result = new HashMap<>();
        String executionTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String hostIp = getHostIpAddress();
        String hostName = getHostName();
        
        try {
            JobKey jobKey = JobKey.jobKey(JOB_NAME, JOB_GROUP);
            
            // 檢查作業是否存在
            if (!scheduler.checkExists(jobKey)) {
                logger.error("作業不存在：{}", jobKey);
                result.put("success", false);
                result.put("message", "作業不存在: " + jobKey);
                result.put("executionTime", executionTime);
                result.put("hostIp", hostIp);
                result.put("hostName", hostName);
                result.put("jobKey", jobKey.toString());
                return result;
            }
            
            // 手動觸發作業
            scheduler.triggerJob(jobKey);
            logger.info("手動執行排程作業成功：{}", jobKey);
            
            result.put("success", true);
            result.put("message", "手動執行排程作業成功");
            result.put("executionTime", executionTime);
            result.put("hostIp", hostIp);
            result.put("hostName", hostName);
            result.put("jobKey", jobKey.toString());
            result.put("jobName", JOB_NAME);
            result.put("jobGroup", JOB_GROUP);
            result.put("schedulerName", scheduler.getSchedulerName());
            result.put("schedulerInstanceId", scheduler.getSchedulerInstanceId());
            result.put("isClustered", scheduler.getMetaData().isJobStoreClustered());
            
            return result;
            
        } catch (SchedulerException e) {
            logger.error("手動執行排程作業時發生錯誤", e);
            result.put("success", false);
            result.put("message", "手動執行排程作業時發生錯誤: " + e.getMessage());
            result.put("executionTime", executionTime);
            result.put("hostIp", hostIp);
            result.put("hostName", hostName);
            result.put("error", e.getClass().getSimpleName());
            return result;
        }
    }
    
    /**
     * 獲取主機IP地址
     */
    private String getHostIpAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            logger.warn("無法獲取主機IP地址", e);
            return "unknown";
        }
    }
    
    /**
     * 獲取主機名稱
     */
    private String getHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            logger.warn("無法獲取主機名稱", e);
            return "unknown";
        }
    }
}