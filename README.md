# Inventory Allocation and Order Processing System (Task 1)

This project is a Full-Stack Inventory Management System built for the Intern Task 1 assignment. It handles order processing, stock allocation, and concurrency management to prevent overselling.

## Tech Stack
- Backend: Java 17, Spring Boot 3.2.0, JPA / Hibernate
- Database: MySQL 8.0
- Frontend: React.js 18
- Build Tools: Maven (Backend), npm (Frontend)

---

## Setup and Run Instructions

### 1. Database Setup (MySQL)
You must create the database before running the app.
1. Open your MySQL client (Workbench or Terminal).
2. Run the following command:
   CREATE DATABASE inventory_db;

### 2. Backend Configuration
Important: Check your database credentials.
Open the file "inventory-system/backend/src/main/resources/application.properties" and ensure these match your local MySQL setup:

spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=password

(If your MySQL password is not "password", you must update it in this file or the application will fail to start.)

### 3. Running the Backend
1. Open a terminal in the "inventory-system/backend" folder.
2. Run the application:
   mvn spring-boot:run
3. The server will start on http://localhost:8080.

### 4. Running the Frontend
1. Open a new terminal in the "inventory-system/frontend" folder.
2. Install dependencies:
   npm install
3. Start the React app:
   npm start
4. The browser should open http://localhost:3000 automatically.

---

## How to Initialize Data
Since the database starts empty, you need to create at least one Customer and some Products before placing an order. You can use Postman or the cURL commands below.

1. Create a Customer (Required first)
   curl -X POST http://localhost:8080/customers -H "Content-Type: application/json" -d '{"name": "John Doe", "email": "john@example.com"}'

2. Add Products
   curl -X POST http://localhost:8080/products -H "Content-Type: application/json" -d '{"name": "Laptop", "sku": "LP001", "price": 1200.0, "availableQuantity": 10}'

   curl -X POST http://localhost:8080/products -H "Content-Type: application/json" -d '{"name": "Mouse", "sku": "MS001", "price": 25.0, "availableQuantity": 50}'

---

## Concurrency Strategy (Task Requirement)

Requirement: Prevent negative stock when multiple orders are placed simultaneously.

My Solution: Pessimistic Locking
I implemented LockModeType.PESSIMISTIC_WRITE in the ProductRepository.

Code Reference:
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.productId = :id")
Optional<Product> findByIdWithLock(Long id);

Why this works:
When an order is being processed, the database locks the specific product row. Any other transaction trying to read or write to that product must wait until the first transaction commits. This guarantees that availableQuantity is always accurate and never drops below zero due to race conditions.

---

## API Endpoints

GET  /products             -> List all products and stock
POST /products             -> Add a new product
GET  /customers            -> List all customers
POST /customers            -> Add a new customer
POST /orders               -> Create an order (Allocates stock)
POST /orders/{id}/cancel   -> Cancel order (Restores stock)