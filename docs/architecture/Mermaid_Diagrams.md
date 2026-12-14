# SAHAY — Official Mermaid Diagram Source Repository (`docs/Sahay_Mermaid_Diagrams.md`)

**Purpose:** Version-controlled Mermaid.js diagram source definitions for all **DFD** and **UML** figures used in the **SAHAY** Stage-1 / V1 Presentation and technical documentation.

---

## 1. DFD Level 0 — Context Diagram

```mermaid
%%{init: {'theme': 'default'}}%%
flowchart LR
    Victim["Citizen / Victim"]
    Relay["Relay / Gateway Phone"]
    Responder["First Responder"]
    Commander["Incident Commander"]

    SAHAY(("0.0<br/>SAHAY<br/>Emergency<br/>System"))

    Victim -- "SOS Trigger, Triage Data, GPS" --> SAHAY
    SAHAY -- "Status Updates, Reverse ACK (Help En Route)" --> Victim

    Relay <-- "Signed DTN Envelopes & Reverse ACKs (BLE / HTTP)" --> SAHAY

    SAHAY -- "Nearby Incidents, Priority & Locations" --> Responder
    Responder -- "Signed Claim Intent & Status Updates" --> SAHAY

    SAHAY -- "Spatial Clusters, Alerts & Conflict Warnings" --> Commander
    Commander -- "P0/P1 Priority Override, Resource & Unit Dispatch" --> SAHAY
```

---

## 2. DFD Level 1 — Functional Decomposition (Edge & Cloud Split)

```mermaid
%%{init: {'theme': 'default'}}%%
flowchart LR
    subgraph Edge["Offline / Mesh Edge"]
        direction TB
        Victim["Citizen / Victim"]
        Relay["Nearby Relay Phones"]
        P1(("1.0<br/>Capture & Sign"))
        P2(("2.0<br/>BLE DTN Mesh"))
        D1[("D1: Room DB")]
    end

    subgraph Cloud["Cloud & Command"]
        direction TB
        P3(("3.0<br/>Sync & Dedup"))
        P4(("4.0<br/>GIS Clustering"))
        P5(("5.0<br/>Claim & Dispatch"))
        P6(("6.0<br/>Reverse ACK"))
        D2[("D2: PostGIS DB")]
        Responder["First Responder"]
        Commander["Incident Commander"]
    end

    Victim -- "SOS + Triage" --> P1
    P1 -- "ECDSA Envelope" --> D1
    D1 <--> P2
    P2 <--> Relay

    D1 -- "Sync Bundle" --> P3
    P3 --> D2
    D2 --> P4
    P4 -- "Clusters" --> Commander
    Commander -- "P0/P1 Dispatch" --> P5
    Responder -- "Claim Intent" --> P5
    P5 -- "Atomic Lock" --> D2
    D2 --> P6
    P6 -- "ACK Bundle" --> P2
    P6 -- "Help + ETA" --> Victim
```

---

## 3. UML 1 — Class Diagram (Supabase Schema + Android DTN/Room)

```mermaid
%%{init: {'theme': 'default'}}%%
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

---

## 4. UML 2 — Use Case Diagram

```mermaid
%%{init: {'theme': 'default'}}%%
flowchart LR
    Citizen["Actor:<br/>Citizen / Victim<br/>(anon / citizen)"]
    Relay["Actor:<br/>Relay / Gateway<br/>Device"]
    Responder["Actor:<br/>First Responder<br/>(volunteer / pro)"]
    Commander["Actor:<br/>Incident Commander<br/>/ Admin"]

    subgraph SAHAY["SAHAY Emergency Platform (System Boundary)"]
        direction TB
        UC1(["Trigger 2-Step Offline SOS"])
        UC2(["Submit Optional 3-Step Triage"])
        UC3(["Track 4-Stage Status & Reverse ACK"])
        UC4(["View Active Hazards"])
        UC5(["Relay BLE DTN Envelopes"])
        UC6(["Opportunistic Gateway Sync"])
        UC7(["Offline Role Elevation via PIN / QR"])
        UC8(["View Proximity Incident Inbox"])
        UC9(["Sign & Submit Claim Intent"])
        UC10(["Update Rescue Status"])
        UC11(["View MapLibre ~100m Clusters"])
        UC12(["Override Priority (P0 / P1)"])
        UC13(["Resolve Claim Conflicts & Allocate Resources"])
    end

    Citizen --- UC1
    Citizen --- UC2
    Citizen --- UC3
    Citizen --- UC4

    UC2 -. "<<extend>>" .-> UC1

    Relay --- UC5
    Relay --- UC6

    Responder --- UC1
    Responder --- UC7
    Responder --- UC8
    Responder --- UC9
    Responder --- UC10
    Responder --- UC4

    Commander --- UC11
    Commander --- UC12
    Commander --- UC13
    Commander --- UC9
```

---

## 5. UML 3 — State Diagram (2-Part Split)

### Part 1: Offline Capture, Mesh Relay & Gateway Sync (Field Plane)
*Stops at connector `(A)` once the incident reaches the central server.*

```mermaid
%%{init: {'theme': 'default'}}%%
stateDiagram-v2
    direction LR
    [*] --> Idle
    Idle --> Armed : Tap 1 (5s Timer + Haptic)
    Armed --> Idle : 5s Timeout / Cancel
    Armed --> Committed_Local : Tap 2 (<1s Room DB + ECDSA Sign)

    Committed_Local --> Mesh_Relaying : Enqueued in PriorityQueue (P0)
    Mesh_Relaying --> TTL_Expired : Hop Limit or TTL Exceeded
    Mesh_Relaying --> Synced_Unassigned : Gateway Upload + Valid Sig (SERVER_ACK)

    Synced_Unassigned --> A((A))
    TTL_Expired --> [*]
```

### Part 2: Command Triage, Responder Claim & Resolution (Coordination Plane)
*Resumes directly from connector `(A)` into `Synced_Unassigned`.*

```mermaid
%%{init: {'theme': 'default'}}%%
stateDiagram-v2
    direction LR
    A((A)) --> Synced_Unassigned

    Synced_Unassigned --> Claimed_Assigned : Atomic Claim Lock (assignments)
    Synced_Unassigned --> Cancelled : Commander / Citizen Cancel

    Claimed_Assigned --> En_Route : Dispatch Reverse ACK (DISPATCH_ACK)
    En_Route --> On_Scene : Responder Arrives
    On_Scene --> Resolved : Rescue Complete

    Resolved --> [*]
    Cancelled --> [*]
```

---

## 6. UML 4 — Sequence Diagram (End-to-End Closed Loop)

```mermaid
%%{init: {'theme': 'default'}}%%
sequenceDiagram
    autonumber
    actor Victim as Victim Phone A (Offline)
    participant Relay as Relay Phone B (BLE Mesh)
    participant Gateway as Gateway Phone C (Opportunistic)
    participant API as FastAPI Sync Gateway
    participant DB as Supabase / PostGIS DB
    actor Commander as Command Dashboard
    actor Responder as First Responder

    Note over Victim: Disaster Blackout (No Cellular / No Internet)
    Victim->>Victim: Tap 2-Step SOS (<1s Room DB Commit + ECDSA P-256 Sign)
    Victim->>Victim: Optional 3-Step Triage Wizard (Count, Hazards, Landmark)

    Note over Victim,Relay: Stage 1 - Store-Carry-Forward Mesh Hop
    Victim->>Relay: BLE GATT Transfer (Priority-0 Signed Envelope)
    Relay-->>Victim: Local Hop Receipt ("Relayed to Nearby Node")

    Note over Relay,Gateway: Stage 2 - Physical Mobility & Multi-Hop Relay
    Relay->>Gateway: BLE / Wi-Fi Handshake + Hash Inventory Sync

    Note over Gateway,API: Stage 3 - Opportunistic Gateway Ingestion
    Gateway->>Gateway: ConnectivityObserver Detects Wi-Fi / Cellular
    Gateway->>API: POST /v1/sync/push (Signed Envelope Bundle)
    API->>API: Deduplicate (sync_receipts) + Verify ECDSA Sig & Sequence
    API->>DB: Upsert Device, Incident & Incident Events
    API-->>Gateway: Return Signed DeliveryAckPayload (SERVER_ACK)

    Note over DB,Commander: Stage 4 - Command Triage & Anti-Collision Dispatch
    DB-->>Commander: Render Incident on MapLibre GIS (~100m Clusters)
    Commander->>Commander: Override Priority (P0 / P1) & Match Resources
    Responder->>API: POST /v1/incidents/{id}/claim (Signed Claim Intent)
    API->>DB: Atomic Claim Lock in assignments (Reject Duplicates)
    API-->>Gateway: Queue DeliveryAckPayload (DISPATCH_ACK + Unit + ETA)

    Note over Gateway,Victim: Stage 5 - Reverse Delivery ACK & Dispatch Loop
    Gateway->>Relay: Broadcast Compact Reverse ACK into BLE Mesh
    Relay->>Victim: Deliver Reverse ACK to Originating Device
    Note over Victim: Status Tracker Updates: "HELP EN ROUTE - Unit Alpha"
```
