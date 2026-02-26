# Code Location Reference - Stock & Quantity Validations

## ✅ QUANTITY VALIDATION

### Location 1: CreateOrderRequestDTO.java (DTO Level)
**File**: `src/main/java/pettopia/api/com/dtos/CreateOrderRequestDTO.java`  
**Lines**: 71-72

```java
@NotNull(message = "quantity is required")
@Min(value = 1, message = "quantity must be at least 1")
private Integer quantity;
```

**What it does**:
- ✅ Ensures quantity is not null
- ✅ Ensures quantity is an Integer
- ✅ Ensures quantity >= 1
- ✅ Validates BEFORE business logic runs

---

### Location 2: OrderService.java (Service Level - Safety Check)
**File**: `src/main/java/pettopia/api/com/services/OrderService.java`  
**Lines**: 226-228

```java
// Validate quantity
if (itemReq.getQuantity() == null || itemReq.getQuantity() < 1) {
    throw new IllegalArgumentException("Quantity must be at least 1 for product ID: " + itemReq.getProductId());
}
```

**What it does**:
- ✅ Double-checks quantity is valid
- ✅ Additional safety layer
- ✅ Provides product-specific error message

---

## ✅ STOCK VALIDATION

### Location: OrderService.java (Stock Sufficiency Check)
**File**: `src/main/java/pettopia/api/com/services/OrderService.java`  
**Lines**: 243-247

```java
// Check stock availability
if (product.getStockQuantity() == null || product.getStockQuantity() < itemReq.getQuantity()) {
    int available = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
    throw new IllegalArgumentException("Insufficient stock for product: " + product.getName() +
            " (Available: " + available + ", Requested: " + itemReq.getQuantity() + ")");
}
```

**What it does**:
- ✅ Checks: `product.stockQuantity >= requestedQuantity`
- ✅ Handles null stock (treats as 0)
- ✅ Shows clear error: "Available: X, Requested: Y"
- ✅ Prevents overselling

---

## ✅ STOCK UPDATE

### Location: OrderService.java (Stock Deduction)
**File**: `src/main/java/pettopia/api/com/services/OrderService.java`  
**Lines**: 264-265

```java
// Update stock
product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
productRepository.save(product);
```

**What it does**:
- ✅ Deducts ordered quantity from stock
- ✅ Saves updated stock to database
- ✅ Happens AFTER all validations pass

---

## Complete Validation Flow in Code

```
1. REQUEST ARRIVES
   └─→ OrderController.createOrder() receives request

2. DTO VALIDATION (Automatic - Spring @Valid)
   └─→ CreateOrderRequestDTO.OrderItemRequestDTO
       └─→ @NotNull + @Min(1) validates quantity
       
3. SERVICE LAYER VALIDATION
   └─→ OrderService.createOrder()
       ├─→ Line 226-228: Quantity validation
       ├─→ Line 231: Product exists check
       ├─→ Line 235-239: Product active/discontinued check
       └─→ Line 243-247: Stock sufficiency check ✓
       
4. STOCK UPDATE (After validation passes)
   └─→ Line 264-265: stockQuantity -= quantity
   
5. ORDER CREATED
   └─→ Return 201 Created
```

---

## Test Commands to Verify

### ✅ Test Quantity Validation

```bash
# Test 1: Missing quantity
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1}]}'

# Expected: 400 - "quantity is required"
```

```bash
# Test 2: Quantity = 0
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": 0}]}'

# Expected: 400 - "quantity must be at least 1"
```

```bash
# Test 3: Negative quantity
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": -5}]}'

# Expected: 400 - "quantity must be at least 1"
```

---

### ✅ Test Stock Validation

```bash
# Test 4: Insufficient stock (assuming product 1 has < 100000 stock)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": 100000}]}'

# Expected: 400 - "Insufficient stock for product: ... (Available: X, Requested: 100000)"
```

---

### ✅ Test Success Case

```bash
# Test 5: Valid request with sufficient stock
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "paymentMethod": "Credit Card", "items": [{"productId": 1, "quantity": 2}]}'

# Expected: 201 Created
# Stock for product 1 should decrease by 2
```

---

## Summary Table

| Validation | File | Lines | Status |
|------------|------|-------|--------|
| Quantity is required | CreateOrderRequestDTO.java | 71 | ✅ |
| Quantity >= 1 | CreateOrderRequestDTO.java | 72 | ✅ |
| Quantity double-check | OrderService.java | 226-228 | ✅ |
| Stock >= Quantity | OrderService.java | 243-247 | ✅ |
| Stock update | OrderService.java | 264-265 | ✅ |

---

## ✅ CONFIRMED: All Validations Implemented

**Quantity Validation**:
- ✅ Must be provided (@NotNull)
- ✅ Must be Integer type
- ✅ Must be >= 1 (@Min(1))

**Stock Validation**:
- ✅ product.stockQuantity >= request.quantity
- ✅ Clear error messages
- ✅ Stock automatically updated

**All requirements met!** 🎉

