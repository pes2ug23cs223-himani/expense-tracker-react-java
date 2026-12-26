package com.example.expense;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;
    @JsonIgnore
    private Long ownerId;
    private String title;
    private double amount;
    private String category;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdAt;

    @PrePersist
    void stamp() {
        createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public Long getId() { return id; }
    @JsonIgnore
    public Long getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getCategory() { return category == null ? "Other" : category; }
    public String getCreatedAt() { return createdAt == null ? "" : createdAt; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
}
