# Finished Goods Inventory and Sales Tracking

Full-stack case study for tracking finished goods stock against sales transactions.

## Modules

- `backend` - Java 21 Spring Boot REST API with stock deduction, low-stock checks, and async notification events.
- `frontend` - Angular sales dashboard for logging sales orders and viewing stock flags.
- `docs/architecture.md` - System design notes for high-frequency sales events and race-condition prevention.

## Backend Quick Start

```powershell
cd backend
mvn spring-boot:run
```

he API starts on `http://localhost:8080` and uses an in-memory H2 database seeded from `data.sql`.
The API starts on `http://localhost:8080` and connects to MySQL.

Create the database before starting Spring Boot:

```sql
CREATE DATABASE inventory_tracking;
```

The default local credentials in `backend/src/main/resources/application.properties` are `root` / `test`; update them if your MySQL login is different.

## Frontend Quick Start

```powershell
cd frontend
npm install
npm start
```

The Angular app starts on `http://localhost:4200` and proxies API requests to the backend.

## Main API

- `GET /api/finished-goods` - list stock and low-stock flags.
- `GET /api/notifications` - list manager notifications.
- `POST /api/sales-orders` - create a sales order and deduct stock immediately.

Example sale:

```json
{
  "customerName": "Acme Stores",
  "items": [
    { "finishedGoodId": 1, "quantity": 12 },
    { "finishedGoodId": 2, "quantity": 4 }
  ]
}
```
