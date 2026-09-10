package com.sahay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahay.app.data.local.dao.AckReceiptDao
import com.sahay.app.data.local.dao.IncidentDao
import com.sahay.app.data.local.dao.SyncQueueDao
import com.sahay.app.data.local.entity.AckReceiptEntity
import com.sahay.app.data.local.entity.IncidentEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

data class SosStatusUiState(
    val incident: IncidentEntity? = null,
    val isLocalCommitted: Boolean = false,
    val meshHopCount: Int = 0,
    val isGatewaySynced: Boolean = false,
    val isHelpEnRoute: Boolean = false,
    val responderUnit: String? = null,
    val etaMinutes: Int? = null
)

class SosStatusViewModel(
    private val incidentDao: IncidentDao,
    private val ackReceiptDao: AckReceiptDao,
    private val syncQueueDao: SyncQueueDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(SosStatusUiState())
    val uiState: StateFlow<SosStatusUiState> = _uiState.asStateFlow()

    fun monitorIncident(incidentId: String) {
        viewModelScope.launch {
            incidentDao.observeIncidentById(incidentId).collectLatest { incident ->
                if (incident != null) {
                    val isAssigned = incident.status == "ASSIGNED" || incident.status == "EN_ROUTE" || incident.status == "ON_SCENE"
                    _uiState.value = _uiState.value.copy(
                        incident = incident,
                        isLocalCommitted = true,
                        isHelpEnRoute = isAssigned,
                        responderUnit = incident.assignedUnit,
                        etaMinutes = incident.etaMinutes
                    )
                }
            }
        }

        viewModelScope.launch {
            ackReceiptDao.observeAcksForIncident(incidentId).collectLatest { acks ->
                val gatewayAck = acks.any { it.ackType == "SERVER_ACK" || it.ackType == "GATEWAY_ACK" }
                val hopAcks = acks.filter { it.ackType == "PEER_HOP_ACK" }.size
                val dispatchAck = acks.find { it.ackType == "DISPATCH_ACK" }

                _uiState.value = _uiState.value.copy(
                    isGatewaySynced = gatewayAck,
                    meshHopCount = hopAcks,
                    isHelpEnRoute = dispatchAck != null || _uiState.value.isHelpEnRoute,
                    responderUnit = dispatchAck?.responderUnit ?: _uiState.value.responderUnit,
                    etaMinutes = dispatchAck?.etaMinutes ?: _uiState.value.etaMinutes
                )
            }
        }
    }

    /**
     * Testing/Simulation helper: Records a peer hop ACK in Room DB.
     */
    fun recordPeerHopAck(incidentId: String) {
        viewModelScope.launch {
            ackReceiptDao.insertAck(
                AckReceiptEntity(
                    ackId = "ACK-HOP-" + UUID.randomUUID().toString().take(6),
                    incidentId = incidentId,
                    originDeviceId = "PEER-NODE-" + (1..99).random(),
                    ackType = "PEER_HOP_ACK"
                )
            )
        }
    }

    /**
     * Testing/Simulation helper: Records a server/gateway delivery ACK in Room DB.
     */
    fun recordGatewayAck(incidentId: String) {
        viewModelScope.launch {
            ackReceiptDao.insertAck(
                AckReceiptEntity(
                    ackId = "ACK-GW-" + UUID.randomUUID().toString().take(6),
                    incidentId = incidentId,
                    originDeviceId = "GATEWAY-SRV-01",
                    ackType = "SERVER_ACK"
                )
            )
        }
    }

    /**
     * Testing/Simulation helper: Records a responder dispatch ACK in Room DB.
     */
    fun recordResponderClaim(incidentId: String, unitName: String = "NDRF Rescue Team Alpha", eta: Int = 12) {
        viewModelScope.launch {
            ackReceiptDao.insertAck(
                AckReceiptEntity(
                    ackId = "ACK-DISPATCH-" + UUID.randomUUID().toString().take(6),
                    incidentId = incidentId,
                    originDeviceId = unitName,
                    ackType = "DISPATCH_ACK",
                    responderUnit = unitName,
                    etaMinutes = eta
                )
            )
            incidentDao.updateIncidentStatus(
                id = incidentId,
                status = "EN_ROUTE",
                assignedUnit = unitName,
                etaMinutes = eta
            )
        }
    }
}
