# POST /api/orders - Success Response (201 Created)

## ✅ Updated Response Structure

The POST endpoint now returns the **full V2 order representation**, matching the GET endpoint structure.

---

## 📊 Complete Success Response Example

### Request
```http
POST /api/orders
Content-Type: application/json
Accept: application/json

{
  "customerId": 1,
  "paymentMethod": "Credit Card",
  "discountCode": "SAVE10",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

### Response (201 Created)
```json
{
  "apiVersion": "v2",
  "orderId": 123,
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
  "total": 53.98,
  "currency": "EUR",
  "discountApplied": true,
  "discount": {
    "code": "SAVE10"
  },
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 6.00
  },
  "links": [
    {
      "rel": "self",
      "href": "/api/orders/123",
      "method": "GET"
    },
    {
      "rel": "create-order",
      "href": "/api/orders",
      "method": "POST"
    },
    {
      "rel": "all-orders",
      "href": "/api/orders",
      "method": "GET"
    }
  ]
}
```

---

## 🔍 Response Fields Explanation

### Core Information
| Field | Type | Description |
|-------|------|-------------|
| `apiVersion` | String | API version identifier - always "v2" for POST responses |
| `orderId` | Integer | Newly created order ID |
| `orderDate` | String | Order creation date (yyyy-MM-dd) |
| `status` | String | Order status (e.g., "Pending", "Shipped") |
| `paymentMethod` | String | Payment method from request |

### Customer Information
| Field | Type | Description |
|-------|------|-------------|
| `customer.customerId` | Integer | Customer ID |
| `customer.displayName` | String | First name + last name initial (e.g., "John D.") |
| `customer.city` | String | Customer city |

### Items Array
| Field | Type | Description |
|-------|------|-------------|
| `items[].productId` | Integer | Product ID |
| `items[].productName` | String | Product name |
| `items[].quantity` | Integer | Quantity ordered |
| `items[].unitPrice` | BigDecimal | Price per unit |
| `items[].lineTotal` | BigDecimal | quantity × unitPrice |

### Pricing Information
| Field | Type | Description |
|-------|------|-------------|
| `itemsCount` | Integer | Total number of items |
| `subtotal` | BigDecimal | Sum of all line totals |
| `total` | BigDecimal | Stored total (may differ if discount applied) |
| `currency` | String | Currency code from pettopia.currency property |

### Discount Information
| Field | Type | Description |
|-------|------|-------------|
| `discountApplied` | Boolean | true if discount code was associated |
| `discount` | Object | Only present when discountApplied=true |
| `discount.code` | String | The discount code (e.g., "SAVE10") |

### Consistency Check
| Field | Type | Description |
|-------|------|-------------|
| `consistencyCheck.totalsMatch` | Boolean | true if subtotal equals total |
| `consistencyCheck.delta` | BigDecimal | Absolute difference: abs(total - subtotal) |

### HATEOAS Links
| Field | Type | Description |
|-------|------|-------------|
| `links[].rel` | String | Relationship (self, create-order, all-orders) |
| `links[].href` | String | URI for the linked resource |
| `links[].method` | String | HTTP method (GET, POST) |

---

## 🔄 Same Structure as GET /api/orders/{orderId}

The POST response follows the **exact same structure** as the GET endpoint V2 response, with the addition of `apiVersion`.

### GET Response (V2)
```bash
GET /api/orders/123
Accept: application/vnd.pettopia.v2+json
```

### POST Response
```bash
POST /api/orders
Content-Type: application/json
```

**Both return identical structure** ✅

---

## 🎯 Key Features

### 1. Full Order Details ✅
- Complete order information immediately available
- No need for follow-up GET request
- All related data included (customer, products, pricing)

### 2. V2 Representation ✅
- Uses V2 discount structure (object with `code`)
- Includes `apiVersion` field
- Structured `consistencyCheck` object

### 3. HATEOAS Links ✅
- `self` - Link to retrieve this order
- `create-order` - Link to create another order
- `all-orders` - Link to view all orders

### 4. Structured Pricing ✅
- Individual line totals
- Calculated subtotal
- Stored total
- Consistency check with delta

---

## 📐 Response Flow

```
1. Client sends POST /api/orders with order data
        ↓
2. OrderService.createOrder() validates and creates order
        ↓
3. OrderService.getOrderById() retrieves full order with relationships
        ↓
4. OrderService.buildOrderDetailsV2() builds complete DTO
        ↓
5. Controller adds apiVersion="v2"
        ↓
6. Controller adds HATEOAS links
        ↓
7. Return 201 Created with full V2 representation
```

---

## 🧪 Test Examples

### Example 1: Order WITH Discount

**Request:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "discountCode": "SAVE10",
    "items": [
      {"productId": 1, "quantity": 2}
    ]
  }'
```

**Response (201 Created):**
```json
{
  "apiVersion": "v2",
  "orderId": 123,
  "subtotal": 59.98,
  "total": 53.98,
  "currency": "EUR",
  "discountApplied": true,
  "discount": {
    "code": "SAVE10"
  },
  "consistencyCheck": {
    "totalsMatch": false,
    "delta": 6.00
  },
  "links": [...]
}
```

---

### Example 2: Order WITHOUT Discount

**Request:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "PayPal",
    "items": [
      {"productId": 5, "quantity": 1}
    ]
  }'
```

**Response (201 Created):**
```json
{
  "apiVersion": "v2",
  "orderId": 124,
  "subtotal": 25.00,
  "total": 25.00,
  "currency": "EUR",
  "discountApplied": false,
  "consistencyCheck": {
    "totalsMatch": true,
    "delta": 0.00
  },
  "links": [...]
}
```

**Note**: `discount` field is omitted when `discountApplied=false`

---

## ⚠️ Error Responses (400 Bad Request)

Error responses remain unchanged:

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

## 📁 Files Modified

1. ✅ **OrderController.java**
   - Changed return type from `CreateOrderResponseDTO` to `OrderDetailsV2DTO`
   - Retrieves full order after creation
   - Builds V2 representation
   - Adds `apiVersion="v2"`
   - Returns 201 Created

2. ✅ **OrderDetailsV2DTO.java**
   - Added `apiVersion` field
   - Added getter/setter for `apiVersion`

---

## ✅ Requirements Met

✅ **201 Created** - Returns HTTP 201 status  
✅ **V2 Representation** - Full V2 structure  
✅ **Same Structure as GET** - Identical to GET /api/orders/{orderId} V2  
✅ **apiVersion** - Includes "v2" identifier  
✅ **Full Order Details** - All fields populated  
✅ **Structured Pricing Object** - consistencyCheck with totalsMatch and delta  
✅ **HATEOAS Links** - self, create-order, all-orders  

---

## 🎉 Complete!

The POST /api/orders endpoint now returns a complete V2 order representation on success, providing all order details in a single response!

**Test it:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [{"productId": 1, "quantity": 2}]
  }'
```

