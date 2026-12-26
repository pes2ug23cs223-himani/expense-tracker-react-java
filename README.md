# Expense Tracker (React + Java)

React frontend and Spring Boot REST API with an H2 database. Built with AI assistance.

## Features
Register, login (BCrypt-hashed passwords, server session), categories, monthly budget with alert, pie chart, CSV/TXT reports, password change and an admin role.
Demo logins: admin/admin123, user1/pass1, user2/pass2 (demo only).
`Login.jsx` talks to `AuthController.java`.

## How they connect
`frontend/src/ExpenseList.jsx` calls `/api/expenses`, served by
`backend/src/main/java/com/example/expense/ExpenseController.java`.

## Run
Needs JDK 21, Maven and Node 20+.

Terminal 1:

    cd backend
    mvn spring-boot:run

Terminal 2:

    cd frontend
    npm install
    npm run dev

Open http://localhost:5173
