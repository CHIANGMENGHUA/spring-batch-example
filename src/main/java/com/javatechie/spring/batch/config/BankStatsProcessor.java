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

import com.javatechie.spring.batch.entity.BankStats;
import com.javatechie.spring.batch.entity.BankTransaction;
import com.javatechie.spring.batch.repository.BankTransactionRepository;

@Component
public class BankStatsProcessor implements ItemProcessor<BankTransaction, BankStats> {

    private static final Logger LOGGER = LogManager.getLogger(BankStatsProcessor.class);

    @Autowired
    private BankTransactionRepository bankTransactionRepository;
    
    private static final ConcurrentHashMap<String, Boolean> processedAccounts = new ConcurrentHashMap<>();

    @Override
    @Nullable
    public BankStats process(@NonNull BankTransaction item) throws Exception {
        String accountNo = item.getAccountNo();
        LOGGER.debug("Processing bank transaction for account: {}", accountNo);
        
        // Skip if we've already processed this account
        if (processedAccounts.putIfAbsent(accountNo, true) != null) {
            LOGGER.debug("Account {} already processed, skipping", accountNo);
            return null;
        }
        
        // Get all transactions for this account
        List<BankTransaction> accountTransactions = bankTransactionRepository.findByAccountNo(accountNo);
        LOGGER.debug("Found {} transactions for account {}", accountTransactions.size(), accountNo);
        
        if (accountTransactions.isEmpty()) {
            LOGGER.warn("No transactions found for account: {}", accountNo);
            return null;
        }
        
        double totalDeposit = accountTransactions.stream()
                .filter(tx -> "DEPOSIT".equalsIgnoreCase(tx.getTransType()))
                .mapToDouble(BankTransaction::getAmount)
                .sum();

        double totalWithdraw = accountTransactions.stream()
                .filter(tx -> "WITHDRAWAL".equalsIgnoreCase(tx.getTransType()))
                .mapToDouble(BankTransaction::getAmount)
                .sum();

        double totalTransfer = accountTransactions.stream()
                .filter(tx -> "TRANSFER".equalsIgnoreCase(tx.getTransType()))
                .mapToDouble(BankTransaction::getAmount)
                .sum();

        LocalDateTime lastUpdate = accountTransactions.stream()
                .map(BankTransaction::getTransDate)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        BankStats bankStats = new BankStats();
        bankStats.setAccountNo(accountNo);
        bankStats.setTotalDeposit(totalDeposit);
        bankStats.setTotalWithdraw(totalWithdraw);
        bankStats.setTotalTransfer(totalTransfer);
        bankStats.setLastUpdate(lastUpdate);
        
        LOGGER.info("Generated bank stats for account {}: Deposits={}, Withdrawals={}, Transfers={}", 
                   accountNo, totalDeposit, totalWithdraw, totalTransfer);
        
        return bankStats;
    }
}
