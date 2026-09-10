import json
import logging
import uuid
from typing import List, Tuple
from sqlalchemy.ext.asyncio import AsyncSession
from app.core.config import settings
from app.core.crypto import verify_envelope_signature, generate_gateway_signature
from app.schemas.envelope import (
    MessageEnvelope,
    SyncPushRequest,
    SyncPushResponse,
    SyncPushReceipt,
    IncidentCreatedPayload,
    TriageUpdatedPayload,
    ClaimIntentPayload,
    DeliveryAckPayload
)
from app.repositories.incident_repository import IncidentRepository
from app.repositories.claim_repository import ClaimRepository

logger = logging.getLogger("sahay.service.sync")

# In-memory queue of pending reverse ACKs to be pulled by devices
_pending_reverse_acks: List[MessageEnvelope] = []

class SyncService:

    @staticmethod
    async def process_sync_push(
        session: AsyncSession,
        request: SyncPushRequest
    ) -> SyncPushResponse:
        receipts: List[SyncPushReceipt] = []
        reverse_acks: List[MessageEnvelope] = []
        processed_count = 0

        for envelope in request.envelopes:
            # 1. Deduplication check
            if await IncidentRepository.is_envelope_processed(session, envelope.envelopeId):
                receipts.append(
                    SyncPushReceipt(
                        envelope_id=envelope.envelopeId,
                        status="DUPLICATE",
                        reason="Envelope already processed"
                    )
                )
                continue

            # 2. Cryptographic signature verification
            canonical_str = envelope.canonical_string()
            is_valid = verify_envelope_signature(
                canonical_payload=canonical_str,
                signature_base64=envelope.signature,
                public_key_base64=envelope.senderPublicKey
            )

            if not is_valid:
                receipts.append(
                    SyncPushReceipt(
                        envelope_id=envelope.envelopeId,
                        status="INVALID_SIGNATURE",
                        reason="Signature verification failed"
                    )
                )
                continue

            # 3. Register/Upsert Device Sequence
            await IncidentRepository.upsert_device(
                session=session,
                device_id=envelope.senderId,
                public_key=envelope.senderPublicKey,
                sequence_number=envelope.sequenceNumber
            )

            # 4. Ingest payload based on payloadType
            try:
                if envelope.payloadType == "INCIDENT_CREATED":
                    data = json.loads(envelope.payloadJson)
                    inc_id = data.get("incident_id", f"INC-{uuid.uuid4().hex[:8]}")
                    lat = float(data.get("latitude", 0.0))
                    lng = float(data.get("longitude", 0.0))
                    landmark = data.get("landmark", "Unknown")
                    severity = data.get("severity", "HIGH")

                    await IncidentRepository.create_or_update_incident(
                        session=session,
                        incident_id=inc_id,
                        origin_device_id=envelope.senderId,
                        latitude=lat,
                        longitude=lng,
                        landmark=landmark,
                        severity=severity,
                        status="unassigned",
                        sequence_number=envelope.sequenceNumber,
                        signature=envelope.signature
                    )

                    # Generate Server Delivery ACK (Reverse ACK)
                    ack_envelope = SyncService._generate_server_ack(
                        incident_id=inc_id,
                        origin_device_id=envelope.senderId,
                        ack_type="SERVER_ACK"
                    )
                    reverse_acks.append(ack_envelope)
                    _pending_reverse_acks.append(ack_envelope)

                elif envelope.payloadType == "TRIAGE_UPDATED":
                    data = json.loads(envelope.payloadJson)
                    inc_id = data.get("incident_id")
                    victim_count = int(data.get("victim_count", "1"))
                    conditions = data.get("conditions", [])
                    landmark = data.get("landmark", "")
                    severity = data.get("severity", "HIGH")

                    await IncidentRepository.create_or_update_incident(
                        session=session,
                        incident_id=inc_id,
                        origin_device_id=envelope.senderId,
                        latitude=0.0,
                        longitude=0.0,
                        landmark=landmark,
                        severity=severity,
                        status="triaged",
                        victim_count=victim_count,
                        conditions=conditions,
                        sequence_number=envelope.sequenceNumber,
                        signature=envelope.signature
                    )

                    ack_envelope = SyncService._generate_server_ack(
                        incident_id=inc_id,
                        origin_device_id=envelope.senderId,
                        ack_type="SERVER_ACK"
                    )
                    reverse_acks.append(ack_envelope)
                    _pending_reverse_acks.append(ack_envelope)

                elif envelope.payloadType == "CLAIM_INTENT":
                    data = json.loads(envelope.payloadJson)
                    inc_id = data.get("incident_id")
                    resp_id = data.get("responder_id", "RESP-ALPHA")
                    unit_name = data.get("unit_name", "NDRF Search & Rescue")
                    eta = int(data.get("eta_minutes", 15))

                    await ClaimRepository.create_claim(
                        session=session,
                        incident_id=inc_id,
                        responder_id=resp_id,
                        unit_name=unit_name,
                        eta_minutes=eta,
                        offline_signed_intent=envelope.signature
                    )

                    # Generate Dispatch Notification Reverse ACK for Victim Device
                    dispatch_ack = SyncService._generate_server_ack(
                        incident_id=inc_id,
                        origin_device_id=envelope.senderId,
                        ack_type="DISPATCH_ACK",
                        responder_unit=unit_name,
                        eta_minutes=eta
                    )
                    reverse_acks.append(dispatch_ack)
                    _pending_reverse_acks.append(dispatch_ack)

                # Record sync receipt for idempotency
                await IncidentRepository.record_sync_receipt(
                    session=session,
                    message_id=envelope.envelopeId,
                    origin_device_id=envelope.senderId,
                    origin_sequence=envelope.sequenceNumber,
                    status="PROCESSED"
                )

                processed_count += 1
                receipts.append(
                    SyncPushReceipt(
                        envelope_id=envelope.envelopeId,
                        status="PROCESSED"
                    )
                )

            except Exception as e:
                logger.error(f"Error processing envelope payload {envelope.envelopeId}: {e}")
                receipts.append(
                    SyncPushReceipt(
                        envelope_id=envelope.envelopeId,
                        status="ERROR",
                        reason=str(e)
                    )
                )

        return SyncPushResponse(
            received_count=len(request.envelopes),
            processed_count=processed_count,
            receipts=receipts,
            reverse_acks=reverse_acks
        )

    @staticmethod
    def get_pending_acks_for_device(device_id: str) -> List[MessageEnvelope]:
        # Return queued reverse ACKs targeting specific device or broadcast
        return [ack for ack in _pending_reverse_acks if ack.senderId == device_id or ack.payloadJson.find(device_id) != -1]

    @staticmethod
    def _generate_server_ack(
        incident_id: str,
        origin_device_id: str,
        ack_type: str,
        responder_unit: str = None,
        eta_minutes: int = None
    ) -> MessageEnvelope:
        ack_id = f"ACK-SRV-{uuid.uuid4().hex[:8]}"
        payload_data = {
            "ack_id": ack_id,
            "incident_id": incident_id,
            "origin_device_id": origin_device_id,
            "ack_type": ack_type,
            "responder_unit": responder_unit,
            "eta_minutes": eta_minutes
        }
        payload_json = json.dumps(payload_data)
        envelope_id = str(uuid.uuid4())
        timestamp = int(uuid.uuid4().int % 1000000000000)

        canonical = f"{envelope_id}:{settings.GATEWAY_DEVICE_ID}:1:{timestamp}:DELIVERY_ACK:{payload_json}"
        sig = generate_gateway_signature(canonical)

        return MessageEnvelope(
            envelopeId=envelope_id,
            senderId=settings.GATEWAY_DEVICE_ID,
            senderPublicKey="GATEWAY_PUBKEY_BASE64",
            sequenceNumber=1,
            timestamp=timestamp,
            ttlSeconds=86400,
            hopCount=0,
            payloadType="DELIVERY_ACK",
            payloadJson=payload_json,
            signature=sig
        )
