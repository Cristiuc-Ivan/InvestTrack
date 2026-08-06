# InvestTrack API

InvestTrack is a REST API for tracking an investment portfolio. It lets a user create assets, record buy and sell transactions, record dividends, and view the current portfolio summary.

## Tech Stack

- Java 25
- Spring Boot
- Spring WebMVC
- Spring Data JPA
- PostgreSQL
- Jakarta Bean Validation
- Maven

## Current MVP Scope

Included:

- Asset CRUD
- Buy and sell transactions
- Dividend records
- Portfolio summary
- DTO-based API responses
- Validation
- Global error handling
- PostgreSQL persistence

Not included in MVP:

- Spring Security and JWT
- Frontend
- External market price API
- Multi-currency conversion
- Docker
- Flyway
- Swagger/OpenAPI
- Testcontainers
- PnL calculation

## Run Locally

Create a PostgreSQL database:

```sql
CREATE DATABASE investtrack_db;
```

Configure the connection through environment variables:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/investtrack_db}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

app.jwt.secret=${JWT_SECRET}
app.jwt.expiration-ms=86400000
```

Run the app:

```bash
./mvnw spring-boot:run
```

On Windows:

```bat
mvnw.cmd spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## Assets

### Create Asset

```http
POST /api/assets
```

```json
{
  "ticker": "MSFT",
  "name": "Microsoft Corporation",
  "assetType": "STOCK",
  "currency": "USD"
}
```

### Get Assets

```http
GET /api/assets
```

### Get Asset By ID

```http
GET /api/assets/1
```

### Update Asset

```http
PUT /api/assets/1
```

```json
{
  "ticker": "MSFT",
  "name": "Microsoft Corp.",
  "assetType": "STOCK",
  "currency": "USD"
}
```

### Delete Asset

```http
DELETE /api/assets/1
```

The current implementation uses soft delete by setting `active` to `false`.

## Transactions

### Create Transaction

```http
POST /api/transactions
```

Buy example:

```json
{
  "assetId": 1,
  "transactionType": "BUY",
  "quantity": 2,
  "price": 400.00,
  "transactionDate": "2026-06-10"
}
```

Sell example:

```json
{
  "assetId": 1,
  "transactionType": "SELL",
  "quantity": 1,
  "price": 450.00,
  "transactionDate": "2026-06-11"
}
```

### Get Transactions

```http
GET /api/transactions
```

Optional date filters:

```http
GET /api/transactions?from=2026-01-01&to=2026-06-30
GET /api/transactions?from=2026-01-01
GET /api/transactions?to=2026-06-30
```

### Get Transactions By Asset

```http
GET /api/assets/1/transactions
```

Business rule: a user cannot sell more quantity than currently available for the asset.

## Dividends

### Create Dividend

```http
POST /api/dividends
```

```json
{
  "assetId": 1,
  "amount": 5.40,
  "paymentDate": "2026-06-15"
}
```

### Get Dividends

```http
GET /api/dividends
```

Optional date filters:

```http
GET /api/dividends?from=2026-01-01&to=2026-06-30
GET /api/dividends?from=2026-01-01
GET /api/dividends?to=2026-06-30
```

### Get Dividends By Asset

```http
GET /api/assets/1/dividends
```

## Portfolio

### Get Portfolio

```http
GET /api/portfolio
```

Example response:

```json
[
  {
    "assetId": 1,
    "ticker": "MSFT",
    "name": "Microsoft Corp.",
    "assetType": "STOCK",
    "currency": "USD",
    "quantity": 2,
    "averageBuyPrice": 410.00,
    "totalInvested": 820.00,
    "totalDividends": 5.40
  }
]
```

Portfolio calculation:

- `quantity = total BUY quantity - total SELL quantity`
- `averageBuyPrice = total buy amount / total buy quantity`
- `totalInvested = quantity * averageBuyPrice`
- `totalDividends = sum of dividend amounts`

Only positions with `quantity > 0` are returned.

## Error Format

Example:

```json
{
  "status": 404,
  "message": "Asset not found with id: 999",
  "timestamp": "2026-06-11 14:30"
}
```

Common errors:

- `400 Bad Request`: validation or invalid transaction
- `404 Not Found`: asset not found
- `409 Conflict`: duplicate ticker

## Postman MVP Flow

1. Create asset `MSFT`.
2. Buy 2 MSFT at 400.
3. Buy 1 MSFT at 430.
4. Sell 1 MSFT at 450.
5. Add dividend 5.40.
6. Get `/api/portfolio`.
7. Verify quantity `2`, average buy price `410.00`, total invested `820.00`, total dividends `5.40`.

## Future Improvements

- Swagger/OpenAPI
- Docker Compose for PostgreSQL
- Flyway migrations
- Unit and integration tests
- Spring Security and JWT
- CSV reports
