package com.sahay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahay.app.data.local.SequenceManager
import com.sahay.app.data.local.dao.IncidentDao
import com.sahay.app.data.local.dao.MessageEnvelopeDao
import com.sahay.app.data.local.dao.ResponderStatusDao
import com.sahay.app.data.local.dao.SyncQueueDao
import com.sahay.app.data.local.entity.IncidentEntity
import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.data.local.entity.ResponderStatusEntity
import com.sahay.app.data.local.entity.SyncQueueEntity
import com.sahay.app.security.EnvelopeSigner
import com.sahay.app.security.KeystoreManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResponderViewModel(
    private val incidentDao: IncidentDao,
    private val responderStatusDao: ResponderStatusDao,
    private val messageEnvelopeDao: MessageEnvelopeDao,
    private val syncQueueDao: SyncQueueDao,
    private val sequenceManager: SequenceManager
) : ViewModel() {

    private val deviceId: String by lazy { KeystoreManager.getPublicKeyBase64().take(12) }

    val incidents: StateFlow<List<IncidentEntity>> = incidentDao
        .observeAllIncidents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Initializes or updates local offline responder profile.
     */
    fun setupResponderProfile(responderId: String, unitName: String, role: String = "NDRF Field Responder") {
        viewModelScope.launch {
            val status = ResponderStatusEntity(
                responderId = responderId,
                unitName = unitName,
                role = role
            )
            responderStatusDao.insertOrUpdateResponder(status)
        }
    }

    /**
     * Claims an incident offline using hardware Keystore-signed claim intent.
     */
    fun claimIncident(incidentId: String, responderId: String, unitName: String, etaMinutes: Int = 15) {
        viewModelScope.launch {
            // 1. Update local Incident state in Room DB
            incidentDao.updateIncidentStatus(
                id = incidentId,
                status = "EN_ROUTE",
                assignedUnit = unitName,
                etaMinutes = etaMinutes
            )

            // 2. Update Responder profile active assignment
            val currentStatus = responderStatusDao.getResponderStatus(responderId)
            responderStatusDao.insertOrUpdateResponder(
                ResponderStatusEntity(
                    responderId = responderId,
                    unitName = unitName,
                    role = currentStatus?.role ?: "Field Responder",
                    activeClaimIncidentId = incidentId,
                    status = "EN_ROUTE"
                )
            )

            // 3. Create & Sign Hardware Cryptographic Claim Intent Envelope
            val seq = sequenceManager.getNextSequenceNumber()
            val payloadJson = """{"incident_id":"$incidentId","responder_id":"$responderId","unit_name":"$unitName","eta_minutes":$etaMinutes,"action":"CLAIM"}"""
            val envelope = EnvelopeSigner.createAndSignEnvelope(
                senderId = deviceId,
                sequenceNumber = seq,
                payloadType = EnvelopeSigner.PAYLOAD_CLAIM_INTENT,
                payloadJson = payloadJson
            )

            // 4. Enqueue in Room MessageEnvelope & SyncQueue
            messageEnvelopeDao.insertEnvelope(
                MessageEnvelopeEntity(
                    envelopeId = envelope.envelopeId,
                    senderId = envelope.senderId,
                    senderPublicKey = envelope.senderPublicKey,
                    sequenceNumber = envelope.sequenceNumber,
                    timestamp = envelope.timestamp,
                    ttlSeconds = envelope.ttlSeconds,
                    hopCount = envelope.hopCount,
                    payloadType = envelope.payloadType,
                    payloadJson = envelope.payloadJson,
                    signature = envelope.signature
                )
            )
            syncQueueDao.enqueueSyncItem(
                SyncQueueEntity(envelopeId = envelope.envelopeId, priority = 2)
            )
        }
    }
}
