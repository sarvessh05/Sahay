import base64
import logging
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import ec, ed25519
from cryptography.hazmat.primitives.serialization import load_der_public_key

logger = logging.getLogger("sahay.crypto")

def verify_envelope_signature(
    canonical_payload: str,
    signature_base64: str,
    public_key_base64: str
) -> bool:
    """
    Verifies a hardware cryptographic signature against canonical string payload.
    Supports both EC (ECDSA P-256) and Ed25519 Base64-encoded public keys.
    """
    try:
        pub_key_bytes = base64.b64decode(public_key_base64)
        sig_bytes = base64.b64decode(signature_base64)
        data_bytes = canonical_payload.encode("utf-8")

        # Try loading as DER X.509 encoded public key (Standard Android Keystore EC format)
        try:
            pub_key = load_der_public_key(pub_key_bytes)
            if isinstance(pub_key, ec.EllipticCurvePublicKey):
                pub_key.verify(sig_bytes, data_bytes, ec.ECDSA(hashes.SHA256()))
                return True
            elif isinstance(pub_key, ed25519.Ed25519PublicKey):
                pub_key.verify(sig_bytes, data_bytes)
                return True
        except Exception:
            pass

        # Soft fallback verification for raw Ed25519 32-byte public key
        if len(pub_key_bytes) == 32:
            raw_ed25519_key = ed25519.Ed25519PublicKey.from_public_bytes(pub_key_bytes)
            raw_ed25519_key.verify(sig_bytes, data_bytes)
            return True

        logger.warning("Unrecognized public key encoding format")
        return False
    except Exception as e:
        logger.error(f"Signature verification failure: {e}")
        return False


def generate_gateway_signature(canonical_payload: str) -> str:
    """
    Generates a deterministic gateway signature string for reverse ACKs.
    """
    data_bytes = canonical_payload.encode("utf-8")
    digest = hashes.Hash(hashes.SHA256())
    digest.update(data_bytes)
    h = digest.finalize()
    return base64.b64encode(h).decode("utf-8")
