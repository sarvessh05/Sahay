# SAHAY — Master Implementation Roadmap & Task Tracker (`task.md`)

**Document Version:** 3.0  
**Status:** V1 Baseline Complete (100%) | V2 Hardware & Real-World Convergence In Progress  

---

## 🌟 Architecture & Versioning Roadmap

- **Version 1.0 (Completed)**: UI/UX-first architecture, Stitch themes, instant 2-step SOS, Room SQLite persistence, Android Keystore Ed25519 signing, FastAPI DTN gateway, React MapLibre command dashboard, automated multi-node simulation test suite, threat modeling, Docker orchestration, and CI/CD pipelines.
- **Version 2.0 (Active Execution)**: Physical device radio lifecycle integration (runtime Android 12-14 permissions), live over-the-air BLE GATT transmissions, dynamic gateway URL configuration, live Supabase Realtime WebSocket streaming for the Command Dashboard, and 2-phone physical field trial validation.

```text
========================================================================================
                          SAHAY MASTER MILESTONE ROADMAP
========================================================================================
 PART 1: VERSION 1.0 — Architecture, Persistence & Simulation Suite ......... 100% [DONE]
 PART 2: VERSION 2.0 — Live Hardware Radios & Cloud Realtime Convergence .... ACTIVE [NEXT]
========================================================================================
```

---

# 📦 PART 1: VERSION 1.0 — Foundation, UI/UX, Persistence & Simulation

## Phase 0: Workspace Initialization & Core Architecture Setup
> **Goal**: Establish monorepo structure, development environment, tooling pipelines, and architectural standards.
- [x] **0.1 Requirements & Tech Stack Agreement** (`Sahay_PRD.md`, `Sahay_Tech_Stack.md`, `Sahay_Architecture_Decisions.md`)
- [x] **0.2 Monorepo Directory & Tooling Setup** (`apps/android`, `apps/dashboard`, `services/api`, `infra/supabase`)
- [x] **0.3 Environment Configuration & Secrets Management** (`.env.example` templates)

## Phase 1: Database & Backend Infrastructure Baseline
> **Goal**: Deploy PostgreSQL PostGIS schemas, tables, index strategies, Row Level Security (RLS) policies, and Supabase config.
- [x] **1.1 Supabase CLI & Project Setup** (`infra/supabase/config.toml`)
- [x] **1.2 Database Migration Scripts & PostGIS Integration** (`00001_initial_schema.sql`)
- [x] **1.3 Row Level Security (RLS) & Security Policies** (`00002_rls_policies.sql`)
- [x] **1.4 Seed Data & Local Test Fixtures** (`infra/supabase/seed.sql`)

## Phase 2: Android Native Field Client — Streamlined Emergency UI Suite
> **Goal**: Build native Android client screens focused purely on Emergency SOS, Triage, Status Tracking, and Responder workflows.
- [x] **2.1 Dependency Catalog & Stitch Theme System** (`Theme.kt`, `Color.kt`, `Type.kt`)
- [x] **2.2 Emergency SOS & Dynamic Triage Questionnaire UI** (`SosButton.kt`, `QuestionnaireScreen.kt`, `StatusBar.kt`)
- [x] **2.3 Onboarding & Mesh Readiness Screen** (`WelcomeScreen.kt`)
- [x] **2.4 SOS Hop Relay & Dispatch Status Tracker** (`SosStatusScreen.kt`)
- [x] **2.5 First-Launch Persona Selection & Field Responder UI** (`PersonaSelectionScreen.kt`, `ResponderInboxScreen.kt`, `ClaimWorkflow.kt`)
- [x] **2.6 Main Navigation & Persistent SOS Action Overlay** (`NavGraph.kt`, Floating SOS FAB)

## Phase 3: Command Center Dashboard UI/UX
> **Goal**: Build React + TypeScript + MapLibre GL JS web app UI/UX with stateful mock data.
- [x] **3.1 Web App Scaffolding & Component Library** (Vite, Tailwind CSS, Lucide Icons)
- [x] **3.2 GIS Live Disaster Map & Spatial Rendering UI** (`DisasterMap.tsx` with clustering)
- [x] **3.3 Incident Command & Human-in-the-Loop Triage Panel UI** (`IncidentQueue.tsx`, `PriorityToggle.tsx`, `IncidentDetailModal.tsx`)
- [x] **3.4 Anti-Collision Dispatch & Resource Allocation UI** (`ResponderClaimTracker.tsx`, `ResourceAllocationPanel.tsx`)

## Phase 4: Android Core Architecture, Persistence & Keystore Integration
> **Goal**: Connect Android UI screens to local Room DB persistence, Kotlin ViewModels, and hardware Keystore cryptographic envelope signing.
- [x] **4.1 Hardware Security & Keystore Integration** (`KeystoreManager.kt`, `EnvelopeSigner.kt`)
- [x] **4.2 Room Database & Persistence Layer** (`AppDatabase.kt`, 6 DAOs & 6 Entities, `SequenceManager.kt`)
- [x] **4.3 ViewModels & App State Management** (`CitizenViewModel.kt`, `SosStatusViewModel.kt`, `ResponderViewModel.kt`)

## Phase 5: FastAPI Coordination Gateway & DTN Protocol Backend
> **Goal**: Build Python 3.11 / FastAPI ingestion backend to validate signatures, deduplicate DTN envelopes, reconcile offline claims, and generate reverse ACKs.
- [x] **5.1 Service Initialization & Dependency Setup** (`pyproject.toml`, `config.py`)
- [x] **5.2 Shared Protocol Envelope & Emergency Pydantic Schemas** (`envelope.py`)
- [x] **5.4 Cryptography & Anti-Replay Module** (`crypto.py`)
- [x] **5.5 Database Repositories & Reverse ACK Ingestion Engine** (`sync_service.py`, `incident_repository.py`, `claim_repository.py`)
- [x] **5.6 REST API Routers & Testing Suite** (`sync.py`, `incidents.py`, `test_crypto.py`, `test_sync.py`)

## Phase 6: Android Multi-Transport Mesh & Store-Carry-Forward Engine Architecture
> **Goal**: Build background multi-transport DTN engine architecture (BLE baseline + Wi-Fi Direct) with battery duty cycling and priority queues.
- [x] **6.1 Radio Permissions & Duty Cycle Service** (`BlePermissionManager.kt`, `MeshForegroundService.kt`)
- [x] **6.2 Background BLE Peer Discovery & Multi-Transport Engine** (`BleAdvertiser.kt`, `BleScanner.kt`, `GattServerManager.kt`, `GattClientManager.kt`, `WifiTransportAdapter.kt`)
- [x] **6.3 Store-Carry-Forward (DTN) Protocol Engine** (`HandshakeManager.kt`, `PriorityQueueManager.kt`)
- [x] **6.4 Opportunistic Gateway Detection & Auto-Sync Worker** (`ConnectivityObserver.kt`, `SyncWorker.kt`)
- [x] **6.5 On-Device Mesh Diagnostics Screen** (`MeshDiagnosticsScreen.kt`)

## Phase 7: System Integration, Multi-Hop Testing & Scale Benchmarks
> **Goal**: Validate end-to-end multi-hop DTN delivery, network partition recovery, deduplication, reverse ACK propagation, and scale benchmarks.
- [x] **7.1 Multi-Node Mesh Integration Tests** (`MultiNodeMeshIntegrationTest.kt`)
- [x] **7.2 Network Partition, Delivery ACK & Scenario Testing** (`NetworkPartitionScenarioTest.kt`)
- [x] **7.3 Scale Benchmarking & Acceptance Audit** (`ScaleBenchmarkingTest.kt` for 1,000 envelopes and <1s SOS commit)

## Phase 8: Hardening, Observability, Threat Model & CI/CD Pipelines
> **Goal**: Document threat model, setup OpenTelemetry monitoring, build Docker containerization, and construct CI/CD pipelines.
- [x] **8.1 Cryptographic & Threat Model Audit** (`docs/Sahay_Threat_Model.md`, `docs/Sahay_DTN_Protocol.md`)
- [x] **8.2 Observability & Telemetry** (`telemetry.py`, `/metrics` endpoint, `DiagnosticLogExporter.kt`)
- [x] **8.3 Infrastructure & Containerization** (`Dockerfile`, `infra/docker/docker-compose.yml`)
- [x] **8.4 CI/CD Pipeline Configuration** (`.github/workflows/ci.yml`)

---

# 🚀 PART 2: VERSION 2.0 — Live Physical Hardware Radios & Cloud Realtime Convergence

## Phase 9: Real Device Hardware Permissions & Radio Lifecycle Integration
> **Goal**: Enable actual Android OS hardware interactions, prompt user for runtime permissions on boot, and start the background mesh service automatically.

- [ ] **9.1 Android 12-14 Multi-Permission Launcher in `MainActivity`**
  - [ ] Implement `ActivityResultContracts.RequestMultiplePermissions` in `MainActivity.kt` requesting `BLUETOOTH_SCAN`, `BLUETOOTH_ADVERTISE`, `BLUETOOTH_CONNECT`, `ACCESS_FINE_LOCATION`, and `POST_NOTIFICATIONS`.
  - [ ] Render a non-intrusive permission rationale banner if permissions are denied or partially granted.

- [ ] **9.2 Automatic Foreground Service Startup on Permission Grant**
  - [ ] Call `ContextCompat.startForegroundService(context, Intent(context, MeshForegroundService::class.java))` immediately upon permission acceptance.
  - [ ] Display sticky persistent Android system notification (*"Sahay Mesh Engine Active — Monitoring Offline Radio Mesh"*).

- [ ] **9.3 Bluetooth & Location Radio Hardware State Observer**
  - [ ] Register `BroadcastReceiver` in `MainActivity` listening for `BluetoothAdapter.ACTION_STATE_CHANGED` and `LocationManager.PROVIDERS_CHANGED_ACTION`.
  - [ ] Prompt user with a standard system dialog to enable Bluetooth if turned off in system quick settings.

---

## Phase 10: Physical Over-The-Air BLE Peer-to-Peer Mesh Transmissions
> **Goal**: Turn on physical Bluetooth Low Energy radios and establish over-the-air packet relaying between 2 or more physical devices.

- [ ] **10.1 Live BluetoothAdapter & Hardware Advertiser Initialization**
  - [ ] Bind `BleAdvertiser.kt` to physical `BluetoothLeAdvertiser` with `AdvertiseSettings.ADVERTISE_MODE_BALANCED` and 16-bit Service UUID.
  - [ ] Broadcast encrypted device presence and gateway capability flag over the air.

- [ ] **10.2 Live GATT Server & GATT Client Exchange Engine**
  - [ ] Wire `GattServerManager.kt` to listen for incoming BLE connections on physical hardware.
  - [ ] Wire `GattClientManager.kt` to connect to discovered peer GATT servers and execute chunked MTU packet transfers.

- [ ] **10.3 2-Device Physical Over-the-Air Hop Test**
  - [ ] Trigger SOS on physical Device A (in Airplane mode with Bluetooth ON).
  - [ ] Verify physical Device B receives packet over BLE, increments hop count, and saves to its local Room DB.

---

## Phase 11: Real-World Gateway Connectivity & Dynamic Server IP Sync
> **Goal**: Enable connected nodes to upload message bundles to the FastAPI backend and propagate reverse server ACKs back across physical radios.

- [ ] **11.1 Configurable Gateway Server Endpoint in App Settings**
  - [ ] Add editable Server Gateway URL field in App Settings / Diagnostics screen (defaulting to configurable LAN IP or ngrok tunnel URL).

- [ ] **11.2 Active WorkManager & Network Callback Hook**
  - [ ] Register `ConnectivityObserver` in `MainActivity` to trigger `SyncWorker` automatically whenever Wi-Fi or Cellular data becomes active.

- [ ] **11.3 Physical Phone-to-FastAPI Sync & Reverse ACK Propagation**
  - [ ] Push local `SyncQueueEntity` batch over HTTP POST `/v1/sync/push`.
  - [ ] Ingest server-signed `DELIVERY_ACK` and pass to `BleAdvertiser` for reverse mesh broadcast.

---

## Phase 12: Command Dashboard Live Realtime Integration
> **Goal**: Connect the React Command Center Web Dashboard to live Supabase Realtime WebSocket events and FastAPI live endpoints.

- [ ] **12.1 Supabase Realtime WebSocket Client Configuration**
  - [ ] Initialize `@supabase/supabase-js` client in `apps/dashboard/src/lib/supabase.ts`.
  - [ ] Subscribe to `postgres_changes` on `incidents`, `incident_events`, and `assignments` tables.

- [ ] **12.2 Live GIS Incident Rendering without Mock Store**
  - [ ] Replace mock Zustand store in `DisasterMap.tsx` with live Supabase Realtime incident stream.
  - [ ] Real-time marker animations on map when new incidents arrive via opportunistic gateways.

- [ ] **12.3 Live Responder Dispatch Actions**
  - [ ] Connect `ResponderClaimTracker.tsx` and `PriorityToggle.tsx` to live FastAPI REST endpoints (`POST /v1/incidents/{id}/claim`).

---

## Phase 13: End-to-End Multi-Device Real-World Field Trial Verification
> **Goal**: Validate the complete physical system across multiple real phones and a live command center during an internet outage simulation.

- [ ] **13.1 2-Phone Blackout Relay Trial**
  - [ ] Phone A (Victim - Airplane Mode, No Internet) -> triggers SOS.
  - [ ] Phone B (Courier/Gateway - Connected to Wi-Fi) -> picks up BLE packet over the air, uploads to FastAPI/Supabase.
  - [ ] Command Dashboard -> Live incident appears instantly on MapLibre map.

- [ ] **13.2 Reverse "Help En Route" Loop Verification**
  - [ ] Commander assigns responder on Dashboard.
  - [ ] Phone B downloads `ResponderDispatchedPayload` from server and broadcasts reverse ACK over BLE to Phone A.
  - [ ] Phone A status screen updates to *"Help En Route — Unit Alpha"* while remaining 100% offline.