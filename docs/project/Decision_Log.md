# SAHAY — Architecture & Technical Decision Log (`decision.md`)

This document records key decisions made during the development of the **Sahay Android Native Prototype App**, explaining **WHY** each choice, architecture pattern, and tool was selected.

---

## Logged Decisions

### Decision 001: Focus 100% on Layer B (Android Native Prototype App)
- **Date**: 02 September 2026
- **Status**: Approved
- **Context**: The Sahay monorepo contains a FastAPI backend, a Supabase DB, and a Web Dashboard. However, the core differentiator and hardest technical problem of Sahay is the **offline-first Android emergency client**.
- **Decision**: Put server-side backend layers on hold and build the Android application prototype first.
- **Why this step was taken**:
  1. Allows immediate hands-on learning of modern Android development (Kotlin + Jetpack Compose).
  2. Ensures the offline persistence (Room DB) and emergency SOS workflow (<1s commit) are perfected before connecting to external cloud servers.
  3. Provides a working Android APK prototype faster for testing emergency scenarios on actual physical devices or emulators.

---

### Decision 002: Use Jetpack Compose over Traditional XML Layouts
- **Date**: 02 September 2026
- **Status**: Approved
- **Context**: Android UI can be built using old XML layouts (`res/layout/activity_main.xml`) or modern Jetpack Compose (`@Composable` Kotlin functions).
- **Decision**: Use 100% Jetpack Compose for all screens and UI components.
- **Why this step was taken**:
  1. **Modern Standard**: Jetpack Compose is Google's official standard for new Android app development.
  2. **Less Code**: Eliminates XML layout files and `findViewById` calls, making UI code written purely in Kotlin.
  3. **Reactive State**: UI updates automatically when state variables change, which is perfect for dynamic emergency status changes (e.g., Offline -> Connected).

---

### Decision 003: Use Room Database for Offline Persistence
- **Date**: 02 September 2026
- **Status**: Approved
- **Context**: An emergency app operating during network failure must save data instantly on device memory.
- **Decision**: Integrate Android's official Room Persistence Library.
- **Why this step was taken**:
  1. Provides compile-time verification of SQLite queries (catches SQL bugs before the app runs).
  2. Integrates directly with Kotlin Coroutines and `Flow` for real-time local data streams.
  3. Guarantees zero data loss if the phone turns off or loses battery right after sending an SOS.

---

### Decision 004: Centralized Dependency Management via `libs.versions.toml`
- **Date**: 02 September 2026
- **Status**: Approved
- **Context**: Adding libraries across Gradle build scripts in Android can cause version mismatch errors.
- **Decision**: Use Gradle's standard Version Catalog (`gradle/libs.versions.toml`) for managing all Android library versions (Room, Compose Navigation, ViewModel).
- **Why this step was taken**:
  1. Keeps all library versions in a single file so upgrading a library requires changing only one line.
  2. Prevents incompatible version combinations between Compose, Room, and Navigation.

---

### Decision 005: Adopt Dual High-Contrast Stitch Design Systems (Emerald Zenith & Sahay Connectivity)
- **Date**: 03 September 2026
- **Status**: Approved
- **Context**: Sahay operates in high-stakes emergency situations (bright outdoor sunlight during search & rescue vs. dark, low-light, or low-power disaster environments). Default OS colors or dynamic wallpaper themes can degrade contrast or blur machine metadata.
- **Decision**: Adopt Stitch Design Systems directly into Jetpack Compose:
  1. **Dark Theme (`emerald_zenith`)**: Signal Emerald (`#10B981`) primary on Deep Charcoal (`#171717`) for low-power, zero-distraction night/lights-out operation.
  2. **Light Theme (`sahay_connectivity_system`)**: Connectivity Blue (`#2563EB`) primary on Crisp White (`#F8F9FA`) for high-contrast outdoor daylight legibility.
  3. **Dual Font Hierarchy**: Standard SansSerif (Inter) for human UI + Monospace (JetBrains Mono equivalent) for technical data (Node IDs, RSSI `-dBm`, speeds `Mbps`, ACK receipts).
  4. **Disable Dynamic Color by Default**: Prevent Android 12+ wallpaper tints from altering critical status indicator contrast ratios.
- **Why this step was taken**:
  1. Ensures immediate status recognition (signal dots, active links, delivery ACKs) under extreme environmental conditions.
  2. Differentiates user text messages from system machine telemetry using distinct typographic voices.
  3. Maintains strict visual consistency between offline mobile nodes and Stitch design system mockups.

---

### Decision 006: 2-Step Armed Safety Guard & Haptic Feedback for SOS Trigger (`SosButton.kt`)
- **Date**: 03 September 2026
- **Status**: Approved
- **Context**: In disaster scenarios, accidental single taps (pocket misclicks or phone drops) can flood emergency mesh networks with false dispatches. Conversely, overly complex multi-finger gestures can cause panic delays when a victim is in true danger.
- **Decision**: Implement a **2-Step Double-Tap Confirmation Flow with Haptic Vibration & Safety Auto-Cancel**:
  1. **Step 1 (First Tap -> Armed State)**: First tap arms the SOS system, changing color to Amber (`WarningAmber`), scaling up slightly, vibrating the phone via Haptic Feedback, starting a 5-second countdown timer, and revealing a prominent "CANCEL EMERGENCY" button.
  2. **Step 2 (Second Tap -> Committed State)**: Tapping a second time within 5 seconds commits the SOS, changing color to Emerald (`SignalEmerald`), triggering strong haptic feedback, and broadcasting the emergency packet into the local mesh memory.
  3. **Auto-Cancel Safety**: If the 2nd tap is not received within 5 seconds, the component automatically disarms back to `IDLE` to prevent stuck armed states.
- **Why this step was taken**:
  1. **Eliminates False Alarms**: Single taps will never trigger an SOS dispatch.
  2. **Zero Delays in True Emergency**: Two rapid taps take <0.5 seconds for a user in distress.
  3. **Tactile Assurance**: Haptic phone vibrations give physical touch confirmation to the victim even if their screen is wet or visibility is impaired.

---

### Decision 007: Non-Mandatory Step-by-Step Card Wizard for Triage Questionnaire (`QuestionnaireScreen.kt`)
- **Date**: 03 September 2026
- **Status**: Approved
- **Context**: In disaster situations, victims suffer from cognitive overload, physical injury, or extreme panic. Forcing a user to fill out a mandatory, long vertical scroll form before sending help creates dangerous delays.
- **Decision**: Design the Triage Questionnaire as an **Optional, 3-Step Card Transition Wizard**:
  1. **Non-Mandatory Guidance Banner**: Clearly informs the victim that their SOS alert is ALREADY ACTIVE and answering is 100% optional.
  2. **1-Tap Auto-Advance**: Tapping a victim count chip (e.g. `1 Person`) automatically advances to Step 2 without needing extra button clicks.
  3. **Horizontal Slide Transitions**: Uses `AnimatedContent` horizontal slides (`togetherWith(slideInHorizontally, slideOutHorizontally)`) instead of vertical page scrolling.
  4. **Prominent Skip Button**: Includes an immediate `SKIP / EXIT` button on all steps.
- **Why this step was taken**:
  1. **Reduces Cognitive Load**: Asking one single question per screen keeps the UI minimal and stress-free.
  2. **Zero Delay to SOS**: Because the baseline SOS packet is already broadcast, the victim can skip or exit at any time without risking their rescue call.
  3. **Improves Data Accuracy**: Structured chips (`Medical`, `Trapped`, `Water`) produce clean triage tags for command center dispatchers rather than unformatted text.

---

### Decision 008: Defer Responder Inbox (Task 1.6) to First-Launch Persona Setup & Assemble Initial Core App (`MainActivity.kt`)
- **Date**: 03 September 2026
- **Status**: Approved
- **Context**: A citizen in distress should never see responder incident inbox tools or claim dispatches. First-launch experience must separate Citizen mode (zero authentication) from Responder mode (authenticated profile).
- **Decision**: 
  1. **Defer Responder Inbox (Task 1.6)**: Moved to `task.md` Phase 3.5 to be paired with First-Launch Persona Selection.
  2. **Assemble Core Citizen Prototype (`MainActivity.kt`)**: Wired `StatusBar.kt` (interactive network mode toggle), `SosButton.kt` (2-step emergency trigger), and `QuestionnaireScreen.kt` (optional bottom sheet triage wizard) directly into `MainActivity.kt`.
- **Why this step was taken**:
  1. Completes a fully working, runnable interactive Android prototype MVP on the phone/emulator.
  2. Preserves extreme simplicity for citizens who need instant emergency SOS access without responder login screens cluttering the initial build.

---

### Decision 009: Adopt UI/UX-First Development Strategy
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: Developing backend API endpoints and data schemas before building and testing the UI often results in missing edge-case fields, incorrect state assumptions, and heavy reliance on Postman/API testing tools.
- **Decision**: Reposition all UI/UX screen development (both native Android Compose client screens and Web Command Dashboard UI) ahead of FastAPI backend services and DTN mesh transport engines in `task.md`.
- **Why this step was taken**:
  1. **Executable Specifications**: UI screens serve as a living contract, ensuring database schemas and API endpoints capture 100% of required fields and status flows.
  2. **Visual Scenario Testing**: Enables interactive testing with mock ViewModels and real UI components without wasting effort crafting manual Postman payloads.
  3. **Faster Feedback Loops**: Users and stakeholders can interactively experience every screen and workflow early.

---

### Decision 010: Single Unified App Architecture with First-Launch Persona Setup & Field Elevation
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: Choosing between building two separate APKs (`Sahay Citizen` vs `Sahay Responder`) or maintaining a single unified APK. During natural disasters, off-duty medical personnel and trained community volunteers need immediate access to responder tools without requiring internet access to download a separate app.
- **Decision**: Adopt Option 1: A single unified Android APK (`Sahay`) featuring First-Launch Persona Setup (`PersonaSelectionScreen.kt`).
  - **Citizen Mode**: Zero-authentication, instant <1s emergency SOS commit, and non-mandatory triage.
  - **Responder Mode**: Authenticated profile setup (via QR code / security credentials) with incident inbox and offline signed claim actions.
  - **Offline Field Elevation**: Allows authorized users to switch between Citizen and Responder modes on the spot during active disasters while offline.
- **Why this step was taken**:
  1. **Disaster Field Reality**: Off-duty nurses, firefighters, or volunteers can elevate their app role in the field without cellular/internet access.
  2. **100% Mesh Reliability**: Ensures every phone runs the identical BLE/Wi-Fi DTN mesh relay protocol without version mismatch.
  3. **P2P Distribution Simplicity**: Only one single APK needs to be shared node-to-node during a complete blackout.

---

### Decision 011: Dedicated Onboarding & Mesh Readiness Screen (`WelcomeScreen.kt`)
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: During natural disasters or cellular network blackouts, first-time users opening an offline emergency app may feel uncertain about whether the app functions without cellular internet or if their data is protected.
- **Decision**: Adapt Stitch specifications (`welcome_to_sahay` & `welcome_to_sahay_dark`) to build a dedicated Onboarding & Mesh Readiness Screen (`WelcomeScreen.kt`) featuring an animated P2P mesh network Canvas visualizer, elevated glassmorphism surface card, zero-internet infrastructure bento badge, and E2E local security indicator.
- **Why this step was taken**:
  1. **Instills Immediate User Confidence**: Seeing the animated mesh network visualizer and "Zero-Internet Required" badge reassures users that the app is operational without cellular towers.
  2. **Establishes Cryptographic Trust**: Highlighting "E2E Local Encryption" assures victims and responders of privacy before broadcasting payloads over radios.
  3. **High-Contrast Gateway**: Provides a high-contrast landing screen that leads smoothly into persona setup and instant SOS access.

---

### Decision 012: Adopt Premium Tactical UI & HD Mesh Asset Upgrade (`WelcomeScreen.kt`)
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: Initial flat Canvas line drawings felt static and bland. High-stakes emergency software requires a state-of-the-art, visually striking presentation that builds immediate confidence and excites users.
- **Decision**: Upgrade `WelcomeScreen.kt` with a high-definition tactical mesh background asset (`R.drawable.mesh_background`), dark vignette gradient overlays, animated radar pulse ripples, a live LED status bar banner (`MESH ENGINE ACTIVE`), glowing gradient borders, and bento cards with accent icons.
- **Why this step was taken**:
  1. **Delivers "WOW" First Impression**: Replaces sterile lines with a dynamic, glowing tactical matrix that feels premium and cutting-edge.
  2. **Improves Visual Hierarchy & Depth**: Glowing gradient stroke borders and backdrop dark vignettes make text content legible and easy to read.
  3. **Establishes Active System Telemetry**: Pulsing green LED dot and status string reassure users that the mesh engine is running in the background.

---

### Decision 013: Streamlined Emergency Architecture — Removal of P2P Chat/Radar & Adoption of SOS Hop Status Tracker
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: Evaluating the citizen mobile user experience during high-panic emergency blackouts. Manual radar scanning graphs, PIN pairing modals, and P2P chat threads add unnecessary UX clutter, confuse victims, and distract from life-saving SOS dispatch.
- **Decision**: Streamline both the Android client and FastAPI/Supabase backend architecture:
  1. **Eliminate Non-Essential Features**: Remove P2P chat messaging, manual peer radar screens, and manual PIN pairing UI.
  2. **Automated Background Radio Engine**: BLE/Wi-Fi transport operates 100% automatically in the background (`MeshForegroundService`).
  3. **Adopt SOS Hop Relay & Dispatch Status Tracker (`ui/status/SosStatusScreen.kt`)**: Implement a 4-stage visual timeline tracking Local Commit (<1s) ➔ Mesh Hop Relays ➔ Gateway Sync & Server ACK ➔ Responder Dispatch Notification (*"Help En Route"*).
  4. **Remap Backend Ingestion Engine (`services/api/`)**: Focus FastAPI schemas and ingestion services purely on emergency envelopes (`IncidentCreatedPayload`, `IncidentUpdatedPayload`, `ClaimIntentPayload`, `DeliveryAckPayload`, `ResponderDispatchedPayload`) and reverse delivery ACK propagation.
- **Why this step was taken**:
  1. **Maximizes Human Psychological Relief**: Showing real-time hop transfer counts and responder dispatch updates reassures victims that their SOS is actively moving across the mesh.
  2. **Simplifies Citizen UX**: Keeps the mobile app 100% focused on one primary goal: instant SOS commit and reliable triage.
  3. **Optimizes Backend & Protocol Efficiency**: Eliminates chat database tables, payload bloat, and endpoint complexity.

---

### Decision 014: Implement SOS Hop Relay & Dispatch Status Tracker Component (`SosStatusScreen.kt`)
- **Date**: 06 September 2026
- **Status**: Approved
- **Context**: During disaster blackouts, victims who broadcast an emergency SOS experience high anxiety wondering if their packet is moving or if their phone is idle.
- **Decision**: Build `SosStatusScreen.kt` featuring a 4-stage real-time delivery & dispatch timeline:
  1. **Stage 1 (Local SOS Commit)**: <1s Room DB write & Keystore signature verification.
  2. **Stage 2 (Mesh Hop Relays)**: Displays local P2P BLE packet transfers to nearby devices (*"Relayed to 2 nearby phones"*).
  3. **Stage 3 (Gateway Sync & Server ACK)**: Displays reverse delivery ACK received from an opportunistic gateway.
  4. **Stage 4 (Responder Dispatch Alert)**: Displays live responder unit claim and ETA alert (*"Responder Unit Alpha En Route — ETA ~12 mins"*).
  - Also includes a built-in testing simulator button to cycle stages during interactive testing.
- **Why this step was taken**:
  1. **Provides Concrete Proof of Relay**: Reassures victims that their SOS is hopping across physical phones in the mesh network.
  2. **Validates Reverse ACK Protocol**: Demonstrates the end-to-end flow of reverse delivery receipts from server back to victim device.
  3. **Eliminates Panic Redundancy**: Keeps victims informed so they don't re-trigger dangerous panic actions while waiting for rescue.

---

### Decision 015: First-Launch Persona Selection, Field Responder Inbox & Offline Signed Claim Workflow (Task 2.5)
- **Date**: 08 September 2026
- **Status**: Approved
- **Context**: Sahay uses a single unified APK deployment for both disaster victims (Citizens) and emergency response personnel (Responders). First-launch setup must route citizens to zero-auth emergency access (<1s SOS commit) while offering authenticated responders an incident inbox, proximity filters, and offline signed claim workflows (Ed25519). Furthermore, off-duty personnel and community volunteers require seamless offline field elevation to elevate to Responder Mode on the spot during active disasters.
- **Decision**: Implement the full Task 2.5 suite across native Android Compose components and integrate directly into `MainActivity.kt`:
  1. **`PersonaSelectionScreen.kt`**: First-launch role setup card layout comparing Citizen Mode (zero-auth <1s SOS) vs Responder Mode (authenticated 4-digit PIN / QR credential verification). Includes clear guidance on offline field elevation.
  2. **`ResponderInboxScreen.kt`**: Real-time spatial incident inbox with filter tabs (`ALL`, `CRITICAL P0`, `MY DISPATCHES`, `NEARBY <1km`), proximity sorting (`0.2 km away • 2 hops`), severity badges (`P0 CRITICAL`, `P1 HIGH`, `P2 MEDIUM`), hazard chips (`🩸 Medical`, `🏗️ Trapped`, `🌊 Water`), landmark descriptions, and instant incident search.
  3. **`ClaimWorkflow.kt` (`ClaimWorkflowScreen`)**: Offline signed claim intent workflow. Displays Ed25519 hardware key signature verification indicator, 4-stage claim status transition stepper (`ASSIGNED` ➔ `EN_ROUTE` ➔ `ON_SCENE` ➔ `RESOLVED`), and reverse ACK dispatch notification simulation ("Help En Route — Unit Alpha").
  4. **Master Integration (`MainActivity.kt`)**: Assembled all screens into a reactive navigation state flow supporting offline field elevation toggles from any screen without waiting.
- **Why this step was taken**:
  1. **Disaster Field Reality**: Guarantees off-duty nurses, firefighters, or volunteers can elevate their app role in the field without cellular or internet access.
  2. **Prevents Duplicate Dispatches**: Offline signed claim intents ensure responder claim choices are cryptographically signed before broadcasting back across the mesh.
  3. **Complete Interactive Prototype**: Enables full visual and state testing of both citizen emergency SOS flows and responder triage/claim operations on physical devices or emulators.

---

### Decision 016: Role-Gated Bottom Navigation & Universal Persistent SOS FAB Overlay (Task 2.6)
- **Date**: 08 September 2026
- **Status**: Approved
- **Context**: Citizens must never see responder operational tools (incident inbox & claim dispatches) to prevent UI confusion and security leaks. Conversely, emergency first responders are humans operating in high-risk disaster environments who may themselves become trapped, injured, or overwhelmed and require immediate SOS distress dispatch.
- **Decision**: Implement `NavGraph.kt` (`SahayMainNavigation`) with role-gated navigation and universal SOS FAB overlay:
  1. **Citizen Navigation**: Citizen Mode bottom navigation displays strictly Citizen Emergency (SOS & Triage), Mesh Readiness (Welcome info), and Status Tracker. The Responder Inbox tab is completely hidden from citizens.
  2. **Responder Navigation**: Responder Mode bottom navigation displays Citizen Emergency, Mesh Readiness, Status Tracker, AND Responder Inbox. Responders retain full access to Citizen Emergency SOS tools.
  3. **Persistent Floating Action SOS Button (SOS FAB Overlay)**: Anchored in the bottom right corner of all secondary screens (`Mesh Readiness`, `Status Tracker`, `Responder Inbox`, `Claim Workflow`). Allows both citizens and responders to trigger a distress SOS in <1s from any screen in the app.
- **Why this step was taken**:
  1. **Strict UX Separation for Citizens**: Keeps the citizen UI 100% focused on emergency distress without clutter from responder inbox tools.
  2. **Life-Saving Protection for Responders**: Ensures first responders in danger can broadcast an urgent SOS alert without needing to log out or switch personas.
  3. **Universal Instant SOS Access (<1s Response)**: The persistent SOS FAB guarantees that an emergency call is always 1 tap away regardless of where the user is in the app hierarchy.

---

### Decision 017: Deterministic Priority Queue Ordering for Emergency SOS Packets
- **Date**: 24 September 2026
- **Status**: Approved
- **Context**: Bandwidth on BLE mesh channels is severely constrained (MTU ~512 bytes). When hundreds of packets contend for radio transmission, non-urgent telemetry could choke life-saving SOS requests.
- **Decision**: Implement strict 5-tier integer priority queueing in `PriorityQueueManager`:
  - Priority 0: `INCIDENT_CREATED` (SOS alerts)
  - Priority 1: `TRIAGE_UPDATED` (Victim count / injury condition changes)
  - Priority 2: `CLAIM_INTENT` (Responder dispatches)
  - Priority 3: `DELIVERY_ACK` (Reverse receipts)
  - Priority 4: Background Telemetry / Pings
- **Why this step was taken**:
  - Ensures critical distress alerts preempt all other traffic across mesh hops.

---

### Decision 018: In-Memory Simulated Mesh Topology for Multi-Hop DTN Testing
- **Date**: 29 September 2026
- **Status**: Approved
- **Context**: Testing complex multi-hop Delay-Tolerant Networking scenarios (such as 3-node store-carry-forward relays, network partitions across valleys, and reverse ACK propagation) on physical phones requires 5+ hardware devices and physical movement.
- **Decision**: Build an in-memory simulated mesh node test harness in Kotlin (`MultiNodeMeshIntegrationTest.kt` and `NetworkPartitionScenarioTest.kt`).
- **Why this step was taken**:
  - Enables instant, automated regression testing of multi-hop propagation, deduplication, TTL decrements, and partition healing directly in standard JVM test runners with 100% repeatability.

---

### Decision 019: MapLibre GL JS + PostGIS Spatial Clustering for Incident Command
- **Date**: 29 September 2026
- **Status**: Approved
- **Context**: Incident commanders managing natural disasters need immediate visual clarity of incident clusters rather than thousands of overlapping map pins.
- **Decision**: Implement client-side and PostGIS spatial clustering with a ~100m proximity threshold in `DisasterMap.tsx` using MapLibre GL JS.
- **Why this step was taken**:
  - Provides instant situational triage for commanders while eliminating map rendering lag during mass casualty events.

---

### Decision 020: Standalone Containerization & Prometheus Metrics Exposure for Coordination Gateways
- **Date**: 29 September 2026
- **Status**: Approved
- **Context**: Coordination gateways must deploy rapidly at edge disaster recovery command posts (e.g. mobile van edge servers) with zero manual environment configuration and real-time observability of incoming mesh traffic.
- **Decision**: Provide multi-service Docker Compose orchestration (`infra/docker/docker-compose.yml`) pairing FastAPI, PostGIS, and Redis, alongside native Prometheus metrics exposition (`/metrics`).
- **Why this step was taken**:
  - Allows single-command edge deployment (`docker compose up`) during disaster mobilization while granting continuous observability into envelope throughput and reverse ACK propagation latencies.

---

### Decision 021: Two-Tier Versioning Architecture (V1: Complete Software Baseline vs V2: Physical Hardware & Field Deployment)
- **Date**: 29 September 2026
- **Status**: Approved
- **Context**: Developing an offline mesh emergency system requires separating software architecture/contract validation from physical multi-phone radio hardware deployment.
- **Decision**: Formally divide the project roadmap into two distinct versions:
  - **Version 1.0 (Foundation & Complete Simulation Baseline)**: Completed across Phases 0–8 (Stitch UI, Room persistence, Keystore Ed25519 signing, FastAPI backend, React MapLibre dashboard, in-memory multi-node mesh test harness, threat model, Docker, and CI/CD).
  - **Version 2.0 (Physical Hardware Radios & Cloud Realtime Convergence)**: Encompassing Phases 9–13 (Runtime Android 12-14 multi-permission prompts on boot, starting `MeshForegroundService` on launch, physical over-the-air BLE GATT exchanges between 2+ phones, dynamic gateway URLs, and live Supabase Realtime WebSocket streaming for the Command Dashboard).
- **Why this step was taken**:
  - Ensures clean architectural boundaries, milestone accountability, and a structured step-by-step path to physical hardware field testing.




