package com.javatechie.spring.batch.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.javatechie.spring.batch.entity.BankStats;

public interface BankStatsRepository extends JpaRepository<BankStats, String> {
    
}
