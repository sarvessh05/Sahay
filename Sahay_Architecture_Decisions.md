# SAHAY — Architecture & Project Decisions (`Sahay_Architecture_Decisions.md`)

**Document Version:** 2.0  
**Date:** 15 August 2026  
**Status:** Approved Active Architectural Baseline  

---

## 1. Overview & System Architecture

Sahay is an offline-first emergency communication and response coordination platform engineered to operate reliably during cellular outages, network congestion, and natural disasters.

### Agreed Component Architecture

```text
┌──────────────────────────────────────────────────────────┐
│              Command Center Dashboard (Web UI)            │
│         React + TypeScript + Vite + Tailwind + MapLibre   │
│            (Prototypes built in Lovable -> Monorepo)     │
└───────────────▲──────────────────────────────▲───────────┘
                │                              │
   Realtime     │ Postgres Subscriptions       │ Supabase Auth
   Data Sync    │                              │ & Direct Queries
                │                              │
┌───────────────┴──────────────────────────────┴───────────┐
│                    Supabase Backend                      │
│      PostgreSQL DB (PostGIS) • Auth & RLS • Realtime      │
└──────────────────────────────▲───────────────────────────┘
                               │ Database Inserts / Writes
┌──────────────────────────────┴───────────────────────────┐
│             FastAPI Gateway & Sync Service               │
│       (Python 3.14 • Pydantic v2 • Sync Endpoints)       │
│  - Verifies device signatures & monotonic sequence IDs   │
│  - Deduplicates DTN store-carry-forward packets           │
│  - Reconciles offline claim conflict intents              │
│  - Generates server delivery ACK bundles                  │
└──────────────────────────────▲───────────────────────────┘
                               │ Opportunistic Gateway HTTP Upload
┌──────────────────────────────┴───────────────────────────┐
│               Android Field Client Nodes                 │
│         Native Kotlin • Jetpack Compose • Room DB        │
│         BLE + Wi-Fi Multi-Transport DTN Mesh Engine      │
└──────────────────────────────────────────────────────────┘
```

---

## 2. Core Architectural Decisions (V1 Baseline)

### 2.1 Gateway Discovery & Opportunistic Gateway Model
* **No Permanent Gateway**: Sahay does NOT rely on dedicated or static gateway hardware.
* **Opportunistic Gateway Capability**: Any connected Sahay Android node that acquires active internet connectivity (cellular/Wi-Fi) automatically acts as an opportunistic gateway.
* **Capability Advertising**: Connected nodes advertise gateway availability over BLE.
* **Gateway Selection Criteria**: Nearby nodes select an available gateway using practical connectivity criteria:
  1. Gateway reachability via P2P link.
  2. Active internet availability.
  3. Connection usability/health.
  4. Preference for lower current queue length or recent successful sync timestamp.
* **Multi-Gateway Redundancy**: Transmitting identical packets through multiple gateways is explicitly acceptable — backend packet deduplication prevents duplicate processing.

### 2.2 Offline Responder Identity & Session Model
* **Authentication Model**: `Online authentication (Supabase Auth)` → `Authenticated User` → `Registered Device` → `Device Cryptographic Key Pair (Android Keystore)` → `Offline Signed Actions`.
* **Offline Action Permissions**: While offline, a responder can view received incidents, claim incidents, update responder status (`Available`, `Assigned`, `En Route`, `On Scene`, `Unavailable`), and mark incidents `Resolved`.
* **Cryptographic Provenance**: Every offline responder action is locally stored and cryptographically signed using the device's private key. Actions sync upon gateway reachability and undergo backend reconciliation.

### 2.3 Incident State Machine
* **Lifecycle States**: The system enforces an explicit state machine:
  $$\text{CREATED} \longrightarrow \text{TRIAGED} \longrightarrow \text{ASSIGNED} \longrightarrow \text{EN\_ROUTE} \longrightarrow \text{ON\_SCENE} \longrightarrow \text{RESOLVED}$$
* **Exceptional Transitions**: Supported exceptional states: `CANCELLED`, `REASSIGNED`, `UNABLE_TO_REACH`, `EXPIRED`.
* **Priority Decoupling**: Incident Priority (`P0` / `P1`) is distinct from lifecycle status and can be adjusted independently by an authorized Incident Commander.

### 2.4 Deterministic Conflict Resolution
* **Offline Conflict Reconciler**: When multiple responders claim the same incident while offline, the FastAPI backend applies deterministic conflict resolution.
* **Specification Requirements**: The design specification formalizes ordering rules based on:
  1. Signed claim timestamps & device sequence numbers.
  2. Claim precedence and unit capability match.
  3. Tie-breaking rules for identical timestamps.
  4. Commander override capabilities.
  5. Out-of-order and stale event handling.

### 2.5 GPS / Location & PostGIS Spatial Architecture
* **Offline GPS Acquisition**: Raw GNSS/GPS location acquisition operates 100% offline without cellular or internet data.
* **Auxiliary Internet Use**: Internet connectivity only assists with A-GPS, map tile downloads, reverse geocoding, and online routing.
* **PostGIS Extension**: All geospatial data (`incidents`, `responders`, `hazards`) is stored in PostgreSQL using **PostGIS** `geography` types.
* **Spatial Querying**: Enables spatial radius queries, proximity searches, spatial grouping, and distance calculations directly in SQL.

### 2.6 Deferral of Full Offline Maps to V2
* **V1 Baseline**: Full offline vector tiles, offline routing, and downloadable map region packages are explicitly **deferred to V2**.
* **V1 Functionality**: Field apps and the command dashboard capture and display raw coordinates, spatial accuracy, and online tiles when connected.

### 2.7 Multi-Transport DTN Architecture (BLE + Wi-Fi)
* **Transport Hierarchy**:
  * **Bluetooth LE (BLE)**: Primary, mandatory, guaranteed transport baseline for peer discovery, small emergency messages, SOS propagation, metadata exchange, and low-power forwarding.
  * **Wi-Fi**: Secondary, high-throughput transport for bulk bundle transfers when available.
* **Transport Agnostic Protocol**: The core DTN protocol layer sits above BLE and Wi-Fi adapters. Sahay remains 100% functional on BLE alone.

### 2.8 Battery-Aware Strategy
* **Operating Modes**:
  * `NORMAL`: Full mesh scanning, advertising, and forwarding.
  * `LOW BATTERY`: Reduced BLE scan frequency and background duty cycling.
  * `CRITICAL BATTERY`: Prioritize SOS / `P0` traffic; restrict routine telemetry.
  * `EXTREME BATTERY`: Preserve device core functionality while maintaining minimal emergency SOS listen/transmit capability.

### 2.9 SOS & Questionnaire Lifecycle
* **Initial SOS**: One-tap SOS press generates `incident_id`, creates the initial SOS packet, commits locally in `<1s`, and begins forwarding immediately without waiting for network or questionnaires.
* **Questionnaire Updates**: Post-SOS questionnaires do NOT create new incidents. They generate `QUESTIONNAIRE_UPDATED`, `VICTIM_COUNT_UPDATED`, or `HAZARD_UPDATED` events linked to the original `incident_id`.

### 2.10 Incident ID vs Device ID
* **Separation of Concerns**:
  * `incident_id` (e.g., `INC-123`): Identifies the emergency incident across its lifetime.
  * `origin_device_id` (e.g., `DEV-456`): Identifies the physical device generating the message for cryptography, signature verification, sequence tracking, and audit logging.

### 2.11 Delivery Acknowledgement & Propagation
* **ACK Progression**:
  $$\text{SOS\_CREATED} \longrightarrow \text{MESH\_RECEIVED} \longrightarrow \text{GATEWAY\_REACHED} \longrightarrow \text{SERVER\_RECEIVED} \longrightarrow \text{COMMAND\_CENTER\_ACKNOWLEDGED}$$
* **Reverse Mesh Propagation**: Server delivery acknowledgements propagate backwards through the DTN mesh to provide sender feedback and control forwarding loops.

### 2.12 DTN Forwarding Completion
* **Loop & Forwarding Termination**: Devices stop forwarding packets once a server ACK receipt is received, or when TTL / hop count limits expire.

### 2.13 False SOS Cancellation
* **Auditable Cancellation**: False SOS reports are cancelled via an explicit `SOS_CANCELLED` update event linked to the `incident_id`, NOT by deleting database records. Original records remain preserved for auditability.

### 2.14 Incident Active Lifetime
* **Expiration Threshold**: V1 uses a default active incident lifetime of **36 hours** (configurable). Expired active incidents transition to `EXPIRED`.

### 2.15 Multiple SOS Actions Handling
* **Emergency Reuse**: Subsequent SOS triggers from the same device during an active emergency reuse the existing active `incident_id`. A separate emergency occurring later receives a distinct `incident_id`.

### 2.16 Multiple Nearby Victims & Spatial Incident Clustering
* **No Automatic Merging**: Nearby incidents are NEVER automatically merged into a single incident entity.
* **Spatial Incident Clustering**: The Command Dashboard UI clusters geographically close incidents (~100m proximity threshold) for commander visualization while maintaining individual incident identities.

### 2.17 Deduplication vs Identity vs Clustering
* **Packet Deduplication**: Identical DTN envelope received multiple times $\rightarrow$ processed once.
* **Incident Identity**: Multiple update events belonging to the same emergency $\rightarrow$ same `incident_id`.
* **Spatial Clustering**: Distinct incidents in close proximity $\rightarrow$ grouped visually in UI via PostGIS spatial clustering.

### 2.18 Questionnaire Schema Versioning
* **Payload Versioning**: Questionnaire packets include schema version tags (e.g., `q_version: 1`) to ensure backward compatibility as questionnaires evolve.

### 2.19 Deferral of Comprehensive Offline Guidance to V2
* **V1 Baseline**: Detailed interactive first-aid and survival guidance manuals are **deferred to V2**. V1 focuses on core SOS, DTN transport, and triage dispatch.

### 2.20 Resource & Responder Capability Model
* **Capability Tags**: Responders and resources register capabilities (`Medical`, `Trauma`, `Fire`, `Search & Rescue`, `Structural Rescue`, `Water Rescue`, `Transport`).
* **Targeted Dispatch**: Incidents declare required capabilities, enabling the dashboard to recommend matching units.

### 2.21 Security & Threat Model Scope
* **Audit Scope**: Document requirements for replay attack protection, fake device detection, claim hijacking prevention, location manipulation protection, and key revocation.

### 2.22 Privacy & Role-Based Visibility
* **Access Control**: Role-based visibility enforced via Supabase Auth and PostgreSQL RLS policies. Sensitive victim details are restricted by operational role (`Citizen`, `Volunteer`, `Professional Responder`, `Commander`, `Admin`).

### 2.23 Scale Validation Targets
* **Benchmark Tiers**: System performance benchmarked across 10-device, 100-device, and 1,000-device simulated topologies.

### 2.24 Mesh Observability & On-Device Diagnostics
* **Field Diagnostics**: On-device telemetry screen displaying discovered peers, local queue size, forwarded/dropped/expired messages, battery mode, and last gateway contact.

### 2.25 Production Deployment Baseline
* **Baseline**: Preserves standard Docker Compose environment for FastAPI, PostgreSQL/Supabase, and Redis. High-availability infra hardening deferred to production deployment phase.

### 2.26 Expanded Acceptance Testing Scenarios
* **Test Scenarios**: Multi-hop DTN delivery, complete internet outage recovery, disconnected cluster reconnection, duplicate offline claim resolution, gateway disappearing mid-sync, ACK propagation, phone restart queue persistence, and out-of-order update reconciliation.

---

## 3. Planned Project Documentation Suite

The project documentation under `docs/` is structured into 12 specifications:

```text
docs/
├── Sahay_PRD.md                           # Master Product Requirements Document
├── Sahay_Tech_Stack.md                    # Technology Stack & Tooling Guidelines
├── Sahay_Architecture_Decisions.md        # Architecture Decisions & System Baseline (This file)
├── Sahay_DTN_Protocol.md                  # DTN Envelope, Store-Carry-Forward & ACK Protocol
├── Sahay_Data_Model.md                    # PostgreSQL Schemas, Event Models & PostGIS Types
├── Sahay_Security_Model.md                # Cryptography, Keystore & Device Verification
├── Sahay_Threat_Model.md                  # Threat Analysis & Attack Mitigation
├── Sahay_BLE_Transport.md                 # BLE GATT Service Specs & Duty Cycling
├── Sahay_Incident_State_Machine.md        # Lifecycle States & Transition Matrix
├── Sahay_Offline_Strategy.md              # Opportunistic Gateway & Offline Session Model
├── Sahay_API_Specification.md             # FastAPI REST & Gateway Endpoints
└── Sahay_Testing_Strategy.md              # Integration, Scale & Mesh Testing Plan
```

### Prioritized Documentation Schedule:
1. `Sahay_DTN_Protocol.md`
2. `Sahay_Data_Model.md`
3. `Sahay_Incident_State_Machine.md`
4. `Sahay_BLE_Transport.md`
5. `Sahay_Security_Model.md`
6. `Sahay_Offline_Strategy.md`
7. `Sahay_API_Specification.md`
8. `Sahay_Testing_Strategy.md`
