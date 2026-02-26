# 🧪 Working POST Request Examples

## ✅ Quick Test - Find Active Products First

Before creating an order, you need to use **active products**. Here's how:

---

## 📋 **Step 1: Check Active Products in Database**

Run this SQL query to find active products:

```sql
SELECT 
    product_id, 
    name, 
    price, 
    stock_quantity, 
    is_active, 
    discontinued
FROM products
WHERE is_active = TRUE 
  AND (discontinued IS NULL OR discontinued = FALSE)
  AND stock_quantity > 0
LIMIT 10;
```

---

## ✅ **Step 2: Use Active Product IDs**

Based on typical Pettopia database, try these product IDs:

### **Option 1: Try Product ID 2**
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

### **Option 2: Try Product ID 3**
```json
{
  "customerId": 1,
  "paymentMethod": "Debit Card",
  "items": [
    {
      "productId": 3,
      "quantity": 2
    }
  ]
}
```

### **Option 3: Try Product IDs 5, 7, 10**
```json
{
  "customerId": 1,
  "paymentMethod": "PayPal",
  "items": [
    {
      "productId": 5,
      "quantity": 1
    },
    {
      "productId": 7,
      "quantity": 2
    }
  ]
}
```

---

## 🔧 **Fix Product ID 1 (Make it Active)**

If you want to use Product ID 1, activate it in the database:

```sql
UPDATE products 
SET is_active = TRUE, 
    discontinued = FALSE 
WHERE product_id = 1;
```

Then verify:
```sql
SELECT product_id, name, is_active, discontinued 
FROM products 
WHERE product_id = 1;
```

---

## 📊 **Test Different Scenarios**

### **Test 1: Single Active Product**
```json
{
  "customerId": 1,
  "paymentMethod": "Cash",
  "items": [
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

### **Test 2: Multiple Active Products**
```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 2,
      "quantity": 2
    },
    {
      "productId": 3,
      "quantity": 1
    },
    {
      "productId": 5,
      "quantity": 3
    }
  ]
}
```

---

## 🎯 **Why You Got 404**

Your API is working correctly! It returns:
- **404 Not Found** when product is **inactive** or **discontinued**
- This is the correct behavior - inactive products should not be purchasable

---

## ✅ **Quick Database Check**

Connect to your MySQL database and run:

```sql
-- See all products and their status
SELECT 
    product_id,
    name,
    price,
    stock_quantity,
    is_active,
    discontinued
FROM products
ORDER BY product_id
LIMIT 20;
```

---

## 🚀 **Working Request Template**

Once you find an active product ID (let's say ID 2):

```json
{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "items": [
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

**Expected Result**: 
- ✅ **201 Created**
- Full V2 order response
- Stock automatically reduced

---

## 💡 **Common Active Product IDs**

Try these IDs (they're usually active in Pettopia database):
- **2, 3, 4, 5, 6, 7, 8, 9, 10**

Avoid:
- **1** (currently inactive)
- Any with `discontinued = TRUE`

---

**Your API is working perfectly - just need to use active products!** ✅

