package com.javatechie.spring.batch.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shop_stats")
public class ShopStats {

    @Id
    @Column(name = "customer_id", length = 20)
    private String customerId;

    @Column(name = "total_orders")
    private Integer totalOrders;

    @Column(name = "total_amount")
    private Double totalAmount;

    @Column(name = "last_purchase")
    private LocalDateTime lastPurchase;

    public ShopStats() {}

    public ShopStats(String customerId, Integer totalOrders, Double totalAmount, LocalDateTime lastPurchase) {
        this.customerId = customerId;
        this.totalOrders = totalOrders;
        this.totalAmount = totalAmount;
        this.lastPurchase = lastPurchase;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getLastPurchase() {
        return lastPurchase;
    }

    public void setLastPurchase(LocalDateTime lastPurchase) {
        this.lastPurchase = lastPurchase;
    }
}