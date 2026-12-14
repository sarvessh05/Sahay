# SAHAY — Complete Technology Explainer (`SAHAY_TECH_EXPLAINER.md`)

**Purpose:** A plain-English guide explaining **every technology used in Sahay**, **what it does**, **where it lives in the repo**, and **why we chose it**—so any team member can explain our stack confidently to teammates, professors, or a technical jury.

---

## Quick Mental Map: The 4 Layers of Sahay

1. **Field Mobile Client (`apps/android`)** — Runs on citizens' and responders' phones (even with zero internet).
2. **Backend Sync Gateway (`services/api`)** — Python server that verifies, deduplicates, and ingests packets whenever a phone finds internet.
3. **Database & GIS Engine (`infra/supabase`)** — Stores incidents, locations, claims, and audit logs cleanly.
4. **Command Center Dashboard (`apps/dashboard`)** — Web GIS map and dispatch console for emergency commanders.

---

## 1. Android Mobile Field App (`apps/android`)

| Technology | What It Is | Where & How We Use It | Why We Chose It (Instead of Alternatives) |
| :--- | :--- | :--- | :--- |
| **Kotlin** | Google's modern official language for Android apps. | All mobile app logic, ViewModels, Room database, and DTN mesh engine. | Null-safe, concise, and supports **Coroutines & Flows** for non-blocking background mesh work and `<1s` UI updates. |
| **Jetpack Compose** | Android's declarative UI toolkit (UI written in Kotlin instead of XML). | All screens (`SosButton.kt`, `QuestionnaireScreen.kt`, `SosStatusScreen.kt`, `ResponderInboxScreen.kt`, `NavGraph.kt`). | Fast state-driven animations (like the pulsing SOS button and 4-stage status timeline) with far less boilerplate than XML. |
| **Stitch Design System** | Our structured dual-theme UI specification (`stitch_sahay_offline_messenger/`). | Mapped to `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` (*Emerald Zenith* dark theme & *Sahay Connectivity* light theme). | Emergency UIs cannot rely on random phone wallpaper colors; high-contrast emerald/blue/amber/red + monospace telemetry fonts remain readable in sunlight or smoke. |
| **Room Database (SQLite)** | Android's official local relational database library. | `data/local/` (6 entities & 6 DAOs: incidents, envelopes, sync queue, ack receipts, responder status, sequence tracker). | Compile-time SQL checks + guarantees **zero data loss** if a victim's battery dies right after tapping SOS. |
| **Android Keystore (`ECDSA P-256`)** | Hardware-backed cryptographic key storage inside the phone's secure chip (TEE/StrongBox) with software fallback. | `security/KeystoreManager.kt` & `EnvelopeSigner.kt` sign every SOS, triage update, and claim intent. | Prevents packet spoofing or tampering in an untrusted public mesh without requiring users to log in or manage passwords. |
| **Bluetooth Low Energy (BLE GATT)** | Low-power short-range wireless radio built into virtually every smartphone. | `transport/ble/` (`BleAdvertiser`, `BleScanner`, `GattServerManager`, `GattClientManager`) for peer discovery and chunked packet exchange. | Works on ~100% of existing smartphones with **zero external LoRa hardware** and much lower battery draw + less OS friction than Wi-Fi Direct dialogs. |
| **Wi-Fi Transport Adapter** | Secondary high-bandwidth local wireless transport interface. | `transport/wifi/WifiTransportAdapter.kt` for bulk payload handoffs when higher throughput is needed. | Complements BLE's small MTU (~512 bytes) when transferring larger batches. |
| **Android Foreground Service** | Persistent background execution container with a visible status notification. | `service/MeshForegroundService.kt` running 4 adaptive battery duty-cycle modes (`Normal`, `Low`, `Critical`, `Extreme`). | Prevents Android OS from killing mesh scanning when the screen is off, while duty-cycling preserves battery during multi-day blackouts. |
| **WorkManager & ConnectivityObserver** | Android's reliable background job scheduler & network state listener. | `worker/ConnectivityObserver.kt` & `SyncWorker.kt` to detect internet and flush queued bundles opportunistically. | Automatically retries failed uploads cleanly when cellular/Wi-Fi flickers in and out. |
| **Gradle & Kotlin Unit Tests** | Android build system + JVM test runner. | `MultiNodeMeshIntegrationTest.kt`, `NetworkPartitionScenarioTest.kt`, `ScaleBenchmarkingTest.kt`. | Lets us mathematically test 2-node/3-node hops, valley partitions, and 1,000-envelope scale automatically without needing 50 physical phones. |

> **1-Sentence Summary for Your Team:**  
> *"On Android, we used Kotlin + Jetpack Compose for an instant panic-proof UI, Room SQLite so an SOS is never lost even if the battery dies, Android Keystore to cryptographically sign every message, and BLE + adaptive Foreground Services to carry messages across phones without internet."*

---

## 2. Backend Coordination Gateway (`services/api`)

| Technology | What It Is | Where & How We Use It | Why We Chose It |
| :--- | :--- | :--- | :--- |
| **Python 3.11+ / 3.14** | High-level backend language widely used for APIs and data engineering. | Powers `services/api/`. | Fast iteration, clean async support, and rock-solid cryptography/database libraries. |
| **FastAPI** | High-performance async Python web framework with automatic OpenAPI (`/docs`). | `app/main.py`, `routers/sync.py`, `routers/incidents.py` (`/v1/sync/push`, `/v1/sync/pull`, `/v1/incidents/{id}/claim`). | Async I/O handles bursty bulk uploads from opportunistic gateways quickly, and `/docs` makes API demos effortless. |
| **Pydantic v2** | Strict runtime data validation & serialization library. | `app/schemas/envelope.py` validates `MessageEnvelope`, `IncidentCreatedPayload`, `TriageUpdatedPayload`, `ClaimIntentPayload`, `DeliveryAckPayload`. | Ensures malformed or corrupted mesh packets are caught immediately at the API boundary. |
| **`cryptography` + `PyJWT`** | Industry-standard Python cryptographic libraries. | `app/core/crypto.py` verifies incoming device **ECDSA P-256 (DER)** and **Ed25519** signatures and signs gateway ACKs. | Zero-trust backend: gateways are untrusted couriers, so the server independently verifies the originating phone's signature. |
| **SQLAlchemy 2.x + `asyncpg`** | Async Python SQL toolkit and high-speed Postgres driver. | `app/db/session.py` & `repositories/` (`incident_repository.py`, `claim_repository.py`) with in-memory fallback for standalone unit tests. | Clean parameterized SQL queries + async pooling + easy fallback when running isolated unit tests without Postgres. |
| **Prometheus / OpenTelemetry Middleware** | Observability & metrics instrumentation. | `app/core/telemetry.py` + `GET /metrics` tracks request counts, envelope throughput, reverse ACK counts, and latency. | Lets emergency operators monitor sync bottlenecks and system health in real time. |
| **`pytest` + `pytest-asyncio`** | Python automated testing framework. | `tests/test_crypto.py`, `tests/test_sync.py`. | Verifies signature validation, idempotent deduplication, and reverse ACK generation on every push. |

> **1-Sentence Summary for Your Team:**  
> *"Our backend is a fast async Python FastAPI service that treats every uploading phone as an untrusted courier—it checks hardware signatures, deduplicates repeat packets, resolves conflicting responder claims, and generates signed Reverse ACKs."*

---

## 3. Database, Spatial GIS & Auth (`infra/supabase`)

| Technology | What It Is | Where & How We Use It | Why We Chose It |
| :--- | :--- | :--- | :--- |
| **PostgreSQL** | Enterprise open-source relational database. | `infra/supabase/migrations/00001_initial_schema.sql` stores `devices`, `incidents`, `incident_events`, `assignments`, and `sync_receipts`. | ACID transactions guarantee that two responders cannot overwrite or double-claim the same victim (`assignments` atomic lock). |
| **PostGIS Extension** | Geospatial extension for PostgreSQL. | Enables geographic coordinate indexing, radius queries (`ST_DWithin`), and spatial clustering (~100m proximity). | Essential for turning thousands of messy GPS pings into clean disaster clusters without slowing down queries. |
| **Supabase (RLS + Realtime)** | Managed Postgres platform with Row Level Security and WebSocket database change streaming. | `00002_rls_policies.sql` enforces access rules; V2 dashboard subscribes to `postgres_changes` via WebSockets. | Gives us built-in Postgres WebSocket push updates and security policies without writing custom WebSocket server code. |

> **1-Sentence Summary for Your Team:**  
> *"We use PostgreSQL with PostGIS via Supabase so the system can handle both strict atomic rescue assignments and fast ~100m geographic clustering, with Row Level Security protecting sensitive victim data."*

---

## 4. Command Center Web Dashboard (`apps/dashboard`)

| Technology | What It Is | Where & How We Use It | Why We Chose It |
| :--- | :--- | :--- | :--- |
| **React + TypeScript** | Component-based frontend UI library with static type safety. | All Command Center panels (`DisasterMap`, `IncidentQueue`, `PriorityToggle`, `ResponderClaimTracker`, `ResourceAllocationPanel`). | TypeScript catches data mismatches across complex incident/dispatch states before runtime. |
| **Vite** | Ultra-fast modern frontend build tool and dev server. | `apps/dashboard/vite.config.ts` (`npm run dev`, `npm run build`). | Sub-second hot reload during development and lean production bundles. |
| **Tailwind CSS + Lucide Icons** | Utility-first CSS framework + clean vector icon set. | High-contrast tactical Command Center dark UI. | Rapid, consistent styling for severity badges, dispatch cards, and status chips. |
| **MapLibre GL JS** | Open-source GPU-accelerated vector map rendering library. | `components/map/DisasterMap.tsx` renders incident markers, spatial clusters, responders, and gateways. | Zero vendor lock-in or Mapbox/Google Maps per-load fees, and stays smooth even with dense clusters. |
| **Zustand** | Lightweight reactive state manager for React. | `stores/useDashboardStore.ts` (filters/tabs/layers) & `stores/useMockDataStore.ts` (V1 demo simulation engine). | Much simpler and faster than Redux for real-time map & queue filtering. |

> **1-Sentence Summary for Your Team:**  
> *"The Command Dashboard uses React, TypeScript, Tailwind, and open-source MapLibre GL JS so commanders get a lag-free live disaster map with ~100m clustering, priority overrides, and responder conflict detection."*

---

## 5. Edge Infrastructure, Containers & CI/CD (`infra/docker`, `.github`)

| Technology | What It Is | Where & How We Use It | Why We Chose It |
| :--- | :--- | :--- | :--- |
| **Docker & Docker Compose** | Containerization tool that packages services + dependencies identically everywhere. | `services/api/Dockerfile` & `infra/docker/docker-compose.yml` (spins up FastAPI + PostGIS + Redis). | If central cloud servers go down, rescue agencies can boot a full Sahay coordination server on a laptop inside an emergency command van with one command (`docker compose up`). |
| **Redis** | High-speed in-memory data store. | Included in `docker-compose.yml` for caching, rate limiting, and transient sync state. | Protects the gateway during massive upload bursts when hundreds of phones regain signal simultaneously. |
| **GitHub Actions** | Automated CI/CD pipeline triggered on push / PR. | `.github/workflows/ci.yml` automatically runs Android Gradle tests, Dashboard Vite build, and FastAPI `pytest`. | Guarantees no team member accidentally breaks the mobile app, web build, or backend API. |

---

## 6. How to Explain V1 vs. V2 to Your Team in 30 Seconds

> *"Everything in our V1 software baseline is built and passing tests: the native Android app with real Room DB and hardware Keystore signing, the FastAPI sync gateway and PostGIS schema, the React MapLibre Command Dashboard, and our 1,000-envelope multi-node DTN simulation tests. For V2 after Monday's presentation, we just have to wire the physical phone-to-phone BLE radio lifecycle and connect the dashboard's mock store to live Supabase Realtime."*
