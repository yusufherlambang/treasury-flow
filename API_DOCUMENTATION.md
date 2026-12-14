# TreasuryFlow API Documentation

This document describes the REST APIs exposed by TreasuryFlow.

## 1. Base URLs

| Service | Base URL |
|---|---|
| Transaction Service | `http://localhost:8081` |
| Settlement Service | `http://localhost:8082` |

All request and response bodies use JSON unless otherwise specified.

---

# 2. Transaction Service

Base path: `/api/v1/transactions`

## 2.1 Create Transaction

Creates a new FX transaction and automatically requests a settlement instruction from Settlement Service.

**Endpoint**

```http
POST /api/v1/transactions
```

**Request Body**

```json
{
  "transactionType": "FX_SPOT",
  "buyCurrency": "USD",
  "sellCurrency": "IDR",
  "buyAmount": 10000.00,
  "sellAmount": 165000000.00,
  "exchangeRate": 16500.00,
  "valueDate": "2026-12-17",
  "maturityDate": null
}
```

**Field Description**

| Field | Type | Required | Description |
|---|---|---|---|
| transactionType | String | Yes | `FX_SPOT` or `FX_FORWARD` |
| buyCurrency | String | Yes | Three-character buy currency |
| sellCurrency | String | Yes | Three-character sell currency |
| buyAmount | BigDecimal | Yes | Buy amount, minimum 0.0001 |
| sellAmount | BigDecimal | Yes | Sell amount |
| exchangeRate | BigDecimal | Yes | Exchange rate, minimum 0.00000001 |
| valueDate | Date | Yes | Transaction value date, today or future |
| maturityDate | Date | Conditional | Required for FX Forward; must be after value date |

Additional business rules:
- Buy and sell currencies must be different.
- Currency values are normalized to uppercase.
- FX Spot transactions must not have a maturity date.
- FX Forward transactions require a maturity date.

**Success Response — 201 Created**

```json
{
  "transactionReference": "TRX-55DB4BB9",
  "transactionType": "FX_SPOT",
  "buyCurrency": "USD",
  "sellCurrency": "IDR",
  "buyAmount": 10000.0000,
  "sellAmount": 165000000.0000,
  "exchangeRate": 16500.00000000,
  "transactionStatus": "PROCESSING",
  "valueDate": "2026-12-17",
  "maturityDate": null,
  "settlementReference": "STL-3F24A345",
  "createdAt": "2026-12-14T08:41:31.127068"
}
```

The transaction is initially created as `PENDING`. When the settlement instruction is successfully created, its status is updated to `PROCESSING`.

## 2.2 Get All Transactions

Retrieves all transactions.

**Endpoint**

```http
GET /api/v1/transactions
```

**Success Response — 200 OK**

```json
[
  {
    "transactionReference": "TRX-55DB4BB9",
    "transactionType": "FX_SPOT",
    "buyCurrency": "USD",
    "sellCurrency": "IDR",
    "buyAmount": 10000.0000,
    "sellAmount": 165000000.0000,
    "exchangeRate": 16500.00000000,
    "transactionStatus": "SETTLED",
    "valueDate": "2026-12-17",
    "maturityDate": null,
    "settlementReference": "STL-3F24A345",
    "createdAt": "2026-12-14T08:41:31.127068"
  }
]
```

## 2.3 Get Transaction by Reference

Retrieves a transaction using its unique reference.

**Endpoint**

```http
GET /api/v1/transactions/{reference}
```

**Example**

```http
GET /api/v1/transactions/TRX-55DB4BB9
```

**Success Response — 200 OK**

Returns a single transaction object using the same response structure as Create Transaction.

## 2.4 Update Transaction Status

Updates the transaction status.

**Endpoint**

```http
PATCH /api/v1/transactions/{reference}/status
```

**Request Body**

```json
{
  "transactionStatus": "SETTLED"
}
```

Allowed target statuses:
- `SETTLED`
- `FAILED`

Business rules:
- Only transactions currently in `PROCESSING` can be updated.
- `PENDING` is not an allowed target status through this endpoint.
- This endpoint is also used by Settlement Service to synchronize transaction status.

**Success Response — 200 OK**

Returns the updated transaction object.

## 2.5 Get Transaction Analytics

Provides transaction statistics using Java Stream operations.

**Endpoint**

```http
GET /api/v1/transactions/analytics
```

**Success Response — 200 OK**

```json
{
  "totalTransactions": 3,
  "countByStatus": {
    "PENDING": 1,
    "SETTLED": 2
  },
  "countByType": {
    "FX_SPOT": 3
  },
  "totalBuyAmountByCurrency": {
    "EUR": 5000.0000,
    "USD": 20000.0000
  }
}
```

**Response Fields**

| Field | Description |
|---|---|
| totalTransactions | Total number of transactions |
| countByStatus | Transaction count grouped by status |
| countByType | Transaction count grouped by transaction type |
| totalBuyAmountByCurrency | Sum of buy amounts grouped by buy currency |

Buy amounts are grouped by currency to avoid adding amounts with different currencies.

## 2.6 Get Transaction Report

Generates an aggregated transaction report using PostgreSQL Native SQL.

**Endpoint**

```http
GET /api/v1/transactions/report
```

**Query Parameters**

| Parameter | Type | Required | Description |
|---|---|---|---|
| startDate | Date | Yes | Report start date, format `yyyy-MM-dd` |
| endDate | Date | Yes | Report end date, format `yyyy-MM-dd` |

**Example**

```http
GET /api/v1/transactions/report?startDate=2026-12-01&endDate=2026-12-31
```

**Success Response — 200 OK**

```json
[
  {
    "transactionType": "FX_SPOT",
    "transactionStatus": "SETTLED",
    "buyCurrency": "EUR",
    "totalTransactions": 1,
    "totalBuyAmount": 5000.0000,
    "totalSellAmount": 90000000.0000,
    "transactionCategory": "COMPLETED"
  },
  {
    "transactionType": "FX_SPOT",
    "transactionStatus": "PENDING",
    "buyCurrency": "USD",
    "totalTransactions": 1,
    "totalBuyAmount": 10000.0000,
    "totalSellAmount": 165000000.0000,
    "transactionCategory": "WAITING"
  }
]
```

The report groups transactions by:
- Transaction type
- Transaction status
- Buy currency

The SQL implementation uses:
- Common Table Expression (CTE)
- `COUNT()`
- `SUM()`
- `GROUP BY`
- `CASE WHEN`
- `BETWEEN`
- `ORDER BY`

Transaction category mapping:

| Transaction Status | Transaction Category |
|---|---|
| SETTLED | COMPLETED |
| FAILED | UNSUCCESSFUL |
| PROCESSING | IN_PROGRESS |
| PENDING | WAITING |

---

# 3. Settlement Service

Base path: `/api/v1/settlements`

## 3.1 Create Settlement

Creates a settlement instruction.

**Endpoint**

```http
POST /api/v1/settlements
```

**Request Body**

```json
{
  "transactionReference": "TRX-55DB4BB9",
  "settlementDate": "2026-12-17"
}
```

**Field Description**

| Field | Type | Required | Description |
|---|---|---|---|
| transactionReference | String | Yes | Reference of the related transaction |
| settlementDate | Date | Yes | Settlement date, today or future |

**Success Response — 201 Created**

```json
{
  "settlementReference": "STL-3F24A345",
  "transactionReference": "TRX-55DB4BB9",
  "settlementStatus": "PENDING",
  "settlementDate": "2026-12-17",
  "failureReason": null,
  "createdAt": "2026-12-14T08:41:31.329409"
}
```

## 3.2 Get Settlement by Reference

Retrieves a settlement instruction using its unique reference.

**Endpoint**

```http
GET /api/v1/settlements/{reference}
```

**Example**

```http
GET /api/v1/settlements/STL-3F24A345
```

**Success Response — 200 OK**

Returns a single settlement object.

## 3.3 Update Settlement Status

Updates the status of a settlement instruction and synchronizes the related transaction status through Transaction Service.

**Endpoint**

```http
PATCH /api/v1/settlements/{reference}/status
```

**Request Body — Successful Settlement**

```json
{
  "settlementStatus": "SETTLED"
}
```

**Request Body — Failed Settlement**

```json
{
  "settlementStatus": "FAILED",
  "failureReason": "Insufficient funds in settlement account"
}
```

Business rules:
- Only settlements currently in `PENDING` can be updated.
- Target status must be `SETTLED` or `FAILED`.
- `failureReason` is required when status is `FAILED`.
- The related transaction is updated to the corresponding status after settlement is saved.

**Success Response — 200 OK**

```json
{
  "settlementReference": "STL-3F24A345",
  "transactionReference": "TRX-55DB4BB9",
  "settlementStatus": "SETTLED",
  "settlementDate": "2026-12-17",
  "failureReason": null,
  "createdAt": "2026-12-14T08:41:31.329409"
}
```

---

# 4. End-to-End Business Flow

The typical transaction lifecycle is:

1. Client submits a transaction to Transaction Service.
2. Transaction Service saves the transaction.
3. Transaction Service calls Settlement Service to create a settlement instruction.
4. Settlement Service saves the instruction with `PENDING` status.
5. Transaction Service updates its status to `PROCESSING` and stores the settlement reference.
6. Client or settlement operator updates the settlement status.
7. Settlement Service saves the new settlement status.
8. Settlement Service calls Transaction Service to synchronize the transaction status.
9. Transaction status becomes `SETTLED` or `FAILED`.

Example:

```text
Transaction Created
        |
        v
    PENDING
        |
        v
Settlement Created
        |
        v
   PROCESSING
        |
        v
Settlement Updated
        |
        +------------------+
        |                  |
        v                  v
     SETTLED             FAILED
        |                  |
        v                  v
Transaction Status    Transaction Status
     SETTLED                FAILED
```

---

# 5. HTTP Status Codes

The application uses centralized exception handling through `@RestControllerAdvice` in both microservices to provide consistent error responses.

| HTTP Status | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 400 Bad Request | Invalid request or validation/business rule violation |
| 404 Not Found | Transaction or settlement reference not found |
| 409 Conflict | Requested operation conflicts with the current resource state |
| 500 Internal Server Error | Unexpected server-side error |

Error responses include the HTTP status, error description, and message. Validation errors may contain field-specific messages.
---

# 6. Notes

- All dates use ISO 8601 date format: `yyyy-MM-dd`.
- Timestamps use ISO 8601 date-time representation.
- Monetary values use Java `BigDecimal`.
- Transaction and settlement references are generated by the application.
- Each microservice manages its own database.
- Inter-service communication uses synchronous REST APIs.
- The default Docker Compose configuration is intended for local development and technical assessment use.