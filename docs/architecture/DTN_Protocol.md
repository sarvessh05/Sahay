# SAHAY — Delay-Tolerant Networking (DTN) Protocol Specification (`docs/Sahay_DTN_Protocol.md`)

**Document Version:** 1.0  
**Date:** 29 September 2026  

---

## 1. Protocol Overview

The **Sahay DTN Protocol** is an epidemic store-carry-forward messaging specification designed for peer-to-peer ad-hoc disaster communications over Bluetooth Low Energy (BLE) and Wi-Fi Direct.

### Key Objectives
1. **Zero Infrastructure Reliance**: Message delivery without cellular towers, Wi-Fi access points, or satellite terminals.
2. **Deterministic Priority**: High-severity SOS traffic preempts low-priority telemetry.
3. **Idempotent Multi-Hop Propagation**: Envelopes hop across multiple peer nodes without duplicating incidents in database sinks.
4. **Reverse Delivery ACKs**: Propagation of server delivery receipts back to victim origin devices.

---

## 2. Message Envelope Schema

```json
{
  "envelopeId": "ENV-9c0498b2-29bf-4841",
  "senderId": "DEVICE-f83199b0",
  "senderPublicKey": "PUBKEY-HEX...",
  "sequenceNumber": 42,
  "timestamp": 1727581200000,
  "ttlSeconds": 86400,
  "hopCount": 2,
  "payloadType": "INCIDENT_CREATED",
  "payloadJson": "{\"incident_id\":\"INC-123\",\"severity\":\"CRITICAL\",\"latitude\":12.9716,\"longitude\":77.5946}",
  "signature": "SIG-ED25519-HEX..."
}
```

---

## 3. Handshake & Transfer State Machine

```mermaid
sequenceDiagram
    participant NodeA as 📱 Node A
    participant NodeB as 📱 Node B

    Note over NodeA, NodeB: Step 1: BLE Peer Discovery
    NodeA->>NodeB: BLE Advertisements (Mesh UUID + Gateway Flag)
    
    Note over NodeA, NodeB: Step 2: Inventory Summary Exchange
    NodeA->>NodeB: INVENTORY_SUMMARY ([ENV-01, ENV-02, ENV-03])
    NodeB->>NodeA: INVENTORY_SUMMARY ([ENV-02, ENV-04])

    Note over NodeA, NodeB: Step 3: Missing Envelope Request
    NodeA->>NodeB: REQUEST_ENVELOPES ([ENV-04])
    NodeB->>NodeA: REQUEST_ENVELOPES ([ENV-01, ENV-03])

    Note over NodeA, NodeB: Step 4: Priority Data Transfer & Hop Count + 1
    NodeA->>NodeB: ENVELOPE_DATA (ENV-01, ENV-03 with hopCount++)
    NodeB->>NodeA: ENVELOPE_DATA (ENV-04 with hopCount++)
```
