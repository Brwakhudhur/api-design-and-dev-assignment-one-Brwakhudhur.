# Order Management API - Quick Start Guide

## What Was Implemented

I've successfully implemented a complete Order Management REST API for the Pettopia database with the following features:

### ✅ Implemented Features

1. **GET /api/orders/{orderId}** - Retrieve order details
   - ✅ Media-type versioning (V1 and V2)
   - ✅ V1: `application/vnd.pettopia.v1+json` (discount as string)
   - ✅ V2: `application/vnd.pettopia.v2+json` (discount as object) - DEFAULT
   - ✅ Returns 404 if order not found
   - ✅ Includes derived data (customer display name, line totals, subtotal)
   - ✅ Includes totalsMatch validation
   - ✅ HATEOAS links

2. **POST /api/orders** - Create new order
   - ✅ Validates customer exists
   - ✅ Validates products exist
   - ✅ Validates products are sellable (active and not discontinued)
   - ✅ Validates sufficient stock
   - ✅ Validates discount code (if provided)
   - ✅ Updates stock quantities
   - ✅ Returns 201 Created with order ID
   - ✅ Returns 400 Bad Request for validation errors
   - ✅ HATEOAS links

3. **Dependency Injection (Spring IoC)**
   - ✅ OrderController depends on OrderService
   - ✅ OrderService depends on 5 repositories
   - ✅ All dependencies injected via constructor (like Unity)
   - ✅ Follows SOLID principles

## Files Created

### DTOs (Data Transfer Objects)
```
src/main/java/pettopia/api/com/dtos/
├── OrderCustomerDTO.java            # Customer info in response
├── OrderItemDTO.java                # Order line items
├── HateoasLink.java                 # HATEOAS link structure
├── OrderDetailsV1DTO.java           # V1 response (discount as string)
├── OrderDetailsV2DTO.java           # V2 response (discount as object)
├── CreateOrderRequestDTO.java       # Request body for POST
└── CreateOrderResponseDTO.java      # Response for POST
```

### Repositories
```
src/main/java/pettopia/api/com/repositories/
├── OrderRepository.java             # Order data access
├── CustomerRepository.java          # Customer data access
├── DiscountCodeRepository.java      # Discount code data access
└── OrderStatusRepository.java       # Order status data access
```

### Services
```
src/main/java/pettopia/api/com/services/
└── OrderService.java                # Business logic
```

### Controllers
```
src/main/java/pettopia/api/com/controllers/
└── OrderController.java             # REST endpoints
```

### Documentation
```
ORDER_API_README.md                  # Complete API documentation
```

## How to Test

### 1. Start the Application
```bash
cd /Users/brwakh/Documents/GitHub/api-design-and-dev-assignment-one-Brwakhudhur
./mvnw spring-boot:run
```

### 2. Test GET Order (V1)
```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/vnd.pettopia.v1+json"
```

Expected: Order with discount as string

### 3. Test GET Order (V2 - Default)
```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Accept: application/json"
```

Expected: Order with discount as object

### 4. Test POST Order (Success)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 1}
    ]
  }'
```

Expected: 201 Created with order ID

### 5. Test POST Order (Validation Error)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 99999,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 1}
    ]
  }'
```

Expected: 400 Bad Request - "Customer not found with ID: 99999"

### 6. Test POST Order (Insufficient Stock)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "Credit Card",
    "items": [
      {"productId": 1, "quantity": 100000}
    ]
  }'
```

Expected: 400 Bad Request - "Insufficient stock for product: ..."

## Dependency Injection Architecture

### Like Unity in C#, Spring manages dependencies automatically:

**OrderController** (like InvoiceManager in Unity example)
```java
@RestController
public class OrderController {
    private final OrderService orderService;
    
    @Autowired  // Spring's equivalent to Unity's container.Resolve<>()
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
}
```

**OrderService** (like InvoicingService in Unity example)
```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    // ... more dependencies
    
    @Autowired  // Spring resolves all dependencies
    public OrderService(
        OrderRepository orderRepository,
        CustomerRepository customerRepository,
        // ... more dependencies
    ) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        // ...
    }
}
```

### Dependency Graph Created by Spring:
```
OrderController
    └── OrderService
            ├── OrderRepository
            ├── CustomerRepository
            ├── ProductRepository
            ├── DiscountCodeRepository
            └── OrderStatusRepository
```

Just like Unity's `container.Resolve<InvoiceManager>()` automatically creates all dependencies, Spring's `@Autowired` does the same!

## Key Design Patterns

1. **Dependency Injection** - Constructor injection throughout
2. **Repository Pattern** - Data access abstraction
3. **Service Layer Pattern** - Business logic separation
4. **DTO Pattern** - API contract definition
5. **HATEOAS** - Hypermedia for API discoverability

## SOLID Principles Applied

- ✅ **Single Responsibility**: Each class has one purpose
- ✅ **Open/Closed**: Easy to extend (add new versions)
- ✅ **Liskov Substitution**: Repositories are interchangeable
- ✅ **Interface Segregation**: Small, focused interfaces
- ✅ **Dependency Inversion**: Depend on abstractions (repositories)

## Business Rules Enforced

1. Customer must exist
2. All products must exist
3. Products must be active
4. Products must not be discontinued
5. Sufficient stock must be available
6. Discount code must be valid (if provided)
7. Discount code must be active (if provided)

All violations return 400 Bad Request with clear error messages.

## Next Steps

1. **Run the application**: `./mvnw spring-boot:run`
2. **Test the endpoints** using the curl commands above
3. **Check the database** to see created orders and updated stock
4. **Review the code** to understand the DI pattern

## Notes

- The API returns JSON by default (V2)
- All dates are formatted as `yyyy-MM-dd`
- Customer displayName is `firstName + lastName initial`
- Line totals are calculated as `quantity * unitPrice`
- Subtotal is sum of all line totals
- `totalsMatch` compares subtotal with stored total
- Stock is automatically updated when orders are created
- HATEOAS links guide API consumers to related actions

## Git Commands (for reference)

After testing:
```bash
git add .
git commit -m "Implement Order Management API with DI, versioning, and HATEOAS"
git push origin first-demo
```

For SSH push issues, add your SSH key to GitHub:
1. Go to https://github.com/settings/keys
2. Click "New SSH key"
3. Paste this key:
```
ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIIK6BsOz5mcgZ3eF+8FeGXf2ZaX9CrBf8D6LgBHezIK2 brwa_as@hotmail.com
```
4. Save and try pushing again

Good luck! 🚀

