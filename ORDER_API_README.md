# Order Management API - Implementation Guide

## Overview
This implementation demonstrates **Dependency Injection** principles (similar to Microsoft Unity) using Spring Framework's IoC container. The API provides order management functionality with media-type versioning and HATEOAS support.

## Dependency Injection Architecture

### How Spring's IoC Container Works (Similar to Unity)

Just like Unity in .NET, Spring uses an **Inversion of Control (IoC) Container** to manage object creation and dependency injection.

#### Example from the OrderController:

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    // Constructor Injection - Spring automatically injects OrderService
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
}
```

#### Example from the OrderService:

```java
@Service
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final OrderStatusRepository orderStatusRepository;
    
    // Constructor Injection - Spring resolves all dependencies
    @Autowired
    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        DiscountCodeRepository discountCodeRepository,
                        OrderStatusRepository orderStatusRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.orderStatusRepository = orderStatusRepository;
    }
}
```

### Dependency Graph

Spring automatically resolves the dependency graph:

```
OrderController
    └── OrderService
            ├── OrderRepository (JpaRepository)
            ├── CustomerRepository (JpaRepository)
            ├── ProductRepository (JpaRepository)
            ├── DiscountCodeRepository (JpaRepository)
            └── OrderStatusRepository (JpaRepository)
```

### Benefits of Dependency Injection

1. **Loose Coupling**: Controllers depend on interfaces (OrderService), not concrete implementations
2. **Testability**: Easy to mock dependencies for unit testing
3. **Maintainability**: Changes to dependencies don't affect client classes
4. **Single Responsibility**: Each class has one clear purpose
5. **Late Binding**: Can swap implementations without recompiling

## API Endpoints

### 1. Retrieve Order Details - GET /api/orders/{orderId}

#### Version 1 (V1)
**Accept Header**: `application/vnd.pettopia.v1+json`

**Response Structure**:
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
      "productName": "Dog Food Premium",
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
  "links": [
    {
      "rel": "self",
      "href": "/api/orders/1",
      "method": "GET"
    },
    {
      "rel": "create-order",
      "href": "/api/orders",
      "method": "POST"
    }
  ]
}
```

#### Version 2 (V2) - DEFAULT
**Accept Header**: `application/vnd.pettopia.v2+json` or `application/json`

**Response Structure** (discount is an object):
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
      "productName": "Dog Food Premium",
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
  "links": [
    {
      "rel": "self",
      "href": "/api/orders/1",
      "method": "GET"
    },
    {
      "rel": "create-order",
      "href": "/api/orders",
      "method": "POST"
    }
  ]
}
```

**Status Codes**:
- `200 OK`: Order found and returned
- `404 Not Found`: Order does not exist
- `406 Not Acceptable`: Unsupported Accept header

### 2. Create Order - POST /api/orders

**Request Body**:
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

**Response** (201 Created):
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

### Business Rules

The following business rules are enforced:

1. **Customer Validation**: Customer must exist
2. **Product Validation**: Each product must exist
3. **Product Sellability**: Products must be active and not discontinued
4. **Stock Availability**: Sufficient stock must exist for all items
5. **Discount Validation**: If provided, discount code must be valid and active

**Status Codes**:
- `201 Created`: Order created successfully
- `400 Bad Request`: Validation failed or business rule violated
  - Customer not found
  - Product not found
  - Product not active
  - Product discontinued
  - Insufficient stock
  - Invalid discount code
  - Discount code not active

## Testing the API

### Test Order Retrieval V1

```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v1+json"
```

### Test Order Retrieval V2 (Default)

```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v2+json"
```

or simply:

```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/json"
```

### Test Order Creation

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "discountCode": "SAVE10",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

### Test Validation Errors

```bash
# Missing required fields
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "items": []
  }'
```

### Test Business Rule Violations

```bash
# Non-existent customer
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 99999,
    "paymentMethod": "Credit Card",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

## HATEOAS Implementation

All responses include HATEOAS links for discoverability:

- **self**: Link to the current resource
- **create-order**: Link to create a new order
- **all-orders**: Link to view all orders (endpoint placeholder)

Example:
```json
"links": [
  {
    "rel": "self",
    "href": "/api/orders/1",
    "method": "GET"
  },
  {
    "rel": "create-order",
    "href": "/api/orders",
    "method": "POST"
  }
]
```

## Key Design Patterns Used

### 1. Dependency Injection (Constructor Injection)
All dependencies are injected through constructors, following the Dependency Inversion Principle.

### 2. Repository Pattern
Data access is abstracted through repository interfaces (OrderRepository, CustomerRepository, etc.).

### 3. Service Layer Pattern
Business logic is encapsulated in service classes (OrderService).

### 4. DTO Pattern
Data Transfer Objects are used to shape the API responses and requests.

### 5. SOLID Principles
- **Single Responsibility**: Each class has one clear purpose
- **Open/Closed**: Easy to extend without modification
- **Liskov Substitution**: Interfaces can be swapped
- **Interface Segregation**: Small, focused interfaces
- **Dependency Inversion**: Depend on abstractions, not concrete classes

## Files Created

### DTOs
- `OrderCustomerDTO.java` - Customer information in order response
- `OrderItemDTO.java` - Order line item information
- `HateoasLink.java` - HATEOAS link structure
- `OrderDetailsV1DTO.java` - V1 response format (discount as string)
- `OrderDetailsV2DTO.java` - V2 response format (discount as object)
- `CreateOrderRequestDTO.java` - Request body for creating orders
- `CreateOrderResponseDTO.java` - Response for created orders

### Repositories
- `OrderRepository.java` - Order data access
- `CustomerRepository.java` - Customer data access
- `DiscountCodeRepository.java` - Discount code data access
- `OrderStatusRepository.java` - Order status data access

### Services
- `OrderService.java` - Order business logic

### Controllers
- `OrderController.java` - REST API endpoints

## Summary

This implementation demonstrates:
✅ **Dependency Injection** using Spring's IoC container
✅ **Media-type versioning** (V1 and V2)
✅ **HATEOAS** links for discoverability
✅ **Business rule validation**
✅ **Proper error handling** with meaningful messages
✅ **SOLID principles** and loose coupling
✅ **Repository pattern** for data access
✅ **DTO pattern** for API contracts

The architecture mirrors the Unity/Microsoft DI patterns discussed in the course material, but uses Spring's built-in IoC container instead of configuring Unity manually.

