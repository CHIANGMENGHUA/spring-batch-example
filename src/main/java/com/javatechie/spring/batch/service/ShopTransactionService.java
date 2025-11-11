package com.javatechie.spring.batch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.javatechie.spring.batch.config.ShopStatsProcessor;
import com.javatechie.spring.batch.entity.ShopStats;
import com.javatechie.spring.batch.entity.ShopTransaction;
import com.javatechie.spring.batch.repository.ShopStatsRepository;
import com.javatechie.spring.batch.repository.ShopTransactionRepository;

@Service
public class ShopTransactionService {

    private static final Logger LOGGER = LogManager.getLogger(ShopTransactionService.class);

    @Autowired
    private ShopTransactionRepository shopTransactionRepository;

    @Autowired
    private ShopStatsRepository shopStatsRepository;
    
    @Autowired
    private ShopStatsProcessor shopStatsProcessor;

    public void processShopTransactions() {
        LOGGER.info("Starting shop transaction processing");
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        List<ShopTransaction> transactions = shopTransactionRepository.findTransactionsFromDate(oneMonthAgo).getContent();

        LOGGER.info("Found {} shop transactions to process", transactions.size());
        List<ShopStats> statsToSave = new ArrayList<>();

        for (ShopTransaction transaction : transactions) {
            try {
                ShopStats stats = shopStatsProcessor.process(transaction);
                if (stats != null) {
                    statsToSave.add(stats);
                }
            } catch (Exception e) {
                LOGGER.error("Error processing shop transaction with Order ID {}: {}", 
                    transaction.getOrderId(), e.getMessage(), e);
                throw new RuntimeException("Failed to process shop transaction", e);
            }
        }
        
        shopStatsRepository.saveAll(statsToSave);
        LOGGER.info("Successfully processed {} shop transactions", statsToSave.size());
    }
}
