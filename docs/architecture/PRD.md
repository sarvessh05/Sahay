**SAHAY**

**Product Requirements Document**

_Offline-first emergency communication and response coordination_

Version 2.0 • 15 August 2026

# 1. Executive Summary

Sahay is a smartphone-based emergency communication and response coordination system designed for situations in which conventional cellular or internet communication is unavailable, overloaded, or partitioned. Its defining capability is not simply an SOS button: Sahay is designed to move structured emergency information through nearby participating smartphones using opportunistic, store-carry-forward communication, while synchronising with an internet-connected gateway when connectivity becomes available.

The product has two operating planes. The field plane runs on Android smartphones and performs local discovery, peer-to-peer message exchange, offline incident handling, local routing/forwarding, and signed responder workflows. The coordination plane is a Python/FastAPI backend with a web-based command dashboard powered by PostgreSQL/PostGIS and Supabase Realtime. The backend is useful when any gateway reaches the internet, but the core emergency workflow must continue when it cannot.

**Core principle:** The network must degrade gracefully. Losing the internet must reduce central visibility, not make the emergency application useless.

# 2. Problem Statement

During disasters, accidents, floods, earthquakes, large public incidents, infrastructure failures, or network congestion, people may be unable to call emergency services or use cloud-dependent applications. A conventional mobile app that sends an SOS to a central server fails precisely when connectivity is most needed.

Sahay addresses five connected problems:

- Emergency reports cannot reliably reach a central server during network failure.
- Victims may have only intermittent connectivity and may not know whether their message was received.
- Responders need structured incident information rather than unstructured calls or chat messages.
- Multiple responders can independently travel to the same incident, causing duplicate dispatch and wasted resources.
- Command teams need a live operational picture, including incidents, responder status, hazards, resources, and network partitions.

# 3. Product Vision

Build a resilient emergency communication layer that can operate as a local mesh of ordinary smartphones, carry structured incident information across disconnected areas, and reconnect with central coordination when an opportunistic internet gateway is available.

- Offline-first by architecture, not as an afterthought.
- Structured emergency data over free-form chat.
- Store-carry-forward delivery for disconnected environments.
- Local autonomy at the edge with eventual central synchronisation.
- Signed offline responder coordination that prevents duplicate dispatch.
- Minimal user interaction during high-stress situations.
- Auditable event history for every incident and state transition.

# 4. Goals and Non-Goals

| **Goals** | **Non-Goals** |
| --- | --- |
| Create and propagate emergency SOS incidents without internet. | Replace government emergency services. |
| Support opportunistic multi-hop forwarding between smartphones using BLE baseline + optional Wi-Fi. | Guarantee delivery when no physical path exists. |
| Provide responder claiming, status and duplicate-dispatch prevention offline. | Provide professional-grade radio hardware. |
| Support opportunistic gateway discovery (any connected node acts as gateway). | Act as a general-purpose social network. |
| Synchronise local state with a FastAPI backend when an opportunistic gateway is available. | Depend on a permanent cloud or gateway infrastructure. |
| Provide a command dashboard with PostGIS spatial clustering for incident and resource coordination. | Promise life-saving outcomes or deterministic response times. |
| **V2 Deferred:** Full offline vector tiles/maps and comprehensive offline first-aid manuals. | Force V2 features (offline vector maps, detailed survival manuals) into V1. |

# 5. Target Users

| **Persona** | **Need** | **Primary capabilities** |
| --- | --- | --- |
| Victim / Citizen | Report an emergency with minimal effort. | SOS, questionnaire updates, delivery ACK status viewer. |
| Volunteer Responder | Discover and act on nearby incidents while offline. | Incident inbox, signed offline claims, responder status, offline coordinates. |
| Professional Responder | Coordinate multiple incidents and resources. | Priority queue, assignment, capability tags, incident timeline. |
| Incident Commander | Maintain operational awareness. | Dashboard, PostGIS spatial clustering, P0/P1 overrides, hazards, resource allocation. |
| System Administrator | Maintain the platform. | Users, roles, devices, opportunistic gateways, audit logs, platform health. |

# 6. Core User Journeys

## 6.1 Victim SOS - Connected

1. User opens Sahay and taps SOS.
2. App generates a unique `incident_id` and commits locally in <1 second.
3. If connected, the SOS event is sent directly to FastAPI backend and persisted into Supabase.
4. User completes optional questionnaire post-SOS, generating `QUESTIONNAIRE_UPDATED` events linked to the same `incident_id`.
5. User sees clear delivery acknowledgement progression: `SOS_CREATED` $\rightarrow$ `SERVER_RECEIVED` $\rightarrow$ `COMMAND_CENTER_ACKNOWLEDGED`.

## 6.2 Victim SOS - Offline

1. User creates an SOS while offline.
2. Incident is committed to local Room DB instantly (< 1s) under a unique `incident_id`.
3. The device enters DTN forwarding mode over BLE (or Wi-Fi where available).
4. Nearby Sahay field nodes store and carry the bundle until reaching an opportunistic gateway node.
5. The opportunistic gateway uploads the bundle to FastAPI `/v1/sync/push`.
6. FastAPI stores the incident in PostGIS PostgreSQL and generates a server delivery ACK.
7. Delivery ACKs propagate back through the mesh to notify the originating victim device.

## 6.3 Responder Claim and Signed Offline Actions

1. Responder receives an incident with location coordinates, severity, type, and current state.
2. Responder claims the incident.
3. When online, the claim is atomically validated by FastAPI/Supabase.
4. When offline, the responder generates a cryptographically signed claim intent (`Available`, `Assigned`, `En Route`, `On Scene`, `Resolved`) using their registered device key.
5. Signed offline actions sync upon gateway reachability and are reconciled deterministically by FastAPI.

# 7. Functional Requirements

| **ID** | **Requirement** | **Description** |
| --- | --- | --- |
| FR-001 | Instant SOS creation | User shall create an emergency SOS in a single tap; local Room DB commit in < 1 second. |
| FR-002 | Structured incident & questionnaire | SOS generates `incident_id`; questionnaire post-SOS generates update events (`QUESTIONNAIRE_UPDATED`) linked to existing `incident_id`. |
| FR-003 | Opportunistic Gateway Model | Any connected Android node shall advertise gateway availability over BLE and forward queued bundles to FastAPI. |
| FR-004 | Peer discovery & Multi-transport | Field devices shall discover peers using BLE as baseline, using Wi-Fi for bulk transfer when available. |
| FR-005 | Message exchange & Deduplication | Peers shall exchange authenticated messages and recognize previously processed message IDs. |
| FR-006 | Store-carry-forward | Devices shall retain undelivered messages until server ACK receipt, TTL expiry, or storage purge. |
| FR-007 | Incident Active Lifetime | Default active incident lifetime of 36 hours before transitioning to `EXPIRED`. |
| FR-008 | Delivery Acknowledgements | Server ACKs shall propagate backwards through the DTN mesh to notify originating sender. |
| FR-009 | Battery-Aware Operating Modes | Adaptive scanning and duty cycling (`NORMAL`, `LOW BATTERY`, `CRITICAL BATTERY`, `EXTREME BATTERY`). |
| FR-010 | Signed Responder Claims | Responders shall create signed offline claim intents (`Assigned`, `En Route`, `On Scene`, `Resolved`). |
| FR-011 | Deterministic Conflict Resolution | Backend shall reconcile conflicting offline claims using signed timestamps, sequence numbers, and rules. |
| FR-012 | PostGIS Spatial Engine | Central database shall use PostGIS `geography` for spatial radius queries, proximity searches, and grouping. |
| FR-013 | Spatial Incident Clustering | Command UI shall group nearby incidents (~100m proximity threshold) without merging underlying incident identities. |
| FR-014 | False SOS Cancellation | Users can cancel false SOS reports via an explicit `SOS_CANCELLED` event, preserving auditable record. |
| FR-015 | Capability-Based Dispatch | Match responder unit capabilities (`Medical`, `Trauma`, `Fire`, `Search & Rescue`, `Transport`) against incident needs. |
| FR-016 | V2 Defers | Full offline vector tile maps and comprehensive offline first-aid manuals are explicitly deferred to V2. |

# 8. Incident Data Model

| **Field** | **Purpose** | **Required** |
| --- | --- | --- |
| incident_id | Globally unique identifier for emergency | Yes |
| origin_device_id | Pseudonymous hardware ID of originating device | Yes |
| created_at | Origin timestamp | Yes |
| incident_type | Medical / Fire / Accident / Flood / Earthquake / Structural / Other | Yes |
| severity | Critical / High / Medium / Low | Yes |
| status | CREATED / TRIAGED / ASSIGNED / EN_ROUTE / ON_SCENE / RESOLVED / CANCELLED / REASSIGNED / UNABLE_TO_REACH / EXPIRED | Yes |
| location | PostGIS geography (lat, long, accuracy) acquired offline | Yes |
| victim_count | Approximate affected people | No |
| victim_condition | Structured condition summary | No |
| description | Short human-readable context | No |
| origin_sequence | Monotonic origin sequence for offline ordering | Yes |
| ttl | Maximum forwarding lifetime | Yes |
| signature | Ed25519 cryptographic signature | Yes |

# 9. Offline Mesh Requirements

- **Transport abstraction:** BLE GATT as primary guaranteed baseline; Wi-Fi high-throughput adapter optional.
- **Opportunistic gateway discovery:** Connected nodes advertise gateway capability; nodes select gateway based on reachability, internet availability, and queue length.
- **Inventory exchange:** Exchange compact hashes to request missing bundles.
- **Priority queues:** SOS/P0 packets prioritized over routine telemetry.
- **Delivery ACK termination:** Stop forwarding once server ACK receipt is received or TTL/hop count expires.
- **Battery strategy:** Four conceptual operating modes (`NORMAL`, `LOW BATTERY`, `CRITICAL BATTERY`, `EXTREME BATTERY`).
- **Mesh Observability:** Field devices display active peers, queue size, forwarded/dropped message counts, and battery status.

# 10. Backend / Command Plane

- **FastAPI REST API:** Sync endpoints (`POST /v1/sync/push`, `POST /v1/sync/pull`), incident ingestion, and responder management.
- **Supabase Realtime & PostGIS:** Live database event broadcasts over WebSockets to Command Dashboard; PostGIS spatial indexing.
- **Conflict Reconciler:** Deterministic resolution of signed offline claim intents.
- **Server Delivery ACK Generator:** Produces ACK bundles for reverse propagation across the DTN mesh.

# 11. Security & Privacy Model

- **Device Identity & Keystore:** Device public/private key pair generated in Android Keystore.
- **Signed Offline Actions:** All offline responder status transitions and SOS updates cryptographically signed.
- **Role-Based Access Control (RBAC):** Supabase Auth & PostgreSQL RLS enforce granular visibility for Citizens, Volunteer Responders, Professional Responders, Commanders, and Admins.
- **Anti-Replay:** Monotonic sequence numbers, timestamps, nonces, and signature verification prevent replay attacks.

# 12. Development & Documentation Roadmap

Project specifications are documented across 12 modular files under `docs/`:
1. `Sahay_PRD.md` (This document)
2. `Sahay_Tech_Stack.md`
3. `Sahay_Architecture_Decisions.md`
4. `Sahay_DTN_Protocol.md`
5. `Sahay_Data_Model.md`
6. `Sahay_Security_Model.md`
7. `Sahay_Threat_Model.md`
8. `Sahay_BLE_Transport.md`
9. `Sahay_Incident_State_Machine.md`
10. `Sahay_Offline_Strategy.md`
11. `Sahay_API_Specification.md`
12. `Sahay_Testing_Strategy.md`