package com.example.expense;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Called by frontend/src/ExpenseList.jsx
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseRepository repository;
    private final ExpenseService service;

    public ExpenseController(ExpenseRepository repository, ExpenseService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping
    public List<Expense> list(@SessionAttribute(name = "userId", required = false) Long userId) {
        return service.visibleTo(service.requireUser(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Expense add(@RequestBody Expense expense,
                       @SessionAttribute(name = "userId", required = false) Long userId) {
        User user = service.requireUser(userId);
        List<String> allowed = user.isAdmin()
                ? List.of(ExpenseService.FEE) : List.of("Food", "Travel", "Other");
        if (expense.getTitle() == null || expense.getTitle().isBlank()
                || !(expense.getAmount() > 0) || !allowed.contains(expense.getCategory())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        expense.setOwnerId(user.getId());
        return repository.save(expense);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @SessionAttribute(name = "userId", required = false) Long userId) {
        User user = service.requireUser(userId);
        repository.findById(id)
                .filter(e -> user.getId().equals(e.getOwnerId()))
                .ifPresent(repository::delete);
    }
}
