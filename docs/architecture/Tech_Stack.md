**SAHAY**

**Technical Architecture & Stack**

_Python 3.14 + FastAPI backend, Supabase + PostGIS PostgreSQL, npm-based web dashboard, native Kotlin Android field client_

Version 2.0 • 15 August 2026

# 1. Architecture Summary

Sahay is implemented as a distributed, offline-first system rather than a conventional client-server app. The architecture has three logical layers: Field Nodes, Coordination Plane and Command UI.

| **Layer** | **Technology** | **Responsibility** |
| --- | --- | --- |
| Field Node | Android native client; Kotlin; Android platform APIs | Peer discovery, local Room DB persistence, offline SOS (<1s commit), BLE/Wi-Fi multi-transport DTN forwarding, signed responder workflows. |
| Coordination Plane | Python 3.14.x + FastAPI | REST API, authentication verification, opportunistic gateway sync ingestion, incident state machine, deterministic conflict reconciler. |
| Web / Command UI | TypeScript + React + Vite + npm | Incident dashboard, MapLibre GL JS maps, PostGIS spatial clustering (~100m threshold), human-in-the-loop P0/P1 triage, responder capability dispatch. |
| Database | PostgreSQL + PostGIS (Supabase) | Authoritative central relational state, PostGIS `geography` spatial index, event history audit log, Supabase Realtime WebSocket engine. |
| Cache / Jobs | Redis + worker process | Transient state, rate limits, async jobs where needed. |
| Observability | OpenTelemetry + Prometheus / Grafana | Metrics, traces, service health. |
| Deployment | Docker + Linux | Repeatable backend and dashboard deployment. |

# 2. Recommended Versions

As of August 2026, Python 3.14.x is the stable feature release. Node.js 24.x LTS is standard for npm-based web tooling.

| **Component** | **Recommendation** | **Why** |
| --- | --- | --- |
| Python | 3.14.x | Current stable feature line; good long-term project baseline. |
| FastAPI | Current stable release compatible with Python baseline | Typed async API, OpenAPI, validation ecosystem. |
| Package manager | uv | Fast Python dependency/environment management. |
| Node.js | 24.x LTS | Stable production baseline for npm/React/Vite tooling. |
| Package manager | npm | Requested project standard and widely supported. |
| Frontend | React + TypeScript + Vite | Fast development and strong ecosystem for dashboard UI. |
| Android | Kotlin + Android SDK | Required access to mobile radios/background services, BLE GATT, and Android Keystore. |
| Database | PostgreSQL 17/18 + PostGIS extension | Reliable relational state, JSONB, and PostGIS `geography` spatial indexing. |
| Maps | MapLibre GL JS + Leaflet | Open map ecosystem for Command Dashboard UI (**Note: Full offline vector map tiles deferred to V2**; V1 uses online tiles + offline raw coordinate display). |

# 3. Repository & Documentation Structure

```text
sahay/
├── apps/
│   ├── android/          # Native Android field app (Kotlin, Compose, Room, BLE/Wi-Fi DTN)
│   └── dashboard/        # Command UI (React, Vite, Supabase Client, MapLibre GL JS)
├── services/
│   └── api/              # FastAPI DTN sync & ingestion service (Python 3.14)
├── infra/
│   ├── supabase/         # Supabase SQL migrations (PostGIS enabled), RLS policies, seed data
│   └── docker/           # Docker compose setup for local dev / FastAPI
├── docs/
│   ├── Sahay_PRD.md                           # Master Product Requirements Document
│   ├── Sahay_Tech_Stack.md                    # Technical Stack & Architecture (This document)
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
├── task.md               # Master Project Task List & Phase Tracker
└── README.md
```

# 4. Backend - Python + FastAPI

FastAPI owns the internet-facing coordination plane. The backend accepts synchronisation bundles from opportunistic field gateways (`POST /v1/sync/push`), performs signature verification, deduplicates envelopes against `sync_receipts`, applies deterministic conflict resolution to signed offline claims, and generates server delivery ACKs for reverse propagation.

| **Library / Tool** | **Purpose** |
| --- | --- |
| FastAPI | HTTP API endpoints for gateway sync and command operations. |
| Pydantic v2 | Request/response validation and protocol envelope models. |
| SQLAlchemy 2.x / asyncpg | Database access and async PostgreSQL/PostGIS drivers. |
| Supabase Python Client | Direct interaction with Supabase services. |
| PyJWT / cryptography | Ed25519 device signature verification and JWT auth. |
| pytest | Unit and integration test suite. |
| Ruff / mypy | Code formatting, linting, and static type safety. |
| uv | Dependency management and environment isolation. |

# 5. Native Android Field App Stack

- **Language:** Kotlin (Targeting latest Android API levels).
- **UI:** Jetpack Compose (Modern reactive UI).
- **Local Persistence:** Room DB (Encrypted local database for `<1s` instant SOS commits).
- **Security:** Android Keystore (EC / Ed25519 device key pair generation and offline action signing).
- **Transports:**
  - **BLE (Bluetooth Low Energy):** Mandatory primary baseline transport for peer discovery, SOS propagation, and metadata exchange.
  - **Wi-Fi Transport:** Optional secondary high-throughput adapter for bulk sync transfers.
- **Battery Management:** Android Foreground Service (`MeshForegroundService.kt`) with four battery operating modes (`NORMAL`, `LOW BATTERY`, `CRITICAL BATTERY`, `EXTREME BATTERY`).
- **Opportunistic Gateway Engine:** Monitors internet connectivity; advertises gateway availability via BLE when online and pushes pending DTN bundles to FastAPI.
- **Mesh Observability:** On-device diagnostic UI (`MeshDiagnosticsScreen.kt`) tracking peer counts, queue sizes, forwarded/dropped packet metrics, and last gateway contact.

# 6. Command Center Dashboard Stack

- **Framework:** React + TypeScript + Vite.
- **UI & Styling:** Tailwind CSS, shadcn/ui components, Lucide icons.
- **State & Data Fetching:** Zustand, TanStack Query.
- **Realtime Engine:** Supabase JS SDK subscribing directly to PostgreSQL WebSocket broadcasts on `incidents` and `assignments` tables.
- **GIS Map:** MapLibre GL JS / Leaflet with PostGIS spatial incident clustering (~100m proximity threshold) for commander visualization.
- **Triage & Dispatch:** Human-in-the-Loop P0/P1 priority toggles and responder capability matching (`Medical`, `Trauma`, `Fire`, `Search & Rescue`, `Structural Rescue`, `Water Rescue`, `Transport`).

# 7. Core Architectural Decisions Summary

1. **Opportunistic Gateway Model:** No fixed gateways; any connected Android device acts as an opportunistic gateway.
2. **Offline Responder Identity:** Online Supabase Auth $\rightarrow$ Registered Device $\rightarrow$ Android Keystore key pair $\rightarrow$ Cryptographically signed offline actions.
3. **Explicit Incident State Machine:** `CREATED` $\rightarrow$ `TRIAGED` $\rightarrow$ `ASSIGNED` $\rightarrow$ `EN_ROUTE` $\rightarrow$ `ON_SCENE` $\rightarrow$ `RESOLVED` (with exceptional states `CANCELLED`, `REASSIGNED`, `UNABLE_TO_REACH`, `EXPIRED`).
4. **PostGIS Spatial Engine:** PostgreSQL PostGIS `geography` for spatial radius queries, proximity searches, and spatial clustering.
5. **Reverse ACK Mesh Propagation:** Server delivery ACKs propagate backwards through the DTN mesh to originating devices.
6. **V2 Explicit Defers:** Full offline vector map tiles/routing and comprehensive offline first-aid guidance manuals are explicitly deferred to V2.