package com.sahay.app

import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.transport.dtn.HandshakeManager
import org.junit.Assert.*
import org.junit.Test

/**
 * Phase 7.2: Network Partition, Scenario & Offline Collision Testing
 *
 * Tests:
 * 1. Network Partition Healing & Multi-Cluster Mesh Merging
 * 2. Offline Duplicate Claim Intent Resolution
 * 3. Mid-Sync Interruption & Queue Resume Idempotency
 */
class NetworkPartitionScenarioTest {

    data class PartitionCluster(
        val clusterName: String,
        val nodes: MutableList<MultiNodeMeshIntegrationTest.SimulatedMeshNode>
    ) {
        fun syncAllInternal() {
            // Full mesh synchronization within cluster
            for (i in 0 until nodes.size) {
                for (j in 0 until nodes.size) {
                    if (i != j) {
                        nodes[i].syncWithPeer(nodes[j])
                    }
                }
            }
        }
    }

    @Test
    fun test_Network_Partition_And_Cluster_Healing() {
        // Step 1: Create two physically partitioned clusters during a flood/blackout
        // Cluster North (Isolated valley): Node N1 (Victim), Node N2 (Local volunteer)
        val nodeN1 = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-N1-VICTIM")
        val nodeN2 = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-N2-VOLUNTEER")
        val clusterNorth = PartitionCluster("North-Valley", mutableListOf(nodeN1, nodeN2))

        // Cluster South (Basecamp with Gateway): Node S1 (HQ Gateway), Node S2 (Ambulance)
        val nodeS1 = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-S1-GATEWAY", isGateway = true)
        val nodeS2 = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-S2-AMBULANCE")
        val clusterSouth = PartitionCluster("South-Basecamp", mutableListOf(nodeS1, nodeS2))

        // Step 2: Emergency generated in isolated North Valley
        nodeN1.createSosIncident("ENV-FLOOD-SOS-01")
        clusterNorth.syncAllInternal()

        // Verify North cluster is synced internally but South has zero packets
        assertEquals(1, nodeN1.localEnvelopes.size)
        assertEquals(1, nodeN2.localEnvelopes.size)
        assertEquals(0, nodeS1.localEnvelopes.size)
        assertEquals(0, nodeS2.localEnvelopes.size)

        // Step 3: Courier node (Drone or Mobile 4x4) travels from North Valley to South Basecamp (Partition Healing)
        val courier = MultiNodeMeshIntegrationTest.SimulatedMeshNode("COURIER-DRONE")
        nodeN2.syncWithPeer(courier) // Courier picks up envelope from North cluster
        assertEquals(1, courier.localEnvelopes.size)

        // Courier arrives at South Basecamp and syncs with Gateway
        courier.syncWithPeer(nodeS1)
        clusterSouth.syncAllInternal()

        // Verify South cluster received the North Valley emergency
        assertEquals(1, nodeS1.localEnvelopes.size)
        assertEquals(1, nodeS2.localEnvelopes.size)
        assertEquals("ENV-FLOOD-SOS-01", nodeS1.localEnvelopes[0].envelopeId)
    }

    @Test
    fun test_Offline_Claim_Intent_Ordering() {
        // Scenario: Two responders claim the same incident while offline in the field
        val incidentId = "INC-DISASTER-77"
        val timestamp = System.currentTimeMillis()

        // Responder Alpha claims at t=100
        val claimAlpha = MessageEnvelopeEntity(
            envelopeId = "CLAIM-ALPHA",
            senderId = "RESPONDER-ALPHA",
            senderPublicKey = "PK-ALPHA",
            sequenceNumber = 10,
            timestamp = timestamp + 100,
            ttlSeconds = 86400,
            hopCount = 0,
            payloadType = "CLAIM_INTENT",
            payloadJson = """{"incident_id":"$incidentId","responder_id":"RESPONDER-ALPHA","status":"ASSIGNED"}""",
            signature = "SIG-ALPHA"
        )

        // Responder Bravo claims at t=350 (later than Alpha)
        val claimBravo = MessageEnvelopeEntity(
            envelopeId = "CLAIM-BRAVO",
            senderId = "RESPONDER-BRAVO",
            senderPublicKey = "PK-BRAVO",
            sequenceNumber = 5,
            timestamp = timestamp + 350,
            ttlSeconds = 86400,
            hopCount = 0,
            payloadType = "CLAIM_INTENT",
            payloadJson = """{"incident_id":"$incidentId","responder_id":"RESPONDER-BRAVO","status":"ASSIGNED"}""",
            signature = "SIG-BRAVO"
        )

        // Reconciliation rule: First timestamp wins (Deterministic ordering)
        val claims = listOf(claimBravo, claimAlpha)
        val resolvedWinner = claims.minByOrNull { it.timestamp }

        assertNotNull(resolvedWinner)
        assertEquals("CLAIM-ALPHA", resolvedWinner?.envelopeId)
        assertEquals("RESPONDER-ALPHA", resolvedWinner?.senderId)
    }

    @Test
    fun test_MidSync_Interruption_Idempotency() {
        val nodeA = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-A")
        val nodeB = MultiNodeMeshIntegrationTest.SimulatedMeshNode("NODE-B")

        // Node A has 3 SOS messages
        nodeA.createSosIncident("ENV-01")
        nodeA.createSosIncident("ENV-02")
        nodeA.createSosIncident("ENV-03")

        // First transfer transfers 3 items
        val sync1 = nodeA.syncWithPeer(nodeB)
        assertEquals(3, sync1)
        assertEquals(3, nodeB.localEnvelopes.size)

        // Simulating repeated sync (e.g. connection dropped and retried immediately)
        val sync2 = nodeA.syncWithPeer(nodeB)
        assertEquals(0, sync2)
        assertEquals(3, nodeB.localEnvelopes.size) // No duplicates created
    }
}
