import base64
import json
import pytest
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec

from app.schemas.envelope import MessageEnvelope, SyncPushRequest
from app.services.sync_service import SyncService


def _generate_ec_keypair_and_sign(canonical: str) -> tuple[str, str]:
    """Generates an ECDSA P-256 keypair matching Android KeystoreManager and signs the payload."""
    private_key = ec.generate_private_key(ec.SECP256R1())
    pub_der = private_key.public_key().public_bytes(
        encoding=serialization.Encoding.DER,
        format=serialization.PublicFormat.SubjectPublicKeyInfo,
    )
    signature = private_key.sign(canonical.encode("utf-8"), ec.ECDSA(hashes.SHA256()))
    return base64.b64encode(pub_der).decode("utf-8"), base64.b64encode(signature).decode("utf-8")


@pytest.mark.asyncio
async def test_sync_push_and_reverse_ack():
    payload_json = json.dumps({
        "incident_id": "INC-TEST-99",
        "latitude": 12.9716,
        "longitude": 77.5946,
        "landmark": "MG Road Metro Station",
        "severity": "CRITICAL",
    })

    envelope_id = "ENV-TEST-001"
    sender_id = "DEV-VICTIM-01"
    seq = 1
    timestamp = 1725900000000
    payload_type = "INCIDENT_CREATED"
    canonical = f"{envelope_id}:{sender_id}:{seq}:{timestamp}:{payload_type}:{payload_json}"
    pub_b64, sig_b64 = _generate_ec_keypair_and_sign(canonical)

    envelope = MessageEnvelope(
        envelopeId=envelope_id,
        senderId=sender_id,
        senderPublicKey=pub_b64,
        sequenceNumber=seq,
        timestamp=timestamp,
        ttlSeconds=86400,
        hopCount=0,
        payloadType=payload_type,
        payloadJson=payload_json,
        signature=sig_b64,
    )

    request = SyncPushRequest(envelopes=[envelope])

    # Process batch in sync service
    response = await SyncService.process_sync_push(session=None, request=request)

    assert response.received_count == 1
    assert response.processed_count == 1
    assert response.receipts[0].status == "PROCESSED"
    assert len(response.reverse_acks) == 1

    reverse_ack = response.reverse_acks[0]
    assert reverse_ack.payloadType == "DELIVERY_ACK"
    assert "SERVER_ACK" in reverse_ack.payloadJson

    # Verify idempotent deduplication on duplicate push
    dup_response = await SyncService.process_sync_push(session=None, request=request)
    assert dup_response.processed_count == 0
    assert dup_response.receipts[0].status == "DUPLICATE"
