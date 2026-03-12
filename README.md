[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/siyDEREQ)

# Pettopia API

This project is a Spring Boot API for Pettopia. Over the course of the assignment, I added product discovery, smart sorting, JSON schema validation, discount code validation, JWT authentication, admin reporting for stock risk, and a VIP membership feature.

The main purpose of this README is:
- to show what the project covers
- to show how each part can be tested

## Quick demo order

If I only had a couple of minutes to demo the project, this is the order I would use in Postman:

1. `POST /authenticate`
2. `GET /api/products/discover?sort=trending&page=0&size=10`
3. `POST /api/products/v2/validate-sort`
4. `POST /api/discounts/validate`
5. `GET /api/reports/inventory-pressure?risk=HIGH,MEDIUM&days=7`
6. `POST /api/vip/{customerId}`
7. `GET /api/vip/customer/{customerId}`
8. `POST /refresh-token`
9. `POST /logout`

---

## Running the project

### App config

Main config file:
- `src/main/resources/application.properties`

Current setup in the repo:
- MySQL: `localhost:3307`
- App port: `8080`
- `spring.jpa.hibernate.ddl-auto=none`

That means the database schema is not auto-created by Hibernate, so the SQL needs to exist already.

### Database

Main SQL file:
- `src/main/resources/static/sql/pettopia.sql`

Extra helper script used during the project:
- `fix_discount_dates.sql`

### Start the app

```bash
./mvnw clean compile
./mvnw spring-boot:run
```

Quick smoke check:

```bash
curl -i http://localhost:8080/api/products/discover
```

---

## Main features implemented

## 1) Product discovery

Controller:
- `src/main/java/pettopia/api/com/controllers/ProductDiscoveryController.java`

Endpoint:
- `GET /api/products/discover`

Supported query params:
- `q`
- `categoryId`
- `minPrice`
- `maxPrice`
- `minRating`
- `minReviewCount`
- `sort`
- `page`
- `size`

Supported sort values:
- `default`
- `priceAsc`
- `priceDesc`
- `rating`
- `trending`

Supported response formats through `Accept` header:
- `application/json`
- `application/xml`
- `application/pdf`

### Notes

- Pagination is implemented.
- Invalid or missing sort values are normalized to `default`.
- Products with no reviews are still included.
- Review counts and average ratings are null-safe.

### How to test it

#### JSON

```bash
curl -H "Accept: application/json" \
  "http://localhost:8080/api/products/discover?sort=trending&page=0&size=10"
```

#### XML

```bash
curl -H "Accept: application/xml" \
  "http://localhost:8080/api/products/discover?sort=trending&page=0&size=10"
```

#### PDF

```bash
curl -H "Accept: application/pdf" \
  "http://localhost:8080/api/products/discover?sort=trending&page=0&size=10" \
  --output product-discovery.pdf
```

#### Useful checks in Postman

- `sort=trending`
- `sort=whatever` -> falls back to default
- change `page` and `size`
- try filters such as:
  - `q=dog`
  - `minPrice=10`
  - `maxPrice=100`
  - `minRating=4`
  - `minReviewCount=5`

---

## 2) Smart sort / trending

This was added as the derived feature.

Repository:
- `src/main/java/pettopia/api/com/repositories/ProductRepository.java`

Trending is not just a plain column sort. It uses derived values from the query:
- units sold in the last 30 days
- average rating
- review count

The trending order is applied in the repository query, not only in Java after the fact.

### How to test it

Use:

```bash
curl "http://localhost:8080/api/products/discover?sort=trending&page=0&size=10"
```

What to look for:
- `meta.sort` should be `trending`
- results should come back in trending order
- products without reviews should still appear in the response

---

## 3) Product discovery V2 with JSON Schema validation

Controller:
- `src/main/java/pettopia/api/com/controllers/ProductDiscoveryControllerV2.java`

Schema file:
- `src/main/resources/schemas/product-discover-schema.json`

Endpoints:
- `POST /api/products/v2/discover`
- `POST /api/products/v2/validate-sort`

This version accepts JSON request bodies and validates them against a JSON schema before running the product search.

### What is validated

Examples:
- `minPrice >= 0`
- `maxPrice >= 0`
- `minRating` must be between `0` and `5`
- `size` must be between `1` and `100`
- `sort` must be one of the allowed values
- extra unexpected properties are rejected

### How to test it

#### Valid example

```json
{
  "q": "dog",
  "categoryId": 1,
  "minPrice": 10.0,
  "maxPrice": 100.0,
  "minRating": 3.5,
  "minReviewCount": 5,
  "sort": "trending",
  "page": 0,
  "size": 20
}
```

Send to:
- `POST /api/products/v2/discover`
- `POST /api/products/v2/validate-sort`

#### Invalid examples to test

```json
{
  "size": 500,
  "sort": "trending"
}
```

```json
{
  "minRating": 6.5,
  "sort": "trending"
}
```

```json
{
  "minPrice": -10.0,
  "sort": "trending"
}
```

```json
{
  "sort": "notARealSort"
}
```

Expected result:
- invalid body -> `400` with validation details
- valid body -> success response

---

## 4) Discount codes

Controller:
- `src/main/java/pettopia/api/com/controllers/DiscountCodeController.java`

Endpoints:
- `GET /api/discounts`
- `GET /api/discounts/{id}`
- `GET /api/discounts/code/{code}`
- `POST /api/discounts/validate`

This feature validates discount codes and calculates the discount amount and discounted total.

### Example request

```json
{
  "code": "PETLOVE10",
  "orderTotal": 100.00
}
```

### Example successful response

```json
{
  "valid": true,
  "code": "PETLOVE10",
  "discountType": "percentage",
  "discountValue": 10.00,
  "originalPrice": 100.00,
  "discountAmount": 10.00,
  "discountedPrice": 90.00,
  "message": "Discount code applied successfully"
}
```

### How to test it

1. `GET /api/discounts`
2. `GET /api/discounts/{id}`
3. `GET /api/discounts/code/{code}`
4. `POST /api/discounts/validate`

Useful cases:
- valid active code
- invalid code
- expired code
- inactive code
- missing body fields

---

## 5) JWT authentication and authorization

Controller:
- `src/main/java/pettopia/api/com/controllers/AuthenticationController.java`

Security files:
- `src/main/java/pettopia/api/com/config/SecurityConfig.java`
- `src/main/java/pettopia/api/com/config/JwtRequestFilter.java`

Endpoints:
- `POST /authenticate`
- `POST /refresh-token`
- `POST /logout`

Protected areas:
- `/api/admin/**`
- `/api/reports/**`

Allowed roles for protected reporting/admin endpoints:
- `ADMIN`
- `MANAGER`

### How to test it

#### Authenticate

```json
{
  "username": "admin_jane",
  "password": "admin1"
}
```

Expected:
- valid credentials -> `200` with `accessToken` and `refreshToken`
- invalid credentials -> `401`

#### Refresh token

```json
{
  "refreshToken": "<refresh-token-here>"
}
```

Expected:
- valid refresh token -> new access token
- invalid/expired refresh token -> `401`

#### Logout

Headers:
- `Authorization: Bearer <accessToken>`

Body example:

```json
{
  "refreshToken": "<refresh-token-here>"
}
```

Expected:
- successful logout -> `200`

---

## 6) Inventory pressure / stock-out risk report

Primary controller:
- `src/main/java/pettopia/api/com/controllers/InventoryPressureController.java`

Primary endpoint:
- `GET /api/reports/inventory-pressure`

Legacy adapter controller:
- `src/main/java/pettopia/api/com/controllers/AdminController.java`

Legacy endpoint:
- `GET /api/admin/stock/at-risk`

Core service:
- `src/main/java/pettopia/api/com/service/InventoryPressureService.java`

### What it does

This is the admin/manager report that calculates products at risk of running out of stock.

It uses:
- stock level
- recent sales velocity
- days of cover
- computed risk label

### Rules currently used

- inactive/discontinued products are excluded
- completed statuses used for velocity: `shipped`, `delivered`
- `risk` query param can filter `HIGH`, `MEDIUM`, `LOW`
- `days` controls the lookback window

### Stock handling policy

This was explicitly normalized in the project:
- missing stock -> treated as `0`
- null stock -> treated as `0`
- zero stock -> treated as real stock-out value
- negative stock -> clamped to `0`

### Days of cover policy

- when velocity is `0`, `days_of_cover` is returned as `null`
- it is not returned as `999.0`

### How to test it

#### Auth checks

1. no token -> expect `401`
2. valid token without correct role -> expect `403`
3. admin/manager token -> expect `200`

#### Functional checks

```bash
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/reports/inventory-pressure?risk=HIGH,MEDIUM&days=7"
```

```bash
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/admin/stock/at-risk"
```

Things to check in the response:
- risk filtering works
- zero stock shows up correctly
- `days_of_cover` becomes `null` when velocity is zero
- stock values are null-safe

---

## 7) VIP membership

Controller:
- `src/main/java/pettopia/api/com/controllers/VipMembershipController.java`

Service:
- `src/main/java/pettopia/api/com/service/VipMembershipService.java`

Entity / repository / enum:
- `src/main/java/pettopia/api/com/entities/VipMembership.java`
- `src/main/java/pettopia/api/com/repositories/VipMembershipRepository.java`
- `src/main/java/pettopia/api/com/enums/VipStatus.java`

Endpoints:
- `POST /api/vip/{customerId}`
- `GET /api/vip/customer/{customerId}`
- `PUT /api/vip/customer/{customerId}/cancel`
- `GET /api/vip`
- `GET /api/vip/customer/{customerId}/active`

### Business rules

- VIP membership lasts 12 months
- discount rate is 10%
- free delivery is enabled
- status can be:
  - `ACTIVE`
  - `EXPIRED`
  - `CANCELLED`

### How to test it

1. upgrade a customer to VIP
2. check VIP status
3. check active boolean endpoint
4. cancel VIP membership
5. list all VIP members

What to verify:
- start and end dates are set correctly
- 12 month duration is applied
- active memberships become expired when appropriate
- cancelling updates status
- customer not found and duplicate active VIP cases return proper errors

---

## 8) Swagger / OpenAPI

Security config already allows Swagger routes.

Open:
- `http://localhost:8080/swagger-ui/index.html`

Docs endpoint:
- `http://localhost:8080/v3/api-docs`

### How to test it

1. make sure the app starts successfully
2. open `/v3/api-docs`
3. then open `/swagger-ui/index.html`

If Swagger fails, the first thing to check is dependency/runtime classpath compatibility.

---

## Postman collections in the repo

- `postman/Smart_Sort_Trending_Collection.json`
- `postman/Validate_Sort_Tests.json`

---

## Key files

- Product discovery: `src/main/java/pettopia/api/com/controllers/ProductDiscoveryController.java`
- Product discovery V2: `src/main/java/pettopia/api/com/controllers/ProductDiscoveryControllerV2.java`
- Discounts: `src/main/java/pettopia/api/com/controllers/DiscountCodeController.java`
- Auth: `src/main/java/pettopia/api/com/controllers/AuthenticationController.java`
- Inventory pressure: `src/main/java/pettopia/api/com/controllers/InventoryPressureController.java`
- Legacy admin stock endpoint: `src/main/java/pettopia/api/com/controllers/AdminController.java`
- VIP: `src/main/java/pettopia/api/com/controllers/VipMembershipController.java`
- Security: `src/main/java/pettopia/api/com/config/SecurityConfig.java`
- App config: `src/main/resources/application.properties`

---

## Short summary of what the project covers

- product discovery with filters and pagination
- smart sort / trending
- JSON Schema validation
- discount code validation
- JWT authentication with refresh token and logout
- protected admin/manager reporting
- VIP membership feature
- Swagger route access

---

This file is meant to show clearly:
1. what has been implemented in the project
2. how each part can be tested
