# Script Writing & Casting Coordination Platform
## Architecture & Product Requirements Document

**Project:** ScriptCast  
**Client:** Antigravity  
**Version:** 1.0  
**Date:** April 2026

---

## Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Product Requirements Document (PRD)](#2-product-requirements-document)
   - 2.1 [Vision & Goals](#21-vision--goals)
   - 2.2 [User Personas](#22-user-personas)
   - 2.3 [Feature Inventory](#23-feature-inventory)
   - 2.4 [User Stories](#24-user-stories)
   - 2.5 [Non-Functional Requirements](#25-non-functional-requirements)
   - 2.6 [Out of Scope (v1)](#26-out-of-scope-v1)
3. [System Architecture](#3-system-architecture)
   - 3.1 [High-Level Overview](#31-high-level-overview)
   - 3.2 [Domain Model](#32-domain-model)
   - 3.3 [Module Breakdown](#33-module-breakdown)
   - 3.4 [Data Flow](#34-data-flow)
   - 3.5 [API Design Principles](#35-api-design-principles)
   - 3.6 [Real-Time Layer](#36-real-time-layer)
   - 3.7 [Access Control Model](#37-access-control-model)
   - 3.8 [Notification Architecture](#38-notification-architecture)
   - 3.9 [Search Architecture](#39-search-architecture)
   - 3.10 [File & Media Handling](#310-file--media-handling)
4. [Additional Features (Antigravity Extensions)](#4-additional-features-antigravity-extensions)
5. [Milestones & Phased Delivery](#5-milestones--phased-delivery)
6. [Risk Register](#6-risk-register)
7. [Glossary](#7-glossary)

---

## 1. Executive Summary

The **Script Writing & Casting Coordination Platform (ScriptCast)** is a centralized, web-based system that digitizes and streamlines the end-to-end creative production workflow — from script authoring through final casting decisions. It replaces ad-hoc communication across emails, spreadsheets, and messaging apps with a single source of truth that all stakeholders — writers, directors, actors, casting coordinators, and administrators — operate from in real time.

The platform is designed to be modular and scalable, suitable for small independent productions as well as large multi-project studios. Antigravity's deployment can operate as a SaaS offering or be self-hosted per client studio.

---

## 2. Product Requirements Document

### 2.1 Vision & Goals

**Vision:** Make the casting ecosystem as structured, transparent, and efficient as modern software development pipelines — where every role, revision, and decision is tracked, versioned, and auditable.

**Primary Goals:**

| # | Goal | Success Metric |
|---|------|---------------|
| G1 | Eliminate version conflicts in script management | Zero duplicate script versions in circulation |
| G2 | Centralize all actor applications per production | 100% of applications submitted through platform |
| G3 | Reduce casting decision time | Decision cycle time reduced by ≥ 40% vs. baseline |
| G4 | Provide real-time visibility into audition progress | All stakeholders see live status without manual updates |
| G5 | Improve talent discovery through structured filtering | Casting teams can find candidates in < 2 minutes |

---

### 2.2 User Personas

#### Persona 1 — The Writer
- Creates and iterates on scripts; needs version history and the ability to share with directors without losing control of the master copy.
- Pain point: Scripts get forwarded, edited locally, and returned — creating conflicts.

#### Persona 2 — The Director
- Defines roles against scripts and makes final casting calls; needs a clear view of each role's applicant pool and audition outcomes.
- Pain point: Applicant information is scattered; comparing candidates requires manual collation.

#### Persona 3 — The Actor
- Searches for open roles matching their profile, applies, and tracks the status of their applications.
- Pain point: No feedback loop — actors rarely know where they stand.

#### Persona 4 — The Casting Coordinator
- Manages the administrative flow between actors and directors — shortlisting, scheduling, communicating outcomes.
- Pain point: Scheduling auditions across multiple actors and time slots is manual and error-prone.

#### Persona 5 — The Administrator
- Manages user accounts, monitors platform health, enforces policy, and generates reports.
- Pain point: No audit trail or system-wide visibility into what actions have been taken.

#### Persona 6 — The Producer *(Antigravity Extension)*
- Oversees multiple productions simultaneously; needs a cross-production dashboard showing budget allocation of roles, overall casting progress, and timeline risk.
- Pain point: Requires status updates from multiple directors with no aggregated view.

---

### 2.3 Feature Inventory

#### Core Modules

**AUTH — Authentication & Identity**
- AUTH-01: Role-based registration (Actor / Writer / Director / Casting Coordinator / Admin)
- AUTH-02: Secure login with session management
- AUTH-03: Password reset and account recovery
- AUTH-04: Role upgrade/downgrade by Admin
- AUTH-05: Audit log of all auth events

**SCRIPT — Script Management**
- SCR-01: Create and edit scripts in a rich-text editor with formatting support for screenplay conventions (scene headings, action, dialogue, transitions)
- SCR-02: Version control — every save creates a numbered revision with diff comparison
- SCR-03: Script sharing with read/comment/edit permission levels
- SCR-04: Script status lifecycle: Draft → Under Review → Published → Archived
- SCR-05: Export to standard screenplay formats (PDF, FDX-compatible structure)
- SCR-06: Inline commenting and annotation by collaborators
- SCR-07: Script tagging (genre, tone, length, production type)

**ROLE — Role Management**
- ROLE-01: Define roles linked to a specific script with structured attributes (character name, age range, gender specification, skills required, description, scene count)
- ROLE-02: Publish roles as open casting calls
- ROLE-03: Role lifecycle: Undefined → Defined → Open for Applications → Under Review → Filled / Cancelled
- ROLE-04: Clone a role with modified requirements
- ROLE-05: Role visibility control (public / invite-only / internal)

**ACTOR — Actor Profile Management**
- ACT-01: Create and maintain a professional profile (bio, headshot, reel link, physical attributes, skills, experience, training)
- ACT-02: Portfolio upload (images, video links, audio samples)
- ACT-03: Availability calendar — actors mark blackout dates
- ACT-04: Resume / CV structured entry with exportable output
- ACT-05: Profile completeness score with prompts to fill gaps

**APP — Application Management**
- APP-01: Browse open roles with filter and search
- APP-02: Submit application for a role with optional cover note and material
- APP-03: Withdraw application before shortlisting
- APP-04: Application status tracking: Applied → Under Review → Shortlisted / Rejected → Audition Scheduled → Audition Attended → Selected / Not Selected
- APP-05: One-click re-apply to a re-opened role

**AUDIT — Audition Management**
- AUD-01: Casting coordinator creates audition slots (date, time, location or virtual link, duration)
- AUD-02: Assign shortlisted actors to slots with conflict detection
- AUD-03: Actor confirmation of slot
- AUD-04: Record audition result per actor (pass / fail / hold / callback)
- AUD-05: Audition reschedule and cancellation handling
- AUD-06: Virtual audition link management (integration hook for video platforms)

**FEEDBACK — Feedback & Evaluation**
- FEED-01: Casting team submits structured feedback per audition (rating 1–10 per category: performance, appearance, fit, range)
- FEED-02: Director adds final notes and decision rationale
- FEED-03: Actors receive a summary feedback notification (pass/fail + optional comments)
- FEED-04: Feedback is linked to the audition record for historical reference

**NOTIF — Notifications**
- NOTIF-01: In-app notification centre with read/unread state
- NOTIF-02: Email notifications for critical events (application received, shortlisted, scheduled, outcome)
- NOTIF-03: Notification preferences per user (toggle per event type)
- NOTIF-04: Bulk notification to all applicants of a role (e.g., role cancelled)

**SEARCH — Search & Discovery**
- SRCH-01: Actor search with filters (skills, age range, location, availability, experience level)
- SRCH-02: Role search with filters (genre, role type, production, requirements)
- SRCH-03: Saved searches and alerts (actor saved search notifies on new matching roles)
- SRCH-04: Full-text search across script titles and role descriptions

**ADMIN — Platform Administration**
- ADM-01: User management (view, suspend, activate, delete, change role)
- ADM-02: System-wide audit log (all write operations with actor, timestamp, before/after state)
- ADM-03: Platform configuration (feature flags, default notification settings)
- ADM-04: System health dashboard (active users, pending applications, scheduled auditions)
- ADM-05: Data export for compliance

---

### 2.4 User Stories

#### Writer
> "As a writer, I want to upload my script and control who can view or edit it, so that I maintain ownership while collaborating."

> "As a writer, I want to see a history of all changes to my script, so that I can revert to an earlier version if needed."

> "As a writer, I want to comment directly on a section of the script, so that I can communicate intent to the director without a separate message thread."

#### Director
> "As a director, I want to define roles against my script with specific requirements, so that casting calls attract the right candidates."

> "As a director, I want to see all applicants for a role side by side with their profiles and feedback, so that I can make an informed casting decision efficiently."

> "As a director, I want to mark a role as filled once I've selected an actor, so that the role is closed and the actor is notified automatically."

#### Actor
> "As an actor, I want to filter open roles by skill and age requirement, so that I only apply to roles I'm suited for."

> "As an actor, I want to know in real time where my application stands, so that I'm not waiting in the dark."

> "As an actor, I want to receive constructive feedback after an audition, so that I can improve for future opportunities."

#### Casting Coordinator
> "As a casting coordinator, I want to schedule auditions and send slots to actors in one action, so that the logistics don't require back-and-forth emails."

> "As a casting coordinator, I want to bulk-notify all applicants of a cancelled role, so that I can communicate professionally without individual messages."

#### Administrator
> "As an administrator, I want a full audit trail of all platform actions, so that I can investigate any dispute or compliance query."

> "As an administrator, I want to view the system health dashboard, so that I can proactively identify bottlenecks or issues."

#### Producer *(Antigravity Extension)*
> "As a producer, I want to see casting progress across all my productions in a single dashboard, so that I can identify which productions are at risk of delay."

---

### 2.5 Non-Functional Requirements

| Category | Requirement |
|----------|-------------|
| **Performance** | Page load < 2 seconds on standard connection. Search results returned < 500ms. |
| **Scalability** | System supports up to 100,000 concurrent users and 10,000 active productions without architectural change. |
| **Availability** | 99.9% uptime SLA. Planned maintenance during off-peak hours with advance notice. |
| **Security** | All data encrypted in transit and at rest. Role-based access enforced at API layer, not just UI. No cross-tenant data leakage. |
| **Auditability** | Every create/update/delete operation is logged with user identity and timestamp. Logs retained for 12 months minimum. |
| **Accessibility** | WCAG 2.1 AA compliance for all user-facing interfaces. |
| **Data Integrity** | Script version conflicts detected and blocked. Optimistic locking on collaborative edits. |
| **Compliance** | GDPR-aligned data handling: right to erasure, data portability, consent management. |
| **Reliability** | Automatic retry on transient failures. Graceful degradation when non-critical services are unavailable. |
| **Internationalisation** | UI supports UTF-8. Date/time stored in UTC, displayed in user's local timezone. |

---

### 2.6 Out of Scope (v1)

- Native mobile applications (platform is mobile-responsive web only in v1)
- Built-in video conferencing (virtual auditions use an external link provided by coordinator)
- Payment or contract management
- AI-assisted casting recommendations *(planned for v2 — see Additional Features)*
- Integration with casting agency databases
- Script writing from scratch inside a screenplay IDE (v1 supports upload + rich-text editing; a full FDX-native editor is v2)

---

## 3. System Architecture

### 3.1 High-Level Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                             │
│                                                                 │
│   ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐ │
│   │  Web App     │  │  Admin Panel │  │  Public Casting Page  │ │
│   │  (SPA)       │  │  (SPA)       │  │  (Static / SSR)       │ │
│   └──────┬───────┘  └──────┬───────┘  └──────────┬───────────┘ │
└──────────┼────────────────┼───────────────────────┼────────────┘
           │                │                       │
           ▼                ▼                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                       API GATEWAY                               │
│   Rate Limiting · Auth Token Validation · Request Routing       │
│   Logging · CORS · Circuit Breaker                              │
└────────────────────────────┬────────────────────────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        ▼                    ▼                    ▼
┌──────────────┐  ┌──────────────────┐  ┌─────────────────┐
│   Auth       │  │  Core Platform   │  │  Notification   │
│   Service    │  │  Service         │  │  Service        │
│              │  │                  │  │                 │
│  - Register  │  │  - Scripts       │  │  - In-app       │
│  - Login     │  │  - Roles         │  │  - Email        │
│  - Sessions  │  │  - Applications  │  │  - Webhooks     │
│  - Tokens    │  │  - Auditions     │  │                 │
└──────┬───────┘  │  - Feedback      │  └────────┬────────┘
       │          │  - Profiles      │           │
       │          └────────┬─────────┘           │
       │                   │                     │
       ▼                   ▼                     ▼
┌─────────────────────────────────────────────────────────────────┐
│                       DATA LAYER                                │
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────────────┐ │
│  │  Primary DB  │  │  Search      │  │  File / Media Store   │ │
│  │  (Relational)│  │  Index       │  │  (Object Storage)     │ │
│  └──────────────┘  └──────────────┘  └───────────────────────┘ │
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐                            │
│  │  Cache       │  │  Message     │                            │
│  │  Layer       │  │  Queue       │                            │
│  └──────────────┘  └──────────────┘                            │
└─────────────────────────────────────────────────────────────────┘
```

---

### 3.2 Domain Model

The domain is composed of the following core entities and their relationships:

```
USER ─────────────────────────────────────────────────┐
 │ uid, name, email, password_hash, role, status       │
 │                                                     │
 ├──[has 1]──► ACTOR_PROFILE                           │
 │              profile_id, skills[], experience,      │
 │              portfolio_urls[], availability_blocks[]│
 │                                                     │
 ├──[creates M]──► SCRIPT                              │
 │                  script_id, title, content,         │
 │                  current_version, status, tags[]    │
 │                       │                             │
 │                       └──[has M]──► SCRIPT_VERSION  │
 │                                     version_id,     │
 │                                     content_delta,  │
 │                                     created_by,     │
 │                                     created_at      │
 │                                                     │
 ├──[defines M via SCRIPT]──► ROLE                     │
 │                             role_id, script_id,     │
 │                             role_name, description, │
 │                             requirements{},         │
 │                             visibility, status      │
 │                                                     │
 ├──[submits M]──► APPLICATION                         │
 │                  app_id, actor_id, role_id,         │
 │                  status, cover_note,                │
 │                  applied_at                         │
 │                       │                             │
 │                       └──[leads to 1]──► AUDITION  │
 │                                          audition_id│
 │                                          app_id,    │
 │                                          slot_id,   │
 │                                          result     │
 │                                               │     │
 │                                               └──► FEEDBACK
 │                                                    feedback_id
 │                                                    rating{},
 │                                                    comments
 │
 └──[receives M]──► NOTIFICATION
                     notif_id, user_id,
                     event_type, payload{},
                     status, sent_at

AUDITION_SLOT
  slot_id, created_by (coordinator),
  date, time, duration_mins,
  location | virtual_link,
  max_actors (capacity)
```

**Key Relationships:**
- A `USER` with role `writer` creates many `SCRIPT`s
- A `SCRIPT` has many `ROLE`s defined by a `director`
- An `ACTOR` submits many `APPLICATION`s, one per `ROLE`
- An `APPLICATION` may lead to one `AUDITION` once shortlisted
- An `AUDITION` belongs to an `AUDITION_SLOT` and receives one `FEEDBACK`
- A `NOTIFICATION` is emitted as a side effect of any status-changing event

---

### 3.3 Module Breakdown

#### 3.3.1 Auth Module

Responsibilities:
- User registration with role assignment
- Credential verification and session token issuance
- Token refresh and revocation
- Password reset flow via time-limited tokens
- All auth events written to an immutable audit log

State machine for User Account:

```
UNREGISTERED
     │ submitRegistration [valid]
     ▼
PENDING_VERIFICATION
     │ verifyEmail
     ▼
ACTIVE ◄──── Admin reactivate ─────┐
     │                             │
     │ Admin suspend               │
     ▼                             │
SUSPENDED ──────────────────────────
     │
     │ user-requested deactivation
     ▼
DEACTIVATED
```

---

#### 3.3.2 Script Module

Responsibilities:
- Create, read, update scripts with auto-versioning on every save
- Manage collaborator access (read / comment / edit) per script
- Manage script lifecycle status
- Diff computation between versions
- Export pipeline (render content to PDF-compatible format)

Version Control Model:
- Every save produces a `SCRIPT_VERSION` record with a full content snapshot and a delta from the previous version
- The active version is a pointer on the `SCRIPT` record
- Writers and directors with edit access can revert to any prior version, which creates a new version (no destructive rollback)

Script Lifecycle:

```
DRAFT → UNDER_REVIEW → PUBLISHED → ARCHIVED
          ↑         ↓
          └── REVISED ┘ (rejected and revised by writer)
```

---

#### 3.3.3 Role Module

Responsibilities:
- Create roles tied to a specific script
- Specify structured requirements (age range, skills, gender specification, scene count, character notes)
- Publish and close casting calls
- Support role cloning for similar characters

Role Lifecycle:

```
UNDEFINED → DEFINED → OPEN_FOR_APPLICATIONS → CLOSED (deadline)
                                │
                                ▼
                             FILLED (actor selected)
                             CANCELLED (production change)
```

---

#### 3.3.4 Actor Profile Module

Responsibilities:
- Structured profile creation and maintenance
- Media asset management (headshots, video reel links, audio samples)
- Availability calendar with blackout date management
- Profile completeness scoring (drives discoverability rank in search)
- Skills taxonomy (standardised tag list to enable accurate filtering)

Profile Completeness Score calculation:
- Headshot uploaded: +20 pts
- Bio completed: +15 pts
- At least 2 skills tagged: +15 pts
- Experience entries: +15 pts
- Portfolio link added: +20 pts
- Availability calendar filled for next 30 days: +15 pts

Score displayed to actor; profiles above 80 pts get a "Complete" badge visible to casting teams.

---

#### 3.3.5 Application Module

Responsibilities:
- Accept and validate applications (one per actor per role)
- Track status through full lifecycle
- Prevent re-application to a filled or cancelled role
- Enable coordinators to bulk-shortlist or bulk-reject with a single action
- Provide a side-by-side comparison view for directors (up to 4 applicants)

Application Lifecycle:

```
INITIATED
    │ actor submits
    ▼
SUBMITTED
    │ coordinator reviews
    ▼
UNDER_REVIEW ──────────────────────────┐
    │ shortlisted                       │ rejected
    ▼                                   ▼
SHORTLISTED                         REJECTED
    │ slot assigned
    ▼
AUDITION_SCHEDULED
    │ actor attends
    ▼
AUDITION_ATTENDED
    │ director decides
    ├── selected ──► SELECTED
    └── not selected ──► NOT_SELECTED
```

Actor can also:
```
SUBMITTED → WITHDRAWN (actor pulls application before shortlisting)
```

---

#### 3.3.6 Audition Module

Responsibilities:
- Coordinator creates time slots with capacity
- System assigns shortlisted actors to slots (manual assignment or auto-suggest based on actor availability)
- Conflict detection: actor cannot be double-booked
- Actor confirms or requests reschedule
- Recording of result per actor per audition
- Reschedule and cancellation handling with automatic notifications

Audition Lifecycle:

```
UNSCHEDULED → SCHEDULED → IN_PROGRESS → COMPLETED
                  │
                  ├── CANCELLED (coordinator cancels)
                  └── NO_SHOW (actor did not attend)
```

---

#### 3.3.7 Feedback Module

Responsibilities:
- Structured feedback form per audition (numerical rating per dimension + free text)
- Feedback dimensions: Performance, Physical Fit, Range, Direction Responsiveness, Overall Impression
- Director appends a final casting rationale note
- Summary feedback surfaced to actor (rating band + optional comments — coordinator controls visibility)
- Feedback archived permanently against the audition record

Feedback Lifecycle:

```
PENDING → DRAFT → SUBMITTED → VALIDATED → PUBLISHED
                                   │
                                   └── DISPUTED (actor flags inaccuracy)
                                              │
                                              └── resolved by Admin
```

---

#### 3.3.8 Search Module

Responsibilities:
- Index actor profiles and roles for fast querying
- Support faceted filtering (multi-select per attribute)
- Return results ranked by profile completeness score and recency
- Saved search subscriptions (actor saved searches emit notifications on new matching roles)
- Full-text search across script titles and role descriptions

Search Index Entities:
- `actor_index`: name, skills[], age, location, availability, experience_level, completeness_score
- `role_index`: role_name, description, requirements{}, production_title, status, posted_at
- `script_index`: title, tags[], status, writer_name

---

#### 3.3.9 Notification Module

Responsibilities:
- Event-driven: every domain event emits a notification payload to a queue
- Fan-out to all relevant recipients based on event type and user preferences
- In-app delivery: persisted to `NOTIFICATION` table, surfaced in UI
- Email delivery: rendered from templates, dispatched via email service
- Preference engine: users opt out of specific notification types without affecting critical alerts

Event → Recipient Matrix:

| Event | Actor | Director | Coordinator | Writer | Admin |
|-------|-------|----------|-------------|--------|-------|
| Application received | ✓ | — | ✓ | — | — |
| Application shortlisted | ✓ | — | — | — | — |
| Application rejected | ✓ | — | — | — | — |
| Audition scheduled | ✓ | — | ✓ | — | — |
| Audition result recorded | ✓ | — | ✓ | — | — |
| Role published | — | — | ✓ | ✓ | — |
| Role filled | — | ✓ | ✓ | ✓ | — |
| Script updated | — | ✓ | — | ✓ | — |
| Feedback published | ✓ | — | — | — | — |
| User suspended | ✓ | — | — | — | ✓ |

---

#### 3.3.10 Admin Module

Responsibilities:
- Full user roster management (view, filter, change role, suspend, reactivate)
- Audit log viewer with filter by entity, actor, action type, and date range
- System health dashboard: real-time counts of active productions, open roles, pending applications, scheduled auditions, active sessions
- Feature flag management (toggle experimental features without deployment)
- Data export: anonymised platform statistics; GDPR data export per user on request

---

### 3.4 Data Flow

#### Flow 1 — Actor Applies for a Role

```
Actor → Browse Roles (SRCH) → Select Role → Submit Application (APP)
     → System validates (one application per role per actor)
     → Application saved to DB → Event emitted: APPLICATION_RECEIVED
     → NOTIF module fans out → Actor (confirmation) + Coordinator (new application)
```

#### Flow 2 — Coordinator Shortlists and Schedules

```
Coordinator → Reviews Application list (APP) → Marks shortlisted
           → Event: APPLICATION_SHORTLISTED → Actor notified
           → Coordinator creates Audition Slot (AUD) → Assigns actor
           → System checks availability conflict → Slot confirmed
           → Event: AUDITION_SCHEDULED → Actor + Coordinator notified
           → Actor confirms slot
```

#### Flow 3 — Audition Execution and Outcome

```
Casting Team → Marks Audition IN_PROGRESS (AUD)
             → Audition COMPLETED
             → Feedback submitted (FEED)
             → Director reviews feedback → Records decision
             → Application status updated to SELECTED / NOT_SELECTED
             → Event: AUDITION_RESULT → Actor notified
             → If SELECTED: Role status → FILLED
             → All other open applications for that role auto-closed
             → All remaining applicants notified
```

#### Flow 4 — Script Collaboration

```
Writer → Creates Script (SCR) → Saves → Version 1 created
       → Invites Director (read access)
       → Director adds comment on scene 3
       → Writer is notified (in-app)
       → Writer uploads revision → Version 2 created
       → Director defines Role linked to Script
       → Role status: DEFINED → writer notified
```

---

### 3.5 API Design Principles

- All endpoints follow REST conventions with resource-oriented URLs
- Consistent envelope: `{ data: {}, meta: {}, errors: [] }`
- Pagination on all collection endpoints using cursor-based pagination (not offset — supports real-time updates without drift)
- Idempotency keys required on all state-mutation endpoints (POST, PATCH, DELETE) to safely support retry
- Versioned API path (`/api/v1/...`) to allow non-breaking evolution
- Bulk operations exposed as separate endpoints (e.g., `POST /applications/bulk-shortlist`) to prevent N+1 patterns from clients

Example endpoint structure:

```
POST   /api/v1/auth/register
POST   /api/v1/auth/login
DELETE /api/v1/auth/session

GET    /api/v1/scripts
POST   /api/v1/scripts
GET    /api/v1/scripts/{scriptId}
PATCH  /api/v1/scripts/{scriptId}
GET    /api/v1/scripts/{scriptId}/versions
GET    /api/v1/scripts/{scriptId}/versions/{versionId}

POST   /api/v1/scripts/{scriptId}/roles
GET    /api/v1/roles (public listing, filterable)
GET    /api/v1/roles/{roleId}
PATCH  /api/v1/roles/{roleId}

POST   /api/v1/roles/{roleId}/applications
GET    /api/v1/roles/{roleId}/applications (director/coordinator)
PATCH  /api/v1/applications/{appId}/status
POST   /api/v1/applications/bulk-shortlist

POST   /api/v1/audition-slots
POST   /api/v1/auditions (assign actor to slot)
PATCH  /api/v1/auditions/{auditionId}/result

POST   /api/v1/auditions/{auditionId}/feedback

GET    /api/v1/actors (search)
GET    /api/v1/actors/{actorId}/profile
PUT    /api/v1/actors/{actorId}/profile

GET    /api/v1/notifications
PATCH  /api/v1/notifications/{notifId}/read
PATCH  /api/v1/notifications/read-all

GET    /api/v1/admin/users
PATCH  /api/v1/admin/users/{userId}/status
GET    /api/v1/admin/audit-log
GET    /api/v1/admin/system-health
```

---

### 3.6 Real-Time Layer

The platform uses a persistent connection channel (WebSocket or Server-Sent Events) for live updates. Clients subscribe to a personal channel on login.

Events pushed to clients in real time:
- New notification received
- Application status changed (actor's view updates without refresh)
- Audition slot assigned (actor's dashboard updates)
- Script updated (collaborator sees banner prompt to reload)
- Role filled (director/coordinator dashboard updates role card)

Connection lifecycle:
- Client connects on authentication, token included in handshake
- Connection dropped on token expiry; client re-authenticates and reconnects
- Message queue holds events for offline users for up to 24 hours; delivered on reconnect

---

### 3.7 Access Control Model

Access control is enforced at the API service layer — the UI reflects permissions but does not enforce them alone.

```
PERMISSION MODEL: Resource × Action × Role

Resource        | Read | Create | Update | Delete | Admin
----------------|------|--------|--------|--------|------
Script (own)    | All* | Writer | Writer | Writer | Admin
Script (other)  | Perm | —      | Perm** | —      | Admin
Role            | All  | Dir    | Dir    | Dir    | Admin
Application     | Own/†| Actor  | Coord  | —      | Admin
Audition Slot   | Coord/Dir | Coord | Coord | Coord | Admin
Audition Result | Coord/Dir/Actor† | Coord | Coord | — | Admin
Feedback        | Coord/Dir/Actor‡ | Coord | Coord | — | Admin
Actor Profile   | All  | Actor  | Actor  | —      | Admin
Notification    | Own  | System | Own    | Own    | Admin
Audit Log       | —    | —      | —      | —      | Admin

* All authenticated users can read published scripts
** Collaborators with explicit edit permission
† Actor can read their own application and their own audition result
‡ Actor can read published feedback on their own audition
```

---

### 3.8 Notification Architecture

```
Domain Event Occurs
        │
        ▼
   Event Bus (internal message queue)
        │
        ▼
  Notification Service (subscriber)
        │
        ├── Lookup recipients from Event → Recipient Matrix
        ├── Check user preferences (opt-out table)
        │
        ├──[in-app]──► Write NOTIFICATION record → Push via WebSocket channel
        │
        └──[email]───► Render template with payload data
                    → Queue email to Email Dispatch Service
                    → Deliver via SMTP provider
                    → Update delivery status on NOTIFICATION record
```

Retry policy for email:
- Attempt 1: immediate
- Attempt 2: 5 minutes on failure
- Attempt 3: 30 minutes on failure
- Marked FAILED after 3 attempts; Admin dashboard surfaces failed notifications

---

### 3.9 Search Architecture

```
Write Path:
  Entity saved to Primary DB
       │
       ▼
  Indexer (async, via message queue)
       │
       ▼
  Search Index updated

Read Path:
  Search Query received
       │
       ▼
  Parse filters and full-text query
       │
       ▼
  Search Index queried (faceted + full-text)
       │
       ▼
  Results ranked (completeness score + recency)
       │
       ▼
  Fetch full records from cache or Primary DB
       │
       ▼
  Return paginated result set
```

Indexer is decoupled from the write path so that search index lag does not affect write performance. Typical index update latency target: < 5 seconds.

---

### 3.10 File & Media Handling

Supported file types:
- Script uploads: PDF, DOCX, plain text (converted and stored internally)
- Actor headshots: JPEG, PNG (max 5MB; auto-resized to standard dimensions)
- Portfolio videos: accepted as external URLs only in v1 (YouTube, Vimeo links stored)
- Portfolio audio: MP3, AAC (max 20MB)

Upload flow:
```
Client requests upload URL → Server generates signed temporary upload URL
Client uploads directly to Object Storage (bypasses application server)
Client notifies server of upload completion → Server validates and records asset reference
```

Direct-to-storage upload keeps large file payloads off the application servers, preserving throughput for API traffic.

Storage structure:
```
/productions/{production_id}/scripts/{script_id}/{version_id}.content
/actors/{actor_id}/headshots/{filename}
/actors/{actor_id}/portfolio/{filename}
/exports/{user_id}/{export_id}.pdf
```

All stored files served via CDN with signed URLs (time-limited access tokens on private assets).

---

## 4. Additional Features (Antigravity Extensions)

These features extend the base platform for Antigravity's studio-grade use cases.

### 4.1 Multi-Production Dashboard (Producer Role)

A cross-production overview for producers managing several projects simultaneously.

Capabilities:
- Aggregate view: all productions, their status, open role count, filled role count, upcoming auditions
- Timeline view: each production plotted against its casting deadline
- Risk flag: productions where > 30% of roles are unfilled within 2 weeks of deadline are flagged automatically
- One-click drill-down into any production

### 4.2 AI-Assisted Casting Suggestions (v2 Foundation)

Data collection in v1 to power an AI ranking layer in v2:

- Record director decisions (selected vs. not selected) per role requirements + actor profile combination
- Record casting team feedback scores per dimension
- Build a structured dataset of role ↔ actor match outcomes

In v2, this data trains a ranking model that surfaces best-fit candidates at the top of an applicant list. In v1, the architecture stores the data; the ranking UI simply uses rule-based ordering.

### 4.3 Inline Script Annotation with Role Tagging

While reviewing a script, a director can highlight a line of dialogue and tag it with a role character name. This generates a character breakdown report automatically — listing every scene a character appears in, their total line count, and the emotional range required scene by scene. Writers see director annotations alongside their own.

### 4.4 Audition Recording Log

Coordinators can record a timestamped log of audition session notes (not video — a structured text log):
- Timestamp of each scene attempted
- Coordinator's live notes per scene
- Director's direction notes ("asked actor to try scene with more restraint")

This creates a richer context record attached to the audition, supporting the feedback form with detailed session notes.

### 4.5 Public Casting Call Pages

Roles marked as `visibility: public` generate a shareable, indexed casting call page accessible without login. Actors can read role details and are prompted to register/log in to apply. This enables productions to reach actors outside the platform through a public URL that can be shared on social media or casting boards.

### 4.6 Availability-First Scheduling

When a coordinator is assigning audition slots, the system queries each shortlisted actor's availability calendar and suggests the slot that maximises actor attendance. It surfaces a ranked list of slots with a count of "how many of your shortlisted actors are available" for each option, so coordinators can pick the highest-attendance slot before sending invites.

### 4.7 Role Re-casting Flow

When a selected actor withdraws post-selection (before shooting begins), the system initiates a structured re-casting flow:
- Director is notified immediately
- Role status reverts to `OPEN_FOR_APPLICATIONS`
- All previously shortlisted-but-not-selected actors receive a priority re-invitation notification
- Previous applications are restored to `SHORTLISTED` status with a `RE-OPEN` flag — coordinator can fast-track without starting from scratch

### 4.8 Audit & Compliance Export

Administrators can generate a full audit export for a specific production covering:
- Every application received, with timestamp and actor identity
- Every status change and who made it
- All audition records and feedback
- Final casting decisions with rationale notes

Output as a structured, timestamped report. Intended for compliance review, dispute resolution, or equal opportunity reporting.

---

## 5. Milestones & Phased Delivery

### Phase 1 — Foundation (Weeks 1–6)
- User registration and authentication (all roles)
- Script creation, upload, and version control
- Role definition and publishing
- Basic actor profile creation
- Public role listing with simple filters

**Deliverable:** Authenticated users can create scripts, define roles, and actors can browse open roles.

---

### Phase 2 — Core Workflow (Weeks 7–12)
- Application submission and tracking
- Coordinator shortlisting and rejection workflow
- Audition slot creation and actor assignment
- Audition result recording
- Email notification delivery for all core events

**Deliverable:** Full application → audition → decision flow is operational end-to-end.

---

### Phase 3 — Collaboration & Visibility (Weeks 13–16)
- Script collaboration (comments, co-editor invitations)
- Real-time in-app notifications via WebSocket
- Structured feedback module
- Admin dashboard and audit log
- Search with faceted filters and saved searches

**Deliverable:** All stakeholder roles have their full feature set. Platform is production-ready for a pilot studio.

---

### Phase 4 — Antigravity Extensions (Weeks 17–22)
- Multi-production producer dashboard
- Public casting call pages
- Availability-first scheduling
- Inline script annotation with role tagging
- Role re-casting flow
- Audit & compliance export

**Deliverable:** Full Antigravity feature set deployed and validated with pilot users.

---

### Phase 5 — Scale & Optimisation (Weeks 23–26)
- Search performance tuning and index optimisation
- Load testing and horizontal scaling validation
- GDPR compliance review and data portability tools
- Accessibility audit and remediation (WCAG 2.1 AA)
- AI-assisted casting data foundation (v2 data collection hooks instrumented)

**Deliverable:** Platform cleared for general availability launch.

---

## 6. Risk Register

| # | Risk | Likelihood | Impact | Mitigation |
|---|------|------------|--------|------------|
| R1 | Script version conflicts under concurrent editing | Medium | High | Optimistic locking; last-write-wins with conflict UI prompt |
| R2 | Email deliverability issues | Medium | Medium | Retry policy; delivery status tracking; fallback to in-app only |
| R3 | Actor data privacy breach | Low | Critical | Encryption at rest; signed URLs; RBAC enforced at API layer |
| R4 | Search index lag causing stale results | Low | Medium | Async indexer with < 5s target; stale indicator on search results |
| R5 | Audition double-booking | Low | High | Conflict detection at slot assignment; availability calendar integration |
| R6 | Large media upload failures | Medium | Medium | Resumable direct upload; client-side retry; size limits enforced |
| R7 | Scope creep on AI features in v1 | High | Medium | AI features explicitly scoped to v2; v1 only collects training data |
| R8 | Low actor adoption (platform cold-start) | High | High | Public casting pages enable discovery without registration barrier |

---

## 7. Glossary

| Term | Definition |
|------|------------|
| **Production** | A film, theatre show, or short project managed within the platform |
| **Script** | A written work uploaded or authored within the platform, representing the source material for a production |
| **Role** | A character defined within a script for which actors can audition |
| **Casting Call** | A published role, open for actor applications |
| **Application** | An actor's submission of interest in a specific role |
| **Audition** | A formal evaluation of a shortlisted actor for a role, scheduled at a specific time |
| **Audition Slot** | A time block created by a coordinator into which actors are assigned for their audition |
| **Feedback** | Structured evaluation submitted by the casting team after an audition |
| **Shortlisted** | An application that has passed initial review and is invited to audition |
| **Profile Completeness Score** | A numeric score (0–100) reflecting how fully an actor has populated their profile |
| **Casting Coordinator** | A user role responsible for managing the logistics of applications and auditions |
| **Version (Script)** | An immutable snapshot of a script at a point in time; every save produces a new version |
| **Availability Calendar** | An actor's declared available and unavailable date blocks, used for scheduling |
| **Event Bus** | Internal asynchronous message channel used to decouple domain events from side effects like notifications |
| **Signed URL** | A time-limited, authenticated URL for accessing private stored files without exposing permanent credentials |
| **RBAC** | Role-Based Access Control — permissions defined by user role, enforced at the API layer |
| **Idempotency Key** | A unique token included with a write request that ensures repeating the request produces the same result without duplication |

---

*Document prepared for Antigravity — ScriptCast v1.0*  
*All architecture decisions are implementation-agnostic. Technology stack selection to follow in a separate Technical Design Document.*
