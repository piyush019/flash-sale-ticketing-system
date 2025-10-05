# Flash Sale Ticketing System

A Spring Boot–based system for handling high-concurrency ticket orders with **idempotency**, **optimistic locking**, and **auto-expiring pending orders**.

---

## Features
- **Never oversell seats** — enforced via optimistic locking & retries.
- **Idempotency** — duplicate requests with same `Idempotency-Key` return the same order.
- **Auto-expiration** — pending orders expire automatically after a configurable duration.
- **Metrics & Observability** — `/actuator/health` + custom metrics (`ordersCreated`, `optimisticLockRetries`).
- **Structured Logging** — all logs include correlation ID (`MDC` + `idempotencyKey`).


---

## Key Endpoints

| Method | Endpoint | Description |
|--------|-----------|-------------|
| `POST /events` | Create a new event |
| `GET /events/{id}` | Get event details |
| `POST /orders` | Place an order (`Idempotency-Key` required) |
| `GET /orders/{id}` | Retrieve an order by ID |

---

## Example Requests

### Create Event
```http
POST /events
Content-Type: application/json

{
  "name": "Rock Concert",
  "totalSeats": 100,
  "startTime": "2025-12-01T12:00:00Z",
  "endTime": "2025-12-01T15:00:00Z"
}
```
### Create Order
```http
POST /orders
Idempotency-Key: abc-123
Content-Type: application/json

{
  "eventId": 1,
  "qty": 2
}
