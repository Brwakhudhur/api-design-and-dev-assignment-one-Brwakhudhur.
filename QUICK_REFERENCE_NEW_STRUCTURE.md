# Quick Reference - New Response Structure

## ✅ Changes Summary

### OLD Structure (Before):
```json
{
  "subtotal": 100.00,
  "total": 90.00,
  "discount": "SAVE10" or null,
  "totalsMatch": false
}
```

### NEW Structure (After):
```json
{
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discountApplied": true,
  "discount": "SAVE10",  // Only when discountApplied=true
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  }
}
```

---

## 📋 New Fields

| Field | Type | Always Present? | Description |
|-------|------|-----------------|-------------|
| `discountApplied` | Boolean | ✅ Yes | true if order has discount |
| `discount` | String/Object | ❌ No | Only when `discountApplied=true` |
| `currency` | String | ✅ Yes | Currency code from properties |
| `consistencyCheck` | Object | ✅ Yes | Replaces `totalsMatch` |
| `consistencyCheck.totalsMatch` | Boolean | ✅ Yes | true if subtotal=total |
| `consistencyCheck.delta` | BigDecimal | ✅ Yes | `abs(total - subtotal)` |

---

## 🔍 Examples

### WITH Discount
```json
{
  "subtotal": 100.00,
  "total": 90.00,
  "currency": "EUR",
  "discountApplied": true,
  "discount": "SAVE10",  // ← Present
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 10.00
  }
}
```

### WITHOUT Discount
```json
{
  "subtotal": 50.00,
  "total": 50.00,
  "currency": "EUR",
  "discountApplied": false,
  // discount field is OMITTED ← Not present
  "consistencyCheck": {
    "totalsMatch": true,
    "delta": 0.00
  }
}
```

---

## 🔄 V1 vs V2 Difference

### V1: Discount as String
```json
{
  "discountApplied": true,
  "discount": "SAVE10"
}
```

### V2: Discount as Object
```json
{
  "discountApplied": true,
  "discount": {
    "code": "SAVE10"
  }
}
```

---

## 🧮 Calculations

### discountApplied
```java
discountApplied = (order.getDiscountCode() != null)
```

### delta
```java
delta = abs(subtotal - total)
```

**Examples**:
- subtotal=100, total=90 → delta=10
- subtotal=50, total=50 → delta=0
- subtotal=75, total=80 → delta=5

### totalsMatch
```java
totalsMatch = (subtotal == total)
```

---

## ✅ Implementation Complete

Files modified:
- ✅ OrderDetailsV1DTO.java
- ✅ OrderDetailsV2DTO.java
- ✅ OrderService.java

Documentation created:
- ✅ DISCOUNT_CONSISTENCY_STRUCTURE.md

**Ready to test!** 🚀

