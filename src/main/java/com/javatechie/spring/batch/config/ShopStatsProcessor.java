package com.javatechie.spring.batch.config;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.javatechie.spring.batch.entity.ShopStats;
import com.javatechie.spring.batch.entity.ShopTransaction;
import com.javatechie.spring.batch.repository.ShopTransactionRepository;

@Component
public class ShopStatsProcessor implements ItemProcessor<ShopTransaction, ShopStats> {

    private static final Logger LOGGER = LogManager.getLogger(ShopStatsProcessor.class);

    @Autowired
    private ShopTransactionRepository shopTransactionRepository;
    
    private static final ConcurrentHashMap<String, Boolean> processedCustomers = new ConcurrentHashMap<>();

    @Override
    @Nullable
    public ShopStats process(@NonNull ShopTransaction item) throws Exception {
        String customerId = item.getCustomerId();
        LOGGER.debug("Processing shop transaction for customer: {}", customerId);
        
        // Skip if we've already processed this customer
        if (processedCustomers.putIfAbsent(customerId, true) != null) {
            LOGGER.debug("Customer {} already processed, skipping", customerId);
            return null;
        }
        
        // Get all transactions for this customer
        List<ShopTransaction> customerTransactions = shopTransactionRepository.findByCustomerId(customerId);
        LOGGER.debug("Found {} transactions for customer {}", customerTransactions.size(), customerId);
        
        if (customerTransactions.isEmpty()) {
            LOGGER.warn("No transactions found for customer: {}", customerId);
            return null;
        }
        
        int totalOrders = customerTransactions.size();
        
        double totalAmount = customerTransactions.stream()
                .mapToDouble(ShopTransaction::getTotalPrice)
                .sum();

        LocalDateTime lastPurchase = customerTransactions.stream()
                .map(ShopTransaction::getOrderDate)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        ShopStats shopStats = new ShopStats();
        shopStats.setCustomerId(customerId);
        shopStats.setTotalOrders(totalOrders);
        shopStats.setTotalAmount(totalAmount);
        shopStats.setLastPurchase(lastPurchase);
        
        LOGGER.info("Generated shop stats for customer {}: Orders={}, Amount={}, LastPurchase={}", 
                   customerId, totalOrders, totalAmount, lastPurchase);
        
        return shopStats;
    }
}
