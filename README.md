# ScriptCast 🎬

**Script Writing & Casting Coordination Platform** — a full-stack production platform that digitises the creative workflow from script authoring through final casting decisions.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 17, Spring Boot 3.2, Spring Security 6, JWT |
| **Database** | PostgreSQL 16 + Flyway migrations |
| **Cache** | Redis 7 |
| **Message Broker** | RabbitMQ 3.13 |
| **Frontend** | React 18, Vite, Redux Toolkit, React Query |
| **Editor** | Tiptap (rich screenplay editor) |
| **Real-time** | WebSocket (STOMP over SockJS) |
| **Testing** | JUnit 5, Testcontainers, React Testing Library |

---

## Quick Start (Local Development)

### 1. Start infrastructure

```bash
docker compose up -d
```

This starts **PostgreSQL**, **Redis**, **RabbitMQ**, and **MailHog** (email catcher).

| Service | URL |
|---|---|
| PostgreSQL | `localhost:5432` |
| Redis | `localhost:6379` |
| RabbitMQ Management | http://localhost:15672 (guest/guest) |
| MailHog Inbox | http://localhost:8025 |

### 2. Run the backend

```bash
cd backend
./mvnw spring-boot:run -pl scriptcast-api
```

The API starts on **http://localhost:8080**.  
Flyway runs V1 + V2 migrations automatically on first start.

### 3. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The app opens on **http://localhost:5173**.

---

## Environment Variables

The backend reads these from the environment (with defaults for local dev):

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/scriptcast` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `scriptcast` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `scriptcast` | DB password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `MAIL_HOST` | `smtp.example.com` | SMTP host (use `localhost` for MailHog) |
| `MAIL_PORT` | `587` | SMTP port (use `1025` for MailHog) |
| `JWT_SECRET` | *(dev default)* | Must be ≥ 32 chars in production |
| `FRONTEND_URL` | `http://localhost:5173` | Used in email links |

---

## User Roles

| Role | Key Capabilities |
|---|---|
| `ACTOR` | Browse roles, submit applications, manage profile |
| `WRITER` | Create and version scripts, invite collaborators |
| `DIRECTOR` | Define roles, make casting decisions, submit feedback |
| `CASTING_COORDINATOR` | Manage shortlisting, schedule auditions |
| `ADMIN` | Full governance — user management, audit log |
| `PRODUCER` | Cross-production oversight |

---

## Project Structure

```
scriptcast/
├── backend/
│   ├── scriptcast-domain/        # Entities, enums, domain events
│   ├── scriptcast-persistence/   # JPA repositories + Flyway migrations
│   ├── scriptcast-service/       # Business logic (all services)
│   ├── scriptcast-api/           # REST controllers + security
│   └── scriptcast-notification/  # Async notification consumer
│
├── frontend/
│   └── src/
│       ├── features/             # auth, scripts, roles, applications…
│       ├── components/           # Layout, ProtectedRoute, etc.
│       ├── api/                  # Axios client + interceptors
│       ├── store/                # Redux slices
│       └── websocket/            # STOMP client
│
└── docker-compose.yml
```

---

## API Overview

All endpoints are prefixed `/api/v1`. All responses use the envelope:

```json
{ "data": {}, "meta": null, "errors": [] }
```

| Module | Endpoints |
|---|---|
| **Auth** | `POST /auth/register`, `/auth/login`, `/auth/refresh`, `DELETE /auth/session`, `GET /auth/verify`, `POST /auth/password-reset/request|confirm` |
| **Scripts** | `GET/POST /scripts`, `GET/PATCH /scripts/:id`, `POST /scripts/:id/revert/:v`, `GET /scripts/:id/export/pdf` |
| **Roles** | `GET/POST /roles`, `GET/PATCH/DELETE /roles/:id`, `POST /roles/:id/clone`, `PATCH /roles/:id/status` |
| **Applications** | `GET/POST /applications`, `PATCH /applications/:id/status`, `POST /applications/bulk-shortlist`, `GET /roles/:id/applications/compare` |
| **Auditions** | `GET/POST /audition-slots`, `POST /auditions/assign`, `POST /auditions/:id/result` |
| **Feedback** | `POST /auditions/:id/feedback`, `PATCH /feedback/:id/status` |
| **Actor Profile** | `GET/PATCH /actors/:id/profile`, `POST /actors/:id/profile/presigned-url`, `GET/POST /actors/:id/profile/availability` |
| **Notifications** | `GET /notifications`, `PATCH /notifications/:id/read`, `PATCH /notifications/read-all` |
| **Search** | `GET /search/roles?q=`, `GET /search/actors?location=&skill=` |
| **Admin** | `GET /admin/users`, `PATCH /admin/users/:id/status`, `DELETE /admin/users/:id`, `GET /admin/audit-log` |

### Idempotency

All `POST`, `PATCH`, and `DELETE` requests must include:
```
Idempotency-Key: <uuid>
```
The frontend Axios client generates this automatically.

---

## Running Tests

```bash
# Integration tests (requires Docker for Testcontainers)
cd backend
./mvnw test -pl scriptcast-api

# Frontend unit tests
cd frontend
npm run test
```

---

## Flyway Migrations

| Version | Description |
|---|---|
| `V1__initial_schema.sql` | All core tables (users, scripts, roles, applications, auditions, feedback, notifications, audit_log) |
| `V2__search_and_taxonomy.sql` | `pg_trgm` extension, GIN indexes for role search, skill taxonomy seed data |

---

## Key Design Decisions

- **Soft delete** — all entities use `deleted_at`; `@SQLRestriction("deleted_at IS NULL")` is applied at the JPA level
- **Optimistic locking** — `@Version` on `Script`, `Role`, and `Application` prevents lost updates
- **SERIALIZABLE transactions** — audition slot assignment uses `SERIALIZABLE` isolation to prevent double-booking
- **JWT rotation** — refresh tokens are hashed in DB and rotated on every use; access tokens expire in 15 minutes
- **Domain events** — all status changes publish a domain event via `ApplicationEventPublisher`; `@TransactionalEventListener(AFTER_COMMIT)` ensures notifications are sent only after successful commits
- **Idempotency** — `IdempotencyFilter` caches 2xx responses in Redis (24h TTL) for duplicate mutation requests
