# SAHAY — Project Implementation Roadmap & Task Tracker (`task.md`)

**Document Version:** 2.0  
**Date:** 15 August 2026  
**Status:** Active Execution Plan  

---

## Executive Summary & System Architecture Overview

**Sahay** is an offline-first emergency communication and response coordination platform engineered to function seamlessly during cellular outages, network congestion, and natural disasters. 

### Core Differentiators
1. **Offline-First Store-Carry-Forward Mesh**: Opportunistic Bluetooth LE (BLE) baseline + optional Wi-Fi multi-transport Delay-Tolerant Networking (DTN) across Android field devices.
2. **Instant SOS + Dynamic Triage**: Instant local commit (<1s) for single `incident_id` followed by structured victim questionnaire updates.
3. **Human-in-the-Loop Priority Command**: Automated severity scoring combined with commander override for Priority 0 (P0) vs Priority 1 (P1) triage on the Command Dashboard.
4. **Anti-Collision Responder Claims**: Server-side atomic claims combined with signed offline claim intents to prevent duplicate dispatches to the same victim site.
5. **Gateway Convergence & Reverse ACK Propagation**: Automatic sync via any connected Android device (opportunistic gateway) to Supabase & FastAPI, propagating server delivery ACKs back across the mesh.
6. **Accessibility-First Emergency UI & Stitch Screen Integration**: Persistent, zero-latency One-Tap SOS trigger accessible on all screens, powered by high-contrast Stitch design themes (`emerald_zenith` dark mode and `sahay_connectivity_system` light mode).

### Repository Layout & Planned Documentation Suite
```text
sahay/
├── apps/
│   ├── android/          # Native Android field node (Kotlin, Compose, Room, BLE/Wi-Fi Engine)
│   └── dashboard/        # Command Center Web UI (React, TypeScript, Vite, Tailwind, MapLibre, Supabase)
├── services/
│   └── api/              # FastAPI DTN Sync Gateway & Coordination Engine (Python 3.14, Pydantic v2)
├── infra/
│   ├── supabase/         # Supabase PostGIS SQL migrations, RLS policies, seed data, config
│   └── docker/           # Docker Compose setup for backend services & local dev
├── stitch_sahay_offline_messenger/ # Stitch UI Mockups, Design Tokens & Component Specs
│   ├── welcome_to_sahay/ / welcome_to_sahay_dark/       # Onboarding & Mesh Readiness UI
│   ├── nearby_devices/ / nearby_devices_dark/           # Peer Discovery Radar & Node List UI
│   ├── secure_pairing/ / secure_pairing_dark/           # Out-of-band Encrypted Pairing UI
│   ├── local_chat/ / local_chat_dark/                   # Local Mesh P2P Messaging & File Transfer UI
│   ├── transfer_status/ / transfer_status_dark/         # Link Metrics, Speed & Topology UI
│   ├── emerald_zenith/                                  # Dark Theme System Spec (Signal Emerald)
│   └── sahay_connectivity_system/                       # Light Theme System Spec (Connectivity Blue)
├── docs/
│   ├── Sahay_PRD.md                           # Master Product Requirements Document
│   ├── Sahay_Tech_Stack.md                    # Technology Stack & Tooling Guidelines
│   ├── Sahay_Architecture_Decisions.md        # System Baseline Architecture Decisions
│   ├── Sahay_DTN_Protocol.md                  # DTN Envelope & ACK Protocol Spec
│   ├── Sahay_Data_Model.md                    # PostgreSQL Schemas, Event Models & PostGIS Types
│   ├── Sahay_Security_Model.md                # Cryptography & Device Security Spec
│   ├── Sahay_Threat_Model.md                  # Threat Analysis & Attack Mitigation
│   ├── Sahay_BLE_Transport.md                 # BLE GATT Service Specs & Duty Cycling
│   ├── Sahay_Incident_State_Machine.md        # Lifecycle States & Transition Matrix
│   ├── Sahay_Offline_Strategy.md              # Opportunistic Gateway & Session Model
│   ├── Sahay_API_Specification.md             # FastAPI REST & Gateway Endpoints
│   └── Sahay_Testing_Strategy.md              # Integration, Scale & Mesh Testing Plan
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

- [x] **0.2 Monorepo Directory & Tooling Setup**
  - [x] Initialize root monorepo `package.json` for workspace orchestration (`apps/dashboard`, `packages/*`).
  - [x] Configure top-level `.gitignore` covering Python (`.venv`, `__pycache__`), Node (`node_modules`, `dist`), Android (`.gradle`, `build`), and environment secrets (`.env`).
  - [x] Create folder structure for `apps/android`, `apps/dashboard`, `services/api`, `infra/supabase`, and `infra/docker`.

- [x] **0.3 Environment Configuration & Secrets Management**
  - [x] Create `.env.example` templates for root, `services/api`, and `apps/dashboard`.
  - [x] Define environment variable definitions for Supabase URL, Supabase Anon Key, Supabase Service Role Key, Database URL, and FastAPI settings.

---

## Phase 1: Database & Backend Infrastructure (Supabase & PostgreSQL)

> **Goal**: Deploy PostgreSQL PostGIS schemas, tables, index strategies, Row Level Security (RLS) policies, and Supabase Realtime configurations.

- [x] **1.1 Supabase CLI & Project Setup**
  - [x] Initialize Supabase in `infra/supabase` with `supabase init`.
  - [x] Configure `infra/supabase/config.toml` for local development.

- [x] **1.2 Database Migration Scripts & PostGIS Integration**
  - [x] Create `infra/supabase/migrations/00001_initial_schema.sql` defining:
    - [x] PostGIS extension enablement (`CREATE EXTENSION IF NOT EXISTS postgis;`).
    - [x] `users`: Authentication mapping, user role enum (`citizen`, `volunteer_responder`, `professional_responder`, `commander`, `admin`).
    - [x] `devices`: Registered hardware IDs, device pseudonyms, public keys, and sequence counters.
    - [x] `incidents`: Central incident state (`incident_id`, `origin_device_id`, `incident_type`, `severity`, `status`, `location` PostGIS geography, `victim_count`, `victim_condition`, `description`, `origin_sequence`, `ttl`, `signature`, `created_at`, `updated_at`).
    - [x] `incident_events`: Append-only event history for audit trails (`event_id`, `incident_id`, `event_type`, `actor_id`, `payload`, `created_at`).
    - [x] `responders`: Profile, team designation, unit capabilities (`medical`, `trauma`, `fire`, `search_rescue`, `structural_rescue`, `water_rescue`, `transport`), and current status (`available`, `assigned`, `en_route`, `on_scene`, `unavailable`).
    - [x] `assignments`: Incident claims (`assignment_id`, `incident_id`, `responder_id`, `claim_status`, `claimed_at`, `conflict_resolved_by`).
    - [x] `hazards`: Geolocation hazard reports (`hazard_id`, `hazard_type`, `severity`, `location` PostGIS geography, `description`, `created_by`, `active`).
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

> **Goal**: Build Python 3.14 / FastAPI ingestion backend to validate signatures, deduplicate DTN envelopes, reconcile offline claim conflicts, propagate ACKs, and write clean state into Supabase.

- [ ] **2.1 Service Initialization & Dependency Setup**
  - [ ] Initialize Python environment using `uv sync` in `services/api/`.
  - [ ] Configure `pyproject.toml` with FastAPI, Pydantic v2, SQLAlchemy 2.x / Supabase client, asyncpg, PyJWT, cryptography, pytest, Ruff, and mypy.
  - [ ] Set up application config module (`app/core/config.py`) reading environment variables.

- [ ] **2.2 Shared Protocol Envelope & Pydantic Schemas**
  - [ ] Implement `app/schemas/envelope.py`:
    - [ ] `MessageEnvelope`: `protocol_version`, `message_id`, `origin_device_id`, `origin_sequence`, `message_type`, `priority`, `created_at`, `ttl_seconds`, `hop_count`, `payload`, `signature`.
  - [ ] Implement payload schemas:
    - [ ] `IncidentCreatedPayload`, `IncidentUpdatedPayload`, `ClaimIntentPayload`, `ResponderStatusPayload`, `DeliveryAckPayload`.

- [ ] **2.3 Design Specifications & Protocol Documentation**
  - [ ] Create `docs/Sahay_Incident_State_Machine.md` defining explicit state machine (`CREATED` -> `TRIAGED` -> `ASSIGNED` -> `EN_ROUTE` -> `ON_SCENE` -> `RESOLVED`, `CANCELLED`, `REASSIGNED`, `UNABLE_TO_REACH`, `EXPIRED`).
  - [ ] Create `docs/Sahay_DTN_Protocol.md` defining deterministic conflict resolution rules (ordering rules, claim precedence, tie-breaking, commander override, stale/out-of-order event handling) and reverse ACK propagation mechanics.

- [ ] **2.4 Cryptography & Anti-Replay Validation Module**
  - [ ] Implement `app/core/crypto.py`:
    - [ ] Ed25519 signature verification against originating device public key.
    - [ ] Device sequence number monotonicity check.
    - [ ] TTL and timestamp drift validation.

- [ ] **2.5 Database Access & Repository Layer**
  - [ ] Implement `app/db/session.py` for database connection management.
  - [ ] Implement `app/repositories/incident_repository.py`:
    - [ ] Atomic insert of new incidents and transaction logging in `incident_events`.
    - [ ] State transition updates with conflict checks.
  - [ ] Implement `app/repositories/claim_repository.py`:
    - [ ] Deterministic claim resolution logic (evaluating online claims vs. offline signed claim intents).

- [ ] **2.6 Edge Sync & Ingestion Engine**
  - [ ] Implement `app/services/sync_service.py`:
    - [ ] Packet deduplication against `sync_receipts`.
    - [ ] Batch processing of pushed DTN bundles from opportunistic field gateways.
    - [ ] Generation of server delivery ACK packets to propagate back through the mesh to originating devices.

- [ ] **2.7 REST API Routers & Endpoints**
  - [ ] `app/routers/sync.py`:
    - [ ] `POST /v1/sync/push`: Bulk upload offline message bundle.
    - [ ] `POST /v1/sync/pull`: Fetch server delta for offline distribution.
  - [ ] `app/routers/incidents.py`:
    - [ ] `POST /v1/incidents`: Direct SOS creation (when online).
    - [ ] `GET /v1/incidents`: Fetch active incidents with filters.
    - [ ] `POST /v1/incidents/{id}/claim`: Online atomic claim.
  - [ ] `app/routers/health.py`:
    - [ ] `GET /health/live` & `GET /health/ready`.

- [ ] **2.8 API Testing Suite**
  - [ ] Write unit tests for envelope validation, signature verification, and deduplication (`tests/test_crypto.py`, `tests/test_sync.py`).
  - [ ] Write integration tests for API routers using pytest and FastAPI TestClient.

---

## Phase 3: Android Native Field Client — Core & Offline Persistence (`apps/android/`)

> **Goal**: Build native Kotlin Android app with local Room DB, hardware Keystore security, dynamic questionnaires, signed offline responder workflows, and local offline SOS execution (<1s commit).

- [ ] **3.1 Android Project Scaffolding & Dependencies**
  - [ ] Initialize Android project (`apps/android`) with Gradle Kotlin DSL (`build.gradle.kts`).
  - [ ] Add dependencies: Jetpack Compose, Hilt (DI), Room DB, Kotlin Coroutines/Flow, AndroidX Lifecycle, Kotlinx Serialization, Security-Crypto.

- [ ] **3.2 Hardware Security & Android Keystore Integration**
  - [ ] Implement `security/KeystoreManager.kt`:
    - [ ] Generate EC/Ed25519 key pair in Android Keystore.
    - [ ] Securely sign outbound DTN message envelopes and offline responder actions.
    - [ ] Export public key for device registration.

- [ ] **3.3 Local Room Database & Data Layer**
  - [ ] Create Room Entities (`data/local/entity/`):
    - [ ] `IncidentEntity`, `MessageEnvelopeEntity`, `SyncQueueEntity`, `ResponderStatusEntity`, `AckReceiptEntity`.
  - [ ] Create DAOs (`data/local/dao/`):
    - [ ] `IncidentDao`, `SyncQueueDao`, `MessageEnvelopeDao`, `AckReceiptDao`.
  - [ ] Implement local monotonic sequence generator (`data/local/SequenceManager.kt`).

- [ ] **3.4 Dynamic SOS & Questionnaire UI (Jetpack Compose)**
  - [ ] Implement `ui/sos/SosScreen.kt`:
    - [ ] One-tap SOS trigger committing instantly (< 1s) to Room DB regardless of network, generating unique `incident_id`.
  - [ ] Implement `ui/sos/QuestionnaireScreen.kt`:
    - [ ] Dynamic form post-SOS creating update events (`QUESTIONNAIRE_UPDATED`) linked to existing `incident_id`.
  - [ ] Implement `ui/guidance/OfflineGuidanceScreen.kt`:
    - [ ] Basic offline status display and emergency coordinate viewer (**Note: Comprehensive offline guidance manuals deferred to V2**).

- [ ] **3.5 Field Responder Workflow & Signed Offline Actions**
  - [ ] Implement `ui/responder/ResponderInboxScreen.kt`:
    - [ ] Local incident list sorted by proximity and severity.
  - [ ] Implement `ui/responder/ClaimWorkflow.kt`:
    - [ ] Creation of signed offline claim intent and status transition updates (`Available`, `Assigned`, `En Route`, `On Scene`, `Resolved`).

- [ ] **3.6 Stitch UI Design System Integration & Accessibility-First Screen Adoption**
  - [ ] Build Jetpack Compose theme mapping Stitch design tokens (`emerald_zenith` dark mode Signal Emerald `#10B981` / `#171717` for lights-out emergency environments; `sahay_connectivity_system` light mode Connectivity Blue `#2563EB`; JetBrains Mono technical metadata typography; 4px baseline grid).
  - [ ] Implement persistent, non-blocking floating SOS action overlay available across ALL secondary view navigation graphs, ensuring <1s SOS trigger accessibility regardless of current feature view.
  - [ ] Adapt `ui/welcome/WelcomeScreen.kt` (from `welcome_to_sahay`): Offline mesh onboarding, zero-infra status banner, E2E encryption badges, and quick-start actions.
  - [ ] Adapt `ui/mesh/NearbyDevicesScreen.kt` (from `nearby_devices`): Radar scan visualization, discovered node cards (`NODE-84A2`), signal strength indicator (-dBm), and transport tags (BLE / Wi-Fi Direct).
  - [ ] Adapt `ui/mesh/SecurePairingScreen.kt` (from `secure_pairing`): Out-of-band pin verification, key pair exchange modal, and encrypted peer bridge initialization.
  - [ ] Adapt `ui/chat/LocalChatScreen.kt` (from `local_chat`): Offline peer/responder messaging stream, file attachment progress bar, and server ACK delivery badges (`done_all`).
  - [ ] Adapt `ui/mesh/TransferStatusScreen.kt` (from `transfer_status`): Real-time link metrics (Mbps, dBm), DTN packet queue progress, and network topology visualizer.

---

## Phase 4: Android Multi-Transport Mesh & Store-Carry-Forward Engine (`apps/android/`)

> **Goal**: Build multi-transport DTN engine (BLE baseline + optional Wi-Fi) with opportunistic gateway discovery, battery-aware operating modes, mesh observability, and delivery ACK propagation.

- [ ] **4.1 Radio Permissions & Duty Cycle Service**
  - [ ] Implement `transport/ble/BlePermissionManager.kt` handling runtime permissions (Bluetooth Scan, Advertise, Connect, Fine Location).
  - [ ] Implement `service/MeshForegroundService.kt`:
    - [ ] Android Foreground Service with Battery Operating Modes (`NORMAL`, `LOW BATTERY`, `CRITICAL BATTERY`, `EXTREME BATTERY`).

- [ ] **4.2 BLE Peer Discovery & Multi-Transport Engine**
  - [ ] Implement `transport/ble/BleAdvertiser.kt` & `transport/ble/BleScanner.kt`:
    - [ ] Advertise pseudonymous service UUIDs and opportunistic gateway availability flags.
    - [ ] Discover nearby Sahay field nodes.
  - [ ] Implement `transport/ble/GattServerManager.kt` & `transport/ble/GattClientManager.kt`:
    - [ ] Establish bidirectional GATT connection for BLE baseline packet transfer.
  - [ ] Implement `transport/wifi/WifiTransportAdapter.kt` (Optional Wi-Fi secondary transport for bulk sync).

- [ ] **4.3 Store-Carry-Forward (DTN) Protocol Manager**
  - [ ] Implement `transport/dtn/HandshakeManager.kt`:
    - [ ] Protocol version, pseudonymous ID, gateway status, and clock offset exchange.
  - [ ] Implement `transport/dtn/InventoryExchange.kt`:
    - [ ] Exchange compact message hashes to request missing packets and delivery ACKs.
  - [ ] Implement `transport/dtn/PriorityQueueManager.kt`:
    - [ ] Prioritize Critical SOS packets over routine telemetry.
    - [ ] Terminate forwarding upon receiving server ACK receipt, TTL expiration, or hop count limit.

- [ ] **4.4 Opportunistic Gateway Detection & Auto-Sync Worker**
  - [ ] Implement `transport/gateway/ConnectivityObserver.kt`:
    - [ ] Detect active cellular / Wi-Fi internet connection and advertise gateway status.
  - [ ] Implement `transport/gateway/SyncWorker.kt` (WorkManager):
    - [ ] Opportunistic gateway push to FastAPI `/v1/sync/push`.
    - [ ] Store server delivery ACKs and route back into DTN mesh for origin feedback.

- [ ] **4.5 On-Device Mesh Observability UI**
  - [ ] Implement `ui/diagnostics/MeshDiagnosticsScreen.kt`:
    - [ ] Display active peers discovered, local queue size, forwarded/dropped/expired message metrics, battery mode, and last gateway sync time.

---

## Phase 5: Command Center Dashboard UI (`apps/dashboard/`)

> **Goal**: Build React + TypeScript + MapLibre GL JS web app with Supabase Realtime for live incident tracking, human-in-the-loop priority overrides, PostGIS spatial clustering, and responder capability dispatch.

- [ ] **5.1 Frontend Scaffolding & Tooling**
  - [ ] Initialize React + TypeScript project with Vite (`apps/dashboard`).
  - [ ] Install dependencies: Supabase JS SDK, MapLibre GL JS, TanStack Query, Zustand, Tailwind CSS, shadcn/ui, Lucide Icons.

- [ ] **5.2 Supabase Client & Realtime Hooks**
  - [ ] Implement `src/lib/supabase.ts` initializing Supabase client.
  - [ ] Implement `src/hooks/useRealtimeIncidents.ts`:
    - [ ] Subscribe to PostgreSQL changes on `incidents` and `assignments` tables.
  - [ ] Implement `src/context/AuthContext.tsx` handling Commander & Admin authentication.

- [ ] **5.3 GIS Live Disaster Map & Spatial Clustering**
  - [ ] Implement `src/components/map/DisasterMap.tsx`:
    - [ ] MapLibre GL JS setup with spatial rendering (**Note: Full offline vector tiles deferred to V2**; V1 uses online tiles + offline raw coordinate/accuracy rendering).
    - [ ] PostGIS spatial incident clustering (~100m proximity threshold) for UI grouping.
    - [ ] Custom markers for P0/P1 incidents, active responders, reported hazards, and opportunistic gateway locations.

- [ ] **5.4 Incident Command & Human-in-the-Loop Triage Panel**
  - [ ] Implement `src/components/incidents/IncidentQueue.tsx`:
    - [ ] Filterable list by severity (`Critical`, `High`, `Medium`, `Low`) and lifecycle status (`CREATED`, `TRIAGED`, `ASSIGNED`, `EN_ROUTE`, `ON_SCENE`, `RESOLVED`, `EXPIRED`).
  - [ ] Implement `src/components/incidents/PriorityToggle.tsx`:
    - [ ] Interactive override allowing Incident Commander to assign P0 vs P1.
  - [ ] Implement `src/components/incidents/IncidentDetailModal.tsx`:
    - [ ] View questionnaire responses, victim notes, delivery ACK status, and audit timeline.

- [ ] **5.5 Anti-Collision Dispatch & Capability Resource Allocation**
  - [ ] Implement `src/components/dispatch/ResponderClaimTracker.tsx`:
    - [ ] Monitor active responder dispatches and highlight potential claim conflicts.
  - [ ] Implement `src/components/resources/ResourceAllocationPanel.tsx`:
    - [ ] Match responder capabilities (`Medical`, `Trauma`, `Fire`, `Search & Rescue`, `Structural Rescue`, `Water Rescue`, `Transport`) against incident requirements.

---

## Phase 6: System Integration, Multi-Hop Testing & Gateway Convergence

> **Goal**: Validate end-to-end multi-hop DTN delivery, network partition recovery, deduplication, delivery ACK propagation, scale benchmarking, and deterministic conflict reconciliation.

- [ ] **6.1 Multi-Node Mesh Integration Tests**
  - [ ] Execute 2-Node direct P2P transport test (Device A SOS -> Device B BLE transfer).
  - [ ] Execute 3-Node hop test (Device A SOS -> Device B Relay -> Device C Opportunistic Gateway -> FastAPI Sync -> Supabase DB -> Command Dashboard).

- [ ] **6.2 Network Partition, Delivery ACK & Scenario Testing**
  - [ ] Test complete internet outage and disconnected cluster operation.
  - [ ] Test offline duplicate claim intent resolution upon gateway reconnection.
  - [ ] Verify server delivery ACK propagation backwards through the mesh to original sender.
  - [ ] Test gateway disappearing mid-sync scenario.
  - [ ] Test phone restart queue persistence and out-of-order event reconciliation.

- [ ] **6.3 Scale Benchmarking & Acceptance Criteria Audit**
  - [ ] Execute scale benchmark tests (10 devices, 100 devices, 1,000 devices).
  - [ ] Verify local SOS commit performance (< 1s).
  - [ ] Verify zero duplicate incident creation on duplicate packet delivery.
  - [ ] Verify command dashboard real-time updates and spatial clustering.

---

## Phase 7: Hardening, Observability & Threat Model Documentation

> **Goal**: Document threat model, setup OpenTelemetry monitoring, build Docker containerization, and construct CI/CD pipelines.

- [ ] **7.1 Cryptographic & Threat Model Audit**
  - [ ] Create `docs/Sahay_Threat_Model.md` documenting mitigation for replay attacks, fake devices, fake SOS, claim hijacking, location spoofing, and key revocation.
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
