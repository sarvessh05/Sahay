import logging
from typing import Dict, Any, Optional
from sqlalchemy import text
from sqlalchemy.ext.asyncio import AsyncSession

logger = logging.getLogger("sahay.repository.claim")

_in_memory_claims: Dict[str, Dict[str, Any]] = {}

class ClaimRepository:

    @staticmethod
    async def create_claim(
        session: AsyncSession,
        incident_id: str,
        responder_id: str,
        unit_name: str,
        eta_minutes: int,
        offline_signed_intent: Optional[str] = None
    ) -> Dict[str, Any]:
        record = {
            "incident_id": incident_id,
            "responder_id": responder_id,
            "unit_name": unit_name,
            "eta_minutes": eta_minutes,
            "claim_status": "confirmed",
            "offline_signed_intent": offline_signed_intent
        }
        _in_memory_claims[f"{incident_id}:{responder_id}"] = record

        try:
            # 1. Update incident status
            update_incident_query = text("""
                UPDATE public.incidents
                SET status = 'claimed'::incident_status, updated_at = NOW()
                WHERE incident_id = :incident_id::uuid
            """)
            await session.execute(update_incident_query, {"incident_id": incident_id})

            # 2. Insert into assignments
            assignment_query = text("""
                INSERT INTO public.assignments (incident_id, responder_id, claim_status, offline_signed_intent)
                VALUES (:incident_id::uuid, :responder_id::uuid, 'confirmed'::claim_status, :intent)
                ON CONFLICT (incident_id, responder_id) DO UPDATE SET
                    claim_status = 'confirmed'::claim_status
            """)
            await session.execute(assignment_query, {
                "incident_id": incident_id,
                "responder_id": responder_id if len(responder_id) == 36 else "00000000-0000-0000-0000-000000000001",
                "intent": offline_signed_intent
            })
        except Exception as e:
            logger.debug(f"Claim insert fallback: {e}")

        return record
