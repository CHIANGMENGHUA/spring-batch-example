package com.javatechie.spring.batch.entity;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bank_stats")
public class BankStats {

    @Id
    @Column(name = "ACCOUNT_NO")
    private String accountNo;

    @Column(name = "TOTAL_DEPOSIT")
    private Double totalDeposit;

    @Column(name = "TOTAL_WITHDRAW")
    private Double totalWithdraw;

    @Column(name = "TOTAL_TRANSFER")
    private Double totalTransfer;

    @Column(name = "LAST_UPDATE")
    private LocalDateTime lastUpdate;

    public BankStats() {}

    public BankStats(String accountNo, Double totalDeposit, Double totalWithdraw, Double totalTransfer,
            LocalDateTime lastUpdate) {
        this.accountNo = accountNo;
        this.totalDeposit = totalDeposit;
        this.totalWithdraw = totalWithdraw;
        this.totalTransfer = totalTransfer;
        this.lastUpdate = lastUpdate;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public Double getTotalDeposit() {
        return totalDeposit;
    }

    public void setTotalDeposit(Double totalDeposit) {
        this.totalDeposit = totalDeposit;
    }

    public Double getTotalWithdraw() {
        return totalWithdraw;
    }

    public void setTotalWithdraw(Double totalWithdraw) {
        this.totalWithdraw = totalWithdraw;
    }

    public Double getTotalTransfer() {
        return totalTransfer;
    }

    public void setTotalTransfer(Double totalTransfer) {
        this.totalTransfer = totalTransfer;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }
}