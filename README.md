# Spring Boot Microservices - Order & Inventory Management System

This project implements two Spring Boot microservices (Order Service and Inventory Service) that communicate via REST APIs. The system demonstrates the Factory Design Pattern, FIFO inventory management, and comprehensive testing practices.

## Table of Contents
- [Architecture Overview](#architecture-overview)
- [Technologies Used](#technologies-used)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Design Patterns](#design-patterns)
- [Database Schema](#database-schema)

## Architecture Overview

The system consists of two main microservices:

1. **Inventory Service**: Manages product inventory with batch tracking and expiry date management
2. **Order Service**: Processes customer orders and communicates with Inventory Service

### Key Features
- FIFO (First-In-First-Out) inventory allocation based on expiry dates
- Factory Design Pattern for extensible inventory handling strategies
- Automatic database initialization using Liquibase
- RESTful API design
- Comprehensive unit and integration tests
- Swagger/OpenAPI documentation

## Technologies Used

- **Java 17**
- **Spring Boot 3.5.10**
- **Spring Data JPA**
- **H2 In-Memory Database**
- **Liquibase** (Database migration and data loading)
- **Lombok** (Reduce boilerplate code)
- **JUnit 5** (Unit testing)
- **Mockito** (Mocking framework)
- **SpringDoc OpenAPI** (API documentation)
- **Gradle** (Build tool)

## Project Structure

```
demo/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── inventory/
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── repository/      # Data access layer
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   └── factory/         # Factory pattern implementation
│   │   │   ├── order/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   ├── dto/
│   │   │   │   └── client/          # Inter-service communication
│   │   │   └── DemoApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data/                # CSV data files
│   │       │   ├── inventory_data.csv
│   │       │   └── orders_data.csv
│   │       └── db/changelog/        # Liquibase changelogs
│   └── test/
│       └── java/com/example/demo/
│           ├── inventory/
│           └── order/
├── build.gradle
└── README.md
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Gradle 7.x or higher (or use included Gradle wrapper)

### Build and Run

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd demo
   ```

2. **Build the project**
   ```bash
   ./gradlew clean build
   ```

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

4. **Access the application**
   - Application: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:testdb`
     - Username: `sa`
     - Password: (leave empty)

### Running Tests

```bash
# Run all tests
./gradlew test

# Run tests with detailed output
./gradlew test --info

# Run specific test class
./gradlew test --tests "InventoryServiceTest"
```

## API Documentation

### Inventory Service Endpoints

#### 1. Get Inventory by Product ID
Returns inventory batches sorted by expiry date (FIFO).

**Endpoint:** `GET /inventory/{productId}`

**Example Request:**
```bash
curl -X GET http://localhost:8080/inventory/1001
```

**Example Response:**
```json
{
  "productId": 1001,
  "productName": "Laptop",
  "batches": [
    {
      "batchId": 1,
      "quantity": 68,
      "expiryDate": "2026-06-25"
    }
  ]
}
```

#### 2. Update Inventory
Updates inventory after an order is placed.

**Endpoint:** `POST /inventory/update`

**Request Body:**
```json
{
  "productId": 1001,
  "quantity": 10,
  "reservedFromBatchIds": [1]
}
```

**Example Request:**
```bash
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1001,
    "quantity": 10,
    "reservedFromBatchIds": [1]
  }'
```

**Example Response:**
```
Inventory updated successfully
```

### Order Service Endpoints

#### 1. Place Order
Places a new order and updates inventory accordingly.

**Endpoint:** `POST /order`

**Request Body:**
```json
{
  "productId": 1002,
  "quantity": 3
}
```

**Example Request:**
```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1002,
    "quantity": 3
  }'
```

**Example Response:**
```json
{
  "orderId": 11,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 3,
  "status": "PLACED",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```

**Error Response (Insufficient Inventory):**
```json
{
  "timestamp": "2026-01-22T10:57:00.000+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Insufficient inventory. Available: 10, Requested: 100"
}
```

## Testing

### Test Coverage

The project includes comprehensive testing:

1. **Unit Tests**
   - `InventoryServiceTest`: Tests business logic for inventory management
   - `FIFOInventoryHandlerTest`: Tests FIFO allocation strategy
   - `OrderServiceTest`: Tests order placement logic

2. **Integration Tests**
   - `InventoryControllerIntegrationTest`: End-to-end tests for inventory endpoints
   - `OrderControllerIntegrationTest`: End-to-end tests for order endpoints

### Test Scenarios Covered

- ✅ Get inventory by product ID
- ✅ Sort batches by expiry date (FIFO)
- ✅ Reserve inventory from single batch
- ✅ Reserve inventory from multiple batches
- ✅ Handle insufficient inventory
- ✅ Update inventory after order
- ✅ Place order successfully
- ✅ Validate inventory availability before order
- ✅ Handle product not found scenarios

### Running Specific Tests

```bash
# Run unit tests only
./gradlew test --tests "*Test"

# Run integration tests only
./gradlew test --tests "*IntegrationTest"

# Run with coverage report
./gradlew test jacocoTestReport
```

## Design Patterns

### Factory Design Pattern

The Inventory Service implements the Factory Design Pattern to allow future extension of inventory handling strategies.

**Components:**

1. **InventoryHandler Interface**: Defines the contract for inventory handling strategies
2. **FIFOInventoryHandler**: Implements FIFO (First-Expiry-First-Out) strategy
3. **InventoryHandlerFactory**: Creates and manages handler instances

**Benefits:**
- Easy to add new inventory strategies (LIFO, Priority-based, etc.)
- Loose coupling between service and implementation
- Single Responsibility Principle
- Open/Closed Principle

**Example - Adding a New Handler:**

```java
@Component
public class LIFOInventoryHandler implements InventoryHandler {
    
    @Override
    public List<InventoryBatch> getSortedBatches(Long productId) {
        // Sort by expiry date descending (newest first)
        return repository.findByProductIdOrderByExpiryDateDesc(productId);
    }
    
    @Override
    public String getHandlerType() {
        return "LIFO";
    }
    
    // Implement other methods...
}
```

## Database Schema

### Inventory Batch Table

| Column       | Type         | Description                    |
|--------------|--------------|--------------------------------|
| batch_id     | BIGINT (PK)  | Unique batch identifier        |
| product_id   | BIGINT       | Product identifier             |
| product_name | VARCHAR(255) | Product name                   |
| quantity     | INT          | Available quantity             |
| expiry_date  | DATE         | Batch expiry date              |

### Orders Table

| Column              | Type         | Description                    |
|---------------------|--------------|--------------------------------|
| order_id            | BIGINT (PK)  | Unique order identifier        |
| product_id          | BIGINT       | Product identifier             |
| product_name        | VARCHAR(255) | Product name                   |
| quantity            | INT          | Ordered quantity               |
| status              | VARCHAR(50)  | Order status (PLACED, etc.)    |
| order_date          | DATE         | Order creation date            |
| reserved_batch_ids  | VARCHAR(500) | Comma-separated batch IDs      |

## Sample Data

The application automatically loads sample data on startup using Liquibase:

### Products Available
- **1001**: Laptop (68 units)
- **1002**: Smartphone (112 units across 2 batches)
- **1003**: Tablet (56 units across 2 batches)
- **1004**: Headphones (76 units across 2 batches)
- **1005**: Smartwatch (131 units across 3 batches)

## Configuration

Key configuration properties in `application.properties`:

```properties
# Server Configuration
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.h2.console.enabled=true

# JPA
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

# Liquibase
spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml

# Swagger
springdoc.swagger-ui.path=/swagger-ui.html
```

## Future Enhancements

- [ ] Add authentication and authorization
- [ ] Implement distributed tracing
- [ ] Add caching layer (Redis)
- [ ] Implement event-driven architecture (Kafka/RabbitMQ)
- [ ] Add monitoring and metrics (Actuator, Prometheus)
- [ ] Implement circuit breaker pattern (Resilience4j)
- [ ] Add API rate limiting
- [ ] Implement LIFO and other inventory strategies
- [ ] Add order cancellation and refund functionality
- [ ] Implement batch processing for bulk orders

## Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   - Change port in `application.properties`: `server.port=8081`

2. **Liquibase fails to load data**
   - Check CSV file paths in changelog files
   - Ensure CSV files are in `src/main/resources/data/`

3. **Tests failing**
   - Run `./gradlew clean test` to ensure clean build
   - Check H2 database is properly initialized

## License

This project is created for educational purposes.

## Contact

For questions or issues, please create an issue in the repository.
