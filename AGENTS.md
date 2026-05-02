# AGENTS.md — ScriptCast by Antigravity
## AI Agent Instructions for Full-Stack Implementation

**Project:** ScriptCast  
**Client:** Antigravity  
**Stack:** Java 17+ (Spring Boot) · JavaScript (React SPA)  
**Version:** 1.0

---

## Table of Contents

1. [Project Context](#1-project-context)
2. [Repository Structure](#2-repository-structure)
3. [Backend Agent — Java / Spring Boot](#3-backend-agent--java--spring-boot)
4. [Frontend Agent — JavaScript / React](#4-frontend-agent--javascript--react)
5. [Domain Model & Entity Rules](#5-domain-model--entity-rules)
6. [Module-by-Module Implementation Guide](#6-module-by-module-implementation-guide)
7. [API Contract Rules](#7-api-contract-rules)
8. [Security Agent — Spring Security & JWT](#8-security-agent--spring-security--jwt)
9. [Real-Time Agent — WebSocket Layer](#9-real-time-agent--websocket-layer)
10. [Notification Agent](#10-notification-agent)
11. [Search Agent](#11-search-agent)
12. [Testing Agent](#12-testing-agent)
13. [Cross-Cutting Concerns](#13-cross-cutting-concerns)
14. [State Machine Enforcement](#14-state-machine-enforcement)
15. [Phased Delivery Checklist](#15-phased-delivery-checklist)

---

## 1. Project Context

ScriptCast is a **Script Writing & Casting Coordination Platform** that digitises and streamlines the creative production workflow — from script authoring through final casting decisions.

### User Roles (RBAC)
Every agent must be aware of these roles at all times:

| Role | Constant | Key Capability |
|---|---|---|
| `ACTOR` | `Role.ACTOR` | Browse roles, submit applications, manage profile |
| `WRITER` | `Role.WRITER` | Create and version scripts, invite collaborators |
| `DIRECTOR` | `Role.DIRECTOR` | Define roles against scripts, make casting decisions |
| `CASTING_COORDINATOR` | `Role.CASTING_COORDINATOR` | Manage shortlisting, scheduling, slot logistics |
| `ADMIN` | `Role.ADMIN` | Full platform governance, audit, user management |
| `PRODUCER` | `Role.PRODUCER` | Cross-production oversight (Antigravity extension) |

### Golden Rules for All Agents

1. **Never expose another user's private data across roles.** RBAC is enforced at the SERVICE layer, not the controller alone.
2. **Every write operation that changes status must emit a domain event** to the internal event bus.
3. **Idempotency keys** are required on all state-mutation endpoints.
4. **Optimistic locking** (`@Version`) is mandatory on `Script`, `Role`, and `Application` entities.
5. **Audit log** every `CREATE`, `UPDATE`, `DELETE` — log the actor (userId), entity type, entity id, before/after state, and timestamp.
6. **Never hard-delete.** Use soft-delete with `deletedAt` timestamp and filter in all repository queries.

---

## 2. Repository Structure

```
scriptcast/
├── backend/                          # Spring Boot multi-module Maven project
│   ├── pom.xml                       # Parent POM
│   ├── scriptcast-api/               # REST layer + controllers
│   │   └── src/main/java/com/antigravity/scriptcast/
│   │       ├── auth/
│   │       ├── script/
│   │       ├── role/
│   │       ├── actor/
│   │       ├── application/
│   │       ├── audition/
│   │       ├── feedback/
│   │       ├── notification/
│   │       ├── search/
│   │       ├── admin/
│   │       └── shared/
│   ├── scriptcast-domain/            # Entities, enums, domain events
│   ├── scriptcast-service/           # Business logic layer
│   ├── scriptcast-persistence/       # JPA repositories, DB migrations
│   └── scriptcast-notification/      # Async notification consumer
│
├── frontend/                         # React SPA
│   ├── src/
│   │   ├── api/                      # Axios clients per module
│   │   ├── components/               # Shared UI components
│   │   ├── features/                 # Feature-based modules (auth, scripts, roles…)
│   │   ├── hooks/                    # Custom React hooks
│   │   ├── store/                    # Redux Toolkit or Zustand slices
│   │   ├── websocket/                # WebSocket client + event handlers
│   │   └── utils/
│   └── public/
│
└── docs/
    └── architecture.md
```

---

## 3. Backend Agent — Java / Spring Boot

### 3.1 Tech Stack & Versions

| Layer | Technology |
|---|---|
| Language | Java 17 (use records, sealed classes, text blocks where appropriate) |
| Framework | Spring Boot 3.x |
| REST | Spring MVC (`@RestController`) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL (primary) |
| Cache | Redis (Spring Cache + `@Cacheable`) |
| Message Queue | RabbitMQ (Spring AMQP) or Spring Events for internal bus |
| Security | Spring Security 6 + JWT (JJWT library) |
| Build | Maven (multi-module) |
| Testing | JUnit 5 + Mockito + Spring Boot Test |
| Migration | Flyway |

### 3.2 Package Naming Convention

```
com.antigravity.scriptcast.<module>.<layer>
```

Example:
```
com.antigravity.scriptcast.application.controller.ApplicationController
com.antigravity.scriptcast.application.service.ApplicationService
com.antigravity.scriptcast.application.repository.ApplicationRepository
com.antigravity.scriptcast.application.domain.Application
com.antigravity.scriptcast.application.dto.ApplicationCreateRequest
com.antigravity.scriptcast.application.dto.ApplicationResponse
com.antigravity.scriptcast.application.event.ApplicationSubmittedEvent
```

### 3.3 Layered Architecture Rules

```
Controller  →  Service  →  Repository
                │
                ├── Emits Domain Events (ApplicationEventPublisher)
                ├── Writes Audit Log (AuditService)
                └── Checks Permissions (SecurityContext + @PreAuthorize)
```

- **Controllers** handle HTTP only: parse request, validate with `@Valid`, call service, return `ResponseEntity`.
- **Services** contain all business logic. Never put business logic in controllers or repositories.
- **Repositories** extend `JpaRepository<T, UUID>`. No custom SQL unless named query is insufficient.
- **DTOs** are Java records. Never return JPA entities directly from controllers.

### 3.4 Standard Response Envelope

All API responses must use this envelope:

```java
public record ApiResponse<T>(
    T data,
    ApiMeta meta,
    List<ApiError> errors
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null, List.of());
    }

    public static <T> ApiResponse<T> success(T data, ApiMeta meta) {
        return new ApiResponse<>(data, meta, List.of());
    }

    public static <T> ApiResponse<T> error(List<ApiError> errors) {
        return new ApiResponse<>(null, null, errors);
    }
}

public record ApiMeta(int page, int size, long total, String nextCursor) {}
public record ApiError(String code, String message, String field) {}
```

### 3.5 Exception Handling

Create a global handler using `@RestControllerAdvice`:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(404)
            .body(ApiResponse.error(List.of(new ApiError("NOT_FOUND", ex.getMessage(), null))));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(403)
            .body(ApiResponse.error(List.of(new ApiError("FORBIDDEN", ex.getMessage(), null))));
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidState(InvalidStateTransitionException ex) {
        return ResponseEntity.status(422)
            .body(ApiResponse.error(List.of(new ApiError("INVALID_STATE_TRANSITION", ex.getMessage(), null))));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(OptimisticLockingFailureException ex) {
        return ResponseEntity.status(409)
            .body(ApiResponse.error(List.of(new ApiError("CONFLICT", "Resource was modified by another user.", null))));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiError> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> new ApiError("VALIDATION_ERROR", fe.getDefaultMessage(), fe.getField()))
            .toList();
        return ResponseEntity.status(400).body(ApiResponse.error(errors));
    }
}
```

### 3.6 Concurrency & Transaction Management

- Use `@Transactional` on service methods that perform multi-step writes.
- Use `@Transactional(readOnly = true)` on all read-only service methods.
- Use `@Version Long version` on `Script`, `Role`, and `Application` entities.
- Audition slot assignment must run inside a `SERIALIZABLE` transaction to prevent double-booking.
- Domain events must be published **after** the transaction commits — use `@TransactionalEventListener(phase = AFTER_COMMIT)`.

### 3.7 Idempotency

```java
@PostMapping
public ResponseEntity<ApiResponse<ApplicationResponse>> apply(
    @RequestHeader("Idempotency-Key") String idempotencyKey,
    @RequestBody @Valid ApplicationCreateRequest request,
    @AuthenticationPrincipal UserPrincipal principal
) {
    // Check cache for idempotencyKey before processing
}
```

Store idempotency key → response in Redis with a 24-hour TTL.

### 3.8 Soft Delete Pattern

```java
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    private Instant deletedAt;

    @Version
    private Long version;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
```

Add `@Where(clause = "deleted_at IS NULL")` on entities where soft-delete applies.

---

## 4. Frontend Agent — JavaScript / React

### 4.1 Tech Stack

| Layer | Technology |
|---|---|
| Framework | React 18+ |
| State Management | Redux Toolkit (global) + React Query (server state) |
| Routing | React Router v6 |
| HTTP Client | Axios (per-module instances) |
| WebSocket | `@stomp/stompjs` (SockJS fallback) |
| UI Library | Tailwind CSS + shadcn/ui components |
| Forms | React Hook Form + Zod validation |
| Rich Text Editor | Tiptap (for script editing) |
| Build | Vite |
| Testing | Vitest + React Testing Library |

### 4.2 Feature Module Structure

Each feature follows this structure:

```
features/
└── applications/
    ├── api.js            # Axios calls — no business logic
    ├── slice.js          # Redux Toolkit slice (if global state needed)
    ├── hooks.js          # useApplications(), useApplyToRole(), etc.
    ├── components/
    │   ├── ApplicationCard.jsx
    │   ├── ApplicationList.jsx
    │   └── ApplyModal.jsx
    └── pages/
        ├── ApplicationsPage.jsx
        └── ApplicationDetailPage.jsx
```

### 4.3 API Client Pattern

```javascript
// api/scriptClient.js
import axios from 'axios';
import { getAuthToken } from '../auth/tokenStore';

const scriptClient = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
});

scriptClient.interceptors.request.use((config) => {
  const token = getAuthToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  // Attach Idempotency-Key for mutating requests
  if (['post', 'patch', 'delete'].includes(config.method)) {
    config.headers['Idempotency-Key'] = crypto.randomUUID();
  }
  return config;
});

scriptClient.interceptors.response.use(
  (res) => res.data.data,   // Unwrap envelope
  (err) => Promise.reject(err.response?.data?.errors ?? err)
);

export default scriptClient;
```

### 4.4 Role-Based UI Guards

```jsx
// components/ProtectedRoute.jsx
export function ProtectedRoute({ allowedRoles, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" />;
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/unauthorized" />;
  }
  return children;
}

// Usage:
<ProtectedRoute allowedRoles={['DIRECTOR', 'CASTING_COORDINATOR']}>
  <AuditionsPage />
</ProtectedRoute>
```

**Important:** UI guards are for UX only. The backend ALWAYS enforces RBAC independently.

### 4.5 Application Status Lifecycle Display

Map backend status enums to UI-friendly labels and badge colours:

```javascript
export const APPLICATION_STATUS_META = {
  SUBMITTED:            { label: 'Applied',             color: 'blue' },
  UNDER_REVIEW:         { label: 'Under Review',        color: 'yellow' },
  SHORTLISTED:          { label: 'Shortlisted',         color: 'purple' },
  REJECTED:             { label: 'Not Progressed',      color: 'red' },
  AUDITION_SCHEDULED:   { label: 'Audition Scheduled',  color: 'indigo' },
  AUDITION_ATTENDED:    { label: 'Audition Attended',   color: 'cyan' },
  SELECTED:             { label: 'Selected ✓',          color: 'green' },
  NOT_SELECTED:         { label: 'Not Selected',        color: 'gray' },
  WITHDRAWN:            { label: 'Withdrawn',           color: 'gray' },
};
```

---

## 5. Domain Model & Entity Rules

### 5.1 Core Entities

Every agent working on persistence must implement these entities exactly as specified.

#### `User`
```java
@Entity @Table(name = "users")
public class User extends BaseEntity {
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) private UserRole role;
    @Enumerated(EnumType.STRING) private AccountStatus status;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = LAZY)
    private ActorProfile actorProfile;
}
```

#### `Script`
```java
@Entity @Table(name = "scripts")
public class Script extends BaseEntity {
    private String title;
    @Lob private String content;
    @ManyToOne(fetch = LAZY) private User author;
    @Enumerated(EnumType.STRING) private ScriptStatus status;
    @ElementCollection private Set<String> tags;
    @OneToMany(mappedBy = "script", cascade = ALL) private List<ScriptVersion> versions;
    private Integer currentVersionNumber;
    // @Version inherited from BaseEntity
}
```

#### `ScriptVersion` (immutable — never update, only insert)
```java
@Entity @Table(name = "script_versions")
public class ScriptVersion {
    @Id @GeneratedValue(strategy = UUID) private UUID id;
    @ManyToOne(fetch = LAZY) private Script script;
    private Integer versionNumber;
    @Lob private String contentSnapshot;   // Full snapshot
    @Lob private String contentDelta;      // Diff from previous version
    @ManyToOne(fetch = LAZY) private User createdBy;
    private Instant createdAt;
}
```

#### `Role`
```java
@Entity @Table(name = "roles")
public class Role extends BaseEntity {
    @ManyToOne(fetch = LAZY) private Script script;
    private String roleName;
    @Lob private String description;
    @Embedded private RoleRequirements requirements;
    @Enumerated(EnumType.STRING) private RoleVisibility visibility;
    @Enumerated(EnumType.STRING) private RoleStatus status;
}

@Embeddable
public record RoleRequirements(
    Integer ageMin, Integer ageMax,
    String genderSpecification,
    @ElementCollection Set<String> requiredSkills,
    Integer sceneCount,
    String characterNotes
) {}
```

#### `Application`
```java
@Entity @Table(name = "applications")
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"actor_id", "role_id"}))
public class Application extends BaseEntity {
    @ManyToOne(fetch = LAZY) private User actor;
    @ManyToOne(fetch = LAZY) private Role role;
    @Enumerated(EnumType.STRING) private ApplicationStatus status;
    @Lob private String coverNote;
    private Instant appliedAt;
    private boolean reopenFlag;   // Used in re-casting flow
    // @Version inherited from BaseEntity
}
```

#### `AuditionSlot`
```java
@Entity @Table(name = "audition_slots")
public class AuditionSlot extends BaseEntity {
    @ManyToOne(fetch = LAZY) private User coordinator;
    private LocalDate date;
    private LocalTime time;
    private Integer durationMinutes;
    private String location;
    private String virtualLink;
    private Integer maxActors;
    @Enumerated(EnumType.STRING) private SlotStatus status;
}
```

#### `Audition`
```java
@Entity @Table(name = "auditions")
public class Audition extends BaseEntity {
    @OneToOne(fetch = LAZY) private Application application;
    @ManyToOne(fetch = LAZY) private AuditionSlot slot;
    @Enumerated(EnumType.STRING) private AuditionStatus status;
    @Enumerated(EnumType.STRING) private AuditionResult result;  // PASS/FAIL/HOLD/CALLBACK
    @OneToOne(mappedBy = "audition", cascade = ALL) private Feedback feedback;
}
```

#### `Feedback`
```java
@Entity @Table(name = "feedback")
public class Feedback extends BaseEntity {
    @OneToOne(fetch = LAZY) private Audition audition;
    @Embedded private FeedbackRatings ratings;
    @Lob private String comments;
    @Lob private String directorRationale;
    @Enumerated(EnumType.STRING) private FeedbackStatus status;
    private boolean visibleToActor;
}

@Embeddable
public record FeedbackRatings(
    int performance, int physicalFit, int range,
    int directionResponsiveness, int overallImpression
) {}
```

#### `Notification`
```java
@Entity @Table(name = "notifications")
public class Notification extends BaseEntity {
    @ManyToOne(fetch = LAZY) private User recipient;
    @Enumerated(EnumType.STRING) private NotificationEventType eventType;
    @Type(JsonType.class) private Map<String, Object> payload;
    @Enumerated(EnumType.STRING) private NotificationStatus status;  // UNREAD/READ
    @Enumerated(EnumType.STRING) private DeliveryStatus emailStatus; // PENDING/SENT/FAILED
    private Instant sentAt;
}
```

### 5.2 Enums

Create these in `scriptcast-domain`:

```java
public enum UserRole { ACTOR, WRITER, DIRECTOR, CASTING_COORDINATOR, ADMIN, PRODUCER }
public enum AccountStatus { PENDING_VERIFICATION, ACTIVE, SUSPENDED, DEACTIVATED }
public enum ScriptStatus { DRAFT, UNDER_REVIEW, REVISED, PUBLISHED, ARCHIVED }
public enum RoleStatus { UNDEFINED, DEFINED, OPEN_FOR_APPLICATIONS, CLOSED, FILLED, CANCELLED }
public enum RoleVisibility { PUBLIC, INVITE_ONLY, INTERNAL }
public enum ApplicationStatus {
    SUBMITTED, UNDER_REVIEW, SHORTLISTED, REJECTED,
    AUDITION_SCHEDULED, AUDITION_ATTENDED, SELECTED, NOT_SELECTED, WITHDRAWN
}
public enum AuditionStatus { UNSCHEDULED, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW }
public enum AuditionResult { PASS, FAIL, HOLD, CALLBACK }
public enum FeedbackStatus { PENDING, DRAFT, SUBMITTED, VALIDATED, PUBLISHED, DISPUTED }
public enum NotificationEventType {
    APPLICATION_RECEIVED, APPLICATION_SHORTLISTED, APPLICATION_REJECTED,
    AUDITION_SCHEDULED, AUDITION_RESULT_RECORDED, ROLE_PUBLISHED, ROLE_FILLED,
    SCRIPT_UPDATED, FEEDBACK_PUBLISHED, USER_SUSPENDED
}
public enum DeliveryStatus { PENDING, SENT, FAILED }
```

---

## 6. Module-by-Module Implementation Guide

### 6.1 AUTH Module

**Agent task:** Implement `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `DELETE /api/v1/auth/session`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/password-reset`.

Rules:
- Registration must set `status = PENDING_VERIFICATION` and send email verification.
- Login must validate credentials, check `status = ACTIVE` before issuing JWT.
- Issue **two tokens**: access token (15 min TTL) + refresh token (7 days, stored in HttpOnly cookie).
- Refresh token rotation: invalidate old refresh token on use. Store refresh token hash in DB.
- All auth events must be written to `AuditLog` with `eventType = AUTH_*`.
- Password hashing: **BCrypt with strength 12** — use `PasswordEncoder` bean.
- Password reset uses a time-limited token (UUID, 1 hour TTL stored in Redis).

### 6.2 SCRIPT Module

**Agent task:** Implement full CRUD + version control + collaboration + export.

Rules:
- Every `PATCH /scripts/{id}` with content change MUST create a new `ScriptVersion` record.
  - Version number increments monotonically.
  - Compute and store a diff (use `java-diff-utils` library).
  - Update `script.currentVersionNumber` pointer.
- Optimistic lock: if client sends a stale `version` field, return HTTP 409.
- `ScriptVersion` records are **immutable** — never update, only insert.
- Revert = create a new version whose content is copied from the target version. Never delete versions.
- Collaborator permission levels: `READ`, `COMMENT`, `EDIT` — stored in `ScriptCollaborator` join table.
- Export to PDF: use iText or Flying Saucer library; render with screenplay formatting template.
- Script status transitions: `DRAFT → UNDER_REVIEW → PUBLISHED → ARCHIVED`. Reject invalid transitions with `InvalidStateTransitionException`.

### 6.3 ROLE Module

**Agent task:** Implement role CRUD + lifecycle + clone.

Rules:
- A role must always be linked to an existing, non-archived script owned by the requesting director.
- `POST /roles/{roleId}/clone` creates a new role with all fields copied except `status = DEFINED`.
- Role visibility `PUBLIC` triggers creation of a public casting page URL.
- When a role is `FILLED`: emit `ROLE_FILLED` event → auto-close all remaining `OPEN_FOR_APPLICATIONS` status applications for that role.
- When a role is `CANCELLED`: emit `ROLE_CANCELLED` event → bulk notify all applicants.

### 6.4 ACTOR PROFILE Module

**Agent task:** Implement profile CRUD + availability calendar + completeness score.

Rules:
- Profile completeness score must be recomputed on every profile update.

```java
public int computeCompletenessScore(ActorProfile profile) {
    int score = 0;
    if (profile.getHeadshotUrl() != null)          score += 20;
    if (hasText(profile.getBio()))                  score += 15;
    if (profile.getSkills().size() >= 2)            score += 15;
    if (!profile.getExperienceEntries().isEmpty())  score += 15;
    if (!profile.getPortfolioUrls().isEmpty())      score += 20;
    if (profile.hasAvailabilityFilledFor30Days())   score += 15;
    return score;
}
```

- Profiles with score ≥ 80 get `completeBadge = true` in the response.
- Availability blocks: stored as date ranges in `ActorAvailability` table with `type = AVAILABLE | BLACKOUT`.
- Media upload: backend issues a signed S3 pre-signed URL. Client uploads directly to S3. Client calls `POST /api/v1/actors/{id}/profile/confirm-upload` to register the asset reference.
- Skills must be validated against a controlled `SkillTaxonomy` table (no free-text skills — use taxonomy IDs).

### 6.5 APPLICATION Module

**Agent task:** Implement submission, status tracking, bulk operations.

Rules:
- **One application per actor per role** — enforced by unique constraint in DB AND service-layer check.
- Bulk shortlist: `POST /api/v1/applications/bulk-shortlist` accepts a list of `appId`s. Update all in one transaction. Emit one `APPLICATION_SHORTLISTED` event per application.
- Side-by-side comparison view: `GET /api/v1/roles/{roleId}/applications/compare?appIds=id1,id2,id3,id4` — max 4 IDs.
- When role is `FILLED`, auto-transition all remaining non-selected applications to `NOT_SELECTED` and emit notifications.
- Re-casting flow: when a `SELECTED` application is withdrawn post-selection, trigger `ReCastingFlowService`.

### 6.6 AUDITION Module

**Agent task:** Slot creation, actor assignment with conflict detection, result recording.

Rules:
- **Double-booking prevention**: when assigning an actor to a slot, query ALL slots where the actor is assigned and check for time overlap. This check must run in a `SERIALIZABLE` transaction.
- Actor confirmation endpoint: `PATCH /api/v1/auditions/{id}/confirm` — only the assigned actor can call this.
- Reschedule flow: `PATCH /api/v1/auditions/{id}/reschedule` — coordinator only. Emits `AUDITION_RESCHEDULED` event.
- Cancellation: `PATCH /api/v1/auditions/{id}/cancel` — updates slot and all assigned actors. Notifies actors.
- Availability-first scheduling (Antigravity extension): `GET /api/v1/audition-slots/suggest?roleId={id}` returns slots ranked by count of shortlisted actors available.

### 6.7 FEEDBACK Module

**Agent task:** Structured feedback form, lifecycle, actor visibility control.

Rules:
- Feedback can only be created by a coordinator for an audition in `COMPLETED` status.
- Ratings must be 1–10 per dimension. Reject if any dimension is out of range.
- `visibleToActor` defaults to `false` — coordinator explicitly publishes.
- Actor can only read feedback in `PUBLISHED` state via `GET /api/v1/auditions/{id}/feedback/my`.
- Disputed feedback must be escalated to Admin — emit `FEEDBACK_DISPUTED` event.
- Director rationale note is stored separately and is **never** visible to actors.

### 6.8 ADMIN Module

**Agent task:** User management, audit log viewer, system health dashboard.

Rules:
- All endpoints under `/api/v1/admin/**` require `ADMIN` role — enforce with `@PreAuthorize("hasRole('ADMIN')")`.
- Audit log must be **append-only** — no updates or deletes on the `audit_log` table.
- System health endpoint returns these real-time counts (cache for 30 seconds):
  - Active users (logged in within last 24 hours)
  - Open roles count
  - Pending applications count
  - Scheduled auditions count (upcoming 7 days)
- GDPR data export: `POST /api/v1/admin/users/{userId}/gdpr-export` — generates a ZIP file with all user data and returns a signed download URL.

---

## 7. API Contract Rules

All agents implementing controllers must follow these rules without exception.

### 7.1 URL Conventions

```
GET    /api/v1/{resource}                 → list (paginated)
POST   /api/v1/{resource}                 → create
GET    /api/v1/{resource}/{id}            → single item
PATCH  /api/v1/{resource}/{id}            → partial update
DELETE /api/v1/{resource}/{id}            → soft delete
POST   /api/v1/{resource}/{id}/{action}   → lifecycle transition
POST   /api/v1/{resource}/bulk-{action}   → bulk operation
```

### 7.2 Pagination

Use cursor-based pagination on all list endpoints:

```java
public record PageRequest(
    @Min(1) @Max(100) int size,
    String cursor   // Base64-encoded sort value of last item
) {}

public record PageResponse<T>(
    List<T> items,
    String nextCursor,
    boolean hasMore,
    long total
) {}
```

### 7.3 Versioned Paths

All paths start with `/api/v1/`. When breaking changes are needed, introduce `/api/v2/` for affected endpoints only.

### 7.4 HTTP Status Codes

| Situation | Status |
|---|---|
| Successful read | 200 |
| Successful create | 201 |
| No content (delete) | 204 |
| Validation failed | 400 |
| Unauthenticated | 401 |
| Forbidden (wrong role) | 403 |
| Resource not found | 404 |
| Conflict (optimistic lock / duplicate) | 409 |
| Unprocessable (invalid state transition) | 422 |
| Internal error | 500 |

---

## 8. Security Agent — Spring Security & JWT

### 8.1 Filter Chain Configuration

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(GET, "/api/v1/roles").permitAll()         // Public listing
                .requestMatchers("/api/v1/public/**").permitAll()          // Public casting pages
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
```

### 8.2 JWT Claims

```java
// Claims to include in access token:
{
  "sub": "user-uuid",
  "email": "user@example.com",
  "role": "ACTOR",
  "iat": 1714000000,
  "exp": 1714000900    // 15 minutes
}
```

### 8.3 Method-Level Security

Use `@PreAuthorize` for fine-grained access:

```java
@PreAuthorize("hasRole('DIRECTOR') and @scriptSecurity.isOwner(#scriptId, authentication)")
public ScriptResponse updateScript(UUID scriptId, ScriptUpdateRequest request) { ... }

@PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
public Page<ApplicationResponse> getApplicationsForRole(UUID roleId, PageRequest page) { ... }
```

Create `@Component` beans like `ScriptSecurity`, `ApplicationSecurity` for ownership checks.

### 8.4 Actor Data Isolation

- Actors can ONLY see their own applications, auditions, and feedback.
- All repository queries for actor-owned data must include `WHERE actor_id = :currentUserId`.
- Never accept `actorId` as a user-supplied parameter on endpoints meant for the authenticated actor — derive from `SecurityContext`.

---

## 9. Real-Time Agent — WebSocket Layer

### 9.1 Backend (Spring WebSocket + STOMP)

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }
}
```

Send to a specific user after any status-changing event:

```java
@Service
public class RealtimePushService {

    private final SimpMessagingTemplate messagingTemplate;

    public void pushNotification(UUID userId, NotificationPayload payload) {
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/notifications",
            payload
        );
    }
}
```

### 9.2 Frontend (STOMP Client)

```javascript
// websocket/client.js
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

let stompClient = null;

export function connectWebSocket(token, onNotification) {
  stompClient = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    connectHeaders: { Authorization: `Bearer ${token}` },
    onConnect: () => {
      stompClient.subscribe('/user/queue/notifications', (frame) => {
        onNotification(JSON.parse(frame.body));
      });
    },
    reconnectDelay: 5000,
  });
  stompClient.activate();
}

export function disconnectWebSocket() {
  stompClient?.deactivate();
}
```

### 9.3 Events Pushed in Real Time

| Event | Frontend Handler |
|---|---|
| New notification | Update notification bell count, show toast |
| Application status changed | Refresh actor's application card |
| Audition slot assigned | Update actor's dashboard |
| Script updated (collaborator) | Show "Reload for latest version" banner |
| Role filled | Update director/coordinator role card to FILLED |

---

## 10. Notification Agent

### 10.1 Event Bus (Internal)

Use Spring's `ApplicationEventPublisher` for internal synchronous events + RabbitMQ for async fan-out to the notification service.

```java
// Publishing a domain event (in service layer, after commit):
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void onApplicationSubmitted(ApplicationSubmittedEvent event) {
    notificationQueuePublisher.publish(
        NotificationMessage.builder()
            .eventType(APPLICATION_RECEIVED)
            .payload(Map.of(
                "actorId", event.actorId(),
                "roleId", event.roleId(),
                "roleName", event.roleName()
            ))
            .build()
    );
}
```

### 10.2 Recipient Resolution

```java
public List<UUID> resolveRecipients(NotificationEventType eventType, Map<String, Object> payload) {
    return switch (eventType) {
        case APPLICATION_RECEIVED -> List.of(
            (UUID) payload.get("actorId"),
            resolveCoordinatorForRole((UUID) payload.get("roleId"))
        );
        case APPLICATION_SHORTLISTED, APPLICATION_REJECTED ->
            List.of((UUID) payload.get("actorId"));
        case ROLE_FILLED -> resolveDirectorAndCoordinatorForRole((UUID) payload.get("roleId"));
        // ... etc per notification matrix in architecture doc
    };
}
```

### 10.3 Email Retry Policy

Implement with `@Retryable` or a dead-letter queue:
- Attempt 1: immediate
- Attempt 2: 5-minute delay
- Attempt 3: 30-minute delay
- After 3 failures: mark `emailStatus = FAILED`, surface in admin dashboard

### 10.4 User Preferences

Before dispatching any notification, check `NotificationPreference` table:

```java
if (!preferenceService.isEnabled(userId, eventType)) {
    return; // User has opted out
}
// Note: CRITICAL_ALERT type events bypass preference check
```

---

## 11. Search Agent

### 11.1 Search Technology

Use **Elasticsearch** (via `spring-data-elasticsearch`) or **PostgreSQL full-text search** (acceptable for v1 at scale ≤ 100k users).

For v1, use PostgreSQL with `tsvector` / `tsquery` + GIN index. Plan Elasticsearch migration path for v2.

### 11.2 Index Documents

```java
// Actor Search Index (denormalised view)
public record ActorSearchDocument(
    UUID actorId, String name, List<String> skills,
    Integer age, String location, ExperienceLevel experienceLevel,
    int completenessScore, boolean available
) {}

// Role Search Index
public record RoleSearchDocument(
    UUID roleId, String roleName, String description,
    Map<String, Object> requirements, String productionTitle,
    RoleStatus status, Instant postedAt
) {}
```

### 11.3 Async Indexer

```java
@EventListener
@Async
public void onActorProfileUpdated(ActorProfileUpdatedEvent event) {
    ActorSearchDocument doc = indexMapper.toDocument(event.profile());
    searchIndexRepository.save(doc);  // Decoupled from write path
}
```

### 11.4 Saved Search Subscriptions

When a new role is indexed with `status = OPEN_FOR_APPLICATIONS`, query all `SavedSearch` records and emit notifications to actors whose saved search matches the new role.

---

## 12. Testing Agent

### 12.1 Testing Pyramid

| Layer | Framework | Coverage Target |
|---|---|---|
| Unit (services) | JUnit 5 + Mockito | 80% line coverage |
| Integration (API) | `@SpringBootTest` + MockMvc | All endpoints tested |
| Repository | `@DataJpaTest` + Testcontainers PostgreSQL | All custom queries |
| Frontend unit | Vitest + React Testing Library | Core components |
| E2E (optional) | Playwright | Critical happy paths |

### 12.2 Service Layer Test Pattern

```java
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock ApplicationRepository applicationRepository;
    @Mock RoleRepository roleRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks ApplicationService applicationService;

    @Test
    void shouldRejectDuplicateApplication() {
        // Given
        UUID actorId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        when(applicationRepository.existsByActorIdAndRoleId(actorId, roleId))
            .thenReturn(true);

        // When / Then
        assertThrows(DuplicateApplicationException.class,
            () -> applicationService.apply(actorId, roleId, mock(ApplicationCreateRequest.class)));

        verify(eventPublisher, never()).publishEvent(any());
    }
}
```

### 12.3 Controller Integration Test Pattern

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc
class ApplicationControllerIntegrationTest {

    @Autowired MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "ACTOR")
    void shouldReturn409WhenDuplicateApplication() throws Exception {
        mockMvc.perform(post("/api/v1/roles/{roleId}/applications", roleId)
            .header("Idempotency-Key", UUID.randomUUID())
            .contentType(APPLICATION_JSON)
            .content("""{ "coverNote": "Hello" }"""))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value("DUPLICATE_APPLICATION"));
    }
}
```

### 12.4 State Machine Tests

Every status transition must have a test for:
1. Valid transition — succeeds.
2. Invalid transition — throws `InvalidStateTransitionException`.

```java
@Test
void shouldThrowWhenTransitioningFilledRoleToOpen() {
    Role role = buildRole(RoleStatus.FILLED);
    assertThrows(InvalidStateTransitionException.class,
        () -> roleService.transitionStatus(role, RoleStatus.OPEN_FOR_APPLICATIONS));
}
```

---

## 13. Cross-Cutting Concerns

### 13.1 Audit Logging

Every create/update/delete must call `AuditService`:

```java
@Service
public class AuditService {
    public void log(UUID actorId, String entityType, UUID entityId,
                    AuditAction action, Object before, Object after) {
        AuditLog entry = AuditLog.builder()
            .actorId(actorId)
            .entityType(entityType)
            .entityId(entityId.toString())
            .action(action)
            .before(toJson(before))
            .after(toJson(after))
            .timestamp(Instant.now())
            .build();
        auditLogRepository.save(entry);
    }
}
```

Audit log table is **append-only** — no `@Version`, no soft-delete, no update operations.

### 13.2 Datetime Handling

- All datetimes stored in DB as UTC (`Instant` in Java, `TIMESTAMP WITH TIME ZONE` in PostgreSQL).
- Frontend receives ISO-8601 UTC strings; converts to user's local timezone in UI layer.
- Availability calendar dates stored as `LocalDate` (date-only, no timezone) in DB.

### 13.3 File Storage

Implement `StorageService` interface:

```java
public interface StorageService {
    PresignedUploadUrl generateUploadUrl(String path, String contentType, Duration ttl);
    PresignedDownloadUrl generateDownloadUrl(String path, Duration ttl);
    void delete(String path);
    boolean exists(String path);
}
```

Storage paths follow the architecture spec:
```
/productions/{productionId}/scripts/{scriptId}/{versionId}.content
/actors/{actorId}/headshots/{filename}
/actors/{actorId}/portfolio/{filename}
/exports/{userId}/{exportId}.pdf
```

### 13.4 Feature Flags

```java
@Service
public class FeatureFlagService {
    // Check platform config table
    public boolean isEnabled(String flagKey) {
        return platformConfigRepository.findByKey(flagKey)
            .map(c -> Boolean.parseBoolean(c.getValue()))
            .orElse(false);
    }
}
```

Wrap Antigravity extension features behind flags: `PRODUCER_DASHBOARD`, `PUBLIC_CASTING_PAGES`, `AI_DATA_COLLECTION`.

### 13.5 GDPR / Data Privacy

- `ActorProfile` contains PII — never log PII fields to application logs.
- Right to erasure: `POST /api/v1/users/{id}/request-deletion` — anonymises user record (null out name, email, replace with UUID placeholder) and soft-deletes all personal data after a 30-day cooling-off period.
- Data portability: GDPR export generates a structured JSON + PDF of all user data.

---

## 14. State Machine Enforcement

Create a `StateMachineValidator` utility that codifies all valid transitions. Agents must use this validator; never write ad-hoc `if` checks for status transitions.

```java
public class StateMachineValidator {

    private static final Map<Enum<?>, Set<Enum<?>>> VALID_TRANSITIONS = Map.of(
        ScriptStatus.DRAFT,          Set.of(ScriptStatus.UNDER_REVIEW),
        ScriptStatus.UNDER_REVIEW,   Set.of(ScriptStatus.PUBLISHED, ScriptStatus.REVISED),
        ScriptStatus.REVISED,        Set.of(ScriptStatus.UNDER_REVIEW),
        ScriptStatus.PUBLISHED,      Set.of(ScriptStatus.ARCHIVED),
        // Application transitions:
        ApplicationStatus.SUBMITTED,          Set.of(UNDER_REVIEW, WITHDRAWN),
        ApplicationStatus.UNDER_REVIEW,       Set.of(SHORTLISTED, REJECTED),
        ApplicationStatus.SHORTLISTED,        Set.of(AUDITION_SCHEDULED),
        ApplicationStatus.AUDITION_SCHEDULED, Set.of(AUDITION_ATTENDED),
        ApplicationStatus.AUDITION_ATTENDED,  Set.of(SELECTED, NOT_SELECTED)
        // ... etc for all status enums
    );

    public static <T extends Enum<T>> void assertValidTransition(T from, T to) {
        Set<Enum<?>> valid = VALID_TRANSITIONS.getOrDefault(from, Set.of());
        if (!valid.contains(to)) {
            throw new InvalidStateTransitionException(
                String.format("Cannot transition from %s to %s", from, to));
        }
    }
}
```

---

## 15. Phased Delivery Checklist

Agents must only implement features within the active phase. Do not build ahead.

### ✅ Phase 1 — Foundation (Weeks 1–6)
- [ ] User registration and JWT authentication (all 6 roles)
- [ ] Email verification flow
- [ ] Script create, upload, version control (SCR-01, SCR-02, SCR-04)
- [ ] Role definition and publish (ROLE-01, ROLE-02, ROLE-03)
- [ ] Basic actor profile creation (ACT-01, ACT-02)
- [ ] Public role listing with filters (APP-01)
- [ ] Flyway migrations for all Phase 1 tables
- [ ] Unit tests for all Phase 1 services

### ✅ Phase 2 — Core Workflow (Weeks 7–12)
- [ ] Application submission and status tracking (APP-02, APP-03, APP-04)
- [ ] Bulk shortlist / reject (APPLICATION bulk endpoints)
- [ ] Audition slot creation and assignment with conflict detection
- [ ] Audition result recording
- [ ] Email notification delivery (all Phase 1–2 events)
- [ ] Idempotency key handling on all mutation endpoints

### ✅ Phase 3 — Collaboration & Visibility (Weeks 13–16)
- [ ] Script collaboration (comments, co-editor invitations) (SCR-03, SCR-06)
- [ ] WebSocket real-time notifications
- [ ] Structured feedback module with visibility control
- [ ] Admin dashboard and audit log viewer
- [ ] Search with faceted filters and saved searches (SRCH-01 through SRCH-04)
- [ ] In-app notification centre (NOTIF-01, NOTIF-02, NOTIF-03)

### ✅ Phase 4 — Antigravity Extensions (Weeks 17–22)
- [ ] Producer role + multi-production dashboard (feature flag: `PRODUCER_DASHBOARD`)
- [ ] Public casting call pages (feature flag: `PUBLIC_CASTING_PAGES`)
- [ ] Availability-first scheduling suggestion endpoint
- [ ] Inline script annotation with role tagging (SCR-06 extended)
- [ ] Role re-casting flow (ReCastingFlowService)
- [ ] Audit & compliance export (ADM-05 extended)

### ✅ Phase 5 — Scale & Optimisation (Weeks 23–26)
- [ ] Search performance: GIN index tuning, query explain analysis
- [ ] Cache layer: Redis `@Cacheable` on hot read paths (role listings, actor profiles)
- [ ] Load test suite (Gatling or k6): validate 100k concurrent user target
- [ ] GDPR: right to erasure, data portability endpoints
- [ ] WCAG 2.1 AA: accessibility audit on all frontend views
- [ ] AI data collection hooks: record `director_decision` events per role ↔ actor pair

---

*This AGENTS.md is the authoritative implementation guide for all AI agents working on ScriptCast.*  
*Any deviation from the rules in this document must be documented as a technical decision with rationale.*  
*Prepared for Antigravity — ScriptCast v1.0*
