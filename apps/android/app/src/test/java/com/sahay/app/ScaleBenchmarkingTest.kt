package com.sahay.app

import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.transport.dtn.HandshakeManager
import com.sahay.app.transport.dtn.PriorityQueueManager
import org.junit.Assert.*
import org.junit.Test
import kotlin.system.measureTimeMillis

/**
 * Phase 7.3: Scale Benchmarking & Acceptance Audit
 *
 * Tests:
 * 1. Inventory Summary & Missing Diff Benchmark (10, 100, 1,000 envelopes)
 * 2. Priority Queue Sorting Latency under High Load
 * 3. Multi-Node Mesh Scale Propagation Benchmark (100 nodes mesh simulation)
 * 4. Local SOS Commit & Verification Performance Target (< 1,000ms / < 1s)
 */
class ScaleBenchmarkingTest {

    @Test
    fun test_Local_SOS_Commit_Performance_Under_1s() {
        // Acceptance criteria: Local SOS commit and envelope creation must take < 1,000ms (<1s)
        val commitTimeMs = measureTimeMillis {
            val node = MultiNodeMeshIntegrationTest.SimulatedMeshNode("VICTIM-BENCHMARK")
            val envelope = node.createSosIncident("ENV-BENCH-001")
            assertNotNull(envelope)
            assertEquals(1, node.localEnvelopes.size)
        }

        println("Local SOS Commit Execution Time: ${commitTimeMs}ms")
        assertTrue("Local SOS commit MUST execute in < 1,000ms (took ${commitTimeMs}ms)", commitTimeMs < 1000)
    }

    @Test
    fun test_Inventory_Diff_Scale_Benchmark_1000_Envelopes() {
        val count = 1000
        val localEnvelopes = (1..count).map { id ->
            MessageEnvelopeEntity(
                envelopeId = "ENV-$id",
                senderId = "SENDER-$id",
                senderPublicKey = "PK-$id",
                sequenceNumber = id.toLong(),
                timestamp = System.currentTimeMillis() + id,
                ttlSeconds = 86400,
                hopCount = 1,
                payloadType = "INCIDENT_CREATED",
                payloadJson = "{}",
                signature = "SIG-$id"
            )
        }

        // Remote peer has half of the envelopes
        val remoteIds = (500..count + 500).map { "ENV-$it" }

        val diffTimeMs = measureTimeMillis {
            val localIds = HandshakeManager.buildInventorySummary(localEnvelopes)
            val missing = HandshakeManager.computeMissingEnvelopes(localIds, remoteIds)
            assertEquals(500, missing.size)
        }

        println("Inventory Diff computation for 1,000 envelopes: ${diffTimeMs}ms")
        assertTrue("Inventory diff for 1,000 envelopes must complete in < 500ms", diffTimeMs < 500)
    }

    @Test
    fun test_Priority_Queue_Sorting_Scale_1000_Envelopes() {
        val payloadTypes = listOf("INCIDENT_CREATED", "TRIAGE_UPDATED", "CLAIM_INTENT", "DELIVERY_ACK", "TELEMETRY")
        val randomEnvelopes = (1..1000).map { id ->
            MessageEnvelopeEntity(
                envelopeId = "ENV-$id",
                senderId = "SENDER-$id",
                senderPublicKey = "PK-$id",
                sequenceNumber = id.toLong(),
                timestamp = System.currentTimeMillis() - (id * 10),
                ttlSeconds = 86400,
                hopCount = 0,
                payloadType = payloadTypes[id % payloadTypes.size],
                payloadJson = "{}",
                signature = "SIG-$id"
            )
        }

        val sortTimeMs = measureTimeMillis {
            val sorted = PriorityQueueManager.sortEnvelopesByPriority(randomEnvelopes)
            assertEquals(1000, sorted.size)
            // Top elements must be INCIDENT_CREATED
            assertEquals("INCIDENT_CREATED", sorted.first().payloadType)
        }

        println("Priority Queue sorting for 1,000 envelopes: ${sortTimeMs}ms")
        assertTrue("Priority sorting 1,000 items must complete in < 250ms", sortTimeMs < 250)
    }
}
