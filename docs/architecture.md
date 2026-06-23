# Architecture Approach

## Components

- Angular sales dashboard logs orders and shows stock flags from REST endpoints.
- Spring Boot REST API owns sale creation, stock mutation, threshold evaluation, and manager notifications.
- MySQL stores finished goods, sales orders, order lines, and notification records.
- Async event processor reacts to committed sales and creates low-stock notifications.

## Sale Transaction Flow

1. User posts a sales order from Angular.
2. `SalesOrderService` starts a database transaction.
3. Each order line deducts stock with an atomic conditional update:

   ```sql
   update finished_good
      set available_stock = available_stock - :quantity
    where id = :id
      and available_stock >= :quantity
   ```

4. If any line updates zero rows, the API returns `409 Conflict` and the whole transaction rolls back.
5. The sale is saved only after all stock deductions succeed.
6. After commit, `SaleCompletedEvent` triggers low-stock checks asynchronously.
7. Low-stock items are flagged and manager notifications are persisted for dashboard display.

## Avoiding Race Conditions and Negative Stock

The API does not rely on a read-then-write stock calculation. Under concurrent sales, two requests may read the same starting value, so the deduction must be guarded by the database. The conditional `UPDATE` is atomic: the database either applies the decrement while stock is sufficient or updates no rows. That prevents negative stock even when many sales arrive at the same time.

Recommended production additions:

- Add a database check constraint: `available_stock >= 0`.
- Keep sale creation and stock deduction in one transaction.
- Use idempotency keys for client retries so duplicate POST requests do not double-deduct stock.
- Partition or queue sales by SKU when throughput becomes very high.
- Use an outbox table for notifications so committed stock changes and emitted events cannot drift apart.
- Process low-stock notifications asynchronously through Kafka, RabbitMQ, SQS, or a transactional outbox worker.

## Scaling High-Frequency Sales Events

For moderate traffic, the current transactional API is sufficient because the database is the consistency boundary. For high-frequency sales:

- Route sale commands through a command service that validates idempotency and writes to the order database.
- Use per-SKU conditional updates or pessimistic row locks only for the rows being decremented.
- Publish committed sale events through an outbox worker to avoid losing events after commit.
- Keep notification and dashboard updates off the synchronous checkout path.
- Cache read models for dashboards, but treat the database stock row as the source of truth.
- Monitor conflict rates. If hot SKUs cause too many failed updates, introduce reservation windows or per-SKU event partitioning.
