# Raktár API

![CI](https://github.com/Ballint08/raktar-api/actions/workflows/ci.yml/badge.svg)

A small inventory (warehouse stock) REST API built with **Java 21, Spring Boot 3, Spring Data JPA and MySQL**.
*Raktár* is Hungarian for *warehouse*.

It keeps a list of products and a ledger of stock movements (goods in / goods out), and answers the two
questions a warehouse asks every day: *how much do we have?* and *what do we need to reorder?*

## Features

- CRUD for products (SKU, name, unit of measure, minimum stock)
- Record stock movements: `IN` (receipt) and `OUT` (issue)
- An `OUT` movement that would make the stock negative is rejected (`409 Conflict`)
- Current stock per product, and a stock list for all products
- A "below minimum stock" report (reorder list)
- Input validation with `@Valid` and consistent JSON errors (RFC 9457 *problem details*)
- A tiny static page at `/` that lists stock levels
- 12 tests: service unit tests (Mockito), a web-layer slice test (`@WebMvcTest`) and end-to-end tests (`@SpringBootTest` + H2)
- GitHub Actions runs the tests on every push

## Architecture

```
HTTP ──> Controller ──> Service ──> Repository (Spring Data JPA) ──> MySQL / H2
         (DTOs, @Valid)  (business rules,   (JPQL queries)
                          transactions)
              └── GlobalExceptionHandler turns exceptions into JSON errors
```

Code is grouped **by feature** (`product`, `stock`, `common`) rather than by layer, so everything
about one concept sits together.

Design decisions worth pointing out:

- **Stock is derived, not stored.** There is no `stock` column on `Product`. The current stock is
  always `SUM(quantity)` over the product's movements, with `quantity` signed (`+` for IN, `-` for OUT).
  Movements are append-only, so the history always explains the current number, the same way a
  stock ledger works in an ERP system. The trade-off: reads need an aggregate query. At this size
  that is nothing; at large volume you would add a cached balance table updated in the same transaction.
- **No negative stock, even under concurrency.** Before an `OUT` movement the service loads the
  product with `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`). Two simultaneous withdrawals
  of the same product are serialised, so they cannot both pass the "enough stock?" check.
- **Requests use positive quantities.** The client sends `{"type": "OUT", "quantity": 5}`; the sign is
  applied inside the entity. A client cannot send a confusing `OUT -5`.
- **DTOs at the edge.** Controllers accept and return Java `record`s, never the JPA entities, so the
  API shape and the database shape can change independently.
- **Products with history cannot be deleted** (`409`), because that would rewrite past stock.
- **Testable time.** The timestamp comes from an injected `Clock`, so unit tests use a fixed clock.

## Endpoints

| Method | Path                            | Description                          |
|--------|---------------------------------|--------------------------------------|
| GET    | `/api/products`                 | List products                        |
| GET    | `/api/products/{id}`            | Get one product                      |
| POST   | `/api/products`                 | Create a product                     |
| PUT    | `/api/products/{id}`            | Update a product                     |
| DELETE | `/api/products/{id}`            | Delete a product (only if no movements) |
| POST   | `/api/products/{id}/movements`  | Record a stock movement              |
| GET    | `/api/products/{id}/movements`  | Movement history, newest first       |
| GET    | `/api/products/{id}/stock`      | Current stock of one product         |
| GET    | `/api/stock`                    | Stock levels of all products         |
| GET    | `/api/stock/low`                | Products below their minimum stock   |

## Running it

Requirements: **JDK 21**. Maven is not needed: the Maven Wrapper (`./mvnw`) downloads it.

### Option A: without Docker (in-memory H2, with sample data)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Open <http://localhost:8080> for the stock page. Data is lost when the app stops.

### Option B: with MySQL in Docker

```bash
docker compose up -d
./mvnw spring-boot:run
```

Connection settings can be overridden with `DB_URL`, `DB_USER` and `DB_PASSWORD`.

### Tests

```bash
./mvnw test
```

Tests use an in-memory H2 database, so they need neither Docker nor MySQL.

## Example calls

```bash
# Create a product
curl -s -X POST localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"CSAV-M8-30","name":"Hex bolt M8x30","unit":"pcs","minStock":200}'

# Goods received: +500
curl -s -X POST localhost:8080/api/products/1/movements \
  -H 'Content-Type: application/json' \
  -d '{"type":"IN","quantity":500,"note":"Supplier delivery"}'

# Goods issued: -120
curl -s -X POST localhost:8080/api/products/1/movements \
  -H 'Content-Type: application/json' \
  -d '{"type":"OUT","quantity":120,"note":"Order #1001"}'

# Current stock
curl -s localhost:8080/api/products/1/stock
# {"productId":1,"sku":"CSAV-M8-30","name":"Hex bolt M8x30","unit":"pcs","minStock":200,"stock":380}

# Reorder list
curl -s localhost:8080/api/stock/low
```

Trying to issue more than is in stock:

```bash
curl -s -X POST localhost:8080/api/products/1/movements \
  -H 'Content-Type: application/json' \
  -d '{"type":"OUT","quantity":9999}'
```

```json
{
  "type": "about:blank",
  "title": "Insufficient stock",
  "status": 409,
  "detail": "Not enough stock for CSAV-M8-30: available 380, requested 9999",
  "instance": "/api/products/1/movements",
  "available": 380,
  "requested": 9999
}
```

A validation error:

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid",
  "errors": { "sku": "must not be blank", "minStock": "must be greater than or equal to 0" }
}
```

## Why this project

For my thesis I built Java modules for the **ABAS ERP** system that company staff used in their daily
work, and I worked in IT operations for a retail chain of 108 stores. Products, units of measure,
goods receipts and issues, minimum stock levels and reorder lists are the everyday vocabulary of
both jobs.

This project rebuilds a small slice of that domain from scratch on a modern, open stack, to show
the same ideas outside a proprietary ERP: a stock ledger instead of a mutable stock field, business
rules enforced in one service layer, database locking where correctness depends on it, and tests
that prove the rules hold.

## Possible next steps

- Flyway migrations instead of `ddl-auto`
- Pagination and search on the product list
- Multiple warehouses / storage locations
- Testcontainers so the integration tests run against real MySQL
- Authentication (Spring Security)
