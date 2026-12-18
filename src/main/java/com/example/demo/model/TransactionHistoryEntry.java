package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionHistoryEntry {
    private LocalDateTime createdAt;
    private String type;
    private String description;
    private BigDecimal amount;

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}