import logging
from typing import List, Dict, Any
from fastapi import APIRouter, Depends, HTTPException, Body
from sqlalchemy.ext.asyncio import AsyncSession
from app.db.session import get_db
from app.repositories.incident_repository import IncidentRepository
from app.repositories.claim_repository import ClaimRepository

logger = logging.getLogger("sahay.router.incidents")
router = APIRouter(prefix="/incidents", tags=["Incidents & Command Center"])

@router.get("", response_model=List[Dict[str, Any]])
async def list_incidents(db: AsyncSession = Depends(get_db)):
    """
    Returns list of all active incidents for the Command Center Web Dashboard.
    """
    try:
        incidents = await IncidentRepository.get_all_incidents(db)
        return incidents
    except Exception as e:
        logger.error(f"Failed to fetch incidents: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/{incident_id}/claim")
async def claim_incident(
    incident_id: str,
    payload: Dict[str, Any] = Body(...),
    db: AsyncSession = Depends(get_db)
):
    """
    Claims an incident from the Command Center Dashboard or Responder app.
    """
    try:
        responder_id = payload.get("responder_id", "RESP-COMMANDER-01")
        unit_name = payload.get("unit_name", "NDRF Command Team Alpha")
        eta_minutes = int(payload.get("eta_minutes", 15))

        claim = await ClaimRepository.create_claim(
            session=db,
            incident_id=incident_id,
            responder_id=responder_id,
            unit_name=unit_name,
            eta_minutes=eta_minutes
        )
        return {"status": "success", "claim": claim}
    except Exception as e:
        logger.error(f"Failed to claim incident {incident_id}: {e}")
        raise HTTPException(status_code=500, detail=str(e))
