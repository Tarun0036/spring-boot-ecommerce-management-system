# Spring Boot E-Commerce Management System

A backend-focused E-Commerce REST API built using **Java 17, Spring Boot, Spring Security, JWT, Hibernate, and MySQL**.

This project demonstrates the development of a secure, layered backend application with user authentication, product and category management, shopping cart operations, order processing, payment handling, and automated testing.

**GitHub Repository:** https://github.com/Tarun0036/spring-boot-ecommerce-management-system

---

## Key Features

- **Authentication & Security**
    - User registration and login
    - JWT-based authentication
    - Spring Security integration
    - Role-based access control

- **Product Management**
    - Create, retrieve, update, and delete products
    - Product search by name
    - Filter products by price and category
    - Advanced filtering
    - Pagination and sorting

- **Category Management**
    - Category management through dedicated REST APIs

- **Shopping Cart**
    - Add products to cart
    - Update product quantities
    - Remove products from cart
    - Calculate cart total

- **Order Management**
    - Checkout and order creation
    - Retrieve user orders and order details
    - Track order status
    - Maintain order status history
    - Validate order status transitions

- **Payment Management**
    - Process payment requests
    - Track payment status
    - Retrieve payment details and payment history

- **Exception Handling & Validation**
    - Centralized exception handling
    - Request validation using Jakarta Bean Validation
    - DTO-based request and response handling

- **Automated Testing**
    - Unit tests
    - Controller tests
    - Integration tests
    - JaCoCo code coverage reporting

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Data persistence |
| Hibernate | ORM |
| Spring Security | Application security |
| JWT (JJWT 0.12.6) | Token-based authentication |
| MySQL | Relational database |
| Maven | Build and dependency management |
| JUnit & Mockito | Automated testing |
| JaCoCo | Code coverage reporting |
| Postman | API testing |

---

## Application Architecture

The application follows a layered architecture:

```text
Client (Postman / REST Client)
            |
            v
      Controllers
            |
            v
        Services
            |
            v
      Repositories
            |
            v
       MySQL DB
```

**Supporting components:**

- `config` – Application and security configuration
- `security` – JWT utilities and authentication filter
- `dto` – Request and response data transfer objects
- `entity` – JPA entity classes
- `exception` – Global exception handling
- `specification` – Dynamic product filtering

---

## Project Structure

```text
src/
 ├── main/
 │    ├── java/com/amal/ecommerce/
 │    │    ├── config/
 │    │    ├── controller/
 │    │    ├── dto/
 │    │    ├── entity/
 │    │    ├── exception/
 │    │    ├── repository/
 │    │    ├── security/
 │    │    ├── service/
 │    │    └── specification/
 │    │
 │    └── resources/
 │         └── application.properties
 │
 └── test/
      ├── java/com/amal/ecommerce/
      └── resources/
           └── application.properties
```

---

## REST API Endpoints

Base URL:

```text
http://localhost:8080
```

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and obtain JWT |

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Create product |
| GET | `/api/products` | Get paginated products |
| GET | `/api/products/{id}` | Get product by ID |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/products/search` | Search products by name |
| GET | `/api/products/filter` | Filter by price |
| GET | `/api/products/category/{categoryId}` | Get products by category |
| GET | `/api/products/advanced-filter` | Apply combined filters |

### Shopping Cart

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/cart/add` | Add product to cart |
| GET | `/api/cart` | View cart |
| PUT | `/api/cart/update/{productId}` | Update quantity |
| DELETE | `/api/cart/remove/{productId}` | Remove product |
| GET | `/api/cart/total` | Calculate cart total |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders/checkout` | Checkout cart |
| GET | `/api/orders` | Get logged-in user's orders |
| GET | `/api/orders/{orderId}` | Get order details |
| PATCH | `/api/orders/{orderId}/status` | Update order status |
| GET | `/api/orders/{orderId}/history` | Get order status history |
| GET | `/api/orders/all` | Get paginated orders |

### Payments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments/process` | Process payment request |
| GET | `/api/payments/order/{orderId}` | Get payment by order |
| GET | `/api/payments/order/{orderId}/history` | Get payment history |

**Note:** Protected endpoints require a valid JWT in the Authorization header:

```text
Authorization: Bearer <your-jwt-token>
```

---

## Getting Started

### Prerequisites

Make sure you have installed:

- Java 17 or later
- MySQL Server
- Git
- IntelliJ IDEA or another Java IDE

### 1. Clone the repository

```bash
git clone https://github.com/Tarun0036/spring-boot-ecommerce-management-system.git
```

### 2. Navigate to the project

```bash
cd spring-boot-ecommerce-management-system
```

### 3. Create the MySQL database

```sql
CREATE DATABASE ecommerce;
```

### 4. Configure environment variables

The application uses environment variables for database credentials and JWT configuration.

Set the following variables in your environment:

| Variable | Description |
|---|---|
| `MYSQL_USERNAME` | MySQL username |
| `MYSQL_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secure JWT signing secret |

Example for Windows PowerShell (replace the example values locally):

```powershell
$env:MYSQL_USERNAME = "your_mysql_username"
$env:MYSQL_PASSWORD = "your_mysql_password"
$env:JWT_SECRET = "your_secure_jwt_secret"
```

Use a sufficiently long, randomly generated JWT secret. Never commit real credentials or secrets to GitHub.

### 5. Run the application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

---

## Running Tests

Execute the automated test suite using Maven:

**Windows:**

```powershell
.\mvnw.cmd clean test
```

**macOS/Linux:**

```bash
./mvnw clean test
```

### JaCoCo Code Coverage Report

Generate the coverage report with:

```powershell
.\mvnw.cmd clean test
```

After successful execution, open:

```text
target/site/jacoco/index.html
```

The report provides coverage details for classes, methods, lines, instructions, and branches.
### JaCoCo Code Coverage Report

The project uses **JaCoCo 0.8.16** to measure automated test coverage.

**Verified Test Coverage Results:**

| Metric | Covered | Coverage |
|---|---:|---:|
| Instructions | 3,318 / 3,318 | 100% |
| Branches | 95 / 95 | 100% |
| Lines | 868 / 868 | 100% |
| Methods | 313 / 313 | 100% |
| Classes | 43 / 43 | 100% |

**Coverage Summary:**
- Total classes analyzed: 43
- Total methods analyzed: 313
- Total lines analyzed: 868
- Missed instructions: 0
- Missed branches: 0

Generate the coverage report with:

```powershell
.\mvnw.cmd clean test
```

After successful execution, open:

```text
target/site/jacoco/index.html
```

The report provides detailed coverage information for application classes, methods, lines, instructions, and branches.
---

## Testing Tools

- Postman for REST API testing
- JUnit for unit testing
- Mockito for mocking dependencies
- Spring Security Test for security-related tests
- JaCoCo for code coverage analysis

---

## Future Enhancements

- Swagger / OpenAPI documentation
- Docker containerization
- CI/CD pipeline using GitHub Actions
- Integration with a real payment gateway
- Deployment to a cloud platform

---

## Author

**Amal Tarun Eede**

Java Backend Developer

GitHub: https://github.com/Tarun0036

---

## License

This project is currently available as a public GitHub repository. A formal open-source license has not yet been added.