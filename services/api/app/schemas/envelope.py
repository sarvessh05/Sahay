from typing import List, Optional, Any
from pydantic import BaseModel, Field, ConfigDict

class MessageEnvelope(BaseModel):
    envelopeId: str
    senderId: str
    senderPublicKey: str
    sequenceNumber: int
    timestamp: int
    ttlSeconds: int = 86400
    hopCount: int = 0
    payloadType: str
    payloadJson: str
    signature: str

    model_config = ConfigDict(populate_by_name=True)

    def canonical_string(self) -> str:
        return f"{self.envelopeId}:{self.senderId}:{self.sequenceNumber}:{self.timestamp}:{self.payloadType}:{self.payloadJson}"


class IncidentCreatedPayload(BaseModel):
    incident_id: str
    latitude: float
    longitude: float
    landmark: str = "Auto-detected Location"
    severity: str = "HIGH"
    victim_count: str = "1"
    conditions: List[str] = []


class TriageUpdatedPayload(BaseModel):
    incident_id: str
    victim_count: str
    conditions: List[str] = []
    landmark: str
    severity: str


class ClaimIntentPayload(BaseModel):
    incident_id: str
    responder_id: str
    unit_name: str
    eta_minutes: int = 15
    action: str = "CLAIM"


class DeliveryAckPayload(BaseModel):
    ack_id: str
    incident_id: str
    origin_device_id: str
    ack_type: str
    responder_unit: Optional[str] = None
    eta_minutes: Optional[int] = None


class SyncPushRequest(BaseModel):
    envelopes: List[MessageEnvelope]
    gateway_device_id: Optional[str] = "OPPORTUNISTIC-GW"


class SyncPushReceipt(BaseModel):
    envelope_id: str
    status: str
    reason: Optional[str] = None


class SyncPushResponse(BaseModel):
    received_count: int
    processed_count: int
    receipts: List[SyncPushReceipt]
    reverse_acks: List[MessageEnvelope]


class SyncPullRequest(BaseModel):
    device_id: str
    last_sequence: int = 0


class SyncPullResponse(BaseModel):
    envelopes: List[MessageEnvelope]
