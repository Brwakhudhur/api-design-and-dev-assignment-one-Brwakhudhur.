# Quick Testing Guide - POST /api/orders

## Start the Application
```bash
cd /Users/brwakh/Documents/GitHub/api-design-and-dev-assignment-one-Brwakhudhur
./mvnw spring-boot:run
```

Wait for: "Started PettopiaApi2026Application..."

---

## ✅ Test 1: SUCCESS - Create Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 2}
    ]
  }'
```

**Expected Response: 201 Created**
```json
{
  "orderId": 123,
  "message": "Order created successfully",
  "links": [...]
}
```

---

## ❌ Test 2: Customer Not Found

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 99999,
    "paymentMethod": "Credit Card",
    "items": [{"productId": 1, "quantity": 1}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Customer not found with ID: 99999",
  ...
}
```

---

## ❌ Test 3: Product Not Found

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [{"productId": 99999, "quantity": 1}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Product not found with ID: 99999",
  ...
}
```

---

## ❌ Test 4: Insufficient Stock

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [{"productId": 1, "quantity": 100000}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Insufficient stock for product: ... (Available: X, Requested: 100000)",
  ...
}
```

---

## ❌ Test 5: Missing Required Fields

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "items": []
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Validation failed for request body.",
  "details": [
    "customerId: customerId is required",
    "paymentMethod: paymentMethod is required",
    "items: items cannot be empty"
  ],
  ...
}
```

---

## ❌ Test 6: Invalid Quantity

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [{"productId": 1, "quantity": 0}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Validation failed for request body.",
  "details": [
    "items[0].quantity: quantity must be at least 1"
  ],
  ...
}
```

---

## ❌ Test 7: Blank Payment Method

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "   ",
    "items": [{"productId": 1, "quantity": 1}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Validation failed for request body.",
  "details": [
    "paymentMethod: paymentMethod cannot be blank"
  ],
  ...
}
```

---

## ❌ Test 8: Invalid Discount Code

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "discountCode": "INVALID123",
    "items": [{"productId": 1, "quantity": 1}]
  }'
```

**Expected Response: 400 Bad Request**
```json
{
  "status": 400,
  "message": "Invalid discount code: INVALID123",
  ...
}
```

---

## All Tests Summary

| Test | Validates | Expected |
|------|-----------|----------|
| 1 | Success case | 201 Created |
| 2 | Customer validation | 400 - Customer not found |
| 3 | Product validation | 400 - Product not found |
| 4 | Stock validation | 400 - Insufficient stock |
| 5 | Request validation | 400 - Multiple field errors |
| 6 | Quantity validation | 400 - Quantity must be >= 1 |
| 7 | Payment method validation | 400 - Cannot be blank |
| 8 | Discount validation | 400 - Invalid discount code |

---

## What Each Test Proves

✅ **Test 1** - Order creation works, stock is updated, HATEOAS links included  
❌ **Test 2** - Customer must exist  
❌ **Test 3** - Product must exist  
❌ **Test 4** - Stock availability is checked  
❌ **Test 5** - Required fields are validated  
❌ **Test 6** - Quantity constraints are enforced  
❌ **Test 7** - Payment method cannot be blank  
❌ **Test 8** - Discount codes are validated  

All error responses include:
- Timestamp
- Status code (400)
- Error description
- Detailed message
- Request path
- Field-level details (where applicable)

