# 404 Not Found - Resource Validation

## ✅ Implementation Complete

The Order API now returns **404 Not Found** for non-existent or unavailable resources, following RESTful best practices.

---

## 🎯 What Returns 404

### 1. Customer Not Found
**Request**:
```bash
POST /api/orders
{
  "customerId": 99999,
  "paymentMethod": "Credit Card",
  "items": [{"productId": 1, "quantity": 1}]
}
```

**Response**: `404 Not Found`
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "404 - Not Found",
  "message": "Customer not found with ID: 99999",
  "path": "/api/orders"
}
```

---

### 2. Product Not Found
**Request**:
```bash
POST /api/orders
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [{"productId": 99999, "quantity": 1}]
}
```

**Response**: `404 Not Found`
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "404 - Not Found",
  "message": "Product not found with ID: 99999",
  "path": "/api/orders"
}
```

---

### 3. Product Inactive (Treated as Not Found)
**Request**:
```bash
POST /api/orders
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [{"productId": 10, "quantity": 1}]
}
```

**Response**: `404 Not Found`
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "404 - Not Found",
  "message": "Product is not available (inactive): Premium Dog Food (ID: 10)",
  "path": "/api/orders"
}
```

---

### 4. Product Discontinued (Treated as Not Found)
**Request**:
```bash
POST /api/orders
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [{"productId": 15, "quantity": 1}]
}
```

**Response**: `404 Not Found`
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "404 - Not Found",
  "message": "Product is not available (discontinued): Old Cat Food (ID: 15)",
  "path": "/api/orders"
}
```

---

### 5. Order Not Found (GET Endpoint)
**Request**:
```bash
GET /api/orders/99999
Accept: application/json
```

**Response**: `404 Not Found`
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "404 - Not Found",
  "message": "Order not found with ID: 99999",
  "path": "/api/orders/99999"
}
```

---

## 🎯 What Returns 400 Bad Request

These remain as 400 because they are **client input errors**, not missing resources:

### 1. Insufficient Stock
```json
{
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Insufficient stock for product: Dog Food (Available: 50, Requested: 100)"
}
```
**Reason**: Resource exists, but business rule prevents the action

---

### 2. Customer Account Not Active
```json
{
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Customer account is not active. Status: banned"
}
```
**Reason**: Resource exists, but status prevents the action

---

### 3. Invalid Discount Code
```json
{
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Invalid discount code: INVALID123"
}
```
**Reason**: Optional field validation failure

---

### 4. Validation Errors
```json
{
  "status": 400,
  "error": "400 - Bad Request",
  "message": "Validation failed for request body.",
  "details": [
    "quantity: quantity must be at least 1"
  ]
}
```
**Reason**: Request format/validation errors

---

## 📊 HTTP Status Code Logic

| Scenario | HTTP Status | Reason |
|----------|-------------|--------|
| Customer doesn't exist | `404 Not Found` | Resource not found |
| Product doesn't exist | `404 Not Found` | Resource not found |
| Product is inactive | `404 Not Found` | Resource unavailable (treated as not found) |
| Product is discontinued | `404 Not Found` | Resource unavailable (treated as not found) |
| Order doesn't exist (GET) | `404 Not Found` | Resource not found |
| Insufficient stock | `400 Bad Request` | Business rule violation |
| Customer not active | `400 Bad Request` | Business rule violation |
| Invalid discount code | `400 Bad Request` | Optional field validation |
| Missing required fields | `400 Bad Request` | Request validation error |
| Invalid quantity | `400 Bad Request` | Request validation error |

---

## 🔧 Implementation Details

### New Exception Class
**ResourceNotFoundException.java**
```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceType, Object id) {
        super(String.format("%s not found with ID: %s", resourceType, id));
    }
}
```

### Global Exception Handler
**GlobalExceptionHandler.java**
```java
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ApiErrorDTO> handleResourceNotFound(
    ResourceNotFoundException ex, HttpServletRequest req) {
    
    ApiErrorDTO err = base(req, 404, "404 - Not Found", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
}
```

### Service Layer Updates
**OrderService.java**
```java
// Customer not found → 404
Customer customer = customerRepository.findById(request.getCustomerId())
    .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

// Product not found → 404
Product product = productRepository.findById(itemReq.getProductId())
    .orElseThrow(() -> new ResourceNotFoundException("Product", itemReq.getProductId()));

// Inactive product → 404 (treated as not found)
if (!Boolean.TRUE.equals(product.getIsActive())) {
    throw new ResourceNotFoundException(
        String.format("Product is not available (inactive): %s (ID: %s)", 
            product.getName(), product.getProductId())
    );
}

// Discontinued product → 404 (treated as not found)
if (Boolean.TRUE.equals(product.getDiscontinued())) {
    throw new ResourceNotFoundException(
        String.format("Product is not available (discontinued): %s (ID: %s)", 
            product.getName(), product.getProductId())
    );
}
```

### Controller Layer Updates
**OrderController.java**
```java
// Order not found → 404
if (order == null) {
    throw new ResourceNotFoundException("Order", orderId);
}
```

---

## 🧪 Test Scenarios

### Test 1: Customer Not Found
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 99999, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": 1}]}'
```
**Expected**: `404 Not Found` with message "Customer not found with ID: 99999"

---

### Test 2: Product Not Found
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 99999, "quantity": 1}]}'
```
**Expected**: `404 Not Found` with message "Product not found with ID: 99999"

---

### Test 3: Product Inactive
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 10, "quantity": 1}]}'
```
**Expected**: `404 Not Found` with message "Product is not available (inactive)..."

---

### Test 4: Product Discontinued
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 15, "quantity": 1}]}'
```
**Expected**: `404 Not Found` with message "Product is not available (discontinued)..."

---

### Test 5: Order Not Found (GET)
```bash
curl -H "Accept: application/json" http://localhost:8080/api/orders/99999
```
**Expected**: `404 Not Found` with message "Order not found with ID: 99999"

---

### Test 6: Insufficient Stock (Still 400)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": 100000}]}'
```
**Expected**: `400 Bad Request` with message "Insufficient stock..."

---

## 📁 Files Modified

1. ✅ **ResourceNotFoundException.java** (NEW)
   - Custom exception for 404 responses
   
2. ✅ **GlobalExceptionHandler.java**
   - Added handler for ResourceNotFoundException
   - Returns 404 status with proper error response

3. ✅ **OrderService.java**
   - Throws ResourceNotFoundException for customer not found
   - Throws ResourceNotFoundException for product not found
   - Throws ResourceNotFoundException for inactive products
   - Throws ResourceNotFoundException for discontinued products

4. ✅ **OrderController.java**
   - Throws ResourceNotFoundException for order not found (GET endpoints)

---

## ✅ RESTful Best Practices

Following REST conventions:
- **404 Not Found** - Resource doesn't exist or is unavailable
- **400 Bad Request** - Request is malformed or violates business rules

**Why inactive/discontinued products return 404:**
- From a client perspective, these products are not available for purchase
- They effectively "don't exist" in the purchasable catalog
- This is clearer than a generic "bad request" error

---

## 🎉 IMPLEMENTATION COMPLETE!

**All resource validation now returns proper HTTP status codes:**
✅ 404 for non-existent resources  
✅ 404 for inactive products  
✅ 404 for discontinued products  
✅ 400 for business rule violations  
✅ 400 for request validation errors  

**Your API now follows RESTful best practices!** 🚀

