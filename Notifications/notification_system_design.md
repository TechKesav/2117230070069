Stage 1 – Notification API Design

In this stage, I focused on designing the APIs required for a notification system. The goal is to allow users (students) to receive updates like placements, results, and events in a structured way.

# Notification System Design

This document captures a simple, human-friendly design for a notification system: API design, database schema suggestions, query optimizations, performance improvements, and reliability patterns.

---

## Stage 1 — Notification API Design

Goal: Allow users (students) to receive updates about placements, results, events, etc.

Base URL: `/api/v1/notifications`

### Endpoints

- Get notifications (with pagination and filters)

```http
GET /api/v1/notifications?page=0&size=10&type=Placement&isRead=false
Authorization: Bearer <token>
```

Example response:

```json
{
  "content": [
    {
      "id": "1",
      "type": "Placement",
      "message": "Amazon hiring",
      "isRead": false,
      "createdAt": "2026-05-01T10:30:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 100
}
```

- Get unread notifications (for badge counts)

```http
GET /api/v1/notifications/unread
```

- Mark a notification as read

```http
PATCH /api/v1/notifications/{id}/read
```

- Send notification (admin)

```http
POST /api/v1/notifications
```

### Real-time considerations

Polling is inefficient for real-time updates. Consider:

- WebSocket — best for low-latency two-way updates.
- Server-Sent Events (SSE) — simpler for unidirectional real-time feeds.

---

## Stage 2 — Database Design

Suggested tables (relational model):

### `notifications`
| Column     | Type      |
|------------|-----------|
| id         | UUID      |
| type       | VARCHAR   |
| message    | TEXT      |
| created_at | TIMESTAMP |

### `users`
| Column | Type    |
|--------|---------|
| id     | UUID    |
| name   | VARCHAR |
| email  | VARCHAR |

### `user_notifications` (mapping, per-user read state)
| Column          | Type  |
|-----------------|-------|
| id              | UUID  |
| user_id         | UUID  |
| notification_id | UUID  |
| is_read         | BOOLEAN |

Reasoning:

- Notifications stored once in `notifications`.
- `user_notifications` maps notifications to recipients and tracks `is_read` per user.

---

## Stage 3 — Query Optimization

Problem example:

```sql
SELECT * FROM notifications
WHERE studentID = 1042 AND isRead = false
ORDER BY createdAt DESC;
```

Without proper indexing this causes full table scans and slows as data grows.

Solution:

- Add a composite index on the mapping table to support filtering by user and read status:

```sql
CREATE INDEX idx_user_read_time
  ON user_notifications(user_id, is_read, notification_id);
```

- Use pagination (`LIMIT`/`OFFSET` or keyset pagination) and avoid `SELECT *`.

Result: faster filtering, improved sorting performance, and better scalability.

---

## Stage 4 — Performance Improvements

Key recommendations:

1. Pagination — fetch only required pages.
2. Caching (Redis) — cache frequently accessed notifications or badge counts.
3. Lazy loading — load heavy payloads only when needed.
4. Avoid over-fetching — return only required fields in API responses.

Outcome: improved response times and reduced DB load under heavy traffic.

---

## Stage 5 — Reliability & Scalability

Problem with synchronous flows:

```
send_email()
save_db()
send_push()
```

If one step fails, the whole process can break.

Solution: asynchronous processing with message queues (Kafka, RabbitMQ):

Flow:

1. Notification created and persisted.
2. Message published to a queue.
3. Worker(s) consume and perform tasks (email, push, DB updates).

Add retries and a dead-letter queue for failures to improve resilience.

Benefits: non-blocking flow, fault tolerance, and horizontal scalability.

---

## Notes

- This document focuses on design and does not prescribe exact DB vendor-specific types or full schema migrations.
- For production systems, consider privacy, retention, and GDPR-like rules for message storage and deletion.
