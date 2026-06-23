# InvestTrack API — Java Spring Boot Portfolio Project

## 1. Краткое описание проекта

**InvestTrack** — это backend-приложение для учета инвестиционного портфеля.

Проект создается как портфолио-проект для устройства на **Java Junior Developer** вакансию.

Приложение будет работать без фронтенда. Все endpoint'ы будут тестироваться через **Postman**.

Основной стек:

- Java 25
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Bean Validation
- Maven
- Postman
- JUnit 5 и Mockito на следующих этапах

Главная цель проекта — показать, что разработчик умеет не только делать простой CRUD, но и понимает:

- REST API;
- проектирование сущностей;
- связи между таблицами;
- DTO;
- service layer;
- repository layer;
- валидацию входных данных;
- обработку ошибок;
- работу с `BigDecimal`;
- бизнес-логику расчетов;
- работу с PostgreSQL;
- аккуратную структуру Spring Boot проекта.

---

## 2. Основная идея

Пользователь может:

1. Добавлять активы в систему.
2. Записывать покупки активов.
3. Записывать продажи активов.
4. Записывать дивиденды.
5. Смотреть список всех активов.
6. Смотреть историю операций.
7. Смотреть дивидендную историю.
8. Получать текущий состав портфеля.
9. Видеть количество актива, среднюю цену покупки, вложенную сумму и полученные дивиденды.

---

## 3. Название проекта

Рекомендуемое название репозитория:

```text
investtrack
```

Описание для GitHub:

```text
Investment portfolio tracking REST API built with Java, Spring Boot and PostgreSQL.
```

---

## 4. MVP проекта

Первая версия должна быть компактной.

В MVP входят:

1. `Asset`
2. `Transaction`
3. `Dividend`
4. `Portfolio summary`
5. DTO
6. Validation
7. Exception handling
8. PostgreSQL

В первую версию не добавлять:

- Spring Security
- JWT
- frontend
- реальные цены акций через внешний API
- сложную мультивалютность
- Docker
- Testcontainers
- сложный расчет PnL
- роли пользователей

Это можно добавить позже, когда базовая версия будет готова.

---

# 5. Сущности проекта

## 5.1. Asset

`Asset` — это актив в портфеле.

Примеры активов:

- Microsoft
- TSMC
- Bitcoin
- Gold
- Cash USD
- CS2 skin

Поля:

```text
id
ticker
name
assetType
currency
createdAt
active
```

Пример JSON для создания актива:

```json
{
  "ticker": "MSFT",
  "name": "Microsoft Corporation",
  "assetType": "STOCK",
  "currency": "USD"
}
```

---

## 5.2. AssetType

Список типов активов должен быть следующим:

```java
public enum AssetType {
    STOCK,
    ETF,
    CRYPTO,
    COMMODITY,
    CASH,
    CS_SKINS
}
```

Описание типов:

| AssetType | Значение |
|---|---|
| `STOCK` | Акции компаний |
| `ETF` | Биржевые фонды |
| `CRYPTO` | Криптовалюты |
| `COMMODITY` | Сырьевые активы: золото, серебро, нефть и т.д. |
| `CASH` | Деньги на брокерском счете или в портфеле |
| `CS_SKINS` | Скины Counter-Strike как альтернативный тип актива |

---

## 5.3. Transaction

`Transaction` — операция покупки или продажи актива.

Поля:

```text
id
asset
transactionType
quantity
price
commission
transactionDate
createdAt
```

Пример JSON для покупки:

```json
{
  "assetId": 1,
  "transactionType": "BUY",
  "quantity": 2,
  "price": 420.50,
  "commission": 1.50,
  "transactionDate": "2026-06-07"
}
```

Пример JSON для продажи:

```json
{
  "assetId": 1,
  "transactionType": "SELL",
  "quantity": 1,
  "price": 450.00,
  "commission": 1.50,
  "transactionDate": "2026-06-10"
}
```

---

## 5.4. TransactionType

```java
public enum TransactionType {
    BUY,
    SELL
}
```

---

## 5.5. Dividend

`Dividend` — запись о полученном дивиденде.

Поля:

```text
id
asset
amount
paymentDate
createdAt
```

Пример JSON:

```json
{
  "assetId": 1,
  "amount": 5.40,
  "paymentDate": "2026-06-07"
}
```

---

# 6. Главная бизнес-логика

Самая важная часть проекта — расчет текущей позиции по активу.

Пример операций:

```text
BUY 2 MSFT по 400
BUY 1 MSFT по 430
SELL 1 MSFT по 450
```

Система должна рассчитать:

```text
Asset: MSFT
Quantity: 2
Average buy price: 410
Total invested: 820
```

Расчет:

```text
Общее количество купленных активов до продажи:
2 + 1 = 3

Общая сумма покупки:
2 * 400 + 1 * 430 = 1230

Средняя цена:
1230 / 3 = 410

После продажи 1 штуки остается:
3 - 1 = 2

Вложенная сумма по оставшейся позиции:
2 * 410 = 820
```

Важно использовать `BigDecimal`, а не `double`, потому что проект работает с деньгами.

---

# 7. REST API

## 7.1. Asset API

### Создать актив

```http
POST /api/assets
```

Request body:

```json
{
  "ticker": "MSFT",
  "name": "Microsoft Corporation",
  "assetType": "STOCK",
  "currency": "USD"
}
```

---

### Получить все активы

```http
GET /api/assets
```

---

### Получить актив по ID

```http
GET /api/assets/1
```

---

### Обновить актив

```http
PUT /api/assets/1
```

Request body:

```json
{
  "ticker": "MSFT",
  "name": "Microsoft Corporation",
  "assetType": "STOCK",
  "currency": "USD"
}
```

---

### Удалить актив

```http
DELETE /api/assets/1
```

Для первой версии можно сделать обычное удаление.

Более профессиональный вариант — soft delete через поле:

```text
active = false
```

---

## 7.2. Transaction API

### Добавить покупку или продажу

```http
POST /api/transactions
```

Request body:

```json
{
  "assetId": 1,
  "transactionType": "BUY",
  "quantity": 2,
  "price": 420.50,
  "commission": 1.50,
  "transactionDate": "2026-06-07"
}
```

---

### Получить все операции

```http
GET /api/transactions
```

---

### Получить операции по активу

```http
GET /api/assets/1/transactions
```

---

### Получить операции за период

```http
GET /api/transactions?from=2026-01-01&to=2026-06-07
```

---

## 7.3. Dividend API

### Добавить дивиденд

```http
POST /api/dividends
```

Request body:

```json
{
  "assetId": 1,
  "amount": 5.40,
  "paymentDate": "2026-06-07"
}
```

---

### Получить все дивиденды

```http
GET /api/dividends
```

---

### Получить дивиденды по активу

```http
GET /api/assets/1/dividends
```

---

### Получить дивиденды за период

```http
GET /api/dividends?from=2026-01-01&to=2026-06-07
```

---

## 7.4. Portfolio API

### Получить текущий портфель

```http
GET /api/portfolio
```

Пример ответа:

```json
[
  {
    "assetId": 1,
    "ticker": "MSFT",
    "name": "Microsoft Corporation",
    "assetType": "STOCK",
    "currency": "USD",
    "quantity": 2,
    "averageBuyPrice": 410.00,
    "totalInvested": 820.00,
    "totalDividends": 12.40
  },
  {
    "assetId": 2,
    "ticker": "TSM",
    "name": "Taiwan Semiconductor Manufacturing Company",
    "assetType": "STOCK",
    "currency": "USD",
    "quantity": 3,
    "averageBuyPrice": 170.00,
    "totalInvested": 510.00,
    "totalDividends": 6.20
  },
  {
    "assetId": 3,
    "ticker": "AK-47-REDLINE",
    "name": "AK-47 Redline Field-Tested",
    "assetType": "CS_SKINS",
    "currency": "USD",
    "quantity": 1,
    "averageBuyPrice": 28.50,
    "totalInvested": 28.50,
    "totalDividends": 0.00
  }
]
```

---

# 8. DTO-классы

Entity не нужно отдавать напрямую наружу.

Нужно использовать DTO.

## 8.1. Request DTO

```text
CreateAssetRequest
UpdateAssetRequest
CreateTransactionRequest
CreateDividendRequest
```

---

## 8.2. Response DTO

```text
AssetResponse
TransactionResponse
DividendResponse
PortfolioPositionResponse
```

---

## 8.3. Пример CreateAssetRequest

```java
package com.ivan.investtrack.dto.request;

import com.ivan.investtrack.enums.AssetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateAssetRequest {

    @NotBlank(message = "Ticker is required")
    @Size(max = 30, message = "Ticker must be less than 30 characters")
    private String ticker;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    private String name;

    @NotNull(message = "Asset type is required")
    private AssetType assetType;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must contain exactly 3 characters")
    private String currency;

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
```

---

# 9. Рекомендуемая структура проекта

```text
src/main/java/com/ivan/investtrack
│
├── controller
│   ├── AssetController
│   ├── TransactionController
│   ├── DividendController
│   └── PortfolioController
│
├── dto
│   ├── request
│   │   ├── CreateAssetRequest
│   │   ├── UpdateAssetRequest
│   │   ├── CreateTransactionRequest
│   │   └── CreateDividendRequest
│   │
│   └── response
│       ├── AssetResponse
│       ├── TransactionResponse
│       ├── DividendResponse
│       └── PortfolioPositionResponse
│
├── entity
│   ├── Asset
│   ├── Transaction
│   └── Dividend
│
├── enums
│   ├── AssetType
│   └── TransactionType
│
├── exception
│   ├── AssetNotFoundException
│   ├── InvalidTransactionException
│   └── GlobalExceptionHandler
│
├── mapper
│   ├── AssetMapper
│   ├── TransactionMapper
│   └── DividendMapper
│
├── repository
│   ├── AssetRepository
│   ├── TransactionRepository
│   └── DividendRepository
│
├── service
│   ├── AssetService
│   ├── TransactionService
│   ├── DividendService
│   └── PortfolioService
│
└── InvestTrackApplication
```

---

# 10. PostgreSQL таблицы

## 10.1. assets

```sql
CREATE TABLE assets (
    id BIGSERIAL PRIMARY KEY,
    ticker VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(30) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 10.2. transactions

```sql
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL,
    transaction_type VARCHAR(10) NOT NULL,
    quantity NUMERIC(19, 8) NOT NULL,
    price NUMERIC(19, 4) NOT NULL,
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transactions_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id)
);
```

---

## 10.3. dividends

```sql
CREATE TABLE dividends (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    payment_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_dividends_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id)
);
```

---

# 11. Entity-связи

## Asset → Transaction

Один актив может иметь много операций.

```text
Asset OneToMany Transaction
Transaction ManyToOne Asset
```

---

## Asset → Dividend

Один актив может иметь много дивидендов.

```text
Asset OneToMany Dividend
Dividend ManyToOne Asset
```

---

# 12. Валидация

Использовать:

```java
@NotBlank
@NotNull
@Positive
@PositiveOrZero
@DecimalMin
@Size
```

Примеры правил:

- `ticker` не должен быть пустым;
- `name` не должен быть пустым;
- `assetType` обязателен;
- `currency` должна быть из 3 символов;
- `quantity` должна быть больше 0;
- `price` должен быть больше 0;
- `commission` не может быть отрицательной;
- `amount` дивиденда должен быть больше 0;

---

# 13. Исключения

Нужно сделать свои exception-классы:

```text
AssetNotFoundException
InvalidTransactionException
DuplicateTickerException
```

И глобальный обработчик:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
}
```

Пример ошибки:

```json
{
  "status": 404,
  "message": "Asset not found with id: 1",
  "timestamp": "2026-06-07T15:30:00"
}
```

---

# 14. Бизнес-правила

## 14.1. Нельзя продать больше, чем есть в портфеле

Если пользователь купил 2 акции MSFT, он не может продать 3.

Пример ошибки:

```json
{
  "status": 400,
  "message": "Not enough quantity to sell. Available: 2, requested: 3"
}
```

---

## 14.2. Цена покупки или продажи должна быть больше нуля

```text
price > 0
```

---

## 14.3. Количество должно быть больше нуля

```text
quantity > 0
```

---

## 14.4. Дивиденды можно добавлять только к существующему активу

Если `assetId` не найден — вернуть `404`.

---

# 15. Расчет PortfolioPositionResponse

Поля ответа:

```text
assetId
ticker
name
assetType
currency
quantity
averageBuyPrice
totalInvested
totalDividends
```

Пример Java-класса:

```java
package com.ivan.investtrack.dto.response;

import com.ivan.investtrack.enums.AssetType;
import java.math.BigDecimal;

public class PortfolioPositionResponse {

    private Long assetId;
    private String ticker;
    private String name;
    private AssetType assetType;
    private String currency;
    private BigDecimal quantity;
    private BigDecimal averageBuyPrice;
    private BigDecimal totalInvested;
    private BigDecimal totalDividends;

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAverageBuyPrice() {
        return averageBuyPrice;
    }

    public void setAverageBuyPrice(BigDecimal averageBuyPrice) {
        this.averageBuyPrice = averageBuyPrice;
    }

    public BigDecimal getTotalInvested() {
        return totalInvested;
    }

    public void setTotalInvested(BigDecimal totalInvested) {
        this.totalInvested = totalInvested;
    }

    public BigDecimal getTotalDividends() {
        return totalDividends;
    }

    public void setTotalDividends(BigDecimal totalDividends) {
        this.totalDividends = totalDividends;
    }
}
```

---

# 16. Пример сценария тестирования через Postman

## Шаг 1. Создать актив MSFT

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

---

## Шаг 2. Купить 2 акции MSFT

```http
POST /api/transactions
```

```json
{
  "assetId": 1,
  "transactionType": "BUY",
  "quantity": 2,
  "price": 400.00,
  "commission": 1.00,
  "transactionDate": "2026-06-07"
}
```

---

## Шаг 3. Купить еще 1 акцию MSFT

```http
POST /api/transactions
```

```json
{
  "assetId": 1,
  "transactionType": "BUY",
  "quantity": 1,
  "price": 430.00,
  "commission": 1.00,
  "transactionDate": "2026-06-08"
}
```

---

## Шаг 4. Продать 1 акцию MSFT

```http
POST /api/transactions
```

```json
{
  "assetId": 1,
  "transactionType": "SELL",
  "quantity": 1,
  "price": 450.00,
  "commission": 1.00,
  "transactionDate": "2026-06-10"
}
```

---

## Шаг 5. Добавить дивиденд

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

---

## Шаг 6. Получить портфель

```http
GET /api/portfolio
```

Ожидаемый результат:

```json
[
  {
    "assetId": 1,
    "ticker": "MSFT",
    "name": "Microsoft Corporation",
    "assetType": "STOCK",
    "currency": "USD",
    "quantity": 2,
    "averageBuyPrice": 410.00,
    "totalInvested": 820.00,
    "totalDividends": 5.40
  }
]
```

---

# 17. Что можно добавить после MVP

После того как MVP будет готов, можно добавить:

## 17.1. Swagger / OpenAPI

Чтобы endpoint'ы были доступны через UI:

```text
/api/swagger-ui
```

---

## 17.2. Docker Compose для PostgreSQL

```yaml
services:
  postgres:
    image: postgres:16
    container_name: investtrack-postgres
    environment:
      POSTGRES_DB: investtrack_db
      POSTGRES_USER: investtrack_user
      POSTGRES_PASSWORD: investtrack_password
    ports:
      - "5432:5432"
    volumes:
      - investtrack-postgres-data:/var/lib/postgresql/data

volumes:
  investtrack-postgres-data:
```

---

## 17.3. Flyway

Миграции:

```text
V1__create_assets_table.sql
V2__create_transactions_table.sql
V3__create_dividends_table.sql
```

---

## 17.4. Тесты

Минимальные тесты:

```text
AssetServiceTest
TransactionServiceTest
DividendServiceTest
PortfolioServiceTest
```

Самые важные кейсы:

```text
создание актива
ошибка при создании актива с повторяющимся ticker
покупка актива
продажа актива
ошибка при продаже большего количества, чем есть в портфеле
добавление дивиденда
расчет portfolio summary
```

---

## 17.5. Spring Security + JWT

Добавить только после того, как основная бизнес-логика уже работает.

---

## 17.6. Import / Export

Можно добавить позже:

```text
GET /api/reports/portfolio
GET /api/reports/dividends
```

И экспортировать данные в CSV.

---

# 18. Что говорить на собеседовании

Можно объяснить проект так:

```text
Я сделал REST API для учета инвестиционного портфеля.

Пользователь может добавлять активы, записывать покупки, продажи и дивиденды.

Главная бизнес-логика находится в расчете текущей позиции по каждому активу: система считает количество, среднюю цену покупки, вложенную сумму и общую сумму полученных дивидендов.

Для денежных расчетов я использовал BigDecimal, для передачи данных — DTO, для валидации — Jakarta Bean Validation, для хранения данных — PostgreSQL и Spring Data JPA.

Также я добавил обработку ошибок через RestControllerAdvice и разделил проект на controller, service, repository, dto, entity и mapper слои.
```

---

# 19. Почему этот проект хорош для Java Junior

Этот проект небольшой, но не примитивный.

Он показывает:

- понимание REST API;
- работу с PostgreSQL;
- умение проектировать сущности;
- работу с `ManyToOne` и `OneToMany`;
- использование enum;
- работу с DTO;
- валидацию;
- обработку ошибок;
- бизнес-логику в service layer;
- аккуратную архитектуру;
- понимание денежных расчетов через `BigDecimal`.

Это лучше, чем обычный CRUD для задач, потому что здесь есть реальный домен и понятная бизнес-логика.

---

# 20. Рекомендуемый порядок разработки

## Этап 1. Подготовка проекта

1. Создать Spring Boot проект.
2. Подключить зависимости:
   - Spring Web
   - Spring Data JPA
   - PostgreSQL Driver
   - Validation
   - Lombok — по желанию
3. Создать базу данных `investtrack_db`.
4. Настроить `application.properties` или `application.yml`.

---

## Этап 2. Asset

1. Создать `AssetType`.
2. Создать `Asset`.
3. Создать `AssetRepository`.
4. Создать request/response DTO.
5. Создать `AssetService`.
6. Создать `AssetController`.
7. Проверить через Postman.

---

## Этап 3. Transaction

1. Создать `TransactionType`.
2. Создать `Transaction`.
3. Создать `TransactionRepository`.
4. Создать request/response DTO.
5. Создать `TransactionService`.
6. Создать `TransactionController`.
7. Добавить проверку, что нельзя продать больше, чем есть.
8. Проверить через Postman.

---

## Этап 4. Dividend

1. Создать `Dividend`.
2. Создать `DividendRepository`.
3. Создать request/response DTO.
4. Создать `DividendService`.
5. Создать `DividendController`.
6. Проверить через Postman.

---

## Этап 5. Portfolio

1. Создать `PortfolioPositionResponse`.
2. Создать `PortfolioService`.
3. Реализовать расчет текущей позиции.
4. Создать `PortfolioController`.
5. Проверить через Postman.

---

## Этап 6. Ошибки и валидация

1. Добавить validation annotations.
2. Создать custom exceptions.
3. Создать `GlobalExceptionHandler`.
4. Проверить плохие запросы через Postman.

---

## Этап 7. README

Добавить в README:

- описание проекта;
- стек технологий;
- как запустить;
- список endpoint'ов;
- примеры JSON-запросов;
- примеры JSON-ответов;
- описание бизнес-логики;
- дальнейшие планы развития проекта.

---

# 21. Финальный ориентир

Цель первой версии — получить работающее REST API, где можно выполнить такой сценарий:

1. Создать актив.
2. Купить актив.
3. Продать часть актива.
4. Добавить дивиденд.
5. Получить текущий портфель.
6. Увидеть корректные расчеты.

Когда этот сценарий работает — MVP готов.
