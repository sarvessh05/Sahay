-- Migration: 00001_initial_schema.sql
-- Description: Core schema definitions for Sahay emergency coordination system

-- Enable necessary extensions
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Custom Enum Types
CREATE TYPE user_role AS ENUM (
    'citizen',
    'volunteer_responder',
    'professional_responder',
    'commander',
    'admin'
);

CREATE TYPE incident_type AS ENUM (
    'medical',
    'fire',
    'structural_collapse',
    'hazmat',
    'water_rescue',
    'general_sos'
);

CREATE TYPE severity_level AS ENUM (
    'low',
    'medium',
    'high',
    'critical'
);

CREATE TYPE incident_status AS ENUM (
    'unassigned',
    'claimed',
    'en_route',
    'on_scene',
    'resolved',
    'cancelled'
);

CREATE TYPE responder_status AS ENUM (
    'available',
    'assigned',
    'en_route',
    'on_scene',
    'unavailable'
);

CREATE TYPE claim_status AS ENUM (
    'pending',
    'confirmed',
    'rejected',
    'superseded'
);

CREATE TYPE hazard_severity AS ENUM (
    'minor',
    'moderate',
    'severe',
    'catastrophic'
);

-- Trigger function to automatically update `updated_at` columns
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 1. Users / User Profiles (maps auth.users to domain roles)
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT UNIQUE NOT NULL,
    full_name TEXT NOT NULL,
    phone TEXT,
    role user_role NOT NULL DEFAULT 'citizen',
    organization TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_role ON public.users(role);

CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON public.users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 2. Devices (Registered hardware IDs, pseudonyms, Ed25519 public keys, sequence counters)
CREATE TABLE IF NOT EXISTS public.devices (
    device_id TEXT PRIMARY KEY,
    user_id UUID REFERENCES public.users(id) ON DELETE SET NULL,
    pseudonym TEXT UNIQUE NOT NULL,
    public_key TEXT NOT NULL,
    last_sequence_number BIGINT NOT NULL DEFAULT 0,
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_devices_user_id ON public.devices(user_id);
CREATE INDEX IF NOT EXISTS idx_devices_pseudonym ON public.devices(pseudonym);

-- 3. Incidents (Central incident state)
CREATE TABLE IF NOT EXISTS public.incidents (
    incident_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    origin_device_id TEXT REFERENCES public.devices(device_id) ON DELETE SET NULL,
    incident_type incident_type NOT NULL DEFAULT 'general_sos',
    severity severity_level NOT NULL DEFAULT 'critical',
    commander_priority TEXT CHECK (commander_priority IN ('P0', 'P1', NULL)),
    status incident_status NOT NULL DEFAULT 'unassigned',
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    victim_count INTEGER NOT NULL DEFAULT 1 CHECK (victim_count >= 1),
    victim_condition JSONB,
    description TEXT,
    origin_sequence BIGINT NOT NULL DEFAULT 0,
    ttl INTEGER NOT NULL DEFAULT 86400,
    signature TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_incidents_status_severity ON public.incidents(status, severity);
CREATE INDEX IF NOT EXISTS idx_incidents_coords ON public.incidents(latitude, longitude);
CREATE INDEX IF NOT EXISTS idx_incidents_origin_device ON public.incidents(origin_device_id);
CREATE INDEX IF NOT EXISTS idx_incidents_created_at ON public.incidents(created_at DESC);

CREATE TRIGGER update_incidents_updated_at
    BEFORE UPDATE ON public.incidents
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 4. Incident Events (Append-only history for audit trails)
CREATE TABLE IF NOT EXISTS public.incident_events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID NOT NULL REFERENCES public.incidents(incident_id) ON DELETE CASCADE,
    event_type TEXT NOT NULL,
    actor_id UUID REFERENCES public.users(id) ON DELETE SET NULL,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_incident_events_incident_id ON public.incident_events(incident_id);
CREATE INDEX IF NOT EXISTS idx_incident_events_created_at ON public.incident_events(created_at DESC);

-- 5. Responders (Profile, team designation, capabilities, current status)
CREATE TABLE IF NOT EXISTS public.responders (
    responder_id UUID PRIMARY KEY REFERENCES public.users(id) ON DELETE CASCADE,
    team_designation TEXT NOT NULL,
    capabilities TEXT[] NOT NULL DEFAULT '{}',
    status responder_status NOT NULL DEFAULT 'available',
    current_latitude DOUBLE PRECISION,
    current_longitude DOUBLE PRECISION,
    last_location_update TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_responders_status ON public.responders(status);
CREATE INDEX IF NOT EXISTS idx_responders_coords ON public.responders(current_latitude, current_longitude);

CREATE TRIGGER update_responders_updated_at
    BEFORE UPDATE ON public.responders
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 6. Assignments (Incident dispatches & anti-collision claim tracking)
CREATE TABLE IF NOT EXISTS public.assignments (
    assignment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID NOT NULL REFERENCES public.incidents(incident_id) ON DELETE CASCADE,
    responder_id UUID NOT NULL REFERENCES public.responders(responder_id) ON DELETE CASCADE,
    claim_status claim_status NOT NULL DEFAULT 'confirmed',
    claimed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    offline_signed_intent TEXT,
    conflict_resolved_by TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT unique_active_incident_responder UNIQUE (incident_id, responder_id)
);

CREATE INDEX IF NOT EXISTS idx_assignments_incident_id ON public.assignments(incident_id);
CREATE INDEX IF NOT EXISTS idx_assignments_responder_id ON public.assignments(responder_id);
CREATE INDEX IF NOT EXISTS idx_assignments_claim_status ON public.assignments(claim_status);

-- 7. Hazards (Geolocation hazard reports)
CREATE TABLE IF NOT EXISTS public.hazards (
    hazard_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hazard_type TEXT NOT NULL,
    severity hazard_severity NOT NULL DEFAULT 'moderate',
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    description TEXT,
    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_hazards_active ON public.hazards(active);
CREATE INDEX IF NOT EXISTS idx_hazards_coords ON public.hazards(latitude, longitude);

CREATE TRIGGER update_hazards_updated_at
    BEFORE UPDATE ON public.hazards
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 8. Resources (Emergency supplies, medical equipment, and asset distribution)
CREATE TABLE IF NOT EXISTS public.resources (
    resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    unit TEXT NOT NULL DEFAULT 'units',
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    assigned_incident_id UUID REFERENCES public.incidents(incident_id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_resources_category ON public.resources(category);
CREATE INDEX IF NOT EXISTS idx_resources_assigned_incident ON public.resources(assigned_incident_id);

CREATE TRIGGER update_resources_updated_at
    BEFORE UPDATE ON public.resources
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 9. Sync Receipts (Idempotency tracking for DTN gateway sync packets)
CREATE TABLE IF NOT EXISTS public.sync_receipts (
    message_id TEXT PRIMARY KEY,
    origin_device_id TEXT NOT NULL REFERENCES public.devices(device_id) ON DELETE CASCADE,
    origin_sequence BIGINT NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status TEXT NOT NULL DEFAULT 'processed'
);

CREATE INDEX IF NOT EXISTS idx_sync_receipts_device_seq ON public.sync_receipts(origin_device_id, origin_sequence);

-- Supabase Realtime Publication Setup
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_publication WHERE pubname = 'supabase_realtime') THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.incidents, public.assignments, public.responders, public.hazards;
    END IF;
EXCEPTION
    WHEN OTHERS THEN NULL;
END $$;
