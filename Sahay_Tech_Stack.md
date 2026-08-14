**SAHAY**

**Technical Architecture & Stack**

_Python + FastAPI backend, npm-based web tooling, native Android field client_

Version 1.0 • 14 August 2026

# 1\. Architecture Summary

Sahay should be implemented as a distributed, offline-first system rather than a conventional client-server app. The architecture has three logical layers: Field Nodes, Coordination Plane and Command UI.

| **Layer**          | **Technology**                                            | **Responsibility**                                                              |
| ------------------ | --------------------------------------------------------- | ------------------------------------------------------------------------------- |
| Field Node         | Android native client; Kotlin; Android platform APIs      | Peer discovery, local persistence, offline SOS, forwarding, responder workflow. |
| Coordination Plane | Python 3.14.x + FastAPI                                   | REST API, authentication, sync, incident state, command services.               |
| Web / Command UI   | TypeScript + React + Vite + npm                           | Incident dashboard, maps, responder and command workflows.                      |
| Database           | PostgreSQL                                                | Authoritative central relational state + event history.                         |
| Cache / Jobs       | Redis + worker process                                    | Transient state, rate limits, async jobs where needed.                          |
| Observability      | OpenTelemetry + Prometheus/Grafana or managed equivalents | Metrics, traces, service health.                                                |
| Deployment         | Docker + Linux                                            | Repeatable backend and dashboard deployment.                                    |

# 2\. Recommended Versions

As of 14 August 2026, Python 3.14.6 is the current stable feature release and Python 3.13.14 is the current 3.13 maintenance release. For the project, use Python 3.14.x unless a dependency or deployment target requires 3.13.x. FastAPI's official documentation supports modern Python versions and currently recommends the standard FastAPI package extras. Node.js 24.x is the LTS line; use Node 24 LTS for the npm-based frontend toolchain rather than the current Node 26 line unless there is a specific reason to adopt it.

| **Component**   | **Recommendation**                                      | **Why**                                                                 |
| --------------- | ------------------------------------------------------- | ----------------------------------------------------------------------- |
| Python          | 3.14.x                                                  | Current stable feature line; good long-term project baseline.           |
| FastAPI         | Current stable release compatible with Python baseline  | Typed async API, OpenAPI, validation ecosystem.                         |
| Package manager | uv                                                      | Fast Python dependency/environment management.                          |
| Node.js         | 24.x LTS                                                | Stable production baseline for npm/React/Vite tooling.                  |
| Package manager | npm                                                     | Requested project standard and widely supported.                        |
| Frontend        | React + TypeScript + Vite                               | Fast development and strong ecosystem for dashboard UI.                 |
| Android         | Kotlin + Android SDK                                    | Required access to mobile radios/background services.                   |
| Database        | PostgreSQL 17/18-compatible managed service             | Reliable relational state, JSONB and geospatial extensions if required. |
| Maps            | MapLibre GL JS + OpenStreetMap-compatible tiles for MVP | Open ecosystem; provider can be changed later.                          |

# 3\. Repository Structure

Recommended monorepo:

sahay/  
├── apps/  
│ ├── android/ # Native Android field/responder app  
│ ├── dashboard/ # React + TypeScript command UI  
│ └── landing/ # Optional public information site  
├── services/  
│ ├── api/ # FastAPI application  
│ ├── worker/ # Background jobs / reconciliation  
│ └── sync/ # Sync protocol helpers if separated later  
├── packages/  
│ ├── api-client/ # Generated TypeScript client  
│ ├── protocol/ # Shared message schema/spec  
│ └── ui/ # Shared dashboard components  
├── infra/  
│ ├── docker/  
│ ├── migrations/  
│ └── observability/  
├── docs/  
│ ├── PRD.md  
│ ├── TECH_STACK.md  
│ ├── PROTOCOL.md  
│ └── THREAT_MODEL.md  
├── tests/  
│ ├── integration/  
│ └── system/  
├── package.json # Workspace orchestration  
└── README.md

# 4\. Backend - Python + FastAPI

FastAPI should own the internet-facing coordination plane. It should not be tightly coupled to Android radio implementation. The backend accepts synchronisation events from field gateways, exposes responder/command APIs, and maintains authoritative central state when connectivity exists.

| **Library / Tool**   | **Purpose**                                          |
| -------------------- | ---------------------------------------------------- |
| FastAPI              | HTTP API and WebSocket endpoints.                    |
| Pydantic v2          | Request/response validation and protocol models.     |
| SQLAlchemy 2.x       | Database access and domain persistence.              |
| Alembic              | Schema migrations.                                   |
| asyncpg              | Async PostgreSQL driver.                             |
| PyJWT / JOSE library | JWT validation/signing as appropriate.               |
| httpx                | Async outbound HTTP integration.                     |
| Redis                | Rate limits, transient coordination and queues.      |
| pytest               | Unit/integration testing.                            |
| Ruff                 | Linting and formatting.                              |
| mypy                 | Static type checking.                                |
| uv                   | Dependency management and reproducible environments. |

# 5\. Backend Layering

- API layer - HTTP/WebSocket routing, authentication dependencies, request parsing.
- Application layer - use cases such as CreateIncident, ClaimIncident, SyncEvents and UpdateResponderStatus.
- Domain layer - incident state machine, assignment rules, message validation and conflict resolution.
- Infrastructure layer - PostgreSQL repositories, Redis, object storage, external services.
- Protocol layer - versioned sync envelopes and event schemas shared with field nodes.

**Rule:** Do not put business logic directly inside FastAPI route functions. Routes should translate transport input into application commands.

# 6\. API Surface

| **Area**    | **Representative endpoints**                                                |
| ----------- | --------------------------------------------------------------------------- |
| Auth        | POST /v1/auth/login, POST /v1/auth/refresh                                  |
| Incidents   | POST /v1/incidents, GET /v1/incidents/{id}, POST /v1/incidents/{id}/updates |
| Assignments | POST /v1/incidents/{id}/claim, POST /v1/incidents/{id}/release              |
| Responders  | GET /v1/responders/me, PATCH /v1/responders/me/status                       |
| Sync        | POST /v1/sync/push, POST /v1/sync/pull                                      |
| Hazards     | POST /v1/hazards, GET /v1/hazards                                           |
| Resources   | GET /v1/resources, PATCH /v1/resources/{id}                                 |
| Dashboard   | GET /v1/dashboard/summary, WebSocket /v1/dashboard/stream                   |
| Health      | GET /health/live, GET /health/ready                                         |

# 7\. Synchronisation Protocol

The sync protocol is the bridge between disconnected field nodes and the central backend. It must be idempotent and tolerant of duplicate, delayed and out-of-order events.

| **Concept** | **Design**                                                      |
| ----------- | --------------------------------------------------------------- |
| Event ID    | UUIDv7/UUID-like globally unique identifier.                    |
| Origin      | origin_device_id identifies the creating node.                  |
| Sequence    | Monotonic per-device sequence for ordering hints.               |
| Version     | Schema/protocol version.                                        |
| Created At  | Origin timestamp; not sole ordering authority.                  |
| TTL         | Limits propagation lifetime.                                    |
| Signature   | Authenticates origin and protects integrity.                    |
| Ack         | Backend returns accepted/duplicate/rejected outcome.            |
| Cursor      | Gateway stores last successfully reconciled server cursor.      |
| Conflict    | Domain-specific deterministic resolution, recorded as an event. |

# 8\. Message Envelope

{  
"protocol_version": 1,  
"message_id": "01...",  
"origin_device_id": "device-pseudonym",  
"origin_sequence": 1842,  
"message_type": "INCIDENT_CREATED",  
"priority": "CRITICAL",  
"created_at": "2026-08-14T07:30:00Z",  
"ttl_seconds": 86400,  
"hop_count": 2,  
"payload": { "...": "..." },  
"signature": "..."  
}

# 9\. Android Field Client

The native Android client is mandatory for the core Sahay mesh. It should be built in Kotlin because Android platform APIs, background execution, Bluetooth and local storage require platform-native control.

| **Component** | **Recommendation**                                                         |
| ------------- | -------------------------------------------------------------------------- |
| Language      | Kotlin                                                                     |
| UI            | Jetpack Compose                                                            |
| Architecture  | Clean-ish modular architecture + MVVM/UDF where useful                     |
| DI            | Hilt                                                                       |
| Local DB      | Room                                                                       |
| Async         | Kotlin Coroutines + Flow                                                   |
| Background    | Foreground service / WorkManager according to operation and OS constraints |
| Transport     | Bluetooth LE + platform-supported local connectivity adapter               |
| Serialization | Kotlinx Serialization / protocol-compatible encoding                       |
| Security      | Android Keystore + app-level cryptographic keys                            |
| Maps          | Offline-capable map component/provider; keep map provider replaceable      |

# 10\. Why Not a Web App for the Field Node?

- Browser APIs do not provide the same control over persistent background radio discovery and execution.
- A disaster app cannot assume the browser tab remains active.
- Android gives explicit access to Bluetooth and foreground-service patterns required by the mesh prototype.
- Local database, device identity, battery behaviour and OS lifecycle need tighter control than a PWA provides.
- The command dashboard can absolutely be web-based; the field mesh node should not be.

# 11\. npm / Web Stack

| **Package**           | **Role**                              |
| --------------------- | ------------------------------------- |
| React                 | Component-based UI.                   |
| TypeScript            | Static typing.                        |
| Vite                  | Development/build tooling.            |
| React Router          | Dashboard routing.                    |
| TanStack Query        | Server-state fetching/caching.        |
| Zustand               | Small client-side state where needed. |
| Tailwind CSS          | UI styling.                           |
| shadcn/ui             | Accessible dashboard primitives.      |
| React Hook Form + Zod | Forms and client validation.          |
| MapLibre GL JS        | Operational map.                      |
| Vitest                | Frontend unit tests.                  |
| Playwright            | End-to-end browser tests.             |
| ESLint                | Linting.                              |

# 12\. Database Design

- PostgreSQL is the source of truth for centrally reconciled incidents.
- Use UUID/UUIDv7-style identifiers for entities and events.
- Prefer relational tables for operational state; use JSONB only for extensible payloads.
- Maintain an incident_events table for audit/history rather than overwriting all history.
- Use PostGIS if geospatial querying becomes important for radius searches, hazard overlays or responder proximity.
- Index incident status, severity, created_at, spatial columns and assignment fields according to query patterns.

| **Core table**      | **Purpose**                                      |
| ------------------- | ------------------------------------------------ |
| users               | Identity and authentication.                     |
| roles / permissions | RBAC.                                            |
| devices             | Registered field nodes/gateways.                 |
| incidents           | Current incident state.                          |
| incident_events     | Append-only state changes and audit.             |
| assignments         | Responder/incident assignments.                  |
| responders          | Responder profile and current status.            |
| hazards             | Reported hazards.                                |
| resources           | Vehicles, teams, medical supplies, shelters etc. |
| sync_receipts       | Idempotency and reconciliation records.          |

# 13\. Authentication & Cryptography

- Human users: short-lived access token + rotating refresh token.
- Devices: registered device identity with asymmetric key pair held in Android Keystore.
- Critical offline events: signed by the originating device.
- Server transport: HTTPS/TLS only.
- Sensitive local data: encrypted database/file storage where practical.
- Do not use a MAC address as the application's public identity.
- Use separate identifiers for internal device records and network-visible pseudonyms.

# 14\. Observability

| **Signal**        | **Implementation**                                                                                        |
| ----------------- | --------------------------------------------------------------------------------------------------------- |
| Logs              | Structured JSON logs with correlation/request IDs.                                                        |
| Metrics           | Prometheus-compatible metrics or managed equivalent.                                                      |
| Tracing           | OpenTelemetry.                                                                                            |
| Errors            | Sentry or equivalent.                                                                                     |
| Field diagnostics | Local ring-buffer logs + export/share diagnostic bundle.                                                  |
| Key metrics       | SOS creation, forwarding attempts, transfer success, queue depth, sync lag, claim conflicts, API latency. |

# 15\. Testing Strategy

| **Level**               | **Examples**                                                          |
| ----------------------- | --------------------------------------------------------------------- |
| Unit                    | Incident state machine, TTL, deduplication, conflict resolution.      |
| API integration         | Auth, incident creation, claims, sync push/pull.                      |
| Protocol                | Envelope compatibility and signature verification.                    |
| Android instrumentation | Room persistence, lifecycle, transport adapters.                      |
| Mesh system tests       | 2-node, 3-node, partition, reconnect, duplicate, delayed delivery.    |
| Frontend E2E            | Commander login → incident → claim → resolve.                         |
| Failure injection       | Backend down, gateway loss, duplicate events, clock skew, full queue. |
| Load                    | Concurrent incident ingestion and dashboard subscriptions.            |

# 16\. Deployment

- API container: FastAPI served by Uvicorn workers behind a managed reverse proxy/load balancer.
- Worker container: asynchronous jobs/reconciliation.
- PostgreSQL: managed database with automated backups.
- Redis: managed service where available.
- Dashboard: static build deployed to a CDN/static host.
- Secrets: environment variables or a managed secret store; never commit keys.
- CI/CD: GitHub Actions for lint, type-check, tests, build and deployment.
- Infrastructure should be reproducible through Docker Compose for local development and a production deployment definition.

# 17\. Local Development

\# Backend  
uv sync  
uv run fastapi dev services/api/app/main.py  
<br/>\# Web  
npm ci  
npm run dev  
<br/>\# Tests  
uv run pytest  
npm run test  
<br/>\# Build  
npm run build

# 18\. Coding Standards

- Python: Ruff + mypy, type annotations for public functions, Pydantic models at API boundaries.
- TypeScript: strict mode, ESLint, no implicit any.
- Android: Kotlin formatting, immutable state where possible, lifecycle-aware coroutines.
- API: version under /v1; never silently break a deployed protocol.
- Database: all schema changes through Alembic migrations.
- Git: conventional commits or an equivalent consistent commit convention.
- PRs: tests required for domain behaviour and protocol changes.

# 19\. Architecture Decisions / Trade-offs

| **Decision**                | **Reason**                                    | **Trade-off**                                                              |
| --------------------------- | --------------------------------------------- | -------------------------------------------------------------------------- |
| Native Android field client | Radio/background/offline control.             | Android-first; iOS is a later architecture problem.                        |
| FastAPI                     | Fast development, typed contracts, async I/O. | Requires disciplined layering for a growing backend.                       |
| React + Vite                | Fast dashboard development.                   | Separate web build from Android client.                                    |
| PostgreSQL                  | Strong consistency and rich relational model. | Central DB is unavailable during partition; edge state must exist locally. |
| Event + state model         | Auditability and reconciliation.              | More complex than simple CRUD.                                             |
| Transport abstraction       | Mesh technology can evolve.                   | Extra interfaces and testing effort.                                       |
| Eventual consistency        | Required for disconnected operation.          | Conflicts are possible and must be explicitly resolved.                    |

# 20\. Recommended Build Order

1. Define the protocol envelope and incident state machine before building UI.
2. Build Android two-device local transport proof of concept.
3. Add Room persistence, queue, TTL and deduplication.
4. Build FastAPI incident API and PostgreSQL schema.
5. Implement gateway sync and acknowledgement reconciliation.
6. Build responder dashboard and claim workflow.
7. Add three-device multi-hop test harness.
8. Add security/signatures and threat-model-driven controls.
9. Add battery, lifecycle and failure testing.
10. Package the final end-to-end demonstration.

# 21\. Architecture Diagram (Logical)

┌───────────────────────────────┐  
│ Command Dashboard │  
│ React + TS + Vite + MapLibre │  
└───────────────┬───────────────┘  
│ HTTPS / WS  
▼  
┌───────────────────────────────┐  
│ FastAPI Coordination │  
│ Auth • Incidents • Sync • RBAC│  
└───────────────┬───────────────┘  
│  
┌───────────┴───────────┐  
▼ ▼  
┌──────────────┐ ┌──────────────┐  
│ PostgreSQL │ │ Redis/Workers│  
└──────────────┘ └──────────────┘  
<br/>OFFLINE / FIELD PLANE  
┌────────────┐ peer link ┌────────────┐ peer link ┌────────────┐  
│ Android A │◄─────────────►│ Android B │◄─────────────►│ Android C │  
│ SOS + DB │ │ Forwarder │ │ Gateway │  
└────────────┘ └────────────┘ └─────┬──────┘  
│ Internet  
└──────────► FastAPI

# 22\. Reference Basis

Version guidance was checked against official Python, FastAPI and Node.js sources on 14 August 2026. Python 3.14.6 is listed as the current 3.14 maintenance release, while Node.js identifies 24.x as an LTS line and 26.x as the current line. FastAPI's official documentation describes FastAPI as built on Starlette and Pydantic and documents current Python support.

- <https://fastapi.tiangolo.com/>
- <https://docs.python.org/3/index.html>
- <https://nodejs.org/en/download/>