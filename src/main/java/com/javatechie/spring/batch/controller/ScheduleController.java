package com.javatechie.spring.batch.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javatechie.spring.batch.service.QuartzScheduleService;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    
    @Autowired
    private QuartzScheduleService quartzScheduleService;
    
    /**
     * 手動更新排程時間
     */
    @PostMapping("/update")
    public ResponseEntity<String> updateSchedule() {
        boolean success = quartzScheduleService.updateScheduleTime("demoBatch");
        if (success) {
            return ResponseEntity.ok("排程時間已成功更新");
        } else {
            return ResponseEntity.badRequest().body("更新排程時間失敗");
        }
    }
    
    /**
     * 獲取當前排程狀態
     */
    @PostMapping("/status")
    public ResponseEntity<String> getScheduleStatus() {
        String status = quartzScheduleService.getCurrentScheduleTime();
        return ResponseEntity.ok("當前排程狀態：" + status);
    }
    
    /**
     * 手動執行排程作業
     */
    @GetMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeScheduleManually() {
        Map<String, Object> result = quartzScheduleService.executeJobManually();

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}