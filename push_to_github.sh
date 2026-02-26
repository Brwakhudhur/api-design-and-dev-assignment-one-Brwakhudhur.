#!/bin/bash

cd /Users/brwakh/Documents/GitHub/api-design-and-dev-assignment-one-Brwakhudhur

echo "=== Adding files ==="
git add .

echo "=== Committing changes ==="
git commit -m "Implement POST /api/orders with comprehensive validation

- Added Order Management API (GET and POST endpoints)
- Implemented media-type versioning (V1 and V2)
- Created POST /api/orders with full validation:
  * Customer validation (exists, active status)
  * Product validation (exists, active, not discontinued)
  * Stock validation (stockQuantity >= requestedQuantity)
  * Request validation (quantity >= 1, payment method required)
  * Discount code validation (exists, active)
- Added HATEOAS links for API discoverability
- Implemented Dependency Injection pattern
- Stock automatically updated after order creation
- Comprehensive error handling (400 Bad Request)
- Success response (201 Created) with order ID
- Added complete documentation"

echo "=== Checking remote ==="
git remote -v

echo "=== Pushing to GitHub ==="
git push origin surprise

echo "=== Done! ==="

