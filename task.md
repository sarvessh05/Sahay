# SAHAY — Project Implementation Roadmap & Task Tracker (`task.md`)

**Document Version:** 2.3  
**Date:** 06 September 2026  
**Status:** Active Master Execution Plan (Streamlined Emergency SOS Architecture)  

---

## Executive Summary & System Architecture Overview

**Sahay** is an offline-first emergency communication and response coordination platform engineered to function seamlessly during cellular outages, network congestion, and natural disasters. 

### Core Development Philosophy: UI/UX-First Approach
1. **Executable Interface Specifications**: Build complete visual interfaces for both field nodes (Android Compose) and command centers (Web Dashboard) prior to backend API integration.
2. **Visual & Scenario Testing**: Eliminate reliance on manual API clients (e.g. Postman); test complete data flows interactively using stateful mock ViewModels, mock state providers, and real visual UI components.
3. **Prevent Schema Misalignment**: Using UI screens as the primary contract ensures database models and API endpoints capture 100% of required UI data fields, status indicators, and state transitions without missing edge cases.

### Core Differentiators
1. **Offline-First Store-Carry-Forward Mesh**: Opportunistic Bluetooth LE (BLE) baseline + optional Wi-Fi multi-transport Delay-Tolerant Networking (DTN) running 100% automatically in the background on Android field devices.
2. **Instant 2-Step SOS + Dynamic Triage**: Instant local commit (<1s) for single `incident_id` using a 2-step anti-misclick double-tap flow with haptic vibration, followed by a non-mandatory 3-step triage questionnaire wizard with t=180s partial auto-commit for unconscious victim protection.
3. **SOS Hop Relay & Dispatch Status Tracker**: Real-time 4-stage visual timeline tracking Local Commit (<1s) ➔ Mesh Hop Relays ➔ Gateway Sync & Server ACK ➔ Responder Dispatch Notification (*"Help En Route"*), providing immediate psychological relief to victims during blackouts.
4. **Human-in-the-Loop Priority Command**: Automated severity scoring combined with commander override for Priority 0 (P0) vs Priority 1 (P1) triage on the Command Dashboard.
5. **Anti-Collision Responder Claims**: Server-side atomic claims combined with signed offline claim intents to prevent duplicate dispatches to the same victim site.
6. **Reverse ACK & Dispatch Propagation**: Automatic sync via any connected Android device (opportunistic gateway) to Supabase & FastAPI, propagating server delivery ACKs and responder dispatch alerts backwards across the mesh.
7. **Accessibility-First Emergency UI & Stitch Theme Integration**: Persistent, zero-latency One-Tap SOS trigger accessible on all screens, powered by fixed high-contrast Stitch design themes (`emerald_zenith` dark mode Signal Emerald `#10B981` / Charcoal `#171717` and `sahay_connectivity_system` light mode Connectivity Blue `#2563EB` / White `#F8F9FA`, with disabled dynamic wallpaper colors).
8. **Single Unified App Architecture with First-Launch Persona Setup**: Single Android APK deployment. On first launch, user selects **Citizen** (zero-auth, instant <1s SOS access) or **Responder** (authenticated profile setup). Enables off-duty emergency personnel or spontaneous community volunteers to elevate to Responder Mode on the spot while offline during disasters.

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
│   ├── transfer_status/ / transfer_status_dark/         # Link Metrics, Hop Status & Topology UI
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
├── decision.md           # Architecture Decision Log
├── changes.md            # Code Change & Concept Explanation Log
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

## Phase 1: Database & Backend Infrastructure Baseline (Supabase & PostgreSQL)

> **Goal**: Deploy PostgreSQL PostGIS schemas, tables, index strategies, Row Level Security (RLS) policies, and Supabase Realtime configurations.

- [x] **1.1 Supabase CLI & Project Setup**
  - [x] Initialize Supabase in `infra/supabase` with `supabase init`.
  - [x] Configure `infra/supabase/config.toml` for local development.

- [x] **1.2 Database Migration Scripts & PostGIS Integration**
  - [x] Create `infra/supabase/migrations/00001_initial_schema.sql` defining PostGIS extensions, `users`, `devices`, `incidents`, `incident_events`, `responders`, `assignments`, `hazards`, `resources`, and `sync_receipts`.

- [x] **1.3 Row Level Security (RLS) & Security Policies**
  - [x] Create `infra/supabase/migrations/00002_rls_policies.sql` for Public, Responder, and Commander access rules.

- [x] **1.4 Seed Data & Local Test Fixtures**
  - [x] Create `infra/supabase/seed.sql` with mock incidents, test responder accounts, hazards, and sample resource inventories.

---

## Phase 2: Android Native Field Client — Streamlined Emergency UI Suite (`apps/android/`)

> **Goal**: Build native Android client screens focused purely on Emergency SOS, Triage, Status Tracking, and Responder workflows, eliminating unnecessary chat and manual pairing screens.

- [ ] **2.1 Dependency Catalog & Stitch Theme System**
  - [x] Add Jetpack Compose, Navigation Compose, ViewModel Compose, Room DB, Material Icons Extended to `build.gradle.kts` and `libs.versions.toml`.
  - [x] Implement `ui/theme/` mapping Stitch tokens: `emerald_zenith` dark theme (`#10B981` / `#171717`), `sahay_connectivity_system` light theme (`#2563EB` / `#F8F9FA`), Monospace typography for metadata, and `dynamicColor = false`.

- [ ] **2.2 Emergency SOS & Dynamic Triage Questionnaire UI**
  - [x] Implement `ui/components/SosButton.kt`: 2-step anti-misclick double-tap SOS trigger with haptic feedback, radar pulse animation, 5s countdown safety auto-cancel, and instant (<1s) local commit.
  - [x] Implement `ui/screens/QuestionnaireScreen.kt`: Dynamic 3-step non-mandatory card wizard post-SOS (Victim count chips 1/2-5/5+, condition chips Medical/Trapped/Water/Fire, landmark text input, `SKIP / EXIT`, and t=180s auto-commit rule).
  - [x] Implement `ui/components/StatusBar.kt`: Network simulation status bar banner (`OFFLINE MESH`, `SEARCHING GATEWAY`, `CLOUD CONNECTED`).
  - [x] Implement `MainActivity.kt`: Core interactive app prototype assembly.

- [x] **2.3 Onboarding & Mesh Readiness Screen**
  - [x] Adapt `ui/welcome/WelcomeScreen.kt` (from `welcome_to_sahay`):
    - [x] Tactical HD background asset (`mesh_background.jpg`), dark vignette gradient overlays, animated radar pulse ripples.
    - [x] Live LED status bar banner (`MESH ENGINE ACTIVE`), zero-infrastructure bento badges, E2E encryption badges, and "Get Started" main action button.

- [x] **2.4 SOS Hop Relay & Dispatch Status Tracker**
  - [x] Adapt `ui/status/SosStatusScreen.kt` (re-scoped from `transfer_status`):
    - [x] Real-time 4-stage visual timeline:
      1. `[✓] Local SOS Commit` (<1s in Room DB)
      2. `[✓] Mesh Hop Relays` (P2P BLE transfer acknowledgments)
      3. `[✓] Gateway Sync & Server ACK` (Reverse delivery ACK propagation)
      4. `[🚨] Help En Route` (Responder claim & dispatch notification with unit name & ETA)
    - [x] Minimal mesh topology & transfer queue visualizer.

- [x] **2.5 First-Launch Persona Selection & Field Responder UI**
  - [x] Implement `ui/welcome/PersonaSelectionScreen.kt` (First-Boot Screen):
    - [x] Role cards: **Citizen Mode** (zero-auth instant <1s emergency SOS) vs **Responder Mode** (authenticated profile with PIN / QR credentials).
    - [x] Offline Field Elevation toggle in app settings to let authorized volunteers switch to Responder Mode on the spot during active disasters.
  - [x] Adapt `ui/responder/ResponderInboxScreen.kt`: Incident inbox list sorted by proximity, severity badges, and status tags.
  - [x] Adapt `ui/responder/ClaimWorkflow.kt`: Claim modal with signed offline claim intent button and status transitions (`Available`, `Assigned`, `En Route`, `On Scene`, `Resolved`).

- [x] **2.6 Main Navigation & Persistent SOS Action Overlay**
  - [x] Implement `ui/navigation/NavGraph.kt` linking all screens via bottom navigation bar:
    1. **Citizen Emergency** (SOS & Triage)
    2. **Mesh Readiness** (Welcome & Onboarding)
    3. **SOS Status Tracker** (Hop Relays & Dispatch Status)
    4. **Responder View** (Incident Inbox & Claims - Gated: ONLY visible in Responder Mode)
  - [x] Ensure persistent Floating Action SOS button overlay remains visible and actionable (<1s response) across all secondary screens for both Citizens and Responders.

---

## Phase 3: Command Center Dashboard UI/UX (`apps/dashboard/`)

> **Goal**: Build React + TypeScript + MapLibre GL JS web app UI/UX with realistic mock state data to visually validate command center operations before connecting backend services.

- [ ] **3.1 Web App Scaffolding & Component Library**
  - [ ] Initialize React + TypeScript project with Vite (`apps/dashboard`).
  - [ ] Install dependencies: MapLibre GL JS, TanStack Query, Zustand, Tailwind CSS, shadcn/ui, Lucide Icons.

- [ ] **3.2 GIS Live Disaster Map & Spatial Rendering UI**
  - [ ] Implement `src/components/map/DisasterMap.tsx`:
    - [ ] MapLibre GL JS setup with spatial incident markers.
    - [ ] Spatial incident clustering (~100m proximity threshold) display.
    - [ ] Custom markers for P0/P1 incidents, active responders, reported hazards, and opportunistic gateways.

- [ ] **3.3 Incident Command & Human-in-the-Loop Triage Panel UI**
  - [ ] Implement `src/components/incidents/IncidentQueue.tsx`:
    - [ ] Filterable list by severity (`Critical`, `High`, `Medium`, `Low`) and lifecycle status (`CREATED`, `TRIAGED`, `ASSIGNED`, `EN_ROUTE`, `ON_SCENE`, `RESOLVED`, `EXPIRED`).
  - [ ] Implement `src/components/incidents/PriorityToggle.tsx`:
    - [ ] Interactive override allowing Incident Commander to switch P0 vs P1.
  - [ ] Implement `src/components/incidents/IncidentDetailModal.tsx`:
    - [ ] View questionnaire responses, victim notes, delivery ACK status, and audit timeline.

- [ ] **3.4 Anti-Collision Dispatch & Resource Allocation UI**
  - [ ] Implement `src/components/dispatch/ResponderClaimTracker.tsx`:
    - [ ] Monitor active responder dispatches and render conflict warnings for double claims.
  - [ ] Implement `src/components/resources/ResourceAllocationPanel.tsx`:
    - [ ] Capability matching matrix (`Medical`, `Trauma`, `Fire`, `Search & Rescue`, `Structural Rescue`, `Water Rescue`, `Transport`).

---

## Phase 4: Android Core Architecture, Persistence & Keystore Integration (`apps/android/`)

> **Goal**: Connect Android UI screens to local Room DB persistence, Kotlin ViewModels, and hardware Keystore cryptographic envelope signing.

- [ ] **4.1 Hardware Security & Keystore Integration**
  - [ ] Implement `security/KeystoreManager.kt`:
    - [ ] Generate EC/Ed25519 key pair inside Android Keystore.
    - [ ] Implement `security/EnvelopeSigner.kt` to sign outbound DTN message envelopes and offline responder actions.

- [ ] **4.2 Room Database & Persistence Layer**
  - [ ] Create Room Entities (`data/local/entity/`): `IncidentEntity`, `MessageEnvelopeEntity`, `SyncQueueEntity`, `ResponderStatusEntity`, `AckReceiptEntity`.
  - [ ] Create DAOs (`data/local/dao/`): `IncidentDao`, `SyncQueueDao`, `MessageEnvelopeDao`, `AckReceiptDao`.
  - [ ] Implement `data/local/SequenceManager.kt` for local monotonic sequence numbers.
  - [ ] Connect Room DAOs to UI screens for persistent local storage.

- [ ] **4.3 ViewModels & App State Management**
  - [ ] Implement `ui/viewmodel/CitizenViewModel.kt` (SOS, hold timers, triage persistence).
  - [ ] Implement `ui/viewmodel/SosStatusViewModel.kt` (Local commit state, hop relay counters, delivery ACKs, responder dispatch alerts).
  - [ ] Implement `ui/viewmodel/ResponderViewModel.kt` (Offline claim intents & status tracking).

---

## Phase 5: FastAPI Coordination Gateway & DTN Protocol Backend (`services/api/`)

> **Goal**: Build Python 3.14 / FastAPI ingestion backend to validate signatures, deduplicate DTN envelopes, reconcile offline claim conflicts, generate reverse ACKs, and write clean state into Supabase.

- [ ] **5.1 Service Initialization & Dependency Setup**
  - [ ] Initialize Python environment using `uv sync` in `services/api/`.
  - [ ] Configure `pyproject.toml` with FastAPI, Pydantic v2, SQLAlchemy 2.x / Supabase client, asyncpg, PyJWT, cryptography, pytest, Ruff, and mypy.
  - [ ] Set up application config module (`app/core/config.py`).

- [ ] **5.2 Shared Protocol Envelope & Emergency Pydantic Schemas**
  - [ ] Implement `app/schemas/envelope.py` for `MessageEnvelope` and core emergency payload schemas:
    - [ ] `IncidentCreatedPayload`, `IncidentUpdatedPayload`, `ClaimIntentPayload`, `DeliveryAckPayload`, `ResponderDispatchedPayload`.

- [ ] **5.3 Protocol Docs & Incident State Machine**
  - [ ] Create `docs/Sahay_Incident_State_Machine.md` and `docs/Sahay_DTN_Protocol.md` (defining state machine, deterministic conflict resolution, t=180s auto-commit, and reverse ACK propagation mechanics).

- [ ] **5.4 Cryptography & Anti-Replay Module**
  - [ ] Implement `app/core/crypto.py` for Ed25519 signature verification, sequence monotonicity checks, and TTL/timestamp validation.

- [ ] **5.5 Database Repositories & Reverse ACK Ingestion Engine**
  - [ ] Implement `app/db/session.py`, `app/repositories/incident_repository.py`, and `app/repositories/claim_repository.py`.
  - [ ] Implement `app/services/sync_service.py`:
    - [ ] Packet deduplication against `sync_receipts`.
    - [ ] Atomic insert into Supabase database.
    - [ ] Generation of signed `DeliveryAckPayload` and `ResponderDispatchedPayload` to propagate back through opportunistic field gateways and mesh nodes to originating victim devices.

- [ ] **5.6 REST API Routers & Testing Suite**
  - [ ] Implement `app/routers/sync.py` (`POST /v1/sync/push`, `POST /v1/sync/pull`).
  - [ ] Implement `app/routers/incidents.py` (`POST /v1/incidents`, `GET /v1/incidents`, `POST /v1/incidents/{id}/claim`).
  - [ ] Write unit & integration tests (`tests/test_crypto.py`, `tests/test_sync.py`).

---

## Phase 6: Android Multi-Transport Mesh & Store-Carry-Forward Engine (`apps/android/`)

> **Goal**: Build background multi-transport DTN engine (BLE baseline + optional Wi-Fi) with opportunistic gateway discovery, battery-aware duty cycling, mesh observability, and delivery ACK propagation.

- [ ] **6.1 Radio Permissions & Duty Cycle Service**
  - [ ] Implement `transport/ble/BlePermissionManager.kt` handling runtime Bluetooth permissions.
  - [ ] Implement `service/MeshForegroundService.kt` with battery operating modes (`NORMAL`, `LOW BATTERY`, `CRITICAL BATTERY`, `EXTREME BATTERY`).

- [ ] **6.2 Background BLE Peer Discovery & Multi-Transport Engine**
  - [ ] Implement `BleAdvertiser.kt` & `BleScanner.kt` for pseudonymous UUID advertising and gateway flags.
  - [ ] Implement `GattServerManager.kt` & `GattClientManager.kt` for bidirectional GATT packet transfer.
  - [ ] Implement `WifiTransportAdapter.kt` (Optional Wi-Fi secondary transport).

- [ ] **6.3 Store-Carry-Forward (DTN) Protocol Engine**
  - [ ] Implement `HandshakeManager.kt`, `InventoryExchange.kt`, and `PriorityQueueManager.kt` (SOS priority over telemetry, forwarding termination on server ACK or TTL expiry).

- [ ] **6.4 Opportunistic Gateway Detection & Auto-Sync Worker**
  - [ ] Implement `ConnectivityObserver.kt` and `SyncWorker.kt` (WorkManager for background push/pull with FastAPI and server ACK propagation back to origin).

- [ ] **6.5 On-Device Mesh Diagnostics Screen**
  - [ ] Implement `ui/diagnostics/MeshDiagnosticsScreen.kt` for monitoring active peers, local queue size, forwarding metrics, battery modes, and last sync time.

---

## Phase 7: System Integration, Multi-Hop Testing & Gateway Convergence

> **Goal**: Validate end-to-end multi-hop DTN delivery, network partition recovery, deduplication, delivery ACK propagation, scale benchmarking, and deterministic conflict reconciliation.

- [ ] **7.1 Multi-Node Mesh Integration Tests**
  - [ ] Execute 2-Node direct P2P transport test (Device A SOS -> Device B BLE transfer).
  - [ ] Execute 3-Node hop test (Device A SOS -> Device B Relay -> Device C Gateway -> FastAPI Sync -> Supabase DB -> Command Dashboard).

- [ ] **7.2 Network Partition, Delivery ACK & Scenario Testing**
  - [ ] Test complete internet outage and disconnected cluster operation.
  - [ ] Test offline duplicate claim intent resolution upon gateway reconnection.
  - [ ] Verify server delivery ACK propagation backwards through the mesh to original sender.
  - [ ] Test gateway disappearing mid-sync scenario and phone restart queue persistence.

- [ ] **7.3 Scale Benchmarking & Acceptance Audit**
  - [ ] Execute scale benchmark tests (10 devices, 100 devices, 1,000 devices).
  - [ ] Verify local SOS commit performance (< 1s) and zero duplicate incidents on duplicate packet delivery.

---

## Phase 8: Hardening, Observability & Threat Model Documentation

> **Goal**: Document threat model, setup OpenTelemetry monitoring, build Docker containerization, and construct CI/CD pipelines.

- [ ] **8.1 Cryptographic & Threat Model Audit**
  - [ ] Create `docs/Sahay_Threat_Model.md` documenting mitigation for replay attacks, fake devices, fake SOS, claim hijacking, location spoofing, and key revocation.

- [ ] **8.2 Observability & Telemetry**
  - [ ] Configure OpenTelemetry and Prometheus metrics in FastAPI (`services/api`).
  - [ ] Implement diagnostic log exporter in Android app.

- [ ] **8.3 Infrastructure & Containerization**
  - [ ] Finalize `infra/docker/docker-compose.yml` orchestrating FastAPI, Supabase local CLI, and Redis.

- [ ] **8.4 CI/CD Pipeline Configuration**
  - [ ] Create GitHub Actions workflow (`.github/workflows/ci.yml`) running tests and linter across Android, Web Dashboard, and FastAPI Backend.

---

## Maintenance & Tracking Instructions
- Mark items as completed `[x]` as implementation progresses.
- Keep `task.md` synchronized with commit milestones.