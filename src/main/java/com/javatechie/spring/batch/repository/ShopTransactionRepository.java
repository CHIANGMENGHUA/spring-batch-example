package com.javatechie.spring.batch.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.javatechie.spring.batch.entity.ShopTransaction;

public interface ShopTransactionRepository extends JpaRepository<ShopTransaction, Long> {
    
    List<ShopTransaction> findByCustomerId(String customerId);
    
    @Query("SELECT st FROM ShopTransaction st WHERE st.orderDate >= :startDate")
    Slice<ShopTransaction> findTransactionsFromDate(@Param("startDate") LocalDateTime startDate);
}
