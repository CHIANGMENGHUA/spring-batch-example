package com.javatechie.spring.batch.service;

import java.sql.Time;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.javatechie.spring.batch.entity.QuartzSchedule;
import com.javatechie.spring.batch.repository.QuartzScheduleRepository;

@Service
public class ScheduleMonitorService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleMonitorService.class);
    
    @Autowired
    private QuartzScheduleRepository quartzScheduleRepository;
    
    @Autowired
    private QuartzScheduleService quartzScheduleService;
    
    private final AtomicReference<Time> lastKnownTime = new AtomicReference<>();
    
    /**
     * 每1分鐘檢查一次資料庫中的排程時間是否有變化
     */
    @Scheduled(fixedRate = 60000) // 每1分鐘執行一次
    public void monitorScheduleChanges() {
        try {
            Optional<QuartzSchedule> scheduleOpt = quartzScheduleRepository.findByQuartzScheduleName("demoBatch");
            
            if (scheduleOpt.isPresent()) {
                Time currentTime = scheduleOpt.get().getQuartzScheduleTime();
                Time previousTime = lastKnownTime.get();
                
                // 如果是第一次執行或時間有變化
                if (previousTime == null || !currentTime.equals(previousTime)) {
                    logger.info("檢測到排程時間變化：從 {} 變更為 {}", previousTime, currentTime);
                    
                    // 更新排程
                    boolean success = quartzScheduleService.updateScheduleTime("demoBatch");
                    if (success) {
                        lastKnownTime.set(currentTime);
                        logger.info("排程時間已自動更新");
                    } else {
                        logger.error("自動更新排程時間失敗");
                    }
                }
            } else {
                logger.warn("找不到名為 'demoBatch' 的排程配置");
            }
        } catch (Exception e) {
            logger.error("監控排程變化時發生錯誤", e);
        }
    }
}