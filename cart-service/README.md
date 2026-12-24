# Cart Service

Standalone Spring Boot Cart microservice (Java 21, Spring Boot 4.2.0, Spring Cloud 2026.0.0).

## API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/carts/{customerId}` | Get active cart; refresh product prices |
| POST | `/api/carts/{customerId}/items` | Add item; create cart automatically |
| PUT | `/api/carts/{customerId}/items/{itemId}` | Update quantity |
| DELETE | `/api/carts/{customerId}/items/{itemId}` | Remove item |
| DELETE | `/api/carts/{customerId}/items` | Clear cart |
| POST | `/api/carts/{customerId}/checkout` | Submit cart to Order Service |

There is no `POST /api/carts`. First add-item request creates the active cart.

## Business rules

- One active cart per customer; one row per product per cart.
- Adding an existing product increases quantity.
- Only existing, active customers and existing products may be added.
- Cached prices refresh from Inventory Service whenever the cart is retrieved or modified.
- Adding to cart does not reserve stock. Order/Inventory workflow validates stock later.
- Order Service independently validates current prices and stock at checkout.
- Cart and cart items have their own database. Customer/product IDs are logical references, not cross-service foreign keys.

## Checkout lifecycle

1. Cart sends customer ID, product IDs and quantities to `POST /api/orders` using OpenFeign.
2. Order Service creates an order in its initial pending state and starts the existing RabbitMQ Saga. HTTP 201 means order creation, not successful reservation/payment.
3. Cart stores the returned order ID and changes to `CHECKOUT_PENDING`.
4. Order Service publishes an outcome event after its state transaction commits.
5. `OrderConfirmedEvent` changes the matching pending cart to `CHECKED_OUT`.
6. `OrderFailedEvent` restores the matching pending cart to `ACTIVE`, clears its order ID, and lets the customer retry.

## Required Order Service event contract

Cart declares durable queues bound to topic exchange `orderExchange`:

- routing key `order.confirmed`: JSON fields `orderId`, `customerId`;
- routing key `order.failed`: JSON fields `orderId`, `customerId`, `reason`.

The Order Service must publish both events. If it currently publishes only `OrderFailedEvent`, add `OrderConfirmedEvent` after the order transitions to `CONFIRMED`, also using the existing after-commit mechanism. The failure event should be emitted after a real transition to `FAILED`, for inventory and payment failures, not repeatedly for duplicate events.

## Configuration

Environment variables: `CART_DB_URL`, `CART_DB_USERNAME`, `CART_DB_PASSWORD`, `EUREKA_URL`, `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`. Default port is 8085.

## Important reliability note

This implementation stores the Order ID after the synchronous Order Service call returns. A process crash or an order outcome event arriving before that association is committed can leave a checkout pending. A production implementation should use a durable checkout-attempt/idempotency key plus an outbox/inbox strategy. A Feign timeout does not prove that Order Service failed to create the order. Authentication-based customer ownership is also not implemented here; the customer ID path variable alone is not authorization.
