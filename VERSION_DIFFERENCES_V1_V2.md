# Version Differences - V1 vs V2 (HATEOAS Requirements)

## Overview
The primary difference between Version 1 and Version 2 is the **discount field structure**.

Both versions include: `discountCode`, `subtotal`, `total`, and `totalsMatch`, but V2 structures the discount information differently.

---

## 📊 Side-by-Side Comparison

### Common Fields (Same in Both Versions)
- `orderId` (Integer)
- `orderDate` (String - "yyyy-MM-dd")
- `status` (String - e.g., "Pending", "Delivered")
- `paymentMethod` (String)
- `customer` (Object with customerId, displayName, city)
- `items` (Array of order items)
- `itemsCount` (Integer)
- **`subtotal`** (BigDecimal - sum of all line totals)
- **`total`** (BigDecimal - stored order total from database)
- **`totalsMatch`** (Boolean - true if subtotal equals total)
- `links` (Array of HATEOAS links)

---

## 🔄 PRIMARY DIFFERENCE: Discount Field

### Version 1 (V1) - Simple String
**Accept Header**: `application/vnd.pettopia.v1+json`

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
  "subtotal": 59.98,
  "total": 59.98,
  "discount": "SAVE10",
  "totalsMatch": true,
  "links": [...]
}
```

**V1 Discount Field**:
- **Type**: String or null
- **When discount applied**: `"discount": "SAVE10"`
- **When no discount**: `"discount": null` (or omitted)

---

### Version 2 (V2) - Structured Object
**Accept Header**: `application/vnd.pettopia.v2+json` or `application/json` (DEFAULT)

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
  "subtotal": 59.98,
  "total": 59.98,
  "discount": {
    "applied": true,
    "code": "SAVE10"
  },
  "totalsMatch": true,
  "links": [...]
}
```

**V2 Discount Field**:
- **Type**: Object with two properties
  - `applied` (Boolean) - indicates if discount was applied
  - `code` (String or null) - the discount code
- **When discount applied**:
  ```json
  "discount": {
    "applied": true,
    "code": "SAVE10"
  }
  ```
- **When no discount**:
  ```json
  "discount": {
    "applied": false,
    "code": null
  }
  ```

---

## 📋 Detailed Field Breakdown

### Discount Code Field

| Aspect | V1 | V2 |
|--------|----|----|
| **Structure** | Simple string | Object with two fields |
| **Type** | `String` | `Object { Boolean applied, String code }` |
| **With Discount** | `"SAVE10"` | `{ "applied": true, "code": "SAVE10" }` |
| **Without Discount** | `null` | `{ "applied": false, "code": null }` |
| **Field Name** | `discount` | `discount` |

### Subtotal Field (Same in Both)

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `subtotal` | BigDecimal | Sum of all line totals (calculated) | `59.98` |

**Calculation**: 
```
subtotal = sum of (quantity × unitPrice) for all items
```

### Total Field (Same in Both)

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `total` | BigDecimal | Stored total from orders table | `59.98` |

**Source**: Directly from `orders.total` in database

### TotalsMatch Field (Same in Both)

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `totalsMatch` | Boolean | True if subtotal equals total | `true` |

**Calculation**: 
```
totalsMatch = (subtotal == total)
```

---

## 🎯 Example Scenarios

### Scenario 1: Order WITH Discount

#### V1 Response:
```json
{
  "orderId": 100,
  "subtotal": 100.00,
  "total": 90.00,
  "discount": "SAVE10",
  "totalsMatch": false
}
```

#### V2 Response:
```json
{
  "orderId": 100,
  "subtotal": 100.00,
  "total": 90.00,
  "discount": {
    "applied": true,
    "code": "SAVE10"
  },
  "totalsMatch": false
}
```

**Note**: `totalsMatch = false` because discount reduced total from 100 to 90

---

### Scenario 2: Order WITHOUT Discount

#### V1 Response:
```json
{
  "orderId": 101,
  "subtotal": 50.00,
  "total": 50.00,
  "discount": null,
  "totalsMatch": true
}
```

#### V2 Response:
```json
{
  "orderId": 101,
  "subtotal": 50.00,
  "total": 50.00,
  "discount": {
    "applied": false,
    "code": null
  },
  "totalsMatch": true
}
```

**Note**: `totalsMatch = true` because no discount was applied

---

## 🔧 Implementation Details

### V1 DTO (OrderDetailsV1DTO.java)
```java
private String discount; // Simple string field
```

### V2 DTO (OrderDetailsV2DTO.java)
```java
private DiscountInfoDTO discount; // Nested object

public static class DiscountInfoDTO {
    private Boolean applied;
    private String code;
}
```

---

## 📡 API Endpoints

### GET Order Details V1
```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v1+json"
```

### GET Order Details V2 (Default)
```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v2+json"

# Or simply:
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/json"
```

---

## 🎨 Why the Difference?

### V1 (Simple String)
- **Pros**: Simple, easy to parse
- **Cons**: Can't distinguish between "no discount" and "discount not loaded"

### V2 (Structured Object)
- **Pros**: 
  - Explicit `applied` flag makes it clear if discount was used
  - Better for future extensibility (can add discount amount, percentage, etc.)
  - More semantic and self-documenting
- **Cons**: Slightly more complex structure

---

## ✅ Summary Table

| Feature | V1 | V2 |
|---------|----|----|
| **Discount Structure** | String | Object |
| **Discount with code** | `"SAVE10"` | `{"applied": true, "code": "SAVE10"}` |
| **Discount without code** | `null` | `{"applied": false, "code": null}` |
| **Subtotal** | ✅ Same | ✅ Same |
| **Total** | ✅ Same | ✅ Same |
| **TotalsMatch** | ✅ Same | ✅ Same |
| **HATEOAS Links** | ✅ Same | ✅ Same |
| **Default Version** | No | ✅ Yes |

---

## 🧪 Test Both Versions

```bash
# Test V1
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v1+json" | jq '.discount'

# Output: "SAVE10" or null

# Test V2
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v2+json" | jq '.discount'

# Output: {"applied": true, "code": "SAVE10"} or {"applied": false, "code": null}
```

---

## ✅ Both Versions Fully Implemented

**V1**: `OrderDetailsV1DTO.java` - Simple string discount  
**V2**: `OrderDetailsV2DTO.java` - Structured discount object  

**Both include**: discountCode, subtotal, total, totalsMatch, and HATEOAS links! 🚀

