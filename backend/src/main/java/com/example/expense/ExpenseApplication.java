package com.example.expense;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExpenseApplication {
    // Demo accounts, created once
    @Bean
    CommandLineRunner seed(UserRepository users) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String[][] demo = {{"admin", "admin123", "ADMIN"}, {"user1", "pass1", "USER"}, {"user2", "pass2", "USER"}};
            for (String[] d : demo) {
                if (users.findByUsername(d[0]).isEmpty()) {
                    users.save(new User(d[0], encoder.encode(d[1]), d[2]));
                }
            }
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(ExpenseApplication.class, args);
    }
}
