# Order Service System

A Spring Boot REST API for order and product management, built up in
stages: database persistence, JWT-secured authentication, event-driven
processing with Kafka, and Redis caching.

## What this project does

- **CRUD REST API** for orders and products, backed by Hibernate/JPA
- **JWT-based authentication** via Spring Security — register/login, then
  every order/product endpoint requires a valid token
- **Kafka event publishing** — placing an order publishes an
  `OrderPlaced` event, consumed asynchronously by a separate listener
- **Redis caching** — product lookups are cached to avoid redundant
  database queries, using Spring's `@Cacheable` / `@CachePut` /
  `@CacheEvict` abstraction

## What's in this project

```
order-service-system/
├── pom.xml                                # Maven dependencies
├── docker-compose.yml                     # local Kafka + Redis
└── src/main/java/com/portfolio/orderservice/
    ├── OrderServiceApplication.java       # entry point
    ├── model/
    │   ├── Order.java                     # JPA entity (maps to DB table)
    │   ├── OrderStatus.java               # enum: PLACED, CONFIRMED, etc.
    │   ├── User.java                      # login credentials
    │   └── Product.java                   # cached entity
    ├── repository/
    │   ├── OrderRepository.java           # Spring Data JPA — no SQL needed
    │   ├── UserRepository.java
    │   └── ProductRepository.java
    ├── service/
    │   ├── OrderService.java              # order business logic
    │   ├── ProductService.java            # @Cacheable / @CachePut / @CacheEvict live here
    │   ├── OrderNotFoundException.java
    │   └── ProductNotFoundException.java
    ├── config/
    │   └── RedisConfig.java               # wires up the cache manager
    ├── controller/
    │   ├── OrderController.java           # order REST endpoints
    │   ├── ProductController.java         # product REST endpoints
    │   ├── AuthController.java            # register / login endpoints
    │   └── GlobalExceptionHandler.java    # clean error JSON responses
    ├── security/
    │   ├── SecurityConfig.java            # wires everything together
    │   ├── JwtUtil.java                   # generate/validate tokens
    │   ├── JwtAuthFilter.java             # checks the token on every request
    │   ├── CustomUserDetailsService.java  # loads users from the DB
    │   └── UsernameAlreadyExistsException.java
    ├── event/
    │   └── OrderPlacedEvent.java          # the message shape sent over Kafka
    └── kafka/
        ├── KafkaProducerConfig.java
        ├── KafkaConsumerConfig.java
        ├── OrderEventProducer.java        # publishes on order creation
        └── OrderEventConsumer.java        # logs events it receives
```

## Prerequisites

- **Java** *Java version: 25.0.3*
- **Maven** *Apache Maven 3.9.16*
- **Docker Desktop** *Docker version 29*

## Starting Kafka + Redis (do this BEFORE running the app)

From inside the `order-service-system` folder:

```bash
docker compose up -d
docker compose ps
```

You should see `order-service-system-kafka` and `order-service-redis` both
with status `Up`.

## Running the app

```bash
mvn spring-boot:run
```

You should see Spring Boot's startup banner, ending with something like:
`Tomcat started on port(s): 8081`

## Testing — Authentication

All `/api/orders/**` and `/api/products/**` endpoints require a valid
JWT. Get one via `/api/auth/**`, which stays public.

**Register:**
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"simran","password":"secret123"}'
```
Response includes a `token` — copy it, you'll need it below.

**Log in (once you have an account):**
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"simran","password":"secret123"}'
```

**Things that should get rejected** (proving security actually works):
```bash
# No token at all — 401/403
curl http://localhost:8081/api/orders

# Garbage token — also rejected
curl http://localhost:8081/api/orders -H "Authorization: Bearer not-a-real-token"

# Wrong password — clean 401
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"simran","password":"wrongpassword"}'

# Duplicate username on register — 409 Conflict
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"simran","password":"secret123"}'
```

## Testing — Orders

Replace `YOUR_TOKEN_HERE` with your real token below.

```bash
# Create an order
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"customerName":"Simran","productName":"Wireless Mouse","quantity":2,"totalPrice":25.98}'

# List all orders
curl http://localhost:8081/api/orders -H "Authorization: Bearer YOUR_TOKEN_HERE"

# Get one order
curl http://localhost:8081/api/orders/1 -H "Authorization: Bearer YOUR_TOKEN_HERE"

# Update order status
curl -X PATCH http://localhost:8081/api/orders/1/status \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"status":"CONFIRMED"}'

# Delete an order
curl -X DELETE http://localhost:8081/api/orders/1 -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Testing — Kafka events

Placing an order (above) also publishes a Kafka event. Check your
application console — within a second you should see:

```
... OrderEventProducer : Published OrderPlacedEvent for order id 1
... OrderEventConsumer : Consumed OrderPlacedEvent: OrderPlacedEvent{orderId=1, customerName='Simran', ...}
```

That's the full event cycle: your app published a message to Kafka, and
a separate listener picked it up asynchronously — without the two ever
calling each other's code directly.

**Optional — inspect the topic directly:**
```bash
docker exec -it order-service-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic order-events \
  --from-beginning
```

## Testing — Redis caching

```bash
# Create a product
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"name":"Wireless Mouse","price":12.99,"stockQuantity":50}'

# Fetch it TWICE in a row (replace 1 with your real id)
curl http://localhost:8081/api/products/1 -H "Authorization: Bearer YOUR_TOKEN_HERE"
curl http://localhost:8081/api/products/1 -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

Check your application console: `CACHE MISS — fetching product 1 from
the database` should appear only **ONCE**, even though you made the
request twice — the second call was served entirely from Redis.

**Update the stock, then fetch again:**
```bash
curl -X PATCH http://localhost:8081/api/products/1/stock \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"stockQuantity":45}'

curl http://localhost:8081/api/products/1 -H "Authorization: Bearer YOUR_TOKEN_HERE"
```
This should return the updated value (45) with no new "CACHE MISS" log —
proving `@CachePut` refreshed the cache instead of leaving it stale.

**Optional — look inside Redis directly:**
```bash
docker exec -it order-service-redis redis-cli
```
Then run `KEYS *` and `GET "products::1"` to see the raw cached JSON.
Type `exit` to leave.

## Viewing the database directly

While the app is running, open **http://localhost:8081/h2-console**.
JDBC URL: `jdbc:h2:mem:orderdb`, username `sa`, no password. Data resets
on every restart (this is an in-memory database, by design for easy
local development).

## Exercises to deepen understanding

1. Add a field to `Order` (e.g. `shippingAddress`) and watch Hibernate
   pick it up automatically after a restart.
2. Add `List<Order> findByStatus(OrderStatus status);` to
   `OrderRepository` and expose it via a new endpoint.
3. Add an `ADMIN` role check: manually change a user's `role` to `ADMIN`
   via the H2 console, then require `.hasRole("ADMIN")` on delete
   endpoints in `SecurityConfig`.
4. Decode a JWT at https://jwt.io — notice the payload is fully readable,
   just signed, not encrypted.
5. Add a second `@KafkaListener` with a different `groupId` and watch
   both consumers receive the same event independently.
6. Change the Redis cache TTL to something short (e.g. 15 seconds) and
   watch a "CACHE MISS" reappear once it expires.
7. Stop Kafka or Redis (`docker compose stop`) while the app is running
   and see what happens when you hit the affected endpoints.
