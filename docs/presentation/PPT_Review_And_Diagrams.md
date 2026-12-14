# SAHAY — DFD, UML Diagrams & Complete PPT Review (`SAHAY_DIAGRAMS_AND_PPT_REVIEW.md`)

**Prepared For:** Group 7 Final Year Project Presentation (R. H. Sapat College of Engineering, Nashik)  
**Comparison Baseline:** StockLence Reference Deck (21 slides) vs. Current SAHAY Deck (15 slides)

---

## 1. Are `00001_initial_schema.sql` and `00002_rls_policies.sql` Enough for UML Diagrams?

**Short Answer:** They cover **~60%** (the Cloud Database Class Diagram and Role Permissions for Use Case), **but you would be missing ~40% of Sahay** if you stopped there.

### What Those Two SQL Files Give You
* **`00001_initial_schema.sql` (Server Domain Model & Enums):**
  * **9 PostgreSQL Tables:** `users`, `devices`, `incidents`, `incident_events`, `responders`, `assignments`, `hazards`, `resources`, `sync_receipts`.
  * **7 Domain Enums:** `user_role`, `incident_type`, `severity_level`, `incident_status` (`unassigned`, `claimed`, `en_route`, `on_scene`, `resolved`, `cancelled`), `responder_status`, `claim_status`, `hazard_severity`.
* **`00002_rls_policies.sql` (Actor Permissions for Use Case Diagram):**
  * `anon` / Citizen: view & insert `incidents`, view `hazards`.
  * `is_responder()`: claim `assignments`, update `incidents`/`responders`/`resources`.
  * `is_commander_or_admin()`: priority override, assign responders, delete incidents, manage `resources`.

### What You Would Be Missing (Lives in Android Room DB, DTN Engine & FastAPI)
1. **Offline DTN Packet & Local Persistence Classes** (in `apps/android/.../data/local/entity/` & `services/api/app/schemas/envelope.py`):
   * `MessageEnvelope` (`envelopeId`, `senderId`, `senderPublicKey`, `sequenceNumber`, `ttlSeconds`, `hopCount`, `payloadType`, `signature`) — not a SQL table, yet it is the core unit moving across BLE!
   * `SyncQueue` (`SyncQueueEntity`: `priority`, `syncStatus`, `retryCount`)
   * `AckReceipt` (`AckReceiptEntity`: `ackId`, `ackType` = `SERVER_ACK` / `DISPATCH_ACK`, `responderUnit`, `etaMinutes`) — **no `ack_receipts` table exists in `00001_initial_schema.sql`**, yet **Reverse ACK** is Sahay's key innovation!
   * `KeystoreSigner` / `MeshTransport` (`KeystoreManager.kt`, `PriorityQueueManager.kt`, `BleAdvertiser`/`BleScanner`).
2. **Client-Side SOS & Packet States** (for the UML State Diagram):
   * `00001_initial_schema.sql` only has server states (`unassigned -> claimed -> en_route -> on_scene -> resolved`). It does not include client states (`IDLE -> ARMED (5s) -> COMMITTED (Room DB) -> RELAYED_IN_MESH -> SERVER_ACK -> HELP_EN_ROUTE`).
3. **End-to-End Multi-Hop & Reverse ACK Interactions** (for the UML Sequence Diagram):
   * SQL files only show tables, not how **Victim Phone → Relay Phone → Gateway Phone → FastAPI → Supabase/PostGIS → Command Dashboard / Responder → Reverse ACK** interact over time.

---

## 2. DFD Level 0 & DFD Level 1 (What They Are + Ready-to-Draw Diagrams)

### What Is DFD Level 0 (Context Diagram)?
* **Concept:** Treats the **entire system as ONE single process bubble** (`0.0 SAHAY System`) and shows only the **external entities** (boxes) and the **high-level data flows** (arrows) entering and leaving the system. No internal databases or sub-modules appear here.

```mermaid
flowchart LR
    Victim["Citizen / Victim"]
    Relay["Relay / Gateway Phone"]
    Responder["First Responder"]
    Commander["Incident Commander"]

    SAHAY(("0.0\nSAHAY\nEmergency\nSystem"))

    Victim -- "SOS Trigger, Triage Data, GPS" --> SAHAY
    SAHAY -- "Status Updates, Reverse ACK (Help En Route)" --> Victim

    Relay <-- "Signed DTN Envelopes & Reverse ACKs (BLE / HTTP)" --> SAHAY

    SAHAY -- "Nearby Incidents, Priority & Locations" --> Responder
    Responder -- "Signed Claim Intent & Status Updates" --> SAHAY

    SAHAY -- "Spatial Clusters, Alerts & Conflict Warnings" --> Commander
    Commander -- "P0/P1 Priority Override, Resource & Unit Dispatch" --> SAHAY
```

### What Is DFD Level 1 (Functional Decomposition)?
* **Concept:** Breaks that single `0.0 SAHAY` bubble into **numbered sub-processes (`1.0`–`6.0`)** plus **data stores** (`D1`, `D2`), showing exactly how data is transformed and stored step by step.

```mermaid
flowchart TD
    Victim["Citizen / Victim"]
    Relay["Nearby Relay Phones"]
    Responder["First Responder"]
    Commander["Incident Commander"]

    P1(("1.0\nCapture, Sign &\nPersist SOS/Triage"))
    P2(("2.0\nBLE DTN\nStore-Carry-Forward"))
    P3(("3.0\nOpportunistic Sync\nVerify & Deduplicate"))
    P4(("4.0\nGIS Spatial\nClustering & Triage"))
    P5(("5.0\nAtomic Claim &\nResource Dispatch"))
    P6(("6.0\nGenerate & Propagate\nReverse ACK"))

    D1[("D1: Android Room DB\n(Incidents, Envelopes, SyncQueue, ACKs)")]
    D2[("D2: Supabase / PostGIS DB\n(devices, incidents, assignments, sync_receipts)")]

    Victim -- "2-Step SOS + Triage" --> P1
    P1 -- "ECDSA P-256 Signed Envelope" --> D1
    D1 <-- "Priority Queue (P0-P4)" --> P2
    P2 <-- "BLE GATT Hop" --> Relay

    D1 -- "Queued Bundle (Wi-Fi/Cellular)" --> P3
    P3 -- "Verified Incidents & Receipts" --> D2

    D2 -- "Spatial Incident Feed" --> P4
    P4 -- "MapLibre ~100m Clusters" --> Commander
    Commander -- "P0/P1 Override & Dispatch" --> P5

    Responder -- "Signed Claim Intent" --> P5
    P5 -- "Atomic Lock (assignments)" --> D2

    D2 -- "SERVER_ACK / DISPATCH_ACK" --> P6
    P6 -- "Reverse ACK Bundle" --> P2
    P6 -- "Help En Route + ETA" --> Victim
```

---

## 3. All 4 UML Diagrams for SAHAY (Matching College Format)

### UML 1: Class Diagram (Combining `00001_initial_schema.sql` + Android DTN/Room)
```mermaid
classDiagram
    class User {
        +UUID id
        +String email
        +String fullName
        +UserRole role
    }
    class Device {
        +String deviceId
        +String pseudonym
        +String publicKey
        +long lastSequenceNumber
    }
    class MessageEnvelope {
        +String envelopeId
        +String senderId
        +long sequenceNumber
        +int ttlSeconds
        +int hopCount
        +String payloadType
        +String signature
        +canonicalString()
    }
    class Incident {
        +UUID incidentId
        +IncidentType incidentType
        +SeverityLevel severity
        +String commanderPriority
        +IncidentStatus status
        +double latitude
        +double longitude
        +int victimCount
    }
    class Responder {
        +UUID responderId
        +String teamDesignation
        +String[] capabilities
        +ResponderStatus status
    }
    class Assignment {
        +UUID assignmentId
        +ClaimStatus claimStatus
        +String offlineSignedIntent
        +String conflictResolvedBy
    }
    class Resource {
        +UUID resourceId
        +String name
        +String category
        +int quantity
    }
    class Hazard {
        +UUID hazardId
        +String hazardType
        +HazardSeverity severity
        +boolean active
    }
    class SyncReceipt {
        +String messageId
        +long originSequence
        +String status
    }
    class AckReceipt {
        +String ackId
        +String ackType
        +String responderUnit
        +int etaMinutes
    }

    User "1" --> "0..*" Device : owns
    User "1" -- "0..1" Responder : profile
    Device "1" --> "0..*" MessageEnvelope : signs
    Device "1" --> "0..*" Incident : originates
    Device "1" --> "0..*" SyncReceipt : tracks
    Incident "1" --> "0..*" Assignment : claimed_via
    Responder "1" --> "0..*" Assignment : claims
    Incident "1" --> "0..*" Resource : allocated
    Incident "1" --> "0..*" AckReceipt : receives
    User "1" --> "0..*" Hazard : reports
```

### UML 2: Use Case Diagram (Derived from `00002_rls_policies.sql` + Mesh Roles)
* **System Boundary:** `SAHAY Emergency Platform`
* **Actors & Use Cases:**
  * **Citizen / Victim (`anon` / `citizen`):** Trigger 2-Step Offline SOS, Submit Optional 3-Step Triage, Track 4-Stage Status & Reverse ACK, View Active Hazards.
  * **Relay / Gateway Device (Automated Background Actor):** Discover Nearby Peers (BLE), Store-Carry-Forward Envelopes, Opportunistically Upload Bundles (`POST /v1/sync/push`), Broadcast Reverse ACKs.
  * **First Responder (`volunteer_responder` / `professional_responder`):** Offline Role Elevation (PIN/QR), View Proximity Incident Inbox, Claim Incident (Signed Intent), Update Rescue Status (`EN_ROUTE` -> `ON_SCENE` -> `RESOLVED`), Trigger Emergency SOS (if trapped).
  * **Incident Commander / Admin (`commander` / `admin`):** View MapLibre Spatial Clusters, Override Incident Priority (`P0`/`P1`), Resolve Conflicting Claims, Allocate Emergency Resources, Manage Users & Hazards.

### UML 3: State Diagram (Combined SOS Packet & Incident Lifecycle)
```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Armed : Tap 1 (5s Timer + Haptic)
    Armed --> Idle : 5s Timeout / Cancel
    Armed --> Committed_Local : Tap 2 (<1s Room DB + ECDSA Sign)

    Committed_Local --> Mesh_Relaying : Enqueued in PriorityQueue (P0)
    Mesh_Relaying --> TTL_Expired : Hop Limit or TTL Exceeded
    Mesh_Relaying --> Synced_Unassigned : Gateway Upload + Signature Valid (SERVER_ACK)

    Synced_Unassigned --> Claimed_Assigned : Atomic Claim Lock (assignments)
    Synced_Unassigned --> Cancelled : Commander / Citizen Cancel

    Claimed_Assigned --> En_Route : Dispatch Reverse ACK (DISPATCH_ACK)
    En_Route --> On_Scene : Responder Arrives
    On_Scene --> Resolved : Rescue Complete
    Resolved --> [*]
    Cancelled --> [*]
    TTL_Expired --> [*]
```

### UML 4: Sequence Diagram
*(Maintained in [Mermaid_Diagrams.md](../architecture/Mermaid_Diagrams.md#6-uml-4--sequence-diagram-end-to-end-closed-loop) and [System_Flows.md](../architecture/System_Flows.md#1-master-end-to-end-sequence-flow-all-actors) — shows `Victim Phone A` → `Relay Phone B` → `Gateway Phone C` → `FastAPI Sync Gateway` → `Supabase/PostGIS` → `Command Dashboard` / `Responder` → `Reverse ACK` back to Victim.)*

---

## 4. Detailed Audit of Your Current 15-Slide SAHAY PPT (Exact Changes Needed)

### A. Critical Fixes in Existing Slides
1. **Fix Broken Numbering & Slide Order (Highest Priority):**
   * Current order on Slides 7–13 is: `04` (System Logic) → `05` (Core Modules) → `6` (Tech Specs, missing leading `0` & dot) → `04` (Results & Discussion — **duplicate 04**) → `05` (Expected Outcome — **duplicate 05**) → `09` (Road to V2 — **out of order!**) → `06` (Conclusion) → `07` (References).
   * And Page 2 (`Contents`) only lists `01`–`08` and omits System Logic, Core Modules, Tech Specs, DFD, UML, and Road to V2!
   * **Fix:** Renumber cleanly from `01` to `12`/`13` (matching the Contents slide 1:1) and move `Road to V2 / Future Scope` **after** `Conclusion`.
2. **Fix Clipped College Header Text:**
   * On **Slide 8** (`05. Core System Modules`) and **Slide 12** (`09. Road to V2`), the right side of the header clips `"Nashik"` into `"Nashi"`; on **Slide 11**, `"Nashik"` is also cropped at the edge. Adjust header font size/width to match Slides 1–6 & 13–15.
3. **Fix Crypto Contradiction Between Slide 9 & Slide 12:**
   * **Slide 9** correctly says **`ECDSA P-256 signing via Android Keystore`**.
   * **Slide 12** (`Road to V2` Step 1) still says **`Ed25519 security`**. Change Slide 12 to **`ECDSA P-256 security`** so your slides don't contradict each other!
4. **Fix Background Consistency on Napkin Slides:**
   * Slides 7, 8, 9, and 12 have a light grey/cream tint around the edges from Napkin exports, whereas Slides 1–6, 10–11, and 13–15 are pure white. Export Napkin diagrams with **transparent/white background** so all slides look like one unified deck.
5. **Replace Generic References (Slide 14) & Missing Literature Survey Table:**
   * Slide 14 currently has generic placeholders (*"Research papers and literature related to DTN"*). Replace with real, verifiable citations:
     1. K. Fall, *"A Delay-Tolerant Network Architecture for Challenged Internets,"* ACM SIGCOMM, 2003.
     2. IRTF RFC 4838 — *Delay-Tolerant Networking Architecture* (DTNRG).
     3. P. Gardner-Stephen et al., *"The Serval Mesh: A Platform for Resilient Communications in Disaster & Crisis,"* IEEE GHTC, 2013.
     4. Android Developers Documentation — *Bluetooth Low Energy (BLE GATT), Room Persistence, and Android Keystore System*.
     5. FastAPI Documentation & PostgreSQL / PostGIS Spatial Documentation.

### B. Recommended Slide Order (Aligning SAHAY With Your College's Reference Format)
1. **Title Slide** *(Keep — looks very clean!)*
2. **Contents** *(Update numbers to match every slide below)*
3. **01. Introduction** *(Current Slide 3 — Core Concept)*
4. **02. Literature Survey & Gap Analysis** *(Add a comparison table like StockLence Slide 4 comparing Traditional 112/Cellular, Serval Mesh, Bridgefy/Briar, LoRa/Meshtastic vs. SAHAY, followed by your current Slide 4 Gap diagram)*
5. **03. Problem Identification & Objectives** *(Current Slides 5 & 6 — very strong)*
6. **04. System Architecture & Core Modules** *(Combine/align current Slide 8 + color-coded V1 Implemented vs. V2 Planned layer diagram like StockLence Slide 8)*
7. **05. Algorithm & Methodology** *(Step-by-step flow: 2-Step SOS → Room Commit → ECDSA P-256 Sign → 5-Tier Priority Queue → BLE Store-Carry-Forward → Gateway Sync & Deduplication → Atomic Claim → Reverse ACK)*
8. **06. DFD Level 0 & Level 1** *(Use the two DFD diagrams in Section 2 above)*
9. **07. UML Diagrams** *(Class, Use Case, State, Sequence — use Section 3 above; split across 2–4 clean slides so diagrams stay readable!)*
10. **08. Module Information & Technical Specifications** *(Current Slide 10 table + add a **Status** column: `V1 Complete` vs `V2 Live Hardware`, plus Slide 9 specs)*
11. **09. System Requirements (Front-End, Back-End & Hardware)** *(Like StockLence Slide 17: Android/Kotlin/Compose/Room, React/TS/MapLibre, Python/FastAPI, PostgreSQL/PostGIS, Docker, plus min Android/PC hardware specs)*
12. **10. Results & Prototype Demonstration** *(Add actual app/dashboard screenshots + verified test results: Gradle multi-node/1,000-envelope tests passing, `pytest` passing, `vite build` passing)*
13. **11. Conclusion** *(Current Slide 13)*
14. **12. Future Scope (Road to V2)** *(Current Slide 12 — moved here, with `Ed25519` fixed to `ECDSA P-256`)*
15. **13. References** *(Real citations above)*
16. **Thank You / Q&A** *(Current Slide 15)*
