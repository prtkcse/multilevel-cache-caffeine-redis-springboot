# CacheSphere, Spring Boot Multi-Level Caching

A Spring Boot application demonstrating multi-level caching using
Caffeine as an L1 in-memory cache and Redis as an L2 distributed cache.

The project demonstrates how caching can reduce database access,
improve API response times, and optimize application performance.

---

## 1. Project Overview

CacheSphere implements a multi-level caching architecture:

- L1 Cache: Caffeine
- L2 Cache: Redis
- Persistent Storage: MySQL
- Backend Framework: Spring Boot
- Database Migrations: Flyway

The application follows the Cache-Aside pattern.

Every cached request follows this lookup sequence:

Caffeine -> Redis -> MySQL

When data is found in a lower-level cache, it is promoted
to the higher-level cache.

The API responses include execution time and the source
from which the requested data was retrieved.

This makes it possible to compare:

- Direct database access
- L1 Caffeine cache hits
- L2 Redis cache hits
- Database cache misses

---

## 2. Architecture

```text
                  REST CLIENT
                      |
                      |
                PRODUCT API
                      |
                      |
                PRODUCT SERVICE
                      |
                      |
                CACHE SERVICE
                      |
                      |
              +---------------+
              |               |
              v               |
        +-----------+         |
        | CAFFEINE  |         |
        |   L1      |         |
        +-----------+         |
              |               |
           MISS               |
              |               |
              v               |
        +-----------+         |
        |   REDIS   |         |
        |    L2     |         |
        +-----------+         |
              |               |
           MISS               |
              |               |
              v               |
        +-----------+         |
        |   MYSQL   |         |
        | DATABASE  |         |
        +-----------+         |
              |               |
              +---------------+
                Populate L2
                Populate L1
```

### Cache Lookup Behavior

| Lookup | Result | Next Action |
|---|---|---|
| Caffeine | HIT | Return data |
| Caffeine | MISS | Check Redis |
| Redis | HIT | Populate Caffeine and return |
| Redis | MISS | Query MySQL |
| MySQL | HIT | Populate Redis and Caffeine |

---

## 3. Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5.16 | Application framework |
| Spring Web | REST APIs |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| Caffeine | L1 caching |
| Redis | L2 caching |
| MySQL | Persistent storage |
| Flyway | Schema versioning |
| Maven | Build management |
| Spring Boot Actuator | Monitoring |
| Lombok | Boilerplate reduction |

---

## 4. Key Features

### Multi-Level Caching

Implements two caching layers:

L1 - Caffeine:
- Local in-memory caching
- Fast lookups without network calls
- Maximum cache size configuration
- Time-based expiration
- Cache statistics

L2 - Redis:
- Distributed caching
- Shared cache across application instances
- JSON serialization
- Configurable TTL
- Cache promotion to L1

### Cache-Aside Pattern

The application follows Cache-Aside:

1. Check the cache.
2. If data exists, return it.
3. If data does not exist, retrieve it from MySQL.
4. Populate the caches.
5. Return the result.

### Performance Comparison

Two separate endpoints are available:

- Uncached endpoint: Always queries MySQL.
- Cached endpoint: Checks Caffeine, Redis, and MySQL.

Both return execution time in milliseconds.

### Cache Management

Supports:

- Evicting an individual L1 entry
- Evicting an individual L1 and L2 entry
- Clearing the entire L1 cache
- Clearing all CacheSphere entries from both layers

### Cache Statistics

Caffeine statistics include:

- Hit count
- Miss count
- Hit rate
- Eviction count
- Estimated cache size

---

## 5. API Documentation

Base URL:

http://localhost:8080

### Product APIs

#### Retrieve product without caching

GET /api/products/{id}/uncached

Example:

GET /api/products/1/uncached

Always retrieves data from MySQL.

#### Retrieve product with caching

GET /api/products/{id}/cached

Example:

GET /api/products/1/cached

Uses the following lookup order:

Caffeine -> Redis -> MySQL

### Cache Management APIs

| Method | Endpoint | Description |
|---|---|---|
| DELETE | /api/cache/l1/{id} | Evict specific L1 entry |
| DELETE | /api/cache/{id} | Evict L1 and L2 entry |
| DELETE | /api/cache/l1 | Clear L1 |
| DELETE | /api/cache | Clear both cache layers |
| GET | /api/cache/stats | View Caffeine statistics |

### Monitoring APIs

GET /actuator/health

GET /actuator/metrics

---

## 6. API Response Structure

Example cached response:

```json
{
  "success": true,
  "cacheLevel": "L1_CAFFEINE",
  "executionTimeMs": 0.85,
  "message": "Product retrieved successfully",
  "data": {
    "id": 1,
    "name": "MacBook Pro",
    "description": "Apple MacBook Pro with M-series processor",
    "price": 1999.00,
    "updatedAt": "2026-12-08T10:00:00"
  }
}
```

Possible cacheLevel values:

| Value | Meaning |
|---|---|
| MYSQL_UNCACHED | Cache bypassed |
| MYSQL_CACHE_MISS | Both caches missed |
| L1_CAFFEINE | Data retrieved from L1 |
| L2_REDIS | Data retrieved from L2 |

---

## 7. Configuration

### Caffeine Configuration

```properties
cachesphere.cache.caffeine.maximum-size=1000
cachesphere.cache.caffeine.expire-after-write-minutes=2
```

### Redis Configuration

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379

cachesphere.cache.redis.ttl-minutes=10
cachesphere.cache.redis.key-prefix=cachesphere:product:
```

### Database Latency Simulation

```properties
cachesphere.database.simulated-latency-ms=300
```

The artificial latency is introduced only to make performance
comparisons visible during demonstration.

Set it to zero to disable the simulation.

---

## 8. Running the Application

### Prerequisites

- Java 21
- Maven
- MySQL
- Redis

### Create Database

```sql
CREATE DATABASE cachesphere_db;
```

### Start Redis

```bash
docker run -d \
  --name cachesphere-redis \
  -p 6379:6379 \
  redis:7-alpine
```

Alternatively, use an existing local Redis installation.

### Configure Credentials

Set DB_USERNAME and DB_PASSWORD environment variables
if your MySQL credentials differ from the defaults.

### Build

```bash
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

Flyway automatically creates the database schema and
inserts the sample products.

---

## 9. Performance Testing

### Test 1: Uncached requests

Execute:

GET /api/products/1/uncached

Repeat several times.

Every request retrieves data from MySQL.

### Test 2: L1 cache

Execute:

GET /api/products/1/cached

First request:
- Caffeine MISS
- Redis MISS
- MySQL READ
- Populate both caches

Second request:
- Caffeine HIT
- Return immediately

### Test 3: L2 cache

Execute:

DELETE /api/cache/l1/1

Then:

GET /api/products/1/cached

Expected:
- Caffeine MISS
- Redis HIT
- Populate Caffeine
- Return data

### Test 4: Complete cache eviction

Execute:

DELETE /api/cache/1

Then:

GET /api/products/1/cached

Expected:
- Caffeine MISS
- Redis MISS
- MySQL READ

### Test 5: Cache statistics

GET /api/cache/stats

Review Caffeine hits, misses, hit rate, and eviction count.

---

## 10. Important Caching Concepts Demonstrated

### L1 vs L2

L1 is local to the application JVM.

L2 is external to the application and can be shared by
multiple application instances.

### Cache Promotion

When Redis returns data, the application promotes that
data into Caffeine.

This reduces subsequent Redis network calls.

### TTL

Caffeine and Redis have independent expiration settings.

Caffeine expires entries after two minutes.

Redis expires entries after ten minutes.

### Cache-Aside

The application controls when data is loaded into
the cache and when the database is queried.

### Cache Eviction

Eviction removes cached entries and forces future
requests to retrieve data from a lower-level source.

---

## 11. Learning Outcomes

By exploring this project, developers can understand:

1. How Caffeine works as an in-memory L1 cache.
2. How Redis works as a distributed L2 cache.
3. How multi-level caching improves performance.
4. How Cache-Aside works.
5. How cache promotion works.
6. How TTL and eviction policies affect cache behavior.
7. How to compare cached and uncached execution times.
8. How to monitor cache statistics.
9. How to handle cache consistency across instances.

---

## 12. SonarCloud Integration

SonarCloud Project Link : https://sonarcloud.io/project/overview?id=prtkcse_multilevel-cache-caffeine-redis-springboot

SonarCloud Project Screenshot :

<img width="874" height="465" alt="image" src="https://github.com/user-attachments/assets/4369b556-15a7-46d8-a3f9-3d06945a8382" />



## 13. Conclusion

CacheSphere demonstrates a practical multi-level caching
architecture using Spring Boot, Caffeine, Redis, and MySQL.

It illustrates how an application can reduce database
load, improve response times, and leverage local and
distributed caching together.

The project is designed to make the internal cache lookup
sequence visible through REST responses, logs, and
cache management endpoints.
```
