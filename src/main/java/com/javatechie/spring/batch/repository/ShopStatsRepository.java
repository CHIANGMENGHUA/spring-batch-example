package com.javatechie.spring.batch.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.javatechie.spring.batch.entity.ShopStats;

public interface ShopStatsRepository extends JpaRepository<ShopStats, String> {
    
}
