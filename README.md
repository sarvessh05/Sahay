# SAHAY — Offline-First Emergency Mesh & Response Coordination Platform

[![V1 Architecture](https://img.shields.io/badge/V1.0%20Foundation-100%25%20Complete-10B981)](docs/project/Roadmap.md)
[![V2 Hardware Convergence](https://img.shields.io/badge/V2.0%20Hardware%20Radios-Next%20Phase-blue)](docs/project/Roadmap.md)
[![License](https://img.shields.io/badge/License-Apache%202.0-2563EB)](LICENSE)
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-blue)](.github/workflows/ci.yml)
[![Android](https://img.shields.io/badge/Android-Kotlin%20%7C%20Compose-3DDC84)](apps/android)
[![Dashboard](https://img.shields.io/badge/Dashboard-React%20%7C%20MapLibre-61DAFB)](apps/dashboard)
[![API Gateway](https://img.shields.io/badge/Gateway-FastAPI%20%7C%20Python%203.11%2B-009688)](services/api)
[![Database](https://img.shields.io/badge/Database-Supabase%20%7C%20PostGIS-3ECF8E)](infra/supabase)

**Sahay** is an offline-first emergency communication and response coordination platform engineered to keep distress signals, triage data, and rescue dispatches flowing during cellular blackouts, network partitions, and natural disasters.

### Release Roadmap & Versions
- **Version 1.0 (Complete)**: Native Android field client (2-step SOS, 3-step triage, Room SQLite persistence, Android Keystore ECDSA P-256 signing, offline responder elevation), FastAPI DTN sync gateway (`POST /v1/sync/push`, deduplication, reverse ACK generation, Prometheus `/metrics`), React + MapLibre GIS Command Dashboard (with simulation controls), Supabase PostGIS schema & RLS policies, multi-node DTN & 1,000-envelope scale simulation tests, Docker Compose orchestration, and CI/CD pipelines.
- **Version 2.0 (Next Phase)**: Runtime Android 12–14 BLE permission lifecycle on boot, live over-the-air multi-phone BLE GATT transfers, dynamic gateway URL configuration + live `SyncWorker` HTTP upload, live Supabase Realtime WebSocket streaming on the Command Dashboard, and 2-phone physical field trials.

---

## Core System Architecture

```text
                                  ┌──────────────────────────┐
                                  │   Emergency Commander    │
                                  │ (apps/dashboard - React) │
                                  └────────────┬─────────────┘
                                               │ WebSocket / Realtime
                                               ▼
┌──────────────────┐  BLE Relay   ┌──────────────────┐  Sync Push   ┌──────────────────────────┐
│  Victim Phone A  │ ───────────► │  Relay Phone B   │ ───────────► │   FastAPI Sync Gateway   │
│ (<1s Local SOS)  │ ◄─────────── │ (Opportunistic)  │ ◄─────────── │   (services/api)         │
└──────────────────┘  Reverse ACK └──────────────────┘  Server ACK  └────────────┬─────────────┘
                                                                                 │
                                                                                 ▼
                                                                    ┌──────────────────────────┐
                                                                    │   Supabase / PostGIS DB  │
                                                                    │   (infra/supabase)       │
                                                                    └──────────────────────────┘
```

---

## Monorepo Structure

```text
Sahay/
├── apps/
│   ├── android/                 # Native Android field client (Kotlin, Jetpack Compose, Room, BLE/DTN)
│   └── dashboard/               # Command Center Web GIS (React, TypeScript, Vite, MapLibre, Tailwind)
├── services/
│   └── api/                     # FastAPI DTN Sync & Ingestion Gateway (Python 3.11+, Pydantic v2)
├── infra/
│   ├── supabase/                # PostgreSQL + PostGIS migrations, RLS policies, and seed fixtures
│   └── docker/                  # Docker Compose edge deployment (FastAPI + PostGIS + Redis)
├── packages/                    # Shared workspace package root
├── docs/
│   ├── architecture/            # System design, Mermaid diagrams, flows, DTN & security specs
│   ├── design/stitch/           # Stitch design system tokens & screen references
│   ├── presentation/            # Jury guide, tech explainer, PPT & diagram review pack
│   └── project/                 # Roadmap, architectural decisions (ADRs), and changelog
├── .github/workflows/ci.yml     # GitHub Actions CI pipeline (Android, Dashboard, FastAPI)
├── LICENSE                      # Apache License 2.0
└── README.md
```

---

## Documentation & Diagrams

| Category | Document | Purpose |
| :--- | :--- | :--- |
| **Diagrams (Mermaid)** | [Mermaid Diagrams](docs/architecture/Mermaid_Diagrams.md) | Source Mermaid code for DFD Level 0, DFD Level 1, Class, Use Case, State (2-part), and Sequence diagrams |
| **System Flows** | [System Flows](docs/architecture/System_Flows.md) | End-to-end multi-POV behavioral flows and V1-vs-V2 execution matrix |
| **Architecture & Specs** | [PRD](docs/architecture/PRD.md) · [Tech Stack](docs/architecture/Tech_Stack.md) · [Architecture Decisions](docs/architecture/Architecture_Decisions.md) | Product requirements, stack choices, and baseline architecture |
| **Protocol & Security** | [DTN Protocol](docs/architecture/DTN_Protocol.md) · [Threat Model](docs/architecture/Threat_Model.md) | Packet wire format, priority queues, replay defense, and key security |
| **Project Tracking** | [Roadmap](docs/project/Roadmap.md) · [Decision Log](docs/project/Decision_Log.md) · [Changelog](docs/project/Changelog.md) | Phase tracking, technical ADRs, and change history |
| **Presentation Pack** | [Jury Master Guide](docs/presentation/Jury_Master_Guide.md) · [Tech Explainer](docs/presentation/Tech_Explainer.md) | Pitches, Q&A defense, V1 demo runbook, and stack explainer |

---

## Quickstart & Verification

### 1. Android Field Client (`apps/android`)
```bash
cd apps/android
./gradlew test
```
*Validates 2-node P2P transfers, 3-node DTN multi-hop relays, reverse ACKs, network partition healing, and 1,000-envelope scale benchmarks.*

### 2. Command Center Web Dashboard (`apps/dashboard`)
```bash
cd apps/dashboard
npm install
npm run build
npm run dev
```

### 3. FastAPI Sync Gateway (`services/api`)
```bash
cd services/api
pytest -v
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

### 4. Local Edge Stack (`infra/docker`)
```bash
cd infra/docker
docker compose up -d
```

---

## Security & DTN Highlights
- **Hardware Keystore Signing**: Emergency envelopes and responder claims are signed on-device with **Android Keystore (ECDSA P-256)** (`SHA256withECDSA`), and verified on the FastAPI gateway (`crypto.py`, supporting ECDSA P-256 and Ed25519).
- **Anti-Replay & Idempotency**: Persisted monotonic sequence numbers (`SequenceManager`) and `sync_receipts` deduplication neutralize packet replay and duplicate gateway uploads.
- **Reverse ACK & Dispatch Propagation**: Server-verified delivery and responder dispatch acknowledgments propagate back through the mesh so trapped victims see *"Help En Route"*.

---

## License
Copyright © 2026 [Ghotekar Sarvesh Bhusan](https://sarveshghotekar.in).  
Distributed under the **Apache License 2.0**. See [LICENSE](LICENSE) for full details.
