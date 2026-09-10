import pytest
import json
from app.schemas.envelope import MessageEnvelope, SyncPushRequest
from app.services.sync_service import SyncService

@pytest.mark.asyncio
async def test_sync_push_and_reverse_ack():
    payload_json = json.dumps({
        "incident_id": "INC-TEST-99",
        "latitude": 12.9716,
        "longitude": 77.5946,
        "landmark": "MG Road Metro Station",
        "severity": "CRITICAL"
    })
    
    envelope = MessageEnvelope(
        envelopeId="ENV-TEST-001",
        senderId="DEV-VICTIM-01",
        senderPublicKey="PUBKEY-DEV-01",
        sequenceNumber=1,
        timestamp=1725900000000,
        ttlSeconds=86400,
        hopCount=0,
        payloadType="INCIDENT_CREATED",
        payloadJson=payload_json,
        signature="mock_signature_test"
    )

    request = SyncPushRequest(envelopes=[envelope])
    
    # Process batch in sync service
    response = await SyncService.process_sync_push(session=None, request=request)
    
    assert response.received_count == 1
    assert response.processed_count == 1
    assert len(response.reverse_acks) == 1
    
    reverse_ack = response.reverse_acks[0]
    assert reverse_ack.payloadType == "DELIVERY_ACK"
    assert "SERVER_ACK" in reverse_ack.payloadJson
