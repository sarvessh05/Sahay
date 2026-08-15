# SAHAY — Project Implementation Roadmap & Task Tracker (`task.md`)

**Document Version:** 1.0  
**Date:** 14 August 2026  
**Status:** Active Execution Plan  

---

## Executive Summary & System Architecture Overview

**Sahay** is an offline-first emergency communication and response coordination platform engineered to function seamlessly during cellular outages, network congestion, and natural disasters. 

### Core Differentiators
1. **Offline-First Store-Carry-Forward Mesh**: Opportunistic Bluetooth LE (BLE) Delay-Tolerant Networking (DTN) across Android field devices.
2. **Instant SOS + Dynamic Triage**: Instant local commit (<1s) followed by structured victim questionnaires (medical, fire, structural rescue).
3. **Human-in-the-Loop Priority Command**: Automated severity scoring combined with commander override for Priority 0 (P0) vs Priority 1 (P1) triage on the Command Dashboard.
4. **Anti-Collision Responder Claims**: Server-side atomic claims combined with signed offline claim intents to prevent duplicate dispatches to the same victim site.
5. **Gateway Convergence & Eventual Consistency**: Automatic sync to Supabase & FastAPI when an edge device reaches internet connectivity, propagating server acknowledgements back across the mesh.

### Repository Layout
```
sahay/
├── apps/
│   ├── android/          # Native Android field node (Kotlin, Compose, Room, BLE GATT Engine)
│   └── dashboard/        # Command Center Web UI (React, TypeScript, Vite, Tailwind, MapLibre, Supabase)
├── services/
│   └── api/              # FastAPI DTN Sync Gateway & Coordination Engine (Python 3.14, Pydantic v2)
├── infra/
│   ├── supabase/         # Supabase migrations, RLS policies, seed data, config
│   └── docker/           # Docker Compose setup for backend services & local dev
├── docs/
│   ├── Sahay_PRD.md
│   ├── Sahay_Tech_Stack.md
│   └── Sahay_Architecture_Decisions.md
├── task.md               # Master Project Task List & Phase Tracker (This document)
└── README.md
```

---

## Phase 0: Workspace Initialization & Core Architecture Setup

> **Goal**: Establish monorepo structure, development environment, tooling pipelines, and architectural standards.

- [x] **0.1 Requirements & Tech Stack Agreement**
  - [x] Finalize PRD (`Sahay_PRD.md`)
  - [x] Finalize Technical Architecture & Stack (`Sahay_Tech_Stack.md`)
  - [x] Document Architecture Decisions (`Sahay_Architecture_Decisions.md`)

- [ ] **0.2 Monorepo Directory & Tooling Setup**
  - [ ] Initialize root monorepo `package.json` for workspace orchestration (`apps/dashboard`, `packages/*`).
  - [ ] Configure top-level `.gitignore` covering Python (`.venv`, `__pycache__`), Node (`node_modules`, `dist`), Android (`.gradle`, `build`), and environment secrets (`.env`).
  - [ ] Create folder structure for `apps/android`, `apps/dashboard`, `services/api`, `infra/supabase`, and `infra/docker`.

- [ ] **0.3 Environment Configuration & Secrets Management**
  - [ ] Create `.env.example` templates for root, `services/api`, and `apps/dashboard`.
  - [ ] Define environment variable definitions for Supabase URL, Supabase Anon Key, Supabase Service Role Key, Database URL, and FastAPI settings.

---

## Phase 1: Database & Backend Infrastructure (Supabase & PostgreSQL)

> **Goal**: Deploy PostgreSQL schemas, tables, index strategies, Row Level Security (RLS) policies, and Supabase Realtime configurations.

- [x] **1.1 Supabase CLI & Project Setup**
  - [x] Initialize Supabase in `infra/supabase` with `supabase init`.
  - [x] Configure `infra/supabase/config.toml` for local development.

- [x] **1.2 Database Migration Scripts**
  - [x] Create `infra/supabase/migrations/00001_initial_schema.sql` defining:
    - [x] `users`: Authentication mapping, user role enum (`citizen`, `volunteer_responder`, `professional_responder`, `commander`, `admin`).
    - [x] `devices`: Registered hardware IDs, device pseudonyms, public keys, and sequence counters.
    - [x] `incidents`: Central incident state (`incident_id`, `origin_device_id`, `incident_type`, `severity`, `status`, `location`, `victim_count`, `victim_condition`, `description`, `origin_sequence`, `ttl`, `signature`, `created_at`, `updated_at`).
    - [x] `incident_events`: Append-only event history for audit trails (`event_id`, `incident_id`, `event_type`, `actor_id`, `payload`, `created_at`).
    - [x] `responders`: Profile, team designation, unit capabilities, and current status (`available`, `assigned`, `en_route`, `on_scene`, `unavailable`).
    - [x] `assignments`: Incident claims (`assignment_id`, `incident_id`, `responder_id`, `claim_status`, `claimed_at`, `conflict_resolved_by`).
    - [x] `hazards`: Geolocation hazard reports (`hazard_id`, `hazard_type`, `severity`, `location`, `description`, `created_by`, `active`).
    - [x] `resources`: Available equipment, medical supplies, and emergency assets.
    - [x] `sync_receipts`: Idempotency tracking for gateway sync packets (`message_id`, `processed_at`, `status`).

- [x] **1.3 Row Level Security (RLS) & Security Policies**
  - [x] Create `infra/supabase/migrations/00002_rls_policies.sql`:
    - [x] Public/Citizen RLS rules for incident insertion and status reading.
    - [x] Responder RLS rules for claiming and updating assigned incidents.
    - [x] Commander/Admin full access RLS rules.

- [x] **1.4 Seed Data & Local Test Fixtures**
  - [x] Create `infra/supabase/seed.sql` with mock incidents, test responder accounts, hazards, and sample resource inventories.

---

## Phase 2: FastAPI Coordination Gateway & Sync Engine (`services/api/`)

> **Goal**: Build Python 3.14 / FastAPI ingestion backend to validate signatures, deduplicate DTN envelopes, reconcile offline claim conflicts, and write clean state into Supabase.

- [ ] **2.1 Service Initialization & Dependency Setup**
  - [ ] Initialize Python environment using `uv sync` in `services/api/`.
  - [ ] Configure `pyproject.toml` with FastAPI, Pydantic v2, SQLAlchemy 2.x / Supabase client, asyncpg, PyJWT, cryptography, pytest, Ruff, and mypy.
  - [ ] Set up application config module (`app/core/config.py`) reading environment variables.

- [ ] **2.2 Shared Protocol Envelope & Pydantic Schemas**
  - [ ] Implement `app/schemas/envelope.py`:
    - [ ] `MessageEnvelope`: `protocol_version`, `message_id`, `origin_device_id`, `origin_sequence`, `message_type`, `priority`, `created_at`, `ttl_seconds`, `hop_count`, `payload`, `signature`.
  - [ ] Implement payload schemas:
    - [ ] `IncidentCreatedPayload`, `IncidentUpdatedPayload`, `ClaimIntentPayload`, `ResponderStatusPayload`.

- [ ] **2.3 Cryptography & Anti-Replay Validation Module**
  - [ ] Implement `app/core/crypto.py`:
    - [ ] Ed25519 signature verification against originating device public key.
    - [ ] Device sequence number monotonicity check.
    - [ ] TTL and timestamp drift validation.

- [ ] **2.4 Database Access & Repository Layer**
  - [ ] Implement `app/db/session.py` for database connection management.
  - [ ] Implement `app/repositories/incident_repository.py`:
    - [ ] Atomic insert of new incidents and transaction logging in `incident_events`.
    - [ ] State transition updates with conflict checks.
  - [ ] Implement `app/repositories/claim_repository.py`:
    - [ ] Deterministic claim resolution logic (evaluating online claims vs. offline signed claim intents).

- [ ] **2.5 Edge Sync & Ingestion Engine**
  - [ ] Implement `app/services/sync_service.py`:
    - [ ] Packet deduplication against `sync_receipts`.
    - [ ] Batch processing of pushed DTN bundles from field gateways.
    - [ ] Generation of sync ACK responses containing server sequence cursors and backend updates to propagate back to the field.

- [ ] **2.6 REST API Routers & Endpoints**
  - [ ] `app/routers/sync.py`:
    - [ ] `POST /v1/sync/push`: Bulk upload offline message bundle.
    - [ ] `POST /v1/sync/pull`: Fetch server delta for offline distribution.
  - [ ] `app/routers/incidents.py`:
    - [ ] `POST /v1/incidents`: Direct SOS creation (when online).
    - [ ] `GET /v1/incidents`: Fetch active incidents with filters.
    - [ ] `POST /v1/incidents/{id}/claim`: Online atomic claim.
  - [ ] `app/routers/health.py`:
    - [ ] `GET /health/live` & `GET /health/ready`.

- [ ] **2.7 API Testing Suite**
  - [ ] Write unit tests for envelope validation, signature verification, and deduplication (`tests/test_crypto.py`, `tests/test_sync.py`).
  - [ ] Write integration tests for API routers using pytest and FastAPI TestClient.

---

## Phase 3: Android Native Field Client — Core & Offline Persistence (`apps/android/`)

> **Goal**: Build native Kotlin Android app with local Room DB, hardware Keystore security, dynamic questionnaires, and local offline SOS execution (<1s commit).

- [ ] **3.1 Android Project Scaffolding & Dependencies**
  - [ ] Initialize Android project (`apps/android`) with Gradle Kotlin DSL (`build.gradle.kts`).
  - [ ] Add dependencies: Jetpack Compose, Hilt (DI), Room DB, Kotlin Coroutines/Flow, AndroidX Lifecycle, Kotlinx Serialization, Security-Crypto.

- [ ] **3.2 Hardware Security & Android Keystore Integration**
  - [ ] Implement `security/KeystoreManager.kt`:
    - [ ] Generate EC/Ed25519 key pair in Android Keystore.
    - [ ] Securely sign outbound DTN message envelopes.
    - [ ] Export public key for device registration.

- [ ] **3.3 Local Room Database & Data Layer**
  - [ ] Create Room Entities (`data/local/entity/`):
    - [ ] `IncidentEntity`, `MessageEnvelopeEntity`, `SyncQueueEntity`, `ResponderStatusEntity`.
  - [ ] Create DAOs (`data/local/dao/`):
    - [ ] `IncidentDao`, `SyncQueueDao`, `MessageEnvelopeDao`.
  - [ ] Implement local monotonic sequence generator (`data/local/SequenceManager.kt`).

- [ ] **3.4 Dynamic SOS & Questionnaire UI (Jetpack Compose)**
  - [ ] Implement `ui/sos/SosScreen.kt`:
    - [ ] One-tap SOS trigger committing instantly (< 1s) to Room DB regardless of network.
  - [ ] Implement `ui/sos/QuestionnaireScreen.kt`:
    - [ ] Dynamic form post-SOS (victim count, medical condition, hazards, requested supplies).
  - [ ] Implement `ui/guidance/OfflineGuidanceScreen.kt`:
    - [ ] Preloaded first-aid and survival manuals available 100% offline.

- [ ] **3.5 Field Responder Workflow**
  - [ ] Implement `ui/responder/ResponderInboxScreen.kt`:
    - [ ] Local incident list sorted by proximity and severity.
  - [ ] Implement `ui/responder/ClaimWorkflow.kt`:
    - [ ] Creation of signed offline claim intent.
    - [ ] Status updates (`Available`, `En Route`, `On Scene`, `Resolved`).

---

## Phase 4: Android BLE Mesh & Store-Carry-Forward Transport (`apps/android/`)

> **Goal**: Build custom Bluetooth LE GATT transport adapter for peer discovery, inventory hashing, priority forwarding, and gateway sync.

- [ ] **4.1 Radio Permissions & Duty Cycle Service**
  - [ ] Implement `transport/ble/BlePermissionManager.kt` handling runtime permissions (Bluetooth Scan, Advertise, Connect, Fine Location).
  - [ ] Implement `service/MeshForegroundService.kt`:
    - [ ] Android Foreground Service keeping mesh active in background with battery-conscious duty cycling.

- [ ] **4.2 BLE Peer Discovery & GATT Engine**
  - [ ] Implement `transport/ble/BleAdvertiser.kt` & `transport/ble/BleScanner.kt`:
    - [ ] Advertise pseudonymous service UUIDs.
    - [ ] Discover nearby Sahay field nodes.
  - [ ] Implement `transport/ble/GattServerManager.kt` & `transport/ble/GattClientManager.kt`:
    - [ ] Establish bidirectional GATT connection for packet transfer.

- [ ] **4.3 Store-Carry-Forward (DTN) Protocol Manager**
  - [ ] Implement `transport/dtn/HandshakeManager.kt`:
    - [ ] Protocol version, pseudonymous ID, and clock offset exchange.
  - [ ] Implement `transport/dtn/InventoryExchange.kt`:
    - [ ] Exchange compact message hashes to request only missing packets.
  - [ ] Implement `transport/dtn/PriorityQueueManager.kt`:
    - [ ] Prioritize Critical SOS packets over routine telemetry.
    - [ ] Handle hop count increments, TTL decrement, and storage purging.

- [ ] **4.4 Gateway Detection & Auto-Sync Worker**
  - [ ] Implement `transport/gateway/ConnectivityObserver.kt`:
    - [ ] Detect active cellular / Wi-Fi internet connection.
  - [ ] Implement `transport/gateway/SyncWorker.kt` (WorkManager):
    - [ ] Push local pending queue to FastAPI `/v1/sync/push`.
    - [ ] Receive server ACK and store server delta back into local Room DB.

---

## Phase 5: Command Center Dashboard UI (`apps/dashboard/`)

> **Goal**: Build high-performance React + TypeScript + MapLibre GL JS web app with Supabase Realtime for live incident tracking, priority overrides, and dispatch coordination.

- [ ] **5.1 Frontend Scaffolding & Tooling**
  - [ ] Initialize React + TypeScript project with Vite (`apps/dashboard`).
  - [ ] Install dependencies: Supabase JS SDK, MapLibre GL JS, TanStack Query, Zustand, Tailwind CSS, shadcn/ui, Lucide Icons.

- [ ] **5.2 Supabase Client & Realtime Hooks**
  - [ ] Implement `src/lib/supabase.ts` initializing Supabase client.
  - [ ] Implement `src/hooks/useRealtimeIncidents.ts`:
    - [ ] Subscribe to PostgreSQL changes on `incidents` and `assignments` tables.
  - [ ] Implement `src/context/AuthContext.tsx` handling Commander & Admin authentication.

- [ ] **5.3 GIS Live Disaster Map**
  - [ ] Implement `src/components/map/DisasterMap.tsx`:
    - [ ] MapLibre GL JS setup with offline vector tile fallback.
    - [ ] Custom markers for P0/P1 incidents, active responders, reported hazards, and gateway locations.
    - [ ] Interactive popups showing victim count and triage status.

- [ ] **5.4 Incident Command & Human-in-the-Loop Triage Panel**
  - [ ] Implement `src/components/incidents/IncidentQueue.tsx`:
    - [ ] Filterable list by severity (`Critical`, `High`, `Medium`, `Low`) and status.
  - [ ] Implement `src/components/incidents/PriorityToggle.tsx`:
    - [ ] Interactive override allowing Incident Commander to assign P0 vs P1.
  - [ ] Implement `src/components/incidents/IncidentDetailModal.tsx`:
    - [ ] View questionnaire responses, victim notes, and audit timeline.

- [ ] **5.5 Anti-Collision Dispatch & Resource Manager**
  - [ ] Implement `src/components/dispatch/ResponderClaimTracker.tsx`:
    - [ ] Monitor active responder dispatches and highlight potential claim conflicts.
  - [ ] Implement `src/components/resources/ResourceAllocationPanel.tsx`:
    - [ ] Track team statuses (Medical, Fire, Search & Rescue) and assign to incidents.

---

## Phase 6: System Integration, Multi-Hop Testing & Gateway Convergence

> **Goal**: Validate end-to-end multi-hop DTN delivery, network partition recovery, deduplication, and deterministic conflict reconciliation.

- [ ] **6.1 Multi-Node Mesh Integration Tests**
  - [ ] Execute 2-Node direct P2P transport test (Device A SOS -> Device B BLE transfer).
  - [ ] Execute 3-Node hop test (Device A SOS -> Device B Relay -> Device C Gateway -> FastAPI Sync -> Supabase DB -> Command Dashboard).

- [ ] **6.2 Network Partition & Conflict Resolution Scenarios**
  - [ ] Simulate network partition (Devices operating offline in disconnected clusters).
  - [ ] Test offline duplicate claim intent resolution upon gateway reconnection.
  - [ ] Verify server ACK propagation backwards through the mesh to original sender.

- [ ] **6.3 Acceptance Criteria Audit**
  - [ ] Verify local SOS commit performance (< 1s).
  - [ ] Verify zero duplicate incident creation on duplicate packet delivery.
  - [ ] Verify command dashboard real-time updates and stale data indicators.

---

## Phase 7: Hardening, Observability & Production Readiness

> **Goal**: Secure cryptography, setup OpenTelemetry monitoring, build Docker containerization, and construct CI/CD pipelines.

- [ ] **7.1 Cryptographic & Threat Model Audit**
  - [ ] Test resistance to packet replay attacks using nonces and monotonic sequences.
  - [ ] Validate privacy preservation (pseudonymous device IDs over radios).

- [ ] **7.2 Observability & Telemetry**
  - [ ] Configure OpenTelemetry and Prometheus metrics in FastAPI (`services/api`).
  - [ ] Implement diagnostic log exporter in Android app for field troubleshooting.

- [ ] **7.3 Infrastructure & Containerization**
  - [ ] Finalize `infra/docker/docker-compose.yml` orchestrating FastAPI, Supabase local CLI, and Redis.

- [ ] **7.4 CI/CD Pipeline Configuration**
  - [ ] Create GitHub Actions workflow (`.github/workflows/ci.yml`) running:
    - [ ] Backend: `uv run ruff check`, `uv run mypy`, `uv run pytest`.
    - [ ] Web: `npm run lint`, `npm run build`, `npm run test`.
    - [ ] Android: `./gradlew test` and `./gradlew lint`.

---

## Maintenance & Tracking Instructions
- Mark items as completed `[x]` as implementation progresses.
- Keep `task.md` synchronized with commit milestones.
