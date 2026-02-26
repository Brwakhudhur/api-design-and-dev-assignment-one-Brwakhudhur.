#!/bin/bash

echo "=== Committing Currency Implementation ==="

cd /Users/brwakh/Documents/GitHub/api-design-and-dev-assignment-one-Brwakhudhur

git add -A

git commit -m "Add currency field to Order API responses (V1 and V2)

- Added pettopia.currency=EUR to application.properties
- Added currency field to OrderDetailsV1DTO and OrderDetailsV2DTO
- Injected currency via @Value annotation in OrderService
- Currency sourced from application properties (not hard-coded)
- Updated VERSION_COMPARISON_VISUAL.md with currency examples
- Created CURRENCY_IMPLEMENTATION.md documentation
- Currency field appears in both V1 and V2 responses
- Same value across all order responses for consistency"

echo "=== Pushing to GitHub ==="
git push origin surprise

echo "=== Complete! ==="

