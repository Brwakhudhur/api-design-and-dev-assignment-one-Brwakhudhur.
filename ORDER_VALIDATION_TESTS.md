# POST /api/orders - Validation & Error Handling Tests

## Overview
This document demonstrates all validations and error handling for the Create Order endpoint.

## Endpoint
**POST** `/api/orders`

**Content-Type**: `application/json`  
**Accept**: `application/json`

---

## ✅ SUCCESS RESPONSE (201 Created)

### Valid Request
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "discountCode": "SAVE10",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 5,
      "quantity": 1
    }
  ]
}
```

### Success Response
```json
{
  "orderId": 123,
  "message": "Order created successfully",
  "links": [
    {
      "rel": "self",
      "href": "/api/orders/123",
      "method": "GET"
    },
    {
      "rel": "all-orders",
      "href": "/api/orders",
      "method": "GET"
    }
  ]
}
```

**HTTP Status**: `201 Created`

---

## ❌ REQUEST VALIDATION ERRORS (400 Bad Request)

### 1. Missing Customer ID
```json
{
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "customerId: customerId is required"
  ]
}
```

---

### 2. Missing Payment Method
```json
{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "paymentMethod: paymentMethod is required"
  ]
}
```

---

### 3. Blank Payment Method
```json
{
  "customerId": 1,
  "paymentMethod": "   ",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "paymentMethod: paymentMethod cannot be blank"
  ]
}
```

---

### 4. Missing Items
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card"
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "items: items are required"
  ]
}
```

---

### 5. Empty Items Array
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": []
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "items: items cannot be empty"
  ]
}
```

---

### 6. Missing Product ID
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "quantity": 2
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "items[0].productId: productId is required"
  ]
}
```

---

### 7. Missing Quantity
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "items[0].quantity: quantity is required"
  ]
}
```

---

### 8. Invalid Quantity (Zero or Negative)
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1,
      "quantity": 0
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "path": "/api/orders",
  "details": [
    "items[0].quantity: quantity must be at least 1"
  ]
}
```

---

## ❌ CUSTOMER VALIDATION ERRORS (400 Bad Request)

### 9. Customer Not Found
```json
{
  "customerId": 99999,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Customer not found with ID: 99999",
  "path": "/api/orders"
}
```

---

### 10. Customer Account Not Active
```json
{
  "customerId": 2,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Customer account is not active. Status: banned",
  "path": "/api/orders"
}
```

---

## ❌ PRODUCT VALIDATION ERRORS (400 Bad Request)

### 11. Product Not Found
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 99999,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Product not found with ID: 99999",
  "path": "/api/orders"
}
```

---

### 12. Product Not Active
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 10,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Product is not active: Premium Dog Food (ID: 10)",
  "path": "/api/orders"
}
```

---

### 13. Product Discontinued
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 15,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Product is discontinued: Old Cat Food (ID: 15)",
  "path": "/api/orders"
}
```

---

## ❌ STOCK VALIDATION ERRORS (400 Bad Request)

### 14. Insufficient Stock
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 1,
      "quantity": 100000
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Insufficient stock for product: Premium Dog Food (Available: 50, Requested: 100000)",
  "path": "/api/orders"
}
```

---

## ❌ DISCOUNT CODE VALIDATION ERRORS (400 Bad Request)

### 15. Invalid Discount Code
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "discountCode": "INVALID123",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Invalid discount code: INVALID123",
  "path": "/api/orders"
}
```

---

### 16. Discount Code Not Active
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "discountCode": "EXPIRED",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**Error Response**:
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Discount code is not active: EXPIRED",
  "path": "/api/orders"
}
```

---

## Complete Validation Checklist

### ✅ Request Validation
- [x] Customer ID is required
- [x] Payment method is required
- [x] Payment method cannot be blank
- [x] Items array is required
- [x] Items array cannot be empty
- [x] Product ID is required for each item
- [x] Quantity is required for each item
- [x] Quantity must be at least 1

### ✅ Customer Validation
- [x] Customer must exist
- [x] Customer must be active (not banned or inactive)

### ✅ Product Validation
- [x] Product must exist
- [x] Product must be active
- [x] Product must not be discontinued
- [x] Product must have a price set

### ✅ Stock Validation
- [x] Stock quantity must be available
- [x] Requested quantity must not exceed available stock
- [x] Stock is updated after successful order creation

### ✅ Discount Code Validation (Optional)
- [x] Discount code must exist (if provided)
- [x] Discount code must be active (if provided)

### ✅ Success Response
- [x] Returns 201 Created
- [x] Returns order ID
- [x] Returns success message
- [x] Returns HATEOAS links (self, all-orders)

### ✅ Error Handling
- [x] Returns 400 Bad Request for validation errors
- [x] Returns detailed error messages
- [x] Returns timestamp and request path
- [x] Multiple validation errors are returned together

---

## Testing Commands

### Test with cURL

#### Success Case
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

#### Customer Not Found
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 99999,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 1}
    ]
  }'
```

#### Insufficient Stock
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 100000}
    ]
  }'
```

#### Missing Required Fields
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "items": []
  }'
```

---

## Summary

The POST /api/orders endpoint includes comprehensive validation at multiple levels:

1. **Request Level**: Jakarta Validation annotations on DTOs
2. **Customer Level**: Existence and status checks
3. **Product Level**: Existence, active status, and discontinued status checks
4. **Stock Level**: Availability checks before order creation
5. **Discount Level**: Valid and active discount code checks

All errors return meaningful messages with proper HTTP status codes (400 Bad Request) and are handled by the GlobalExceptionHandler.

