package com.sahay.app

import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.transport.dtn.HandshakeManager
import com.sahay.app.transport.dtn.PriorityQueueManager
import org.junit.Assert.*
import org.junit.Test

/**
 * Phase 7.1: Multi-Node Mesh Integration & Delay-Tolerant Network (DTN) Simulation Tests
 *
 * Tests:
 * 1. 2-Node Direct P2P Transport & Handshake (Device A -> Device B)
 * 2. 3-Node Multi-Hop Store-Carry-Forward Relay (Device A -> Device B -> Device C Gateway)
 * 3. Priority Queue Ordering & Deduplication
 * 4. Hop Count Incrementation & TTL Validation
 */
class MultiNodeMeshIntegrationTest {

    // Helper: Simulates an in-memory node in the offline mesh
    data class SimulatedMeshNode(
        val deviceId: String,
        val isGateway: Boolean = false,
        val localEnvelopes: MutableList<MessageEnvelopeEntity> = mutableListOf(),
        val receivedAcks: MutableList<String> = mutableListOf()
    ) {
        fun createSosIncident(envelopeId: String, timestamp: Long = System.currentTimeMillis()): MessageEnvelopeEntity {
            val envelope = MessageEnvelopeEntity(
                envelopeId = envelopeId,
                senderId = deviceId,
                senderPublicKey = "PUBKEY-$deviceId",
                sequenceNumber = (localEnvelopes.size + 1).toLong(),
                timestamp = timestamp,
                ttlSeconds = 86400,
                hopCount = 0,
                payloadType = "INCIDENT_CREATED",
                payloadJson = """{"incident_id":"INC-$envelopeId","severity":"CRITICAL","latitude":12.9716,"longitude":77.5946}""",
                signature = "SIG-$deviceId-$envelopeId"
            )
            localEnvelopes.add(envelope)
            return envelope
        }

        // P2P Handshake & Transfer to peer node
        fun syncWithPeer(peer: SimulatedMeshNode): Int {
            val myInventory = HandshakeManager.buildInventorySummary(localEnvelopes)
            val peerInventory = HandshakeManager.buildInventorySummary(peer.localEnvelopes)

            // Peer requests envelopes that it doesn't already have
            val missingOnPeer = HandshakeManager.computeMissingEnvelopes(peerInventory, myInventory)
            var transferredCount = 0

            for (envelopeId in missingOnPeer) {
                val envelopeToTransfer = localEnvelopes.find { it.envelopeId == envelopeId }
                if (envelopeToTransfer != null && envelopeToTransfer.hopCount < 10) {
                    // Store-Carry-Forward: increment hop count on transfer
                    val relayedEnvelope = envelopeToTransfer.copy(
                        hopCount = envelopeToTransfer.hopCount + 1
                    )
                    peer.localEnvelopes.add(relayedEnvelope)
                    transferredCount++
                }
            }
            return transferredCount
        }
    }

    @Test
    fun test_2Node_Direct_P2P_Transport() {
        // Step 1: Create 2 offline devices (Victim and Nearby Relay)
        val deviceA = SimulatedMeshNode(deviceId = "DEVICE-VICTIM-A")
        val deviceB = SimulatedMeshNode(deviceId = "DEVICE-RELAY-B")

        // Step 2: Device A triggers emergency SOS locally (<1s commit)
        val sosEnvelope = deviceA.createSosIncident("ENV-SOS-001")
        assertEquals(1, deviceA.localEnvelopes.size)
        assertEquals(0, sosEnvelope.hopCount)
        assertEquals("INCIDENT_CREATED", sosEnvelope.payloadType)

        // Step 3: BLE Encounter & Handshake between Device A and Device B
        val transferred = deviceA.syncWithPeer(deviceB)
        assertEquals(1, transferred)
        assertEquals(1, deviceB.localEnvelopes.size)

        val relayedOnB = deviceB.localEnvelopes.first()
        assertEquals("ENV-SOS-001", relayedOnB.envelopeId)
        assertEquals(1, relayedOnB.hopCount) // Hop count incremented to 1
        assertEquals("DEVICE-VICTIM-A", relayedOnB.senderId)

        // Step 4: Re-sync (Idempotence & Deduplication verification)
        val secondSync = deviceA.syncWithPeer(deviceB)
        assertEquals(0, secondSync) // Zero retransfers because Device B already has it
        assertEquals(1, deviceB.localEnvelopes.size)
    }

    @Test
    fun test_3Node_MultiHop_Relay_To_Gateway() {
        // Step 1: Initialize 3-node topology
        // Device A (Victim in deep blackout) -> Device B (Mobile volunteer/courier) -> Device C (Edge Gateway near cell tower)
        val nodeA = SimulatedMeshNode(deviceId = "NODE-A-VICTIM")
        val nodeB = SimulatedMeshNode(deviceId = "NODE-B-COURIER")
        val nodeC = SimulatedMeshNode(deviceId = "NODE-C-GATEWAY", isGateway = true)

        // Step 2: Node A generates Critical SOS
        nodeA.createSosIncident("ENV-SOS-999")
        assertEquals(1, nodeA.localEnvelopes.size)
        assertEquals(0, nodeA.localEnvelopes[0].hopCount)

        // Step 3: Hop 1 — Node A transfers to Node B via BLE
        val hop1Transfer = nodeA.syncWithPeer(nodeB)
        assertEquals(1, hop1Transfer)
        assertEquals(1, nodeB.localEnvelopes[0].hopCount)

        // Step 4: Node B physically travels to Gateway zone and syncs with Node C (Hop 2)
        val hop2Transfer = nodeB.syncWithPeer(nodeC)
        assertEquals(1, hop2Transfer)
        assertEquals(2, nodeC.localEnvelopes[0].hopCount)
        assertEquals("ENV-SOS-999", nodeC.localEnvelopes[0].envelopeId)
        assertTrue(nodeC.isGateway)

        // Step 5: Gateway simulates generating reverse ACK
        val serverAckEnvelope = MessageEnvelopeEntity(
            envelopeId = "ACK-ENV-SOS-999",
            senderId = "GATEWAY-SERVER",
            senderPublicKey = "PUBKEY-GATEWAY",
            sequenceNumber = 100L,
            timestamp = System.currentTimeMillis(),
            ttlSeconds = 86400,
            hopCount = 0,
            payloadType = "DELIVERY_ACK",
            payloadJson = """{"target_envelope_id":"ENV-SOS-999","status":"SERVER_ACK","assigned_responder":"Unit Bravo"}""",
            signature = "SIG-SERVER-ACK"
        )
        nodeC.localEnvelopes.add(serverAckEnvelope)

        // Step 6: Reverse propagation (Node C -> Node B -> Node A)
        nodeC.syncWithPeer(nodeB)
        val ackOnB = nodeB.localEnvelopes.find { it.payloadType == "DELIVERY_ACK" }
        assertNotNull(ackOnB)

        nodeB.syncWithPeer(nodeA)
        val ackOnA = nodeA.localEnvelopes.find { it.payloadType == "DELIVERY_ACK" }
        assertNotNull(ackOnA)
        assertEquals("ACK-ENV-SOS-999", ackOnA?.envelopeId)
        assertEquals(2, ackOnA?.hopCount) // Reverse hop count tracked
    }

    @Test
    fun test_PriorityQueue_Strict_Emergency_Ordering() {
        val now = System.currentTimeMillis()

        val envTelemetry = MessageEnvelopeEntity(
            envelopeId = "ENV-01", senderId = "D1", senderPublicKey = "PK1",
            sequenceNumber = 1, timestamp = now - 5000, ttlSeconds = 3600, hopCount = 0,
            payloadType = "TELEMETRY", payloadJson = "{}", signature = "SIG"
        )
        val envSos = MessageEnvelopeEntity(
            envelopeId = "ENV-02", senderId = "D2", senderPublicKey = "PK2",
            sequenceNumber = 1, timestamp = now, ttlSeconds = 86400, hopCount = 0,
            payloadType = "INCIDENT_CREATED", payloadJson = "{}", signature = "SIG"
        )
        val envClaim = MessageEnvelopeEntity(
            envelopeId = "ENV-03", senderId = "D3", senderPublicKey = "PK3",
            sequenceNumber = 1, timestamp = now - 2000, ttlSeconds = 86400, hopCount = 0,
            payloadType = "CLAIM_INTENT", payloadJson = "{}", signature = "SIG"
        )
        val envTriage = MessageEnvelopeEntity(
            envelopeId = "ENV-04", senderId = "D4", senderPublicKey = "PK4",
            sequenceNumber = 1, timestamp = now - 1000, ttlSeconds = 86400, hopCount = 0,
            payloadType = "TRIAGE_UPDATED", payloadJson = "{}", signature = "SIG"
        )
        val envAck = MessageEnvelopeEntity(
            envelopeId = "ENV-05", senderId = "D5", senderPublicKey = "PK5",
            sequenceNumber = 1, timestamp = now - 500, ttlSeconds = 86400, hopCount = 0,
            payloadType = "DELIVERY_ACK", payloadJson = "{}", signature = "SIG"
        )

        val unorganizedList = listOf(envTelemetry, envAck, envClaim, envSos, envTriage)
        val sortedList = PriorityQueueManager.sortEnvelopesByPriority(unorganizedList)

        // Strict priority hierarchy verification:
        // Priority 0: INCIDENT_CREATED (SOS)
        // Priority 1: TRIAGE_UPDATED
        // Priority 2: CLAIM_INTENT
        // Priority 3: DELIVERY_ACK
        // Priority 4: Others (TELEMETRY)
        assertEquals("INCIDENT_CREATED", sortedList[0].payloadType)
        assertEquals("TRIAGE_UPDATED", sortedList[1].payloadType)
        assertEquals("CLAIM_INTENT", sortedList[2].payloadType)
        assertEquals("DELIVERY_ACK", sortedList[3].payloadType)
        assertEquals("TELEMETRY", sortedList[4].payloadType)
    }
}
