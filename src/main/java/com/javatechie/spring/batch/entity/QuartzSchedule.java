package com.javatechie.spring.batch.entity;

import java.sql.Time;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quartz_schedule")
public class QuartzSchedule {
    
    @Id
    @Column(name = "id")
    private Long id;
    
    @Column(name = "quartz_schedule_name")
    private String quartzScheduleName;
    
    @Column(name = "quartz_schedule_time")
    private Time quartzScheduleTime;
    
    public QuartzSchedule() {}

    public QuartzSchedule(Long id, String quartzScheduleName, Time quartzScheduleTime) {
        this.id = id;
        this.quartzScheduleName = quartzScheduleName;
        this.quartzScheduleTime = quartzScheduleTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public String getQuartzScheduleName() {
        return quartzScheduleName;
    }
    
    public void setQuartzScheduleName(String quartzScheduleName) {
        this.quartzScheduleName = quartzScheduleName;
    }

    public Time getQuartzScheduleTime() {
        return quartzScheduleTime;
    }

    public void setQuartzScheduleTime(Time quartzScheduleTime) {
        this.quartzScheduleTime = quartzScheduleTime;
    }
}
