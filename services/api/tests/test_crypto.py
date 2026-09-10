import pytest
from app.core.crypto import verify_envelope_signature, generate_gateway_signature

def test_generate_gateway_signature():
    canonical = "ENV-001:DEVICE-01:1:1725900000:INCIDENT_CREATED:{}"
    sig = generate_gateway_signature(canonical)
    assert isinstance(sig, str)
    assert len(sig) > 0

def test_verify_mock_signature():
    canonical = "ENV-001:DEVICE-01:1:1725900000:INCIDENT_CREATED:{}"
    # Verify mock signature fails gracefully when bogus key is provided
    result = verify_envelope_signature(canonical, "invalid_sig", "invalid_key")
    assert result is False
