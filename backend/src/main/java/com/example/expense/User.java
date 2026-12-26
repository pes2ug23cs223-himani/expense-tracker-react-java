package com.example.expense;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    private String passwordHash;
    private String role;
    private Double monthlyBudget;

    protected User() {}

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public double getMonthlyBudget() { return monthlyBudget == null ? 0 : monthlyBudget; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setMonthlyBudget(double budget) { this.monthlyBudget = budget; }
}
