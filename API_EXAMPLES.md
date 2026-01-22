# API Testing Examples

This document provides practical examples for testing the microservices APIs.

## Starting the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## Inventory Service API Examples

### 1. Get Inventory for Laptop (Product ID: 1001)

```bash
curl -X GET http://localhost:8080/inventory/1001
```

**Expected Response:**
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

### 2. Get Inventory for Smartphone (Product ID: 1002) - Multiple Batches

```bash
curl -X GET http://localhost:8080/inventory/1002
```

**Expected Response (sorted by expiry date):**
```json
{
  "productId": 1002,
  "productName": "Smartphone",
  "batches": [
    {
      "batchId": 9,
      "quantity": 29,
      "expiryDate": "2026-05-31"
    },
    {
      "batchId": 10,
      "quantity": 83,
      "expiryDate": "2026-11-15"
    }
  ]
}
```

### 3. Get Inventory for Smartwatch (Product ID: 1005) - FIFO Ordering

```bash
curl -X GET http://localhost:8080/inventory/1005
```

**Expected Response (earliest expiry first):**
```json
{
  "productId": 1005,
  "productName": "Smartwatch",
  "batches": [
    {
      "batchId": 5,
      "quantity": 39,
      "expiryDate": "2026-03-31"
    },
    {
      "batchId": 7,
      "quantity": 40,
      "expiryDate": "2026-04-24"
    },
    {
      "batchId": 2,
      "quantity": 52,
      "expiryDate": "2026-05-30"
    }
  ]
}
```

## Order Service API Examples

### 1. Place Order for Smartphone (Small Quantity - Single Batch)

```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1002,
    "quantity": 10
  }'
```

**Expected Response:**
```json
{
  "orderId": 11,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 10,
  "status": "PLACED",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```

### 2. Place Order for Smartwatch (Large Quantity - Multiple Batches)

```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1005,
    "quantity": 50
  }'
```

**Expected Response (uses FIFO - earliest expiry batches first):**
```json
{
  "orderId": 12,
  "productId": 1005,
  "productName": "Smartwatch",
  "quantity": 50,
  "status": "PLACED",
  "reservedFromBatchIds": [5, 7],
  "message": "Order placed. Inventory reserved."
}
```

### 3. Place Order with Insufficient Inventory (Error Case)

```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1002,
    "quantity": 500
  }'
```

**Expected Response (HTTP 500):**
```json
{
  "timestamp": "2026-01-22T11:07:00.000+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Insufficient inventory. Available: 112, Requested: 500"
}
```

### 4. Place Order for Tablet

```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1003,
    "quantity": 15
  }'
```

**Expected Response:**
```json
{
  "orderId": 13,
  "productId": 1003,
  "productName": "Tablet",
  "quantity": 15,
  "status": "PLACED",
  "reservedFromBatchIds": [4],
  "message": "Order placed. Inventory reserved."
}
```

## Verifying Inventory Updates

After placing an order, you can verify the inventory was updated:

```bash
# Place an order
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'

# Check updated inventory
curl -X GET http://localhost:8080/inventory/1001
```

The quantity should be reduced by 10 (from 68 to 58).

## Swagger UI

Access the interactive API documentation at:
```
http://localhost:8080/swagger-ui.html
```

## H2 Database Console

Access the H2 console to view database contents:
```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (leave empty)
```

### Useful SQL Queries

```sql
-- View all inventory batches
SELECT * FROM inventory_batch ORDER BY product_id, expiry_date;

-- View all orders
SELECT * FROM orders ORDER BY order_id;

-- Check total inventory by product
SELECT product_id, product_name, SUM(quantity) as total_quantity
FROM inventory_batch
GROUP BY product_id, product_name;

-- View orders with their reserved batches
SELECT order_id, product_id, product_name, quantity, status, reserved_batch_ids
FROM orders
ORDER BY order_id DESC;
```

## Testing Scenarios

### Scenario 1: FIFO Allocation
1. Check Smartwatch inventory (3 batches with different expiry dates)
2. Place order for 50 units
3. Verify that batches with earliest expiry dates are used first

### Scenario 2: Multiple Batch Allocation
1. Check Smartphone inventory (2 batches: 29 + 83 units)
2. Place order for 40 units
3. Verify order uses both batches (29 from first, 11 from second)

### Scenario 3: Insufficient Inventory
1. Try to order 500 units of any product
2. Verify error response with available quantity

### Scenario 4: Sequential Orders
1. Place order for 20 Laptops
2. Place another order for 30 Laptops
3. Verify inventory decreases correctly after each order

## Running Tests

```bash
# Run all tests
./gradlew test

# Run with detailed output
./gradlew test --info

# View test report
open build/reports/tests/test/index.html
```
