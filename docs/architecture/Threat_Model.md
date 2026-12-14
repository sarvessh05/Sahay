# SAHAY — Threat Model & Attack Mitigation Specification (`docs/Sahay_Threat_Model.md`)

**Document Version:** 1.0  
**Date:** 29 September 2026  
**Status:** Approved Security Baseline  

---

## 1. Threat Modeling Overview

Sahay operates in high-risk, hostile, and degraded environments during disaster scenarios where cellular networks, power grids, and DNS infrastructure are compromised. In an ad-hoc Delay-Tolerant Network (DTN) running over Bluetooth Low Energy (BLE) and Wi-Fi Direct, any participating node can observe, relay, or attempt to tamper with packets.

This document identifies potential threat vectors across mobile mesh nodes, opportunistic gateways, and central servers, outlining cryptographic and algorithmic mitigations implemented in Sahay.

---

## 2. Threat Matrix & Mitigation Strategies

| Threat ID | Threat Vector | Impact | Likelihood | Mitigation Strategy |
| :--- | :--- | :--- | :--- | :--- |
| **THREAT-01** | **Packet Replay Attacks** | Overwhelm mesh buffer or cause phantom emergency dispatches. | High | **Monotonic Sequence & TTL**: Every device signs an incrementing monotonic sequence number (`sequenceNumber`) and fixed expiry timestamp (`timestamp` + `ttlSeconds`). Gateway drops stale or repeated sequence numbers. |
| **THREAT-02** | **Malicious SOS Spoofing / Sybil Attack** | Attacker creates hundreds of fake emergencies to divert first responders. | Medium | **Hardware Keystore Identity**: All envelopes must be signed using non-exportable hardware-backed Ed25519/ECDSA private keys from Android Keystore. Server associates public keys with device reputation scores. |
| **THREAT-03** | **Offline Claim Hijacking / Conflict** | Malicious node claims an incident offline to prevent real responders from attending. | Medium | **Signed Responder Intents**: Responders sign claim envelopes with authenticated responder keys. First-timestamp deterministic ordering combined with server atomic assignment (`assignments` table) rejects conflicting or forged claims. |
| **THREAT-04** | **Packet Tampering in Transit** | Malicious relay node alters victim location coordinates or injury severity. | High | **Canonical Payload Signing**: Digital signature is computed across `envelopeId + senderId + sequenceNumber + timestamp + payloadType + payloadJson`. Any payload modification invalidates the cryptographic signature, causing immediate drop. |
| **THREAT-05** | **Mesh Flooding / Denial of Service (DoS)** | Rogue device floods the BLE mesh with thousands of bogus packets to block real SOS. | High | **Strict 5-Tier Priority Queueing**: `PriorityQueueManager` prioritizes `INCIDENT_CREATED` (SOS) at Priority 0. Relay nodes drop low-priority telemetry and unverified envelopes when memory limits are reached. |
| **THREAT-06** | **Location Spoofing & GPS Drift** | Inaccurate or deliberately manipulated GPS coordinates misleading responders. | Medium | **Multi-Signal Verification & Landmark Notes**: Triangulation with relay node proximity RSSI dBm and mandatory landmark questionnaire text description in `QuestionnaireScreen`. |
| **THREAT-07** | **Compromised Gateway / Eavesdropping** | Malicious gateway intercepts traffic or impersonates server delivery ACK. | Low | **End-to-End Server Signature**: Reverse delivery receipts (`DELIVERY_ACK`) are signed with the Command Center's private key, which mobile clients verify before rendering the *"Help En Route"* status. |

---

## 3. Cryptographic Specification & Key Hierarchy

1. **Device Identity Key Pair**:
   - Algorithm: **Ed25519** (Curve25519) / **ECDSA secp256r1**.
   - Storage: Android Keystore (`AndroidKeyStore`), hardware-isolated in Trusted Execution Environment (TEE) / StrongBox.
   - Purpose: Sign all outbound DTN envelopes (`INCIDENT_CREATED`, `TRIAGE_UPDATED`, `CLAIM_INTENT`).

2. **Command Gateway Key Pair**:
   - Algorithm: **Ed25519** server key.
   - Purpose: Sign inbound delivery receipts (`DELIVERY_ACK`) and server responder dispatch notices (`RESPONDER_DISPATCHED`).

3. **Envelope Signature Canonical String Format**:
```text
<envelopeId>:<senderId>:<sequenceNumber>:<timestamp>:<payloadType>:<payloadJson>
```

---

## 4. Key Revocation & Compromised Node Quarantine

- **Server-Side Quarantine**: Ingested envelopes with failing signatures or conflicting sequences place the corresponding `senderPublicKey` in the `revoked_keys` table.
- **Mesh Propagation of Revocation**: The server issues a signed `KEY_REVOCATION` envelope with a high TTL, distributed across opportunistic gateways to instruct local mesh nodes to drop packets signed by the revoked key.
