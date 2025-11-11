package com.javatechie.spring.batch.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.javatechie.spring.batch.entity.BankTransaction;

public interface BankTransactionRepository extends JpaRepository<BankTransaction,Integer> {
    
    List<BankTransaction> findByAccountNo(String accountNo);
    
    @Query("SELECT bt FROM BankTransaction bt WHERE bt.transDate >= :startDate")
    Slice<BankTransaction> findTransactionsFromDate(@Param("startDate") LocalDateTime startDate);
}
