package com.example.expense;

import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ExpenseService {
    public static final String FEE = "Platform Fee";
    private final ExpenseRepository expenses;
    private final UserRepository users;

    public ExpenseService(ExpenseRepository expenses, UserRepository users) {
        this.expenses = expenses;
        this.users = users;
    }

    public User requireUser(Long userId) {
        if (userId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public List<Expense> visibleTo(User user) {
        return expenses.findByOwnerIdOrCategoryOrderById(user.getId(), FEE);
    }

    public List<Expense> thisMonth(User user) {
        String month = YearMonth.now().toString();
        return visibleTo(user).stream().filter(e -> e.getCreatedAt().startsWith(month)).toList();
    }
}
