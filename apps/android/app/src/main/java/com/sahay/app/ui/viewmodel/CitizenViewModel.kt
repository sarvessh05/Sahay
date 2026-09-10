package com.sahay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahay.app.data.local.SequenceManager
import com.sahay.app.data.local.dao.IncidentDao
import com.sahay.app.data.local.dao.MessageEnvelopeDao
import com.sahay.app.data.local.dao.SyncQueueDao
import com.sahay.app.data.local.entity.IncidentEntity
import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.data.local.entity.SyncQueueEntity
import com.sahay.app.security.EnvelopeSigner
import com.sahay.app.security.KeystoreManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class CitizenViewModel(
    private val incidentDao: IncidentDao,
    private val messageEnvelopeDao: MessageEnvelopeDao,
    private val syncQueueDao: SyncQueueDao,
    private val sequenceManager: SequenceManager
) : ViewModel() {

    private val deviceId: String by lazy { KeystoreManager.getPublicKeyBase64().take(12) }

    private val _currentIncidentId = MutableStateFlow<String?>(null)
    val currentIncidentId: StateFlow<String?> = _currentIncidentId.asStateFlow()

    private val _isSosActive = MutableStateFlow(false)
    val isSosActive: StateFlow<Boolean> = _isSosActive.asStateFlow()

    private val _autoCommitSecondsRemaining = MutableStateFlow(180)
    val autoCommitSecondsRemaining: StateFlow<Int> = _autoCommitSecondsRemaining.asStateFlow()

    private var autoCommitJob: Job? = null

    /**
     * Executes instant (<1s) local commit for emergency SOS trigger.
     */
    fun triggerSos(
        latitude: Double = 12.9716,
        longitude: Double = 77.5946,
        landmark: String = "Auto-detected Location"
    ) {
        viewModelScope.launch {
            val incidentId = "INC-" + UUID.randomUUID().toString().take(8).uppercase()
            _currentIncidentId.value = incidentId
            _isSosActive.value = true

            // 1. Create Room Incident Entity
            val incident = IncidentEntity(
                id = incidentId,
                latitude = latitude,
                longitude = longitude,
                landmark = landmark,
                victimCount = "1",
                medicalConditionsJson = "[]",
                status = "CREATED",
                severity = "HIGH"
            )
            incidentDao.insertOrUpdateIncident(incident)

            // 2. Build & Sign Envelope
            val seq = sequenceManager.getNextSequenceNumber()
            val payloadJson = """{"incident_id":"$incidentId","latitude":$latitude,"longitude":$longitude,"landmark":"$landmark","severity":"HIGH"}"""
            val envelope = EnvelopeSigner.createAndSignEnvelope(
                senderId = deviceId,
                sequenceNumber = seq,
                payloadType = EnvelopeSigner.PAYLOAD_INCIDENT_CREATED,
                payloadJson = payloadJson
            )

            // 3. Store in Room MessageEnvelope & SyncQueue
            val envelopeEntity = MessageEnvelopeEntity(
                envelopeId = envelope.envelopeId,
                senderId = envelope.senderId,
                senderPublicKey = envelope.senderPublicKey,
                sequenceNumber = envelope.sequenceNumber,
                timestamp = envelope.timestamp,
                ttlSeconds = envelope.ttlSeconds,
                hopCount = envelope.hopCount,
                payloadType = envelope.payloadType,
                payloadJson = envelope.payloadJson,
                signature = envelope.signature,
                status = "PENDING"
            )
            messageEnvelopeDao.insertEnvelope(envelopeEntity)
            syncQueueDao.enqueueSyncItem(
                SyncQueueEntity(
                    envelopeId = envelope.envelopeId,
                    priority = 0 // Priority 0 for Emergency SOS
                )
            )

            // 4. Start t=180s auto-commit timer for unconscious victim safety
            startAutoCommitTimer(incidentId)
        }
    }

    /**
     * Submits non-mandatory 3-step triage questionnaire answers.
     */
    fun submitTriage(
        victimCount: String,
        medicalConditions: List<String>,
        landmark: String
    ) {
        val incidentId = _currentIncidentId.value ?: return
        autoCommitJob?.cancel()

        viewModelScope.launch {
            val conditionsJson = medicalConditions.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
            val severity = when {
                medicalConditions.contains("Trapped / Rubble") || medicalConditions.contains("Severe Bleeding") -> "CRITICAL"
                medicalConditions.contains("Medical Emergency") -> "HIGH"
                else -> "MEDIUM"
            }

            // Update Room DB
            incidentDao.updateTriageInfo(
                id = incidentId,
                victimCount = victimCount,
                conditionsJson = conditionsJson,
                landmark = landmark.ifBlank { "Unspecified Landmark" },
                status = "TRIAGED"
            )

            // Sign Triage Envelope
            val seq = sequenceManager.getNextSequenceNumber()
            val payloadJson = """{"incident_id":"$incidentId","victim_count":"$victimCount","conditions":$conditionsJson,"landmark":"$landmark","severity":"$severity"}"""
            val envelope = EnvelopeSigner.createAndSignEnvelope(
                senderId = deviceId,
                sequenceNumber = seq,
                payloadType = EnvelopeSigner.PAYLOAD_TRIAGE_UPDATED,
                payloadJson = payloadJson
            )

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
                SyncQueueEntity(envelopeId = envelope.envelopeId, priority = 1)
            )
        }
    }

    private fun startAutoCommitTimer(incidentId: String) {
        autoCommitJob?.cancel()
        _autoCommitSecondsRemaining.value = 180
        autoCommitJob = viewModelScope.launch {
            while (_autoCommitSecondsRemaining.value > 0) {
                delay(1000)
                _autoCommitSecondsRemaining.value -= 1
            }
            // Auto-commit partial triage on t=180s expiry
            incidentDao.updateIncidentStatus(incidentId, "TRIAGED", null, null)
        }
    }
}
