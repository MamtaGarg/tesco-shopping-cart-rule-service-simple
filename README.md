# Shopping Cart Restriction Rule Service

A Spring Boot service that validates shopping cart items against configurable business restriction rules, returning a **MET** or **BREACHED** status.

## Problem

Tesco requires enforcement of business restrictions on product purchases:

| Rule | Description | Default |
|------|-------------|---------|
| **BulkBuyLimit** | No single product can exceed a quantity threshold | 10 |
| **BulkBuyLimitCategory** | Total quantity of products in a category cannot exceed a threshold | 5 (Paracetamol) |

## Design

```
RestrictionRule (interface)         <-- Strategy Pattern
  ├── BulkBuyLimitRule              <-- checks per-item quantity
  └── BulkBuyLimitCategoryRule      <-- checks aggregate qty per category

RestrictionRuleEngine (service)     <-- evaluates all rules against cart
CartController (REST)               <-- POST endpoint
```

**Key design decisions:**
- **Strategy Pattern** — each rule implements `RestrictionRule.evaluate()`, making it easy to add new rules without modifying existing code (Open/Closed Principle).
- **Spring DI** — rules are auto-discovered `@Component` beans and injected into the engine as a `List<RestrictionRule>`.
- **Case-insensitive** category matching to handle inconsistent input casing.

## Prerequisites

- Java 17+
- Maven 3.8+

## Build & Run

```bash
# Build and run tests
mvn clean test

# Start the application
mvn spring-boot:run
```

## API

### POST `/api/cart/check-restrictions`

**Request Body:**
```json
[
  { "productId": 1, "category": "Paracetamol", "quantity": 3 },
  { "productId": 2, "category": "analgesic",    "quantity": 3 },
  { "productId": 3, "category": "chocolate",    "quantity": 8 },
  { "productId": 4, "category": "Paracetamol",  "quantity": 2 }
]
```

**Response:**
```json
{
  "overallStatus": "MET",
  "results": [
    { "ruleName": "BulkBuyLimit",         "status": "MET" },
    { "ruleName": "BulkBuyLimitCategory", "status": "MET" }
  ]
}
```

## Example — BREACHED

If Paracetamol total exceeds 5:
```json
[
  { "productId": 1, "category": "Paracetamol", "quantity": 3 },
  { "productId": 2, "category": "Paracetamol", "quantity": 3 }
]
```
Response: `overallStatus: "BREACHED"` (BulkBuyLimitCategory breached, total = 6 > 5).

## Adding a New Rule

1. Create a class implementing `RestrictionRule`
2. Annotate with `@Component`
3. Done — Spring auto-injects it into the engine

```java
@Component
public class MaxItemsPerOrderRule implements RestrictionRule {
    @Override
    public RestrictionResult evaluate(List<CartItem> cartItems) {
        boolean breached = cartItems.size() > 20;
        return new RestrictionResult("MaxItemsPerOrder",
                breached ? RestrictionStatus.BREACHED : RestrictionStatus.MET);
    }
}
```

## Project Structure

```
src/main/java/com/tesco/cart/
├── Application.java                        # Spring Boot entry point
├── controller/CartController.java          # REST endpoint
├── engine/RestrictionRuleEngine.java       # Evaluates all rules
├── model/
│   ├── CartItem.java                       # Product in cart
│   ├── CartRestrictionResponse.java        # Overall + per-rule results
│   ├── RestrictionResult.java              # Single rule result
│   └── RestrictionStatus.java              # MET / BREACHED enum
└── rule/
    ├── RestrictionRule.java                # Strategy interface
    ├── BulkBuyLimitRule.java               # Per-item qty check
    └── BulkBuyLimitCategoryRule.java       # Per-category qty check

src/test/java/com/tesco/cart/
└── engine/RestrictionRuleEngineTest.java   # 8 unit tests
```
