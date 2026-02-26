# Version Differences - Visual Comparison

## 🔄 PRIMARY DIFFERENCE: Discount Field Structure

```
┌─────────────────────────────────────────────────────────────────┐
│                    VERSION 1 (V1)                                │
│          Accept: application/vnd.pettopia.v1+json                │
└─────────────────────────────────────────────────────────────────┘

{
  "orderId": 1,
  "orderDate": "2026-02-26",
  "status": "Pending",
  "paymentMethod": "Credit Card",
  "customer": { ... },
  "items": [ ... ],
  "itemsCount": 1,
  "subtotal": 100.00,           ← Same in both versions
  "total": 90.00,               ← Same in both versions
  "currency": "EUR",            ← Same in both versions (from pettopia.currency)
  "discount": "SAVE10",         ← ⚠️ DIFFERENCE: Simple string
  "totalsMatch": false,         ← Same in both versions
  "links": [ ... ]              ← Same in both versions
}

─────────────────────────────────────────────────────────────────

┌─────────────────────────────────────────────────────────────────┐
│                    VERSION 2 (V2) - DEFAULT                      │
│    Accept: application/vnd.pettopia.v2+json or application/json  │
└─────────────────────────────────────────────────────────────────┘

{
  "orderId": 1,
  "orderDate": "2026-02-26",
  "status": "Pending",
  "paymentMethod": "Credit Card",
  "customer": { ... },
  "items": [ ... ],
  "itemsCount": 1,
  "subtotal": 100.00,           ← Same in both versions
  "total": 90.00,               ← Same in both versions
  "currency": "EUR",            ← Same in both versions (from pettopia.currency)
  "discount": {                 ← ⚠️ DIFFERENCE: Structured object
    "applied": true,
    "code": "SAVE10"
  },
  "totalsMatch": false,         ← Same in both versions
  "links": [ ... ]              ← Same in both versions
}
```

---

## 📊 Field Comparison Table

| Field | Type | V1 Example | V2 Example | Notes |
|-------|------|------------|------------|-------|
| `orderId` | Integer | `1` | `1` | ✅ Same |
| `orderDate` | String | `"2026-02-26"` | `"2026-02-26"` | ✅ Same |
| `status` | String | `"Pending"` | `"Pending"` | ✅ Same |
| `paymentMethod` | String | `"Credit Card"` | `"Credit Card"` | ✅ Same |
| `customer` | Object | `{...}` | `{...}` | ✅ Same |
| `items` | Array | `[...]` | `[...]` | ✅ Same |
| `itemsCount` | Integer | `1` | `1` | ✅ Same |
| **`subtotal`** | BigDecimal | `100.00` | `100.00` | ✅ Same - Calculated |
| **`total`** | BigDecimal | `90.00` | `90.00` | ✅ Same - From DB |
| **`currency`** | String | `"EUR"` | `"EUR"` | ✅ Same - From pettopia.currency |
| **`discount`** | **Different** | `"SAVE10"` | `{"applied": true, "code": "SAVE10"}` | ⚠️ **DIFFERENT** |
| **`totalsMatch`** | Boolean | `false` | `false` | ✅ Same - Comparison |
| `links` | Array | `[...]` | `[...]` | ✅ Same - HATEOAS |

---

## 💡 Discount Field - The ONLY Difference

### V1: Simple String
```json
"discount": "SAVE10"
```
or
```json
"discount": null
```

### V2: Structured Object
```json
"discount": {
  "applied": true,
  "code": "SAVE10"
}
```
or
```json
"discount": {
  "applied": false,
  "code": null
}
```

---

## 📐 Calculations (Same in Both Versions)

### Subtotal Calculation
```
subtotal = Σ (item.quantity × item.unitPrice)
```

**Example**:
- Item 1: 2 × $29.99 = $59.98
- Item 2: 1 × $40.00 = $40.00
- **Subtotal = $99.98**

### Total Field
```
total = value from orders.total column (stored in database)
```

### TotalsMatch Calculation
```
totalsMatch = (subtotal == total)
```

**Examples**:
- If `subtotal = 100.00` and `total = 100.00` → `totalsMatch = true`
- If `subtotal = 100.00` and `total = 90.00` → `totalsMatch = false` (discount applied)

---

## 🧪 Testing Examples

### Test 1: Order WITH Discount

#### Request V1:
```bash
curl -H "Accept: application/vnd.pettopia.v1+json" \
  http://localhost:8080/api/orders/1
```

#### Response V1:
```json
{
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discount": "SAVE10",
  "totalsMatch": false
}
```

#### Request V2:
```bash
curl -H "Accept: application/vnd.pettopia.v2+json" \
  http://localhost:8080/api/orders/1
```

#### Response V2:
```json
{
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discount": {
    "applied": true,
    "code": "SAVE10"
  },
  "totalsMatch": false
}
```

---

### Test 2: Order WITHOUT Discount

#### Response V1:
```json
{
  "subtotal": 50.00,
  "total": 50.00,
  "discount": null,
  "totalsMatch": true
}
```

#### Response V2:
```json
{
  "subtotal": 50.00,
  "total": 50.00,
  "discount": {
    "applied": false,
    "code": null
  },
  "totalsMatch": true
}
```

---

## ✅ Summary: What's Different?

| Aspect | V1 | V2 |
|--------|----|----|
| **Discount Structure** | String | Object |
| **Everything Else** | ✅ Identical | ✅ Identical |

### Fields That Are SAME in Both:
✅ `orderId`  
✅ `orderDate`  
✅ `status`  
✅ `paymentMethod`  
✅ `customer`  
✅ `items`  
✅ `itemsCount`  
✅ **`subtotal`** (calculated sum)  
✅ **`total`** (stored value)  
✅ **`currency`** (from pettopia.currency property)  
✅ **`totalsMatch`** (comparison boolean)  
✅ `links` (HATEOAS)  

### Fields That Are DIFFERENT:
⚠️ **`discount`** - String in V1, Object in V2

---

## 🎯 Quick Reference

**To get V1 response**:
```bash
curl -H "Accept: application/vnd.pettopia.v1+json" \
  http://localhost:8080/api/orders/1
```

**To get V2 response (default)**:
```bash
curl -H "Accept: application/vnd.pettopia.v2+json" \
  http://localhost:8080/api/orders/1

# Or simply:
curl -H "Accept: application/json" \
  http://localhost:8080/api/orders/1
```

---

## ✅ CONFIRMED

Both versions include:
- ✅ `discountCode` (structured differently)
- ✅ `subtotal` (calculated)
- ✅ `total` (from database)
- ✅ `currency` (from pettopia.currency property - "EUR")
- ✅ `totalsMatch` (boolean comparison)

**The ONLY difference is the discount field structure!** 🎉

