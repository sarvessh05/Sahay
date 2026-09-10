# SAHAY — End-to-End System Flow & Architecture Blueprint (`flow.md`)

**Document Version:** 1.0  
**Date:** 06 September 2026  
**Status:** Living Architecture & User Flow Document  

---

## 📌 Document Overview & Purpose

This document serves as the **living behavioral blueprint** for the **Sahay Emergency Platform**. It maps the complete flow of data, UI state transitions, Delay-Tolerant Network (DTN) packet relays, gateway convergence, and responder dispatches across the entire system.

As implementation progresses, `flow.md` is updated alongside `task.md`, `decision.md`, and `changes.md` to ensure complete alignment across mobile field clients, radio engines, Python gateways, and web dashboards.

---

## 1. High-Level System Architecture Flow

The diagram below illustrates the end-to-end journey of an emergency alert from a victim's phone through the offline BLE mesh, across an opportunistic gateway, into the cloud backend, and onto the Command Dashboard—followed by **Reverse ACK & Dispatch Propagation** back to the victim.

```mermaid
sequenceDiagram
    autonumber
    actor Victim as 📱 Victim (Citizen)
    participant RelayNode as 📱 Relay Phone (BLE Mesh)
    participant Gateway as 📱 Gateway Phone (Cellular/Wi-Fi)
    participant API as ⚡ FastAPI Gateway (services/api)
    participant DB as 🗄️ Supabase / PostGIS
    actor Commander as 🖥️ Command Dashboard
    actor Responder as 🚑 First Responder

    Note over Victim: Emergency Occurs (No Internet)
    Victim->>Victim: Tap 2-Step SOS Button (<1s Commit in Room DB)
    Victim->>Victim: (Optional) Fill 3-Step Triage Wizard

    Note over Victim, RelayNode: Stage 1: Store-Carry-Forward Mesh Hop
    Victim->>RelayNode: BLE GATT P2P Packet Broadcast (Signed Envelope)
    RelayNode-->>Victim: Local Hop ACK ("Relayed to 1 Nearby Phone")

    Note over RelayNode, Gateway: Stage 2: Mesh Propagation
    RelayNode->>Gateway: BLE / Wi-Fi Direct P2P Relay Transfer

    Note over Gateway, API: Stage 3: Opportunistic Gateway Sync
    Gateway->>Gateway: Detect Cellular / Internet Connection
    Gateway->>API: POST /v1/sync/push (Bulk Message Bundle)
    API->>API: Verify Ed25519 Signature & Monotonic Sequence
    API->>DB: Atomic Write to `incidents` & `incident_events`
    API-->>Gateway: Issue Signed `DeliveryAckPayload`

    Note over DB, Commander: Stage 4: Command Center Realtime Dispatch
    DB-->>Commander: Supabase Realtime Push (New Incident Marker on Map)
    Commander->>Commander: Triage Severity (P0 / P1 Override)
    Responder->>API: POST /v1/incidents/{id}/claim (Signed Claim Intent)
    API->>DB: Atomic Claim Verification (`assignments` table)
    API-->>Gateway: Queue `ResponderDispatchedPayload`

    Note over Gateway, Victim: Stage 5: Reverse Delivery ACK & Dispatch Propagation
    Gateway->>RelayNode: BLE Reverse ACK Broadcast
    RelayNode->>Victim: BLE Reverse ACK Broadcast
    Note over Victim: Status UI Updates: "HELP EN ROUTE — Unit Alpha (ETA 12m)"
```

---

## 2. Citizen Field Mobile User Flow (`apps/android/`)

The Citizen mobile app follows a streamlined, zero-distraction emergency workflow designed to minimize friction and maximize human psychological reassurance.

```mermaid
flowchart TD
    Start([Launch Sahay App]) --> FirstBoot{First Launch?}
    FirstBoot -- Yes --> PersonaSetup[Welcome & Persona Selection Screen]
    FirstBoot -- No --> MainNav[Main Navigation]

    PersonaSetup --> ChooseMode{Select Role}
    ChooseMode -- Citizen Mode --> EmergencyHome[Emergency SOS Screen]
    ChooseMode -- Responder Mode --> ResponderAuth[Responder Authenticated Profile Setup]

    EmergencyHome --> SOSTrigger{2-Step Double-Tap SOS Button}
    SOSTrigger -- Step 1: Tap 1 --> ArmedState[ARMED State: Haptic Vibe + 5s Safety Countdown]
    ArmedState -- Auto-Cancel (5s Timeout) --> EmergencyHome
    ArmedState -- Step 2: Tap 2 --> SOSCommitted[COMMITTED State: <1s Room DB Write + Envelope Signed]

    SOSCommitted --> TriageWizard{Optional Triage Sheet}
    TriageWizard -- Skip / Exit --> StatusTracker[SOS Hop Relay & Dispatch Status Tracker]
    TriageWizard -- Fill Form --> SubmitTriage[Attach Victim Count + Hazard Chips + Notes] --> StatusTracker

    StatusTracker --> LiveUpdates[Monitor 4-Stage Timeline]
    LiveUpdates --> Timeline1[1. Local Commit Verified]
    Timeline1 --> Timeline2[2. Mesh Hop Relays Tracked]
    Timeline2 --> Timeline3[3. Server Delivery ACK Received]
    Timeline3 --> Timeline4[4. Responder En Route Alert Received]
```

---

## 3. Store-Carry-Forward (DTN) Mesh Radio Flow (`transport/dtn/`)

The Delay-Tolerant Networking engine runs **100% automatically in the background** via Android Foreground Service (`MeshForegroundService.kt`), managing peer discovery, handshake, and packet priority.

```mermaid
flowchart LR
    Service[MeshForegroundService] --> Scanner[BLE Scanner / Advertiser]
    Scanner --> PeerDiscovered[Nearby Sahay Node Discovered]
    PeerDiscovered --> Handshake[Exchange Protocol Version & Gateway Status]
    Handshake --> Inventory[Exchange Compact Hash Inventory]
    
    Inventory --> CompareHashes{Missing Packets?}
    CompareHashes -- Yes --> RequestPayloads[Request Outbound DTN Envelopes]
    CompareHashes -- No --> Idle[Sleep Duty Cycle]

    RequestPayloads --> PriorityQueue{Priority Filter}
    PriorityQueue -- Critical SOS --> HighPriority[Top Queue Slot: Immediate Transmission]
    PriorityQueue -- Routine Telemetry --> LowPriority[Background Queue Slot]

    HighPriority --> Transfer[GATT P2P Chunked Transfer]
    Transfer --> TerminationCheck{Server ACK Received OR Hop Limit Exceeded?}
    TerminationCheck -- Yes --> DropFromQueue[Purge Message from Local Forwarding Queue]
    TerminationCheck -- No --> RetainQueue[Retain for Next Store-Carry-Forward Hop]
```

---

## 4. Gateway Convergence & Reverse ACK Flow (`services/api/`)

When any mobile device in the mesh encounters internet connectivity (cellular or Wi-Fi), it acts as an **Opportunistic Gateway**.

```mermaid
flowchart TD
    Connectivity[ConnectivityObserver] --> NetCheck{Internet Available?}
    NetCheck -- No --> ContinueMesh[Maintain P2P Mesh Mode]
    NetCheck -- Yes --> GatewayMode[Advertise Gateway Status to Mesh]

    GatewayMode --> ReadQueue[Fetch Outbound Envelopes from Room SyncQueue]
    ReadQueue --> PushBundle[POST /v1/sync/push to FastAPI Backend]

    PushBundle --> FastAPI[FastAPI Sync Endpoint]
    FastAPI --> DeDup{Check `sync_receipts` Idempotency}
    DeDup -- Duplicate --> Ignore[Return Existing Receipt ACK]
    DeDup -- New Message --> Verify[Verify Ed25519 Device Signature & Sequence]

    Verify -- Invalid Signature --> Reject[400 Bad Request]
    Verify -- Valid --> DBWrite[Write Incident & Transaction Event to Supabase]

    DBWrite --> IssueACK[Generate Signed `DeliveryAckPayload`]
    IssueACK --> PullDelta[POST /v1/sync/pull: Download Server Deltas & ACKs]
    PullDelta --> MeshReverse[Broadcast Reverse ACKs Back Into Local Mesh]
```

---

## 5. Command Center & Responder Dispatch Flow (`apps/dashboard/`)

Command Center dispatchers and field responders interact with live spatial incidents and atomic claim dispatches.

```mermaid
flowchart TD
    SupabaseRealtime[(Supabase Realtime Engine)] --> Dashboard[Command Center Web UI]
    Dashboard --> MapRender[Render Incident Markers on MapLibre GL GIS Map]
    Dashboard --> SpatialCluster[Group Incidents within ~100m Radius]

    Dashboard --> CommanderAction{Commander Action}
    CommanderAction -- P0/P1 Priority Override --> UpdatePriority[Update Incident Severity Score]
    CommanderAction -- View Details --> Modal[View Triage Answers, Victim Count & Audit Trail]

    ResponderApp[Sahay Responder Mobile UI] --> ClaimIntent{Claim Incident}
    ClaimIntent --> SignedClaim[Sign Claim Intent with Hardware Key]
    SignedClaim --> APIClaim[POST /v1/incidents/{id}/claim]

    APIClaim --> ConflictCheck{Atomic DB Check in `assignments`}
    ConflictCheck -- Conflict (Already Claimed) --> RejectClaim[Notify Responder of Prior Claim]
    ConflictCheck -- Success --> Assign[Assign Incident & Trigger Reverse Dispatch ACK]

    Assign --> DispatchAlert[Notify Victim: 'Unit Alpha En Route']
```

---

## 📌 Document Maintenance Log

| Version | Date | Description | Affected Modules |
| :--- | :--- | :--- | :--- |
| **1.0** | 06 Sept 2026 | Initial creation of end-to-end architecture & user flow blueprint | All (`apps/android`, `apps/dashboard`, `services/api`) |
| **1.1** | 08 Sept 2026 | Updated Android native persona selection & responder claim workflow specs (Task 2.5) | `apps/android` (`PersonaSelectionScreen`, `ResponderInboxScreen`, `ClaimWorkflow`) |
| **1.2** | 08 Sept 2026 | Implemented role-gated navigation graph and persistent SOS FAB overlay (Task 2.6) | `apps/android` (`NavGraph.kt`, `MainActivity.kt`) |


