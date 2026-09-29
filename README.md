# SAHAY — Offline-First Emergency Mesh & Response Coordination Platform

[![V1 Architecture](https://img.shields.io/badge/V1.0%20Foundation-100%25%20Complete-10B981)](task.md)
[![V2 Hardware Convergence](https://img.shields.io/badge/V2.0%20Hardware%20Radios-In%20Progress-blue)](task.md)
[![License](https://img.shields.io/badge/License-Apache%202.0-2563EB)](LICENSE)
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-blue)](.github/workflows/ci.yml)
[![Android](https://img.shields.io/badge/Android-Kotlin%20%7C%20Compose-3DDC84)](apps/android)
[![Dashboard](https://img.shields.io/badge/Dashboard-React%20%7C%20MapLibre-61DAFB)](apps/dashboard)
[![API Gateway](https://img.shields.io/badge/Gateway-FastAPI%20%7C%20Python%203.14-009688)](services/api)
[![Database](https://img.shields.io/badge/Database-Supabase%20%7C%20PostGIS-3ECF8E)](infra/supabase)

**Sahay** is an offline-first emergency communication and response coordination platform engineered to function seamlessly during total cellular outages, network congestion, and natural disasters.

### Release Roadmap & Versions
- **Version 1.0 (Completed)**: UI/UX-first architecture, Stitch themes, instant 2-step SOS, Room SQLite persistence, Android Keystore Ed25519 signing, FastAPI DTN gateway, React MapLibre command dashboard, automated multi-node simulation test suite, threat modeling, Docker orchestration, and CI/CD pipelines.
- **Version 2.0 (Active Execution)**: Physical device radio lifecycle integration (runtime Android 12-14 permissions), live over-the-air BLE GATT transmissions, dynamic gateway URL configuration, live Supabase Realtime WebSocket streaming for the Command Dashboard, and 2-phone physical field trial validation.


---

## 🌟 Core System Architecture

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

## 📂 Monorepo Structure

```text
sahay/
├── apps/
│   ├── android/          # Native Android field node (Kotlin, Compose, Room, BLE Mesh)
│   └── dashboard/        # Command Center Web UI (React, TypeScript, Vite, MapLibre, Tailwind)
├── services/
│   └── api/              # FastAPI DTN Sync Gateway & Ingestion Engine (Python 3.14)
├── infra/
│   ├── supabase/         # Supabase PostGIS migrations, RLS policies, seed fixtures
│   └── docker/           # Docker Compose local infrastructure setup
├── stitch_sahay_offline_messenger/ # Stitch design system specifications & tokens
├── task.md               # Master Project Task List & Phase Tracker
├── decision.md           # Architectural Decision Record (ADR)
├── changes.md            # Detailed Code Change & Concept Explanation Log
├── flow.md               # End-to-End System Flow & Architecture Blueprint
├── Sahay_PRD.md          # Master Product Requirements Document
├── Sahay_Tech_Stack.md   # Technology Stack & Tooling Guidelines
└── Sahay_Architecture_Decisions.md # Baseline System Architectural Decisions
```

---

## 🚀 Quickstart & Verification

### 1. Android Field Client Unit & Integration Tests
```bash
cd apps/android
./gradlew test
```
*Validates 2-node P2P BLE transfers, 3-node DTN multi-hop relays, reverse ACKs, partition healing, and 1,000-envelope scale benchmarks.*

### 2. Command Center Web Dashboard
```bash
cd apps/dashboard
npm install
npm run build
npm run dev
```

### 3. Supabase Local Backend
```bash
cd infra/supabase
supabase start
```

---

## 🛡️ Security & DTN Protocols
- **Hardware Keystore Signing**: All emergency envelopes are cryptographically signed on device via Ed25519 hardware keys.
- **Monotonic Sequence Numbers**: Prevents replay attacks across disconnected mesh nodes.
- **Reverse ACK & Dispatch Propagation**: Delivers psychological reassurance back to victims when help is dispatched.
