package com.example.expense;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    // A user's own expenses plus the platform fees shared with everyone
    List<Expense> findByOwnerIdOrCategoryOrderById(Long ownerId, String category);
    List<Expense> findByOwnerId(Long ownerId);
}
