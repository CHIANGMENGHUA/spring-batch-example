package com.javatechie.spring.batch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.javatechie.spring.batch.entity.QuartzSchedule;

public interface QuartzScheduleRepository extends JpaRepository<QuartzSchedule, Long> {
    
    Optional<QuartzSchedule> findByQuartzScheduleName(String quartzScheduleName);
}
