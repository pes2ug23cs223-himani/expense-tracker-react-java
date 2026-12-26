package com.example.expense;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Called by frontend/src/Login.jsx and App.jsx
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final ExpenseRepository expenses;
    private final ExpenseService service;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users, ExpenseRepository expenses, ExpenseService service) {
        this.users = users;
        this.expenses = expenses;
        this.service = service;
    }

    public record Credentials(String username, String password) {}

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Credentials c, HttpServletRequest request) {
        if (c.username() == null || c.username().isBlank() || c.password() == null || c.password().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        String name = c.username().trim();
        if (users.findByUsername(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return signIn(users.save(new User(name, encoder.encode(c.password()), "USER")), request);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Credentials c, HttpServletRequest request) {
        User user = users.findByUsername(c.username() == null ? "" : c.username().trim())
                .filter(u -> c.password() != null && encoder.matches(c.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return signIn(user, request);
    }

    @GetMapping("/me")
    public Map<String, Object> me(@SessionAttribute(name = "userId", required = false) Long userId) {
        return profile(service.requireUser(userId));
    }

    public record PasswordChange(String newPassword) {}

    @PutMapping("/password")
    public void changePassword(@RequestBody PasswordChange body,
                               @SessionAttribute(name = "userId", required = false) Long userId) {
        User user = service.requireUser(userId);
        if (body.newPassword() == null || body.newPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        user.setPasswordHash(encoder.encode(body.newPassword()));
        users.save(user);
    }

    public record Budget(double amount) {}

    @PutMapping("/budget")
    public Map<String, Object> setBudget(@RequestBody Budget body,
                                         @SessionAttribute(name = "userId", required = false) Long userId) {
        User user = service.requireUser(userId);
        if (user.isAdmin() || !(body.amount() >= 0) || Double.isInfinite(body.amount())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        user.setMonthlyBudget(body.amount());
        return profile(users.save(user));
    }

    // Admin only: removes a user and their expenses
    @DeleteMapping("/users/{username}")
    public void deleteUser(@PathVariable String username,
                           @SessionAttribute(name = "userId", required = false) Long userId) {
        if (!service.requireUser(userId).isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User target = users.findByUsername(username)
                .filter(u -> !u.isAdmin())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        expenses.deleteAll(expenses.findByOwnerId(target.getId()));
        users.delete(target);
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    private Map<String, Object> signIn(User user, HttpServletRequest request) {
        request.getSession(true);
        request.changeSessionId();
        request.getSession().setAttribute("userId", user.getId());
        return profile(user);
    }

    private Map<String, Object> profile(User user) {
        return Map.of("username", user.getUsername(), "admin", user.isAdmin(), "budget", user.getMonthlyBudget());
    }
}
