package com.javatechie.spring.batch.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "bank_transaction")
public class BankTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TRANS_ID")
    private Long transId;

    @Column(name = "ACCOUNT_NO")
    private String accountNo;

    @Column(name = "TRANS_TYPE")
    private String transType;

    @Column(name = "AMOUNT")
    private Double amount;

    @Column(name = "TRANS_DATE")
    private LocalDateTime transDate;

    @Column(name = "DESCRIPTION")
    private String description;

    public BankTransaction() {}

    public BankTransaction(String accountNo, String transType, Double amount, LocalDateTime transDate, String description) {
        this.accountNo = accountNo;
        this.transType = transType;
        this.amount = amount;
        this.transDate = transDate;
        this.description = description;
    }

    public Long getTransId() { return transId; }
    public void setTransId(Long transId) { this.transId = transId; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getTransType() { return transType; }
    public void setTransType(String transType) { this.transType = transType; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public LocalDateTime getTransDate() { return transDate; }
    public void setTransDate(LocalDateTime transDate) { this.transDate = transDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
