# Updated Response Structure - discountApplied & consistencyCheck

## ✅ NEW STRUCTURE IMPLEMENTED

The Order API responses (V1 and V2) have been updated with the following changes:

1. **`discountApplied`** - Boolean field indicating if a discount is associated with the order
2. **`discount`** - Only included when `discountApplied=true`
3. **`consistencyCheck`** - Structured object replacing `totalsMatch`

---

## 📊 V1 Response Structure

### Example WITH Discount
```json
{
  "orderId": 1,
  "orderDate": "2026-02-26",
  "status": "Pending",
  "paymentMethod": "Credit Card",
  "customer": {
    "customerId": 1,
    "displayName": "John D.",
    "city": "Dublin"
  },
  "items": [
    {
      "productId": 1,
      "productName": "Premium Dog Food",
      "quantity": 2,
      "unitPrice": 29.99,
      "lineTotal": 59.98
    }
  ],
  "itemsCount": 1,
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discountApplied": true,
  "discount": "SAVE10",
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  },
  "links": [...]
}
```

### Example WITHOUT Discount
```json
{
  "orderId": 2,
  "orderDate": "2026-02-26",
  "status": "Delivered",
  "paymentMethod": "PayPal",
  "customer": {...},
  "items": [...],
  "itemsCount": 1,
  "subtotal": 50.00,
  "total": 50.00,
  "currency": "EUR",
  "discountApplied": false,
  "consistencyCheck": {
    "totalsMatch": true,
    "delta": 0.00
  },
  "links": [...]
}
```

**Note**: `discount` field is **NOT included** when `discountApplied=false`

---

## 📊 V2 Response Structure

### Example WITH Discount
```json
{
  "orderId": 1,
  "orderDate": "2026-02-26",
  "status": "Pending",
  "paymentMethod": "Credit Card",
  "customer": {
    "customerId": 1,
    "displayName": "John D.",
    "city": "Dublin"
  },
  "items": [
    {
      "productId": 1,
      "productName": "Premium Dog Food",
      "quantity": 2,
      "unitPrice": 29.99,
      "lineTotal": 59.98
    }
  ],
  "itemsCount": 1,
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discountApplied": true,
  "discount": {
    "code": "SAVE10"
  },
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  },
  "links": [...]
}
```

### Example WITHOUT Discount
```json
{
  "orderId": 2,
  "orderDate": "2026-02-26",
  "status": "Delivered",
  "paymentMethod": "PayPal",
  "customer": {...},
  "items": [...],
  "itemsCount": 1,
  "subtotal": 50.00,
  "total": 50.00,
  "currency": "EUR",
  "discountApplied": false,
  "consistencyCheck": {
    "totalsMatch": true,
    "delta": 0.00
  },
  "links": [...]
}
```

**Note**: `discount` object is **NOT included** when `discountApplied=false`

---

## 🔍 Field Descriptions

### `discountApplied` (Boolean)
- **Type**: Boolean
- **Required**: Yes (always present)
- **Description**: Indicates whether the order has an associated discount
- **Values**:
  - `true` - Order has a discount code
  - `false` - No discount applied

### `discount` (Conditional)
- **Type**: String (V1) or Object (V2)
- **Required**: Only when `discountApplied=true`
- **Description**: The discount code associated with the order
- **V1 Structure**: Simple string (e.g., `"SAVE10"`)
- **V2 Structure**: Object with `code` property (e.g., `{"code": "SAVE10"}`)
- **Important**: This field is **OMITTED** when `discountApplied=false`

### `consistencyCheck` (Object)
- **Type**: Object
- **Required**: Yes (always present)
- **Description**: Structured object containing consistency validation
- **Properties**:
  - **`totalsMatch`** (Boolean):
    - `true` if stored total equals derived subtotal
    - `false` if they differ
  - **`delta`** (BigDecimal):
    - Absolute difference between stored total and derived subtotal
    - Calculation: `abs(total - subtotal)`
    - Example: If subtotal=100.00 and total=90.00, delta=10.00

---

## 📐 Calculations

### Delta Calculation
```java
BigDecimal delta = subtotal.subtract(order.getTotal()).abs();
```

**Examples**:
- subtotal=100.00, total=90.00 → delta=10.00
- subtotal=50.00, total=50.00 → delta=0.00
- subtotal=75.50, total=80.00 → delta=4.50

### TotalsMatch Calculation
```java
boolean totalsMatch = subtotal.compareTo(order.getTotal()) == 0;
```

**Examples**:
- subtotal=100.00, total=90.00 → totalsMatch=false
- subtotal=50.00, total=50.00 → totalsMatch=true

---

## 🔄 Version Differences Summary

| Field | V1 | V2 | Always Present |
|-------|----|----|----------------|
| `discountApplied` | Boolean | Boolean | ✅ Yes |
| `discount` | String | Object `{code}` | ❌ Only when `discountApplied=true` |
| `consistencyCheck` | Object | Object | ✅ Yes |
| `consistencyCheck.totalsMatch` | Boolean | Boolean | ✅ Yes |
| `consistencyCheck.delta` | BigDecimal | BigDecimal | ✅ Yes |

---

## 🧪 Test Scenarios

### Scenario 1: Order WITH Discount (10% off)
```
Subtotal: 100.00
Total: 90.00
Discount Code: "SAVE10"

Response:
{
  "discountApplied": true,
  "discount": "SAVE10" (V1) or {"code": "SAVE10"} (V2),
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  }
}
```

### Scenario 2: Order WITHOUT Discount
```
Subtotal: 50.00
Total: 50.00
Discount Code: null

Response:
{
  "discountApplied": false,
  // "discount" field is OMITTED
  "consistencyCheck": {
    "totalsMatch": true,
    "delta": 0.00
  }
}
```

### Scenario 3: Order WITH Discount + Rounding Difference
```
Subtotal: 99.97
Total: 89.97
Discount Code: "SAVE10"

Response:
{
  "discountApplied": true,
  "discount": "SAVE10",
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  }
}
```

---

## 📁 Implementation Files

### DTOs
1. **OrderDetailsV1DTO.java**
   - Added `discountApplied` (Boolean)
   - `discount` is String, conditional
   - Added `ConsistencyCheck` nested class
   - Removed `totalsMatch` (now in consistencyCheck)

2. **OrderDetailsV2DTO.java**
   - Added `discountApplied` (Boolean)
   - `discount` is Object, conditional
   - Updated `DiscountInfoDTO` (removed `applied`, kept only `code`)
   - Added `ConsistencyCheck` nested class
   - Removed `totalsMatch` (now in consistencyCheck)

### Service
**OrderService.java**
- Updated `buildOrderDetailsV1()`:
  - Sets `discountApplied` based on `order.getDiscountCode() != null`
  - Only sets `discount` when `discountApplied=true`
  - Creates `ConsistencyCheck` object with `totalsMatch` and `delta`

- Updated `buildOrderDetailsV2()`:
  - Sets `discountApplied` based on `order.getDiscountCode() != null`
  - Only sets `discount` object when `discountApplied=true`
  - Creates `ConsistencyCheck` object with `totalsMatch` and `delta`

---

## 🎯 Key Features

✅ **`discountApplied`** - Clear boolean flag  
✅ **Conditional `discount`** - Only present when true (cleaner JSON)  
✅ **`consistencyCheck`** - Structured validation object  
✅ **`delta`** - Shows exact difference in totals  
✅ **Same structure in V1 and V2** - Except discount format  

---

## 🧪 Quick Tests

### Test V1 Response
```bash
curl -H "Accept: application/vnd.pettopia.v1+json" \
  http://localhost:8080/api/orders/1 | jq '{discountApplied, discount, consistencyCheck}'
```

### Test V2 Response
```bash
curl -H "Accept: application/vnd.pettopia.v2+json" \
  http://localhost:8080/api/orders/1 | jq '{discountApplied, discount, consistencyCheck}'
```

---

## ✅ COMPLETE

All changes implemented and ready for testing! 🚀

**Key Changes**:
1. ✅ `discountApplied` boolean added
2. ✅ `discount` only included when `discountApplied=true`
3. ✅ `consistencyCheck` object with `totalsMatch` and `delta`
4. ✅ Same logic in both V1 and V2

