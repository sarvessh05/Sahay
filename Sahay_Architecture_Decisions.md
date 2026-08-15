# SAHAY — Architecture & Project Decisions

**Document Version:** 1.0  
**Date:** 14 August 2026  
**Status:** Approved / In Track  

---

## 1. Overview & Core Vision

Sahay is an end-to-end emergency communication and response coordination system engineered for offline resilience (cellular outages, network congestion, or natural disasters). 

Key differentiators:
* **Offline-First & DTN Resilience**: Uses Delay-Tolerant Networking (Store-Carry-Forward) over Bluetooth LE and local radio transports across Android field devices.
* **Instant SOS + Context Questionnaire**: Instant initial SOS trigger followed by structured questionnaires (e.g., medical vs. fire vs. structural rescue).
* **Targeted Resource Distribution**: Ensures specific supplies/responders reach victims with matching needs (e.g., medical units dispatched only to victims requiring medical attention).
* **Human-in-the-Loop Triage**: System categorizes incoming questionnaire data, but human dispatchers at the Command Dashboard retain final decision authority for assigning **Priority 0 (P0)** vs **Priority 1 (P1)**.
* **Anti-Collision Responder Claims**: Real-time responder tracking and atomic/intent-based claim tracking (`Assigned`, `En Route`, `On Scene`) to prevent multiple teams from clashing at one victim site while leaving others unserved.

---

## 2. Agreed Technical Architecture (Option A)

```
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
│      PostgreSQL DB • Auth & RLS • Realtime Engine         │
└──────────────────────────────▲───────────────────────────┘
                               │ Database Inserts / Writes
┌──────────────────────────────┴───────────────────────────┐
│             FastAPI Gateway & Sync Service               │
│       (Python 3.14 • Pydantic v2 • Sync Endpoints)       │
│  - Verifies device signatures & monotonic sequence IDs   │
│  - Deduplicates DTN store-carry-forward packets           │
│  - Reconciles offline claim conflict intents              │
└──────────────────────────────▲───────────────────────────┘
                               │ REST / Gateway HTTP Upload
┌──────────────────────────────┴───────────────────────────┐
│               Android Field Client Nodes                 │
│         Native Kotlin • Jetpack Compose • Room DB        │
│         BLE Store-Carry-Forward Mesh Engine               │
└──────────────────────────────────────────────────────────┘
```

### Component Roles & Responsibilities

1. **Database & Realtime Platform (Supabase)**:
   * **PostgreSQL**: Central authoritative event and state store.
   * **Realtime Subscriptions**: Broadcasts instant database changes via WebSockets to the Command Dashboard without needing a custom WebSocket server.
   * **Auth & RLS (Row Level Security)**: Secure role-based access control for Incident Commanders, Professional/Volunteer Responders, and Administrators.

2. **DTN Gateway & Sync Engine (FastAPI)**:
   * **Edge Sync API**: Serves as the ingestion point when an offline Android gateway device reaches internet connectivity (`POST /v1/sync/push`).
   * **Edge Business Logic**: Performs cryptographic signature checks, device sequence validation, deduplication, TTL checking, and deterministic claim conflict resolution before persisting clean events into Supabase.

3. **Command Center Dashboard (Lovable + Local Monorepo)**:
   * **Workflow**: Components and UI layouts are rapidly prototyped and generated using **Lovable**, then integrated directly into the project workspace (`apps/dashboard/`).
   * **Features**: Live GIS map (MapLibre GL JS / Leaflet), real-time incident queues, human-in-the-loop P0/P1 priority toggle, responder status tracking, and dispatch control.

4. **Field Node App (Native Android)**:
   * **Stack**: Native Kotlin, Jetpack Compose, Room DB, Android Keystore, Coroutines, and BLE GATT transport manager.
   * **Function**: Executes instant local SOS commits, captures optional questionnaires, stores messages locally, and propagates bundles via P2P Store-Carry-Forward mesh until a gateway is found.

---

## 3. Core Functional Rules

| Feature | Design Specification |
| :--- | :--- |
| **SOS Triggering** | Instant commit (< 1s locally) to Room DB regardless of network availability. |
| **Questionnaires** | Dynamic questionnaires presented post-SOS to capture victim count, medical condition, hazards, and requested resources. |
| **Resource Match** | Command dashboard highlights matching resources (e.g., triage unit, search team) for targeted allocation. |
| **Priority Assignment** | Automated categorization suggests initial severity, but human commander makes the final P0/P1 decision on the dashboard. |
| **Responder Claiming** | Atomic server claim when online; signed claim intent when offline. Prevents duplicate team dispatches. |
| **DTN Forwarding** | Bluetooth LE discovery & message inventory exchange with deduplication and TTL expiration. |
| **Gateway Convergence** | Connected Android node uploads pending queue to FastAPI backend, which returns server ACK to propagate back. |

---

## 4. Repository Structure Plan

```
sahay/
├── apps/
│   ├── android/          # Native Android app (Kotlin, Compose, Room, BLE)
│   └── dashboard/        # Command UI (React, Vite, Supabase Client, MapLibre)
├── services/
│   └── api/              # FastAPI DTN sync & ingestion service (Python 3.14)
├── infra/
│   ├── supabase/         # Supabase SQL migrations, RLS policies, seed data
│   └── docker/           # Docker compose setup for local dev / FastAPI
├── docs/
│   ├── Sahay_PRD.md
│   ├── Sahay_Tech_Stack.md
│   └── Sahay_Architecture_Decisions.md
└── README.md
```

---

## 5. Status & Next Steps

* [x] **PRD & Requirements Finalized**
* [x] **Tech Stack & Architecture (Option A with Supabase + Lovable + FastAPI) Finalized**
* [x] **Architecture Decisions Documented**
* [x] **Phase-wise Roadmap & Task Tracker Created ([task.md](file:///c:/Users/Lenovo/Documents/VSCode/Sahay/task.md))**
* [ ] Monorepo structure setup & dependency initialization
* [ ] Supabase database schema & RLS policies design
* [ ] FastAPI DTN envelope & sync endpoints implementation
* [ ] Lovable Dashboard UI import & Supabase Realtime integration
* [ ] Native Android BLE mesh & local store-carry-forward implementation
