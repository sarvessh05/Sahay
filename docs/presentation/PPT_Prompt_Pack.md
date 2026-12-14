# SAHAY — Complete V1 Presentation & Napkin AI Prompt Pack (`SAHAY_PPT_AND_NAPKIN_PROMPT.md`)

**Audience:** Written for a non-developer teammate / presentation designer so you can build a crisp, accurate, jury-ready **Version 1.0 PPT** on the very first try—even without knowing the code.

---

## Golden Rule for Monday's V1 Presentation
Be **100% honest and confident** about what **V1** is:
- **What IS built & working in V1:** Both UIs (Android Native App + Web Command Dashboard), real on-device Android SQLite persistence + hardware cryptographic signing, FastAPI backend sync gateway + PostGIS database schema + Prometheus metrics, and an automated multi-node DTN mesh simulation & 1,000-packet scale test suite.
- **What is V2 (Next Phase after Monday):** Turning on live phone-to-phone Bluetooth Low Energy (BLE) over-the-air transfers between multiple physical devices and connecting the Web Dashboard to live Supabase Realtime WebSockets (currently the dashboard uses a built-in interactive simulator for demoing).

Never claim physical multi-phone BLE is already running live if it isn't—present V1 as a **complete, verified software & simulation baseline**, and V2 as **physical radio convergence**. Judges love technical honesty + clear milestones.

---

## Part 1: Master Napkin AI Prompt (Paste This Directly Into Napkin AI)

Use this **Master Prompt** if you want Napkin AI to generate the full visual story / slide diagrams in one shot, or use the **Per-Slide Napkin Prompts** in Part 2 for individual high-impact diagrams.

```text
Create clean, high-contrast technical and product presentation visuals for SAHAY, an offline-first disaster emergency mesh and response coordination platform.

Visual Style:
- Modern emergency-tech palette: Deep Charcoal (#171717), Signal Emerald (#10B981), Connectivity Blue (#2563EB), Warning Amber (#F59E0B), Emergency Red (#EF4444).
- Minimal text per diagram, bold labels, clear directional arrows, icon-first layout suitable for widescreen 16:9 presentation slides.

Core Story to Visualize:
1. PROBLEM: During floods, earthquakes, and landslides, cellular towers collapse and emergency numbers (112) fail. Victims cannot share their location or trapped count, and rescue teams fly blind without knowing where clusters of victims are or whether another team is already rescuing the same person.
2. SOLUTION (SAHAY): Every ordinary smartphone becomes an encrypted, battery-aware emergency relay node—no LoRa dongles or new hardware required.
3. HOW IT WORKS (5-STAGE CLOSED LOOP):
   - Stage 1 (Victim Phone - Zero Internet): 2-step Armed SOS button commits in <1 second to local Room SQLite database and signs the alert using Android Keystore (ECDSA P-256). An optional 3-step 1-tap triage wizard captures victim count, hazards (Medical, Trapped, Water, Fire), and landmark notes.
   - Stage 2 (Offline Store-Carry-Forward Mesh): Phones exchange signed packets peer-to-peer over Bluetooth Low Energy (BLE) using a 5-tier priority queue where SOS alerts always preempt routine traffic, plus 4 battery duty-cycle modes.
   - Stage 3 (Opportunistic Gateway): Any moving phone (ambulance, volunteer, evacuee) that reaches Wi-Fi or cellular automatically uploads queued bundles to the FastAPI Sync Gateway.
   - Stage 4 (Command Center & Spatial DB): FastAPI verifies signatures, deduplicates packets, prevents replay attacks, and writes to Supabase PostgreSQL + PostGIS. The React + MapLibre GL JS Command Dashboard clusters incidents within ~100m, lets commanders override priority (P0/P1), and enforces atomic responder claims so two teams don't collide on one victim.
   - Stage 5 (Signature Innovation — Reverse ACK): Once ingested and claimed, a compact signed Delivery/Dispatch ACK propagates back through the mesh to the victim's phone showing "HELP EN ROUTE — Unit Alpha", reducing panic during blackouts.
4. UNIFIED APK + OFFLINE FIELD ELEVATION: One single Android app serves Citizens (zero login, instant SOS) and First Responders (PIN/QR offline role elevation to unlock the Responder Inbox while keeping the persistent SOS button).
5. V1 VS V2 ROADMAP:
   - V1.0 (Complete Today): Native Android UI + Room DB + Keystore Crypto, React MapLibre GIS Dashboard (with live simulation controls), FastAPI Gateway + PostGIS schema + Docker + CI/CD, and automated 1,000-envelope multi-node DTN simulation tests.
   - V2.0 (Next Phase): Runtime Android 12–14 BLE permissions on boot, live physical multi-phone BLE GATT transfers, live HTTP sync worker, and live Supabase Realtime WebSocket streaming.
```

---

## Part 2: Complete 11-Slide PPT Blueprint (Slide-by-Slide Content + Per-Slide Napkin Prompts)

### Slide 1 — Title Slide
* **Title:** **SAHAY** — Offline-First Emergency Mesh & Response Coordination Platform
* **Subtitle:** Saving Lives When Cellular Networks Collapse | Version 1.0 Presentation
* **Body:**
  * Team Names / Date / Track
  * One-line hook: *"Zero internet. Zero extra hardware. Closed-loop rescue coordination."*
* **Speaker Notes:** Start strong: disasters destroy communication infrastructure first. Sahay turns everyday smartphones into a resilient emergency lifeline.

---

### Slide 2 — The Problem: Communication Blackouts Cost Lives
* **Heading:** When Disasters Strike, Telecom Towers Are the First Casualty
* **Bullets:**
  * **Blackout Isolation:** Floods, landslides, and earthquakes knock out cellular towers—112 / SMS / WhatsApp stop working.
  * **Blind Dispatching:** Rescue teams lack verified locations, casualty counts, and medical hazards.
  * **Duplicate Effort:** Multiple teams accidentally respond to the same accessible victim while isolated pockets are missed.
  * **Psychological Panic:** Victims receive zero confirmation that anyone knows they are trapped.
* **Napkin AI Prompt for Slide 2:**
  > *"Create a 4-quadrant problem diagram showing what fails during a disaster telecom blackout: 1) Collapsed cell tower (No 112/Internet), 2) Trapped victims with no feedback/panic, 3) Rescue commanders flying blind with no map, 4) Duplicate rescue teams colliding on the same call."*

---

### Slide 3 — Our Solution: SAHAY at a Glance
* **Heading:** Turning Every Smartphone Into a Resilient Emergency Relay
* **Bullets:**
  * **<1s Offline SOS:** Two-step armed SOS commits immediately to local storage with zero internet.
  * **Store-Carry-Forward Mesh (DTN):** Phones carry and hop encrypted alerts via Bluetooth Low Energy (BLE) when moving across disconnected zones.
  * **Opportunistic Gateways:** Any phone that reaches Wi-Fi or cellular automatically uploads pending SOS bundles.
  * **Closed-Loop Reverse ACK:** Victims receive a *"Help Is En Route"* confirmation back on their screen.
  * **Zero Extra Hardware:** Works on ordinary Android smartphones—no external LoRa radios needed.
* **Napkin AI Prompt for Slide 3:**
  > *"Create a clean 4-pillar architecture overview diagram for SAHAY: Pillar 1 Victim App (<1s Offline SOS), Pillar 2 DTN BLE Mesh (Store-Carry-Forward), Pillar 3 Opportunistic Gateway + FastAPI/PostGIS, Pillar 4 Command GIS Dashboard + Reverse 'Help En Route' ACK."*

---

### Slide 4 — End-to-End System Flow (The Closed Loop)
* **Heading:** From Offline SOS to Command Dispatch — And Back to the Victim
* **Visual:** Use a 5-step horizontal sequence flow generated from Napkin AI.
* **Bullets (Keep Short):**
  1. **Victim Phone:** 2-Step SOS + Optional 3-Step Triage -> Local Room DB + Hardware Signature.
  2. **Relay Phone:** BLE P2P hop using 5-tier priority queue.
  3. **Gateway Phone:** Reaches signal -> `POST /v1/sync/push` to FastAPI.
  4. **Command Center:** PostGIS spatial clustering + MapLibre GIS + atomic responder claim.
  5. **Reverse ACK:** Signed *"Help En Route"* receipt flows back to victim.
* **Napkin AI Prompt for Slide 4:**
  > *"Create a left-to-right 5-step closed-loop flowchart: Victim Phone (Offline SOS) -> Relay Phone (BLE Mesh Hop) -> Gateway Phone (Opportunistic Upload) -> FastAPI + Supabase PostGIS + MapLibre Command Dashboard -> Reverse Arrow back to Victim Phone labeled 'Reverse ACK: Help En Route'."*

---

### Slide 5 — Citizen Experience: Designed for Panic & Low Cognitive Load
* **Heading:** Instant Action Without Complicated Forms
* **Bullets:**
  * **2-Step Armed SOS Button:** Tap 1 arms (Amber + vibration + 5s auto-cancel prevents pocket misclicks); Tap 2 commits in `<1s` (Emerald).
  * **Non-Mandatory 3-Step Triage:** SOS is *already saved* before the wizard opens—1-tap Victim Count, Hazard Chips (`Medical`, `Trapped`, `Water`, `Fire`), and Landmark Note, with an anytime **SKIP / EXIT** button.
  * **4-Stage Status Tracker:** Shows *Local Commit → Mesh Hop Relays → Server ACK → Help En Route*.
  * **Dual High-Contrast Stitch Themes:** *Emerald Zenith* (dark mode for night/OLED battery saving) & *Sahay Connectivity* (bright daylight legibility).
* **Visual:** Place screenshots/recordings of `WelcomeScreen`, `SosButton`, `QuestionnaireScreen`, and `SosStatusScreen` side by side.

---

### Slide 6 — Unified Single APK & Offline Field Elevation
* **Heading:** One App for Both Citizens and First Responders
* **Bullets:**
  * **Why One APK:** When the internet is down, off-duty doctors, nurses, and volunteers cannot download a separate "Responder App."
  * **Citizen Mode:** Zero login, instant SOS, Responder Inbox completely hidden.
  * **Offline Field Elevation:** Authorized personnel unlock **Responder Mode** offline via PIN / QR credential verification.
  * **Responder Safety:** Responders keep a persistent red **SOS Floating Action Button** across all screens in case they get trapped too.
* **Napkin AI Prompt for Slide 6:**
  > *"Create a split comparison diagram of a Single Unified Android APK: Left side 'Citizen Mode' (Zero Auth, 2-Step SOS, Status Tracker); Center arrow 'Offline PIN/QR Elevation'; Right side 'Responder Mode' (Proximity-Sorted Inbox, Signed Claim Workflow, Persistent SOS Safety Button)."*

---

### Slide 7 — Delay-Tolerant Networking (DTN) & Security Architecture
* **Heading:** Built for Broken Topology, Low Battery & Zero Trust
* **Bullets:**
  * **5-Tier Priority Queue:** `P0 SOS` > `P1 Triage` > `P2 Claim Intent` > `P3 Reverse ACK` > `P4 Telemetry` — distress signals always preempt chatter.
  * **4 Battery Duty-Cycle Modes:** `Normal` (10s/10s), `Low` (5s/30s), `Critical` (3s/60s), `Extreme` (SOS only).
  * **Hardware Cryptography:** Every packet is signed inside **Android Keystore (ECDSA P-256)** with a strict **monotonic sequence number**.
  * **Zero-Trust Gateway Verification:** FastAPI (`crypto.py`) verifies signatures, blocks replay attacks, and deduplicates via `sync_receipts`.
* **Napkin AI Prompt for Slide 7:**
  > *"Create a vertical 5-tier priority queue stack diagram (P0 Emergency SOS at top in Red, P1 Triage, P2 Responder Claim, P3 Reverse ACK, P4 Telemetry at bottom) paired with a security shield showing Android Keystore ECDSA P-256 Signature + Monotonic Sequence Anti-Replay + Idempotent Deduplication."*

---

### Slide 8 — Command Center GIS Dashboard & Anti-Collision Dispatch
* **Heading:** Situational Awareness Without Map Clutter or Double-Dispatch
* **Bullets:**
  * **MapLibre GL JS + PostGIS:** GPU-accelerated vector map clustering incidents within ~100m so commanders see hot zones clearly.
  * **Human-in-the-Loop Triage:** Commanders can override severity (`P0 CRITICAL` / `P1 HIGH`) and inspect victim tags & hop trails.
  * **Anti-Collision Dispatch:** Atomic `assignments` locks prevent two rescue teams from claiming the same victim offline—conflicting units are redirected.
  * **Capability Matching:** Filter & assign `Medical`, `Fire`, `Water Rescue`, `Structural Rescue`, and `Transport` units.
* **Visual:** Screenshot of `apps/dashboard` showing `DisasterMap`, `IncidentQueue`, `ResponderClaimTracker`, and `ResourceAllocationPanel`.

---

### Slide 9 — Technology Stack & Edge Deployment
* **Heading:** Production-Grade, Open-Source & Portable to Disaster Vans
* **Bullets:**
  * **Mobile Field Client:** Kotlin + Jetpack Compose + Room SQLite + Android Keystore + BLE GATT.
  * **Backend Coordination Plane:** Python + FastAPI + Pydantic v2 + SQLAlchemy + Prometheus `/metrics`.
  * **Spatial Database:** Supabase PostgreSQL + PostGIS (`geography` indexing + Row Level Security).
  * **Command Web UI:** React + TypeScript + Vite + Tailwind CSS + Zustand + MapLibre GL JS.
  * **Portable Edge Infrastructure:** Docker Compose (`FastAPI + PostGIS + Redis`) + GitHub Actions CI/CD.
* **Napkin AI Prompt for Slide 9:**
  > *"Create a 4-layer clean tech stack architecture diagram: Layer 1 Android Mobile (Kotlin, Jetpack Compose, Room DB, Keystore, BLE); Layer 2 Sync Gateway (Python, FastAPI, Pydantic, Prometheus); Layer 3 Spatial DB (Supabase PostgreSQL + PostGIS + RLS); Layer 4 Command Web UI (React, TypeScript, MapLibre GL JS) — all wrapped by Docker Compose & GitHub Actions CI."*

---

### Slide 10 — What We Built & Verified in V1 (Honest Engineering Proof)
* **Heading:** V1.0 Complete: Verified Codebase, Simulations & Tests
* **Bullets:**
  * **Android App:** Complete UI + real Room SQLite persistence + Keystore signing + Gradle unit & simulation tests **PASSING**.
  * **Multi-Node DTN Harness:** Automated tests validating 2-node & 3-node hops, valley partition healing, reverse ACKs, `<1s` SOS commit, and **1,000-envelope scale benchmarks**.
  * **FastAPI Gateway:** Sync endpoints, signature verification, deduplication, and `pytest` integration tests **PASSING**.
  * **Web Dashboard:** Interactive MapLibre GIS, clustering, triage, dispatch & simulation controls building cleanly (`vite build` **PASSING**).
  * **Security & Ops:** Threat model, DTN protocol spec, Prometheus `/metrics`, Docker Compose, and CI pipeline ready.
* **Napkin AI Prompt for Slide 10:**
  > *"Create a clean engineering verification scorecard with 4 green check cards: 1) Android App & Room DB (Gradle Tests Passing), 2) Multi-Node DTN Simulation (1,000 Envelopes & Partition Healing Tested), 3) FastAPI Crypto & Sync Gateway (Pytest Passing), 4) React MapLibre Command Dashboard (Production Build Passing)."*

---

### Slide 11 — V1 vs. V2 Roadmap & Live Demo Transition
* **Heading:** From V1 Software & Simulation Baseline to V2 Physical Field Trial
* **Two-Column Comparison:**
  * **V1.0 (Completed — Demoing Today):**
    * Native Android UI, Room persistence & Keystore signing
    * FastAPI sync gateway, PostGIS schema & Docker setup
    * MapLibre Command Dashboard (simulator-driven demo)
    * Multi-node DTN & 1,000-packet scale test suite
  * **V2.0 (Next Execution Phase):**
    * Runtime Android 12–14 BLE permission launcher on boot
    * Live physical phone-to-phone BLE GATT transfers
    * Live `SyncWorker` HTTP upload to dynamic FastAPI URL
    * Live Supabase Realtime WebSocket stream on Dashboard
* **Closing Line:** *"Let's walk through our live V1 demonstration."*

---

## Part 3: What Screenshots / Screen Captures to Grab Before Monday
1. **Android Emulator / Phone:**
   - `WelcomeScreen` (dark tactical mesh look)
   - `SahayHomeScreen` with SOS button in `IDLE`, `ARMED` (Amber), and `COMMITTED` (Emerald)
   - `QuestionnaireScreen` bottom sheet
   - `SosStatusScreen` 4-stage timeline with *"HELP IS EN ROUTE"*
   - `ResponderInboxScreen` & `ClaimWorkflow`
2. **Web Command Dashboard (`npm run dev` in `apps/dashboard`):**
   - Full MapLibre map with clustered incidents after clicking **"Simulate New SOS"**
   - `IncidentDetailModal` + `ResponderClaimTracker`
3. **Terminal / Swagger Proof:**
   - FastAPI `/docs` Swagger UI (`uvicorn app.main:app`)
   - Terminal screenshot showing `gradlew.bat test` and `pytest -v` all green.
