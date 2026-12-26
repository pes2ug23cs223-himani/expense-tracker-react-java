package com.example.expense;

import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Downloads linked from frontend/src/ExpenseList.jsx
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ExpenseService service;

    public ReportController(ExpenseService service) {
        this.service = service;
    }

    @GetMapping("/{type}")
    public ResponseEntity<String> download(@PathVariable String type,
            @SessionAttribute(name = "userId", required = false) Long userId) {
        User user = service.requireUser(userId);
        if (!type.equals("csv") && !type.equals("txt")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        List<Expense> list = service.thisMonth(user);
        double total = list.stream().mapToDouble(Expense::getAmount).sum();
        double budget = user.getMonthlyBudget();
        boolean csv = type.equals("csv");

        StringBuilder out = new StringBuilder(csv ? "\uFEFFDate,Category,Title,Amount\n"
                : "EXPENSE REPORT: " + user.getUsername() + "\n");
        for (Expense e : list) {
            out.append(csv
                    ? String.join(",", e.getCreatedAt(), e.getCategory(), quote(e.getTitle()), String.valueOf(e.getAmount()))
                    : "[" + e.getCreatedAt() + "] " + e.getCategory() + " | " + e.getTitle() + " : ₹" + e.getAmount())
               .append('\n');
        }
        String sep = csv ? ",,," : ": ₹";
        out.append("Monthly Budget").append(sep).append(budget).append('\n')
           .append("Total Expenses").append(sep).append(total).append('\n')
           .append("Remaining").append(sep).append(budget - total).append('\n');

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ExpenseReport." + type + "\"")
                .contentType(MediaType.parseMediaType((csv ? "text/csv" : "text/plain") + ";charset=UTF-8"))
                .body(out.toString());
    }

    private static String quote(String value) {
        if (!value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0) value = "'" + value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
