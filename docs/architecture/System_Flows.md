# SAHAY — End-to-End System Flow & Multi-POV Architecture Blueprint (`flow.md`)

**Document Version:** 2.0  
**Date:** 11 December 2026  
**Status:** Living Architecture & Multi-Perspective Flow Reference (V1 Complete + V2 Roadmap)

---

## Document Overview

This document maps **every point of view (POV)** across the **Sahay** offline-first disaster response platform—so developers, presenters, and evaluators can trace exactly how data, user actions, radio packets, cryptographic proofs, and command decisions move through the system.

> **V1 vs. V2 Boundary Note:**  
> - **V1.0 (Current Baseline)** implements the full Android Compose UI + Room SQLite + Android Keystore signing, FastAPI sync gateway + PostGIS SQL migrations + Prometheus metrics, React MapLibre Command Dashboard (with simulation controls), and an automated Kotlin multi-node DTN simulation & scale test suite.  
> - **V2.0 (Next Hardware Convergence Phase)** wires live physical multi-phone BLE GATT transfers, Android 12–14 runtime permission launchers, live HTTP upload from `SyncWorker` to FastAPI, and live Supabase Realtime WebSocket streaming on the Command Dashboard.

---

## 1. Master End-to-End Sequence Flow (All Actors)

```mermaid
sequenceDiagram
    autonumber
    actor Victim as Victim Phone A (Offline)
    participant Relay as Relay Phone B (DTN Mesh)
    participant Gateway as Opportunistic Gateway Phone C
    participant API as FastAPI Sync Gateway (services/api)
    participant DB as Supabase / PostGIS DB
    actor Commander as Command Dashboard (Web GIS)
    actor Responder as First Responder (Phone or HQ)

    Note over Victim: Disaster Blackout (Zero Cellular / Zero Internet)
    Victim->>Victim: 2-Step Armed SOS (<1s Room DB Commit + ECDSA P-256 Keystore Sign)
    Victim->>Victim: Optional 3-Step Triage Wizard (Victim Count + Hazards + Landmark)

    Note over Victim,Relay: Stage 1: Store-Carry-Forward Mesh Hop (BLE GATT)
    Victim->>Relay: Advertise & Transfer Priority-0 Signed Envelope
    Relay-->>Victim: Local Hop Receipt ("Relayed to Nearby Mesh Node")

    Note over Relay,Gateway: Stage 2: Physical Mobility & Multi-Hop Relay
    Relay->>Gateway: BLE / Wi-Fi Transport Handshake + Hash Diff Sync

    Note over Gateway,API: Stage 3: Opportunistic Gateway Upload
    Gateway->>Gateway: ConnectivityObserver Detects Wi-Fi or Cellular
    Gateway->>API: POST /v1/sync/push (Batch of Signed Envelopes)
    API->>API: Deduplicate (sync_receipts) + Verify ECDSA/Ed25519 Signature + Sequence
    API->>DB: Upsert Device, Incident & Incident Events (PostGIS)
    API-->>Gateway: Return Signed DeliveryAckPayload (SERVER_ACK)

    Note over DB,Commander: Stage 4: Command Center Triage & Anti-Collision Dispatch
    DB-->>Commander: Incident Appears on MapLibre GIS (~100m Clustering)
    Commander->>Commander: Human-in-the-Loop P0/P1 Priority Override & Resource Match
    Responder->>API: POST /v1/incidents/{id}/claim (Signed Claim Intent)
    API->>DB: Atomic Claim Lock in assignments Table (Reject Duplicates)
    API-->>Gateway: Queue Signed DeliveryAckPayload (DISPATCH_ACK + Unit + ETA)

    Note over Gateway,Victim: Stage 5: Reverse Delivery ACK & Dispatch Propagation
    Gateway->>Relay: Broadcast Compact Reverse ACK Back Into BLE Mesh
    Relay->>Victim: Flood Reverse ACK to Originating Device
    Note over Victim: Status Screen Updates: "HELP EN ROUTE — Unit Alpha (ETA ~12m)"
```

---

## 2. POV 1: Victim / Citizen Field User (`apps/android`)

**Goal:** Guarantee that a panicked, injured, or non-technical citizen can trigger a verified SOS in **under 1 second** with **zero internet**, **zero login**, and **clear reassurance** that help knows where they are.

```mermaid
flowchart TD
    Launch([Launch Sahay APK]) --> Welcome[WelcomeScreen: Mesh Readiness Overview]
    Welcome --> Persona[PersonaSelectionScreen: Choose Citizen Mode]
    Persona --> Home[SahayHomeScreen: Emergency SOS Hub]

    Home --> Tap1[Tap 1: SOS Armed - Amber + Haptic Vibration + 5s Timer]
    Tap1 -- No 2nd Tap in 5s / Cancel --> Home
    Tap1 -- Tap 2 within 5s --> Commit[SOS Committed - Emerald <1s]

    Commit --> Persist[Room DB Atomic Write + Monotonic Seq + Keystore Signature]
    Persist --> Triage{Optional 3-Step Triage Bottom Sheet}

    Triage -- Skip / Exit Anytime --> Status[SosStatusScreen: 4-Stage Tracker]
    Triage -- 1. Victim Count --> Step2[2. Hazard Chips: Medical / Trapped / Water / Fire]
    Step2 --> Step3[3. Landmark Note] --> SaveTriage[Write TRIAGE_UPDATED Envelope] --> Status

    Status --> S1[Stage 1: Local Commit Verified]
    S1 --> S2[Stage 2: Mesh Hop Relays Tracked]
    S2 --> S3[Stage 3: Gateway Server ACK Received]
    S3 --> S4[Stage 4: HELP EN ROUTE Banner + Unit & ETA]
```

**Key UX Safeguards:**
* **2-Step Anti-Misclick:** Eliminates pocket-dial false alarms while allowing `<1s` intentional activation.
* **Non-Blocking Triage:** The SOS envelope is *already saved and queued* before the questionnaire opens—skipping never loses the distress call.
* **Persistent SOS FAB:** Even if a citizen switches to the Welcome or Status screen, the red SOS Floating Action Button stays anchored in the bottom-right corner (`NavGraph.kt`).

---

## 3. POV 2: First Responder & Volunteer (`apps/android` — Unified APK)

**Goal:** Enable both on-duty responders and off-duty doctors/nurses/volunteers to **elevate their role offline** using the exact same APK, triage nearby mesh incidents, and submit **cryptographically signed claim intents** without causing duplicate dispatches.

```mermaid
flowchart TD
    CitizenMode[Citizen Mode Active] --> Elevate[Tap 'ELEVATE ROLE' or Responder Option]
    Elevate --> AuthDialog[Offline PIN / QR Credential Verification]
    AuthDialog -- Valid --> ResponderMode[Responder Mode Unlocked in NavGraph]

    ResponderMode --> Tabs[4 Bottom Tabs: SOS + Mesh + Status + Responder Inbox]
    ResponderMode --> FabSafety[Retains Persistent SOS FAB if Responder Needs Rescue]

    Tabs --> Inbox[ResponderInboxScreen: Room DB Incident Stream]
    Inbox --> Filter[Filter: ALL / CRITICAL P0 / MY DISPATCHES / NEARBY <1km]
    Filter --> Select[Select Incident -> ClaimWorkflowScreen]

    Select --> SignClaim[Generate Signed CLAIM_INTENT Envelope via Keystore]
    SignClaim --> Stepper[Status Stepper: ASSIGNED -> EN_ROUTE -> ON_SCENE -> RESOLVED]
    Stepper --> AckLoop[Queue Claim for Mesh + Gateway Sync -> Triggers Victim DISPATCH_ACK]
```

---

## 4. POV 3: DTN Store-Carry-Forward Mesh Engine (`transport/dtn/` & `service/`)

**Goal:** Move the highest-priority emergency packets across disconnected physical terrain using adaptive battery duty cycles, compact hash inventory diffs, and zero manual Bluetooth pairing.

```mermaid
flowchart LR
    Svc[MeshForegroundService: 4 Battery Duty Modes] --> Cycle{Battery State}
    Cycle -- Normal --> Duty1[10s Scan / 10s Rest]
    Cycle -- Low --> Duty2[5s Scan / 30s Rest]
    Cycle -- Critical --> Duty3[3s Scan / 60s Rest]
    Cycle -- Extreme --> Duty4[SOS Emergency Only]

    Duty1 & Duty2 & Duty3 --> Radio[BleAdvertiser & BleScanner / WifiTransportAdapter]
    Radio --> Peer[Peer Discovered with Sahay Service UUID]
    Peer --> Handshake[HandshakeManager: Exchange Protocol Version, Gateway Flag & Hash Inventory]

    Handshake --> Diff{Peer Missing Envelopes?}
    Diff -- No --> Sleep[Return to Duty Rest Window]
    Diff -- Yes --> PQ[PriorityQueueManager: Sort Outbound Queue]

    PQ --> P0[Priority 0: INCIDENT_CREATED - SOS]
    PQ --> P1[Priority 1: TRIAGE_UPDATED]
    PQ --> P2[Priority 2: CLAIM_INTENT]
    PQ --> P3[Priority 3: DELIVERY_ACK - Reverse ACKs]
    PQ --> P4[Priority 4: Telemetry / Pings]

    P0 & P1 & P2 & P3 & P4 --> GATT[GattClientManager / GattServerManager Chunked Transfer]
    GATT --> TTL{ACKed or TTL / Hop Limit Reached?}
    TTL -- Yes --> Purge[Purge from Forwarding Queue]
    TTL -- No --> Carry[Retain in Room DB for Next Encountered Peer]
```

---

## 5. POV 4: Opportunistic Gateway Node (`worker/`)

**Goal:** Require **zero dedicated cellular towers or fixed relay hardware**—any phone carrying Sahay packets that walks into Wi-Fi, cellular, or satellite range automatically becomes an uplink gateway.

```mermaid
flowchart TD
    Obs[ConnectivityObserver] --> Check{Internet Reachable?}
    Check -- No --> MeshOnly[Stay in Pure Offline DTN Relay Mode]
    Check -- Yes --> Advertise[Set isGateway = true in BLE Advertisement Flags]

    Advertise --> Trigger[Schedule SyncWorker via WorkManager]
    Trigger --> ReadQ[Read Pending Envelopes from Room DB]
    ReadQ --> Push[HTTP POST /v1/sync/push to FastAPI]

    Push --> Resp[Receive Receipts + Signed Reverse ACKs]
    Resp --> MarkAck[Mark Local Envelopes ACKNOWLEDGED in Room DB]
    Resp --> Pull[POST /v1/sync/pull for Pending Dispatch ACKs]
    Pull --> StoreAck[Save AckReceiptEntity + Re-Broadcast Reverse ACKs Over BLE]
```

---

## 6. POV 5: Backend Coordination Gateway & Spatial DB (`services/api/` & `infra/supabase/`)

**Goal:** Provide an idempotent, tamper-resistant, spatially aware ingestion plane that works both in **cloud (Supabase + PostGIS)** and on a **portable disaster-van laptop (Docker Compose)**.

```mermaid
flowchart TD
    Req[POST /v1/sync/push] --> Metrics[PrometheusMiddleware Logs Latency & Throughput]
    Metrics --> Loop[For Each MessageEnvelope in Batch]

    Loop --> Dedup{Seen envelopeId in sync_receipts?}
    Dedup -- Yes --> DupResp[Return Status: DUPLICATE - Idempotent Skip]
    Dedup -- No --> SigCheck[crypto.verify_envelope_signature: ECDSA P-256 DER / Ed25519]

    SigCheck -- Invalid --> Reject[Return Status: INVALID_SIGNATURE]
    SigCheck -- Valid --> DeviceUpsert[Upsert public.devices + Monotonic last_sequence_number]

    DeviceUpsert --> TypeSwitch{payloadType}
    TypeSwitch -- INCIDENT_CREATED --> UpsertInc[Upsert public.incidents + Issue SERVER_ACK]
    TypeSwitch -- TRIAGE_UPDATED --> UpdateTriage[Update Victim Count, Conditions, Severity + Issue SERVER_ACK]
    TypeSwitch -- CLAIM_INTENT --> ClaimRepo[Atomic Claim Lock in assignments + Issue DISPATCH_ACK]

    UpsertInc & UpdateTriage & ClaimRepo --> Receipt[Insert sync_receipts Record -> PROCESSED]
    Receipt --> Return[Return SyncPushResponse + reverse_acks Bundle]
```

**Backend Endpoints Exposed (`services/api`):**
* `POST /v1/sync/push` — Bulk DTN bundle ingestion, deduplication, signature verification, and reverse ACK generation.
* `POST /v1/sync/pull` — Pull queued reverse `DELIVERY_ACK` / `DISPATCH_ACK` envelopes for a device/gateway.
* `GET /v1/incidents` & `POST /v1/incidents/{id}/claim` — Query active incidents and execute atomic responder claim intents.
* `GET /health` & `GET /metrics` — Service health and OpenTelemetry/Prometheus observability metrics.

---

## 7. POV 6: Incident Commander & Web GIS Dashboard (`apps/dashboard/`)

**Goal:** Turn raw, bursty disaster packets into clear spatial clusters so Incident Commanders never get buried under overlapping pins or double-dispatch scarce rescue units.

```mermaid
flowchart TD
    Source[Data Feed: Mock Simulation Store in V1 / Supabase Realtime in V2] --> Store[Dashboard State + Filters]
    Store --> Map[DisasterMap.tsx: MapLibre GL JS + ~100m Spatial Clustering]
    Store --> Queue[IncidentQueue.tsx: Ranked P0/P1/P2 Triage List]

    Queue --> SelectInc[Click Incident -> IncidentDetailModal.tsx]
    SelectInc --> Override[PriorityToggle.tsx: Commander P0/P1 Override]
    SelectInc --> Match[ResourceAllocationPanel.tsx: Match Medical / Fire / Water / Structural Units]

    Queue --> Claims[ResponderClaimTracker.tsx: Detect Conflicting Offline Claims]
    Claims --> Resolve[Keep Earliest Validated Claim -> Redirect Secondary Unit]

    Map & Queue --> SimControls[V1 Demo Controls: Simulate New SOS / Gateway Sync / Network Partition]
```

---

## 8. POV 7: Security, Failure & Partition Recovery POV

| Threat / Failure Scenario | How Sahay Handles It |
| :--- | :--- |
| **Phone dies 1 second after SOS tap** | SOS is committed atomically to Room SQLite **before** radio broadcast; foreground service resumes forwarding on reboot. |
| **Spoofed or tampered SOS packet** | Every envelope is signed with device hardware keys (`AndroidKeyStore` ECDSA P-256); `crypto.py` rejects any signature mismatch (`INVALID_SIGNATURE`). |
| **Replay attack (re-sending old SOS)** | Devices increment a persisted monotonic sequence (`SequenceManager.kt`); backend tracks `GREATEST(last_sequence_number)` and deduplicates `envelopeId` via `sync_receipts`. |
| **Duplicate upload by 2 different gateways** | Gateway ingestion checks `sync_receipts` first and returns `DUPLICATE` without creating duplicate incidents. |
| **Two responders claim the same victim offline** | Claims carry signed timestamps/intents; `assignments` table enforces atomic lock for the first valid claim and redirects conflicting units. |
| **Total valley isolation (Network Partition)** | Envelopes remain in Room `SyncQueue` until a mobile courier physically bridges the partition (validated in `NetworkPartitionScenarioTest.kt`). |

---

## 9. V1 Implemented vs. V2 Next-Phase Execution Matrix

| Flow Stage | V1.0 Status (Current Demo Baseline) | V2.0 Target (Post-V1 Hardware Convergence) |
| :--- | :--- | :--- |
| **SOS, Triage, Claims & Room DB** | **Live on Android** (`MainActivity.kt`, Room 6 DAOs, `KeystoreManager.kt`) | Same core, adding fused GPS + battery telemetry |
| **Multi-Hop DTN & Partition Healing** | **Verified in Kotlin Test Suite** (`MultiNodeMeshIntegrationTest`, `NetworkPartitionScenarioTest`, `ScaleBenchmarkingTest`) | **Live over physical BLE GATT** between 2+ real phones (`BleAdvertiser`, `BleScanner`, `GattServerManager`, `GattClientManager`) |
| **Runtime BLE Permissions & Service Boot** | Permission helper built (`BlePermissionManager.kt`) | Auto-prompt Android 12–14 permissions + auto-start `MeshForegroundService` in `MainActivity` |
| **Gateway Sync (`SyncWorker` -> FastAPI)** | FastAPI `/v1/sync/push` & `/v1/sync/pull` built; Android `SyncWorker` simulates local ACK | `SyncWorker` makes live HTTP `POST` to configurable LAN/ngrok FastAPI URL |
| **Command Dashboard Realtime** | Full MapLibre GIS + Triage + Dispatch UI powered by `useMockDataStore.ts` | Live `@supabase/supabase-js` `postgres_changes` WebSocket subscription + live FastAPI claim calls |

---

## Document Maintenance Log

| Version | Date | Description |
| :--- | :--- | :--- |
| **1.0** | 06 Sept 2026 | Initial end-to-end architecture & user flow blueprint |
| **1.1** | 08 Sept 2026 | Added persona selection & responder claim workflow specs |
| **1.2** | 08 Sept 2026 | Added role-gated `NavGraph` and persistent SOS FAB overlay |
| **2.0** | 11 Dec 2026 | Expanded into complete multi-POV flow reference (Victim, Responder, DTN Radio, Gateway, Backend/DB, Commander, Security/Recovery, and V1-vs-V2 execution matrix) |
