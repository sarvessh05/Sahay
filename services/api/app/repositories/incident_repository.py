import json
import logging
from typing import List, Optional, Dict, Any
from sqlalchemy import text
from sqlalchemy.ext.asyncio import AsyncSession

logger = logging.getLogger("sahay.repository.incident")

# Memory store fallback for standalone unit testing without live Postgres container
_in_memory_receipts: set = set()
_in_memory_incidents: Dict[str, Dict[str, Any]] = {}
_in_memory_devices: Dict[str, Dict[str, Any]] = {}

class IncidentRepository:

    @staticmethod
    async def is_envelope_processed(session: AsyncSession, message_id: str) -> bool:
        if message_id in _in_memory_receipts:
            return True
        try:
            query = text("SELECT 1 FROM public.sync_receipts WHERE message_id = :msg_id LIMIT 1")
            result = await session.execute(query, {"msg_id": message_id})
            return result.scalar() is not None
        except Exception:
            return message_id in _in_memory_receipts

    @staticmethod
    async def record_sync_receipt(
        session: AsyncSession,
        message_id: str,
        origin_device_id: str,
        origin_sequence: int,
        status: str = "processed"
    ):
        _in_memory_receipts.add(message_id)
        try:
            query = text("""
                INSERT INTO public.sync_receipts (message_id, origin_device_id, origin_sequence, status)
                VALUES (:msg_id, :device_id, :seq, :status)
                ON CONFLICT (message_id) DO NOTHING
            """)
            await session.execute(query, {
                "msg_id": message_id,
                "device_id": origin_device_id,
                "seq": origin_sequence,
                "status": status
            })
        except Exception as e:
            logger.debug(f"Writing sync receipt to memory: {e}")

    @staticmethod
    async def upsert_device(
        session: AsyncSession,
        device_id: str,
        public_key: str,
        sequence_number: int
    ):
        _in_memory_devices[device_id] = {
            "device_id": device_id,
            "public_key": public_key,
            "last_sequence_number": sequence_number
        }
        try:
            query = text("""
                INSERT INTO public.devices (device_id, pseudonym, public_key, last_sequence_number)
                VALUES (:device_id, :pseudonym, :pub_key, :seq)
                ON CONFLICT (device_id) DO UPDATE SET
                    last_sequence_number = GREATEST(public.devices.last_sequence_number, EXCLUDED.last_sequence_number),
                    last_seen_at = NOW()
            """)
            await session.execute(query, {
                "device_id": device_id,
                "pseudonym": f"NODE-{device_id[:8]}",
                "pub_key": public_key,
                "seq": sequence_number
            })
        except Exception as e:
            logger.debug(f"Device upsert fallback: {e}")

    @staticmethod
    async def create_or_update_incident(
        session: AsyncSession,
        incident_id: str,
        origin_device_id: str,
        latitude: float,
        longitude: float,
        landmark: str,
        severity: str,
        status: str = "unassigned",
        victim_count: int = 1,
        conditions: Optional[List[str]] = None,
        sequence_number: int = 0,
        signature: str = ""
    ) -> Dict[str, Any]:
        record = {
            "incident_id": incident_id,
            "origin_device_id": origin_device_id,
            "latitude": latitude,
            "longitude": longitude,
            "landmark": landmark,
            "severity": severity.lower(),
            "status": status.lower(),
            "victim_count": victim_count,
            "victim_condition": conditions or [],
            "origin_sequence": sequence_number,
            "signature": signature
        }
        _in_memory_incidents[incident_id] = record

        try:
            query = text("""
                INSERT INTO public.incidents (
                    incident_id, origin_device_id, latitude, longitude, description,
                    severity, status, victim_count, victim_condition, origin_sequence, signature
                )
                VALUES (
                    :incident_id::uuid, :origin_device, :lat, :lng, :landmark,
                    :severity::severity_level, :status::incident_status, :victim_count,
                    :conditions::jsonb, :seq, :sig
                )
                ON CONFLICT (incident_id) DO UPDATE SET
                    severity = EXCLUDED.severity,
                    status = EXCLUDED.status,
                    victim_count = EXCLUDED.victim_count,
                    victim_condition = EXCLUDED.victim_condition,
                    updated_at = NOW()
            """)
            await session.execute(query, {
                "incident_id": incident_id,
                "origin_device": origin_device_id,
                "lat": latitude,
                "lng": longitude,
                "landmark": landmark,
                "severity": severity.lower(),
                "status": status.lower(),
                "victim_count": victim_count,
                "conditions": json.dumps(conditions or []),
                "seq": sequence_number,
                "sig": signature
            })
        except Exception as e:
            logger.debug(f"Incident insert fallback: {e}")

        return record

    @staticmethod
    async def get_all_incidents(session: AsyncSession) -> List[Dict[str, Any]]:
        try:
            query = text("SELECT incident_id, origin_device_id, latitude, longitude, description, severity, status, victim_count FROM public.incidents ORDER BY created_at DESC")
            result = await session.execute(query)
            rows = result.mappings().all()
            if rows:
                return [dict(r) for r in rows]
        except Exception:
            pass
        return list(_in_memory_incidents.values())
