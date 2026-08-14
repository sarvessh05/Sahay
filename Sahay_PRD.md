**SAHAY**

**Product Requirements Document**

_Offline-first emergency communication and response coordination_

Version 1.0 • 14 August 2026

# 1\. Executive Summary

Sahay is a smartphone-based emergency communication and response coordination system designed for situations in which conventional cellular or internet communication is unavailable, overloaded, or partitioned. Its defining capability is not simply an SOS button: Sahay is designed to move structured emergency information through nearby participating smartphones using opportunistic, store-carry-forward communication, while synchronising with an internet-connected gateway when connectivity becomes available.

The product has two operating planes. The field plane runs on Android smartphones and performs local discovery, peer-to-peer message exchange, offline incident handling, local routing/forwarding, and responder workflows. The coordination plane is a Python/FastAPI backend with a web-based command dashboard. The backend is useful when any gateway reaches the internet, but the core emergency workflow must continue when it cannot.

**Core principle:** The network must degrade gracefully. Losing the internet must reduce central visibility, not make the emergency application useless.

# 2\. Problem Statement

During disasters, accidents, floods, earthquakes, large public incidents, infrastructure failures, or network congestion, people may be unable to call emergency services or use cloud-dependent applications. A conventional mobile app that sends an SOS to a central server fails precisely when connectivity is most needed.

Sahay addresses five connected problems:

- Emergency reports cannot reliably reach a central server during network failure.
- Victims may have only intermittent connectivity and may not know whether their message was received.
- Responders need structured incident information rather than unstructured calls or chat messages.
- Multiple responders can independently travel to the same incident, causing duplicate dispatch and wasted resources.
- Command teams need a live operational picture, including incidents, responder status, hazards, resources, and network partitions.

# 3\. Product Vision

Build a resilient emergency communication layer that can operate as a local mesh of ordinary smartphones, carry structured incident information across disconnected areas, and reconnect with central coordination when an internet gateway is available.

- Offline-first by architecture, not as an afterthought.
- Structured emergency data over free-form chat.
- Store-carry-forward delivery for disconnected environments.
- Local autonomy at the edge with eventual central synchronisation.
- Responder coordination that prevents duplicate dispatch.
- Minimal user interaction during high-stress situations.
- Auditable event history for every incident and state transition.

# 4\. Goals and Non-Goals

| **Goals**                                                                   | **Non-Goals**                                                 |
| --------------------------------------------------------------------------- | ------------------------------------------------------------- |
| Create and propagate emergency SOS incidents without internet.              | Replace government emergency services.                        |
| Support opportunistic multi-hop forwarding between smartphones.             | Guarantee delivery when no viable physical path exists.       |
| Provide responder claiming, status and duplicate-dispatch prevention.       | Provide professional-grade radio hardware.                    |
| Provide offline maps, incident guidance and local operational state.        | Act as a general-purpose social network.                      |
| Synchronise local state with a FastAPI backend when a gateway is available. | Depend on a permanent cloud connection.                       |
| Provide a command dashboard for incident and resource coordination.         | Promise life-saving outcomes or deterministic response times. |

# 5\. Target Users

| **Persona**            | **Need**                                     | **Primary capabilities**                                    |
| ---------------------- | -------------------------------------------- | ----------------------------------------------------------- |
| Victim / Citizen       | Report an emergency with minimal effort.     | SOS, incident details, status, offline guidance.            |
| Volunteer Responder    | Discover and act on nearby incidents.        | Incident inbox, claim, navigation, status updates.          |
| Professional Responder | Coordinate multiple incidents and resources. | Priority queue, assignment, team status, incident timeline. |
| Incident Commander     | Maintain operational awareness.              | Dashboard, map, resources, hazards, dispatch control.       |
| System Administrator   | Maintain the platform.                       | Users, roles, devices, gateways, audit logs, health.        |

# 6\. Core User Journeys

## 6.1 Victim SOS - Connected

1. User opens Sahay and taps SOS.
2. App captures timestamp, approximate location if available, incident type, severity and optional victim count/condition.
3. Incident receives a globally unique incident ID and a local device sequence number.
4. If internet is available, the event is uploaded to FastAPI.
5. Backend validates, stores and broadcasts the incident to authorised responders/command users.
6. User sees a clear acknowledgement state: Created → Received → Assigned → Responding → Resolved.

## 6.2 Victim SOS - Offline

1. User creates an SOS while offline.
2. Incident is committed to the local encrypted database before any network transmission is attempted.
3. The device enters forwarding mode and exchanges pending messages with eligible nearby Sahay peers.
4. A peer stores the message and later forwards it to another peer or an internet gateway.
5. The gateway uploads the incident to FastAPI and receives acknowledgement.
6. Acknowledgement propagates back through the opportunistic network when a route becomes available.

## 6.3 Responder Claim and Duplicate Prevention

1. Responder receives an incident with priority, location, type and current assignment state.
2. Responder requests a claim.
3. When connected to the backend, the claim is atomically accepted or rejected.
4. When disconnected, the responder creates a signed claim intent locally; conflict resolution occurs during synchronisation.
5. The incident state changes to Assigned/Responding once a valid assignment wins.
6. Other responders see the assignment when they receive the updated state, reducing duplicate dispatch.

# 7\. Functional Requirements

| **ID** | **Requirement**         | **Description**                                                                                                               |
| ------ | ----------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| FR-001 | SOS creation            | User shall create an emergency incident in a maximum of a few deliberate interactions.                                        |
| FR-002 | Structured incident     | Incident shall contain type, severity, timestamp, location quality, victim count/condition and optional notes/media metadata. |
| FR-003 | Offline persistence     | Incidents shall be stored locally before transmission.                                                                        |
| FR-004 | Peer discovery          | Field devices shall discover nearby Sahay peers using supported phone-to-phone transports.                                    |
| FR-005 | Message exchange        | Peers shall exchange authenticated, deduplicated messages.                                                                    |
| FR-006 | Store-carry-forward     | A device shall retain undelivered messages and retry when an eligible peer appears.                                           |
| FR-007 | TTL                     | Every forwarded message shall have an expiry/TTL to prevent indefinite propagation.                                           |
| FR-008 | Deduplication           | Devices shall recognise previously seen message IDs and avoid redundant processing.                                           |
| FR-009 | Priority                | Emergency messages shall have priority over routine telemetry.                                                                |
| FR-010 | Responder claim         | Authorised responders shall be able to claim incidents.                                                                       |
| FR-011 | Assignment conflict     | The system shall resolve conflicting claims deterministically.                                                                |
| FR-012 | Responder status        | Responder shall publish statuses such as Available, Assigned, En Route, On Scene and Unavailable.                             |
| FR-013 | Incident timeline       | Every significant incident state change shall be recorded.                                                                    |
| FR-014 | Offline guidance        | The app shall expose preloaded emergency guidance without requiring internet.                                                 |
| FR-015 | Hazards                 | Authorised users shall create and propagate hazard reports.                                                                   |
| FR-016 | Resources               | Command users shall manage resources and availability.                                                                        |
| FR-017 | Gateway sync            | A connected gateway shall synchronise local events with FastAPI.                                                              |
| FR-018 | Conflict reconciliation | Backend shall reconcile duplicate/out-of-order events using event IDs, versions and timestamps.                               |
| FR-019 | Dashboard               | Command users shall see incidents, responders, hazards and network status.                                                    |
| FR-020 | Audit                   | Security-sensitive actions shall be auditable.                                                                                |

# 8\. Incident Data Model

| **Field**        | **Purpose**                                                                  | **Required** |
| ---------------- | ---------------------------------------------------------------------------- | ------------ |
| incident_id      | Globally unique identifier                                                   | Yes          |
| origin_device_id | Device that created the incident                                             | Yes          |
| created_at       | Origin timestamp                                                             | Yes          |
| incident_type    | Medical / Fire / Accident / Flood / Earthquake / Other                       | Yes          |
| severity         | Critical / High / Medium / Low                                               | Yes          |
| status           | Created / Received / Assigned / Responding / On Scene / Resolved / Cancelled | Yes          |
| location         | Latitude/longitude plus accuracy/quality                                     | Preferred    |
| victim_count     | Approximate affected people                                                  | No           |
| victim_condition | Structured condition summary                                                 | No           |
| description      | Short human-readable context                                                 | No           |
| origin_sequence  | Monotonic origin sequence for offline ordering                               | Yes          |
| ttl              | Maximum forwarding lifetime                                                  | Yes          |
| signature        | Message authenticity/integrity                                               | Yes          |

# 9\. Offline Mesh Requirements

The offline layer is the differentiating component of Sahay. The product should use a transport abstraction so that discovery and exchange mechanisms can evolve independently from the message protocol.

- Transport adapters: Bluetooth Low Energy discovery/control and a higher-throughput local transport where supported.
- Peer handshake: exchange protocol version, device pseudonymous ID, capabilities, clock estimate and supported message types.
- Inventory exchange: peers first exchange compact message identifiers/hashes, then transfer only missing messages.
- Priority queues: SOS/incident events before telemetry, then lower-priority updates.
- Store-and-forward: retain messages until acknowledgement, expiry, storage pressure, or explicit deletion policy.
- Duplicate suppression: message ID + origin device + sequence/version.
- Hop metadata: optional hop count and route provenance for diagnostics; never rely on a single path.
- Partition awareness: devices operate independently in disconnected clusters and reconcile after reconnection.
- Security: all application payloads are authenticated and sensitive payloads are encrypted end-to-end where feasible.

**Important engineering constraint:** The Android field client is the authoritative offline node. A normal browser/PWA should not be treated as equivalent because background peer-to-peer discovery and device radios are platform constrained.

# 10\. Backend / Command Plane

- FastAPI REST API for authentication, incident ingestion, responder operations, resources, hazards and synchronisation.
- WebSocket/SSE channel for live command-dashboard updates when internet connectivity exists.
- PostgreSQL as the authoritative central event/state store.
- Redis for transient coordination, rate limiting and background job support where required.
- Object storage for optional incident attachments; never make media mandatory for core SOS delivery.
- Background workers for reconciliation, notifications, cleanup and analytics.
- OpenAPI-generated API contract shared with frontend and test tooling.

# 11\. Roles and Permissions

| **Role**               | **Permissions**                                                                         |
| ---------------------- | --------------------------------------------------------------------------------------- |
| Citizen                | Create own incidents, view own incident status, submit updates/cancel where permitted.  |
| Volunteer Responder    | View assigned/eligible incidents, claim, update responder status, submit field updates. |
| Professional Responder | Manage assigned incidents, teams, resources and field reports.                          |
| Incident Commander     | Full operational control over incidents, dispatch, hazards, resources and dashboard.    |
| Administrator          | System configuration, users, roles, devices, audit and platform health.                 |

# 12\. Non-Functional Requirements

| **Area**        | **Requirement**                                                                                     |
| --------------- | --------------------------------------------------------------------------------------------------- |
| Availability    | Core field workflows must remain usable without backend availability.                               |
| Performance     | Local SOS creation should feel immediate; target local commit under 1 second on supported devices.  |
| Scalability     | Backend should support horizontal API scaling and stateless request handling.                       |
| Reliability     | Message processing must be idempotent.                                                              |
| Security        | Use authenticated identities, signed events, encrypted transport and least-privilege access.        |
| Privacy         | Collect only operationally necessary location and identity data; define retention rules.            |
| Battery         | Peer discovery/forwarding must use adaptive duty cycles rather than continuous high-power scanning. |
| Observability   | Central service logs, metrics and traces; field diagnostics should be exportable.                   |
| Accessibility   | High-contrast, large touch targets, clear emergency states and minimal text entry.                  |
| Maintainability | Protocol, transport, API and UI must be modular and versioned.                                      |

# 13\. Security Model

- Device identity should use a stable internal identifier plus rotating/pseudonymous network identity where practical.
- Use public-key signatures for critical event authenticity and device-to-device trust.
- Use TLS for all internet communication.
- Use short-lived access tokens and refresh-token rotation for backend accounts.
- Separate citizen, responder and command privileges through RBAC.
- Do not expose internal device identifiers unnecessarily.
- Prevent replay using event IDs, nonces, timestamps and monotonic sequences.
- Treat offline claims as intents until reconciled by authoritative conflict-resolution rules.
- Maintain immutable or append-only audit records for dispatch and assignment decisions.

# 14\. MVP Scope

- Android field app with SOS creation and local persistence.
- Peer discovery and basic message exchange using one primary transport.
- Store-carry-forward queue with TTL and deduplication.
- FastAPI backend with authentication and incident ingestion.
- PostgreSQL incident store.
- Responder web dashboard with incident list/map and claim workflow.
- Gateway synchronisation from a connected Android device.
- Basic offline emergency guidance.
- Audit/event timeline.

# 15\. Post-MVP

- Multi-transport adaptive routing.
- Advanced routing metrics and congestion control.
- Team/vehicle/resource allocation.
- Hazard and infrastructure mapping.
- Encrypted media forwarding.
- Formal responder organisations and verification.
- Advanced analytics and after-action reports.
- Dedicated gateway devices or community gateway mode.
- Interoperability with external emergency systems where APIs are available.

# 16\. Success Metrics

| **Metric**               | **Target / Interpretation**                                                                                |
| ------------------------ | ---------------------------------------------------------------------------------------------------------- |
| Offline SOS local commit | < 1 second on reference device.                                                                            |
| Successful peer transfer | Measured across controlled distance/interference scenarios; target ≥95% under defined lab conditions.      |
| Duplicate processing     | <1% of received messages cause duplicate application-level records.                                        |
| Gateway convergence      | A queued incident reaches backend after connectivity becomes available and a valid forwarding path exists. |
| Claim conflict rate      | Low enough that deterministic resolution is rare and observable.                                           |
| Battery overhead         | Measure against baseline device use during 1h/4h emergency-mode trials.                                    |
| Crash-free sessions      | ≥99% for MVP field trials.                                                                                 |
| Dashboard freshness      | Near-real-time when connected; explicit stale indicator when disconnected.                                 |

# 17\. Acceptance Criteria

1. Two Android devices can exchange a structured SOS without internet.
2. A three-device chain can carry an SOS from origin to a device that did not directly meet the origin.
3. A queued SOS survives application restart and continues forwarding.
4. The same message received twice does not create two incidents.
5. A device that later reaches internet can upload previously queued incidents.
6. Backend acknowledgement can be reconciled back to the origin device when a route exists.
7. Two responders cannot both become authoritative assignees for the same incident.
8. Command dashboard clearly differentiates current, stale and offline data.
9. All critical state changes are auditable.
10. The system remains usable for core SOS creation when the backend is completely unreachable.

# 18\. Risks and Mitigations

| **Risk**                            | **Impact** | **Mitigation**                                                                                        |
| ----------------------------------- | ---------- | ----------------------------------------------------------------------------------------------------- |
| Mobile OS background restrictions   | High       | Design an explicit emergency mode, foreground service strategy and platform-specific transport layer. |
| Peer-to-peer radio limitations      | High       | Prototype transport feasibility early; keep transport abstraction modular.                            |
| Battery drain                       | Medium     | Adaptive discovery intervals, priority-based forwarding and duty cycling.                             |
| Clock differences                   | Medium     | Use event IDs and logical ordering; timestamps are contextual, not sole conflict authority.           |
| Malicious/spam incidents            | High       | Authentication, rate limits, trust levels, signatures and moderation/escalation.                      |
| No physical path between partitions | High       | Make limitation explicit; use gateways and store-carry-forward when a path eventually appears.        |
| GPS unavailable                     | Medium     | Store location quality; allow manual landmark/location description.                                   |
| Backend outage                      | High       | Edge-first design and local operation; gateway sync retries later.                                    |

# 19\. Development Phases

| **Phase**         | **Outcome**                                                                    |
| ----------------- | ------------------------------------------------------------------------------ |
| P0 - Feasibility  | Prove Android peer discovery + transfer + persistence in airplane mode.        |
| P1 - Offline Core | SOS, local DB, message envelope, queue, TTL, deduplication.                    |
| P2 - Backend      | FastAPI auth, incidents, sync endpoints, PostgreSQL.                           |
| P3 - Responder    | Dashboard, claims, responder states, map.                                      |
| P4 - Resilience   | Multi-hop testing, partitions, reconciliation, failure injection.              |
| P5 - Hardening    | Security, battery, accessibility, observability, documentation and final demo. |

# 20\. Product Decisions

**Decision 1:** Sahay is not a web-only product. The field node is a native Android application because the core value depends on device radios, background execution and offline persistence.

**Decision 2:** FastAPI is the central coordination/API layer, not the mechanism that creates the offline mesh.

**Decision 3:** npm/Node is used for the web/dashboard development toolchain and frontend ecosystem; it does not replace the Android networking layer.

**Decision 4:** The system uses eventual consistency across partitions. The backend is authoritative when reachable, while offline devices remain operational and reconcile later.

# 21\. Reference Basis

Technology-version checks for this document were made on 14 August 2026. Python 3.14.6 is the current stable Python feature release; Python 3.13.14 is a mature alternative. FastAPI documentation currently recommends installation through its standard package extras and supports Python 3.10+. Node.js 24.x is an LTS line while Node.js 26.x is the current line; the project should standardise on an LTS release for production.

Official references:

- <https://fastapi.tiangolo.com/>
- <https://www.python.org/doc/versions/>
- <https://nodejs.org/en/download/>