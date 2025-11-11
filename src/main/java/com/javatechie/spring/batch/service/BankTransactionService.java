package com.javatechie.spring.batch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.javatechie.spring.batch.config.BankStatsProcessor;
import com.javatechie.spring.batch.entity.BankStats;
import com.javatechie.spring.batch.entity.BankTransaction;
import com.javatechie.spring.batch.repository.BankStatsRepository;
import com.javatechie.spring.batch.repository.BankTransactionRepository;

@Service
public class BankTransactionService {

    private static final Logger LOGGER = LogManager.getLogger(BankTransactionService.class);

    @Autowired
    private BankTransactionRepository bankTransactionRepository;

    @Autowired
    private BankStatsRepository bankStatsRepository;
    
    @Autowired
    private BankStatsProcessor bankStatsProcessor;
    
    public void processBankTransactions() {
        LOGGER.info("Starting bank transaction processing");
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        List<BankTransaction> transactions = bankTransactionRepository.findTransactionsFromDate(oneMonthAgo).getContent();
        
        LOGGER.info("Found {} bank transactions to process", transactions.size());
        List<BankStats> statsToSave = new ArrayList<>();
        
        for (BankTransaction transaction : transactions) {
            try {
                BankStats stats = bankStatsProcessor.process(transaction);
                if (stats != null) {
                    statsToSave.add(stats);
                }
            } catch (Exception e) {
                LOGGER.error("Error processing bank transaction with ID {}: {}", 
                    transaction.getTransId(), e.getMessage(), e);
                throw new RuntimeException("Failed to process bank transaction", e);
            }
        }
        
        bankStatsRepository.saveAll(statsToSave);
        LOGGER.info("Successfully processed {} bank transactions", statsToSave.size());
    }
}
