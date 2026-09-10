import logging
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from app.db.session import get_db
from app.schemas.envelope import SyncPushRequest, SyncPushResponse, SyncPullRequest, SyncPullResponse
from app.services.sync_service import SyncService

logger = logging.getLogger("sahay.router.sync")
router = APIRouter(prefix="/sync", tags=["DTN Gateway Sync"])

@router.post("/push", response_model=SyncPushResponse)
async def push_sync_envelopes(
    request: SyncPushRequest,
    db: AsyncSession = Depends(get_db)
):
    """
    Ingests a batch of hardware-signed DTN MessageEnvelopes from field nodes or opportunistic gateways.
    Deduplicates envelopes, verifies signatures, updates database, and returns reverse ACKs.
    """
    try:
        response = await SyncService.process_sync_push(db, request)
        return response
    except Exception as e:
        logger.error(f"Failed to process sync push: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/pull", response_model=SyncPullResponse)
async def pull_sync_envelopes(
    request: SyncPullRequest,
    db: AsyncSession = Depends(get_db)
):
    """
    Fetches queued reverse ACKs and responder dispatch alerts targeting the requested device_id.
    """
    try:
        acks = SyncService.get_pending_acks_for_device(request.device_id)
        return SyncPullResponse(envelopes=acks)
    except Exception as e:
        logger.error(f"Failed to process sync pull: {e}")
        raise HTTPException(status_code=500, detail=str(e))
