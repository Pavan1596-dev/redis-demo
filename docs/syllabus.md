# Redis Learning Syllabus — Payments Platform Focus

## Progress Tracker

| # | Lesson | Status |
|---|---|---|
| 1 | What Redis is and when to use it | ✅ Done |
| 2 | Installing Redis + CLI basics (`SET`, `GET`, `DEL`, `INCR`, `MSET`, `MGET`) | ✅ Done |
| 3 | Core Data Structures | 🔄 In Progress |
| | ↳ Strings | ✅ Done |
| | ↳ Lists | ✅ Done |
| | ↳ Sets | ⏭ Skipped |
| | ↳ Sorted Sets | ⏭ Skipped |
| | ↳ Hashes | ⏭ Skipped |
| 4 | Key Expiry and TTL strategies (`EX`, `TTL`, `PERSIST`, `EXPIREAT`) | ⏳ Pending |
| 5 | Redis in Spring Boot (RedisTemplate, Lettuce, config) | ⏳ Pending |
| 6 | Payments Platform Use Cases | ⏳ Pending |
| | ↳ 6a. Session caching | ⏳ |
| | ↳ 6b. Idempotency key storage | ⏳ |
| | ↳ 6c. Rate limiting API calls | ⏳ |
| | ↳ 6d. Distributed locking | ⏳ |
| 7 | Monitoring (`INFO`, `MONITOR`, `SLOWLOG`) | ⏳ Pending |
| 8 | Production best practices (eviction, persistence, clustering) | ⏳ Pending |

---

## Lesson Notes

### Lesson 1 — What is Redis?
- In-memory key-value store, sub-millisecond latency
- Not a primary DB — pure cache/session/queue layer
- Payments use cases: user profile cache, OTP, idempotency keys, rate limiting

### Lesson 2 — CLI Basics

| Command | Description |
|---|---|
| `SET key value` | Create or overwrite a key |
| `GET key` | Read value (returns nil if missing) |
| `DEL key` | Delete a key |
| `INCR key` | Atomic +1 (auto-creates at 0) |
| `MSET k1 v1 k2 v2` | Set multiple keys in one round trip |
| `MGET k1 k2 k3` | Get multiple values in one round trip |

Key naming convention: `entity:id:field` e.g. `user:42:name`, `payment:txn:1001:status`

### Lesson 3a — Strings
- One key, one value — flat data, counters, status flags
- `INCR` is atomic — safe for counters under concurrent load
- `MSET`/`MGET` reduce round trips when working with multiple keys

```
SET payment:txn:1001 "PENDING"
SET payment:txn:1001 "COMPLETED"
INCR payment:counter
MSET payment:txn:1002 "PENDING" payment:txn:1003 "PENDING"
MGET payment:txn:1001 payment:txn:1002 payment:txn:1003
```

### Lesson 3b — Lists
- Ordered, allows duplicates, push left or right
- `LPUSH` = newest first (notification feed)
- `RPUSH` + `LPOP` = FIFO queue (job processing)
- Always use `LTRIM` in production to cap list size

```
LPUSH notifications:user:42 "Payment received"
LRANGE notifications:user:42 0 -1
LRANGE notifications:user:42 0 4
LLEN notifications:user:42
LTRIM notifications:user:42 0 99
```

---

## Upcoming Lessons

### Lesson 4 — TTL and Key Expiry
Set automatic expiry on keys — critical for OTPs, sessions, idempotency keys.

### Lesson 5 — Spring Boot Integration
Wire Redis into the `redis-demo` project using `RedisTemplate` and Lettuce.

### Lesson 6 — Payments Use Cases (Java code)
- Session caching
- Idempotency key storage (prevent duplicate payments)
- Rate limiting API calls
- Distributed locking

### Lesson 7 — Monitoring
```
INFO server
INFO stats
MONITOR
SLOWLOG GET 10
```

### Lesson 8 — Production Best Practices
- Eviction policies (`allkeys-lru` for pure cache)
- Persistence: RDB vs AOF (AOF for payments)
- Always set `maxmemory`
- Use `SCAN` not `KEYS *`
- Key naming conventions
