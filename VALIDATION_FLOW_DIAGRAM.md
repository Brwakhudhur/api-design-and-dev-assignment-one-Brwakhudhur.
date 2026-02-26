# POST /api/orders - Complete Validation Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     CLIENT SENDS POST REQUEST                            │
│                     POST /api/orders                                     │
│                     Content-Type: application/json                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  LAYER 1: DTO VALIDATION (@Valid)                        │
│                  CreateOrderRequestDTO                                   │
├─────────────────────────────────────────────────────────────────────────┤
│  ✓ customerId is required (@NotNull)                                    │
│  ✓ paymentMethod is required (@NotNull, @NotBlank)                      │
│  ✓ items is required and not empty (@NotNull, @NotEmpty)                │
│  ✓ Each item has productId (@NotNull)                                   │
│  ✓ Each item has quantity >= 1 (@NotNull, @Min(1))                      │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ VALIDATION PASSED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  LAYER 2: CUSTOMER VALIDATION                            │
│                  OrderService.createOrder()                              │
├─────────────────────────────────────────────────────────────────────────┤
│  1. Customer Exists?                                                     │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Customer not found with ID: {id}"                    │
│                                                                           │
│  2. Customer Status = active?                                            │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Customer account is not active. Status: {status}"    │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ CUSTOMER VALIDATED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  LAYER 3: DISCOUNT CODE VALIDATION (Optional)            │
│                  OrderService.createOrder()                              │
├─────────────────────────────────────────────────────────────────────────┤
│  IF discountCode provided:                                               │
│    1. Discount Code Exists?                                              │
│       ├─ YES → Continue                                                  │
│       └─ NO  → throw "Invalid discount code: {code}"                     │
│                                                                           │
│    2. Discount Code Active?                                              │
│       ├─ YES → Continue                                                  │
│       └─ NO  → throw "Discount code is not active: {code}"               │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ DISCOUNT VALIDATED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  LAYER 4: PRODUCT VALIDATION (For Each Item)             │
│                  OrderService.createOrder()                              │
├─────────────────────────────────────────────────────────────────────────┤
│  For EACH item in request.items:                                         │
│                                                                           │
│  1. Product Exists?                                                      │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Product not found with ID: {id}"                     │
│                                                                           │
│  2. Product is Active?                                                   │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Product is not active: {name} (ID: {id})"            │
│                                                                           │
│  3. Product NOT Discontinued?                                            │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Product is discontinued: {name} (ID: {id})"          │
│                                                                           │
│  4. Product Has Price?                                                   │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Product price is not set for: {name}"                │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ ALL PRODUCTS VALIDATED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  LAYER 5: STOCK VALIDATION (For Each Item)               │
│                  OrderService.createOrder()                              │
├─────────────────────────────────────────────────────────────────────────┤
│  For EACH item in request.items:                                         │
│                                                                           │
│  1. Stock Available >= Quantity Requested?                               │
│     ├─ YES → Continue                                                    │
│     └─ NO  → throw "Insufficient stock for product: {name}               │
│                     (Available: {stock}, Requested: {qty})"              │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ ALL STOCK VALIDATED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  ORDER CREATION & STOCK UPDATE                           │
│                  @Transactional                                          │
├─────────────────────────────────────────────────────────────────────────┤
│  1. Calculate total price                                                │
│  2. Create Order entity                                                  │
│  3. Save Order (get orderId)                                             │
│  4. Create OrderItems                                                    │
│  5. Update product stock quantities                                      │
│  6. Save all changes                                                     │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                        ✓ ORDER CREATED
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  SUCCESS RESPONSE (HTTP 201 CREATED)                     │
├─────────────────────────────────────────────────────────────────────────┤
│  {                                                                        │
│    "orderId": 123,                                                       │
│    "message": "Order created successfully",                              │
│    "links": [                                                            │
│      {                                                                   │
│        "rel": "self",                                                    │
│        "href": "/api/orders/123",                                        │
│        "method": "GET"                                                   │
│      },                                                                  │
│      {                                                                   │
│        "rel": "all-orders",                                              │
│        "href": "/api/orders",                                            │
│        "method": "GET"                                                   │
│      }                                                                   │
│    ]                                                                     │
│  }                                                                        │
└─────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════
                           ERROR HANDLING PATH
═══════════════════════════════════════════════════════════════════════════

                    ANY VALIDATION FAILS
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  GlobalExceptionHandler                                  │
│                  @ControllerAdvice                                       │
├─────────────────────────────────────────────────────────────────────────┤
│  IF MethodArgumentNotValidException (DTO validation):                    │
│    → Extract field errors                                                │
│    → Return 400 with details                                             │
│                                                                           │
│  IF IllegalArgumentException (business rules):                           │
│    → Extract error message                                               │
│    → Return 400 with message                                             │
└─────────────────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  ERROR RESPONSE (HTTP 400 BAD REQUEST)                   │
├─────────────────────────────────────────────────────────────────────────┤
│  {                                                                        │
│    "timestamp": "2026-02-26T10:30:00",                                   │
│    "status": 400,                                                        │
│    "error": "400 - Bad Request",                                         │
│    "message": "Detailed error message here",                             │
│    "path": "/api/orders",                                                │
│    "details": ["field1: error1", "field2: error2"]  // if applicable     │
│  }                                                                        │
└─────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════
                    VALIDATION SUMMARY CHECKLIST
═══════════════════════════════════════════════════════════════════════════

✅ REQUEST VALIDATIONS
   ├─ customerId is required
   ├─ paymentMethod is required and not blank
   ├─ items is required and not empty
   ├─ productId is required for each item
   └─ quantity >= 1 for each item

✅ CUSTOMER VALIDATIONS
   ├─ Customer exists
   └─ Customer status is active

✅ PRODUCT VALIDATIONS (per item)
   ├─ Product exists
   ├─ Product is active
   ├─ Product is not discontinued
   └─ Product has price

✅ STOCK VALIDATIONS (per item)
   └─ Stock available >= quantity requested

✅ DISCOUNT VALIDATIONS (optional)
   ├─ Discount code exists (if provided)
   └─ Discount code is active (if provided)

✅ SUCCESS RESPONSE
   ├─ HTTP 201 Created
   ├─ Returns order ID
   ├─ Returns success message
   └─ Returns HATEOAS links

✅ ERROR HANDLING
   ├─ HTTP 400 Bad Request
   ├─ Detailed error messages
   ├─ Timestamp and request path
   └─ Field-level validation errors

