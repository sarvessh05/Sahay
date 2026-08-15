-- Seed Data for Sahay Emergency Coordination Platform (`seed.sql`)

-- 1. Insert Test Users into auth.users (Supabase Auth schema)
INSERT INTO auth.users (
    id, instance_id, aud, role, email, encrypted_password, email_confirmed_at,
    raw_app_meta_data, raw_user_meta_data, created_at, updated_at
) VALUES 
(
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000000',
    'authenticated',
    'authenticated',
    'commander@sahay.org',
    crypt('Password123!', gen_salt('bf')),
    NOW(),
    '{"provider": "email", "providers": ["email"], "role": "commander"}'::jsonb,
    '{"full_name": "Commander Sarah Apex"}'::jsonb,
    NOW(), NOW()
),
(
    '00000000-0000-0000-0000-000000000002',
    '00000000-0000-0000-0000-000000000000',
    'authenticated',
    'authenticated',
    'responder1@sahay.org',
    crypt('Password123!', gen_salt('bf')),
    NOW(),
    '{"provider": "email", "providers": ["email"], "role": "professional_responder"}'::jsonb,
    '{"full_name": "Dr. Sarah Chen"}'::jsonb,
    NOW(), NOW()
),
(
    '00000000-0000-0000-0000-000000000003',
    '00000000-0000-0000-0000-000000000000',
    'authenticated',
    'authenticated',
    'volunteer1@sahay.org',
    crypt('Password123!', gen_salt('bf')),
    NOW(),
    '{"provider": "email", "providers": ["email"], "role": "volunteer_responder"}'::jsonb,
    '{"full_name": "Marcus Vance"}'::jsonb,
    NOW(), NOW()
),
(
    '00000000-0000-0000-0000-000000000004',
    '00000000-0000-0000-0000-000000000000',
    'authenticated',
    'authenticated',
    'citizen1@sahay.org',
    crypt('Password123!', gen_salt('bf')),
    NOW(),
    '{"provider": "email", "providers": ["email"], "role": "citizen"}'::jsonb,
    '{"full_name": "Priya Sharma"}'::jsonb,
    NOW(), NOW()
)
ON CONFLICT (id) DO NOTHING;

-- 2. Insert Public User Profiles
INSERT INTO public.users (id, email, full_name, phone, role, organization) VALUES
('00000000-0000-0000-0000-000000000001', 'commander@sahay.org', 'Commander Sarah Apex', '+1-555-0100', 'commander', 'National Disaster Management Authority'),
('00000000-0000-0000-0000-000000000002', 'responder1@sahay.org', 'Dr. Sarah Chen', '+1-555-0101', 'professional_responder', 'Alpha Emergency Medical Response Unit'),
('00000000-0000-0000-0000-000000000003', 'volunteer1@sahay.org', 'Marcus Vance', '+1-555-0102', 'volunteer_responder', 'Bravo Urban Search & Rescue Volunteers'),
('00000000-0000-0000-0000-000000000004', 'citizen1@sahay.org', 'Priya Sharma', '+1-555-0103', 'citizen', 'Community Resident')
ON CONFLICT (id) DO NOTHING;

-- 3. Register Test Mesh Devices
INSERT INTO public.devices (device_id, user_id, pseudonym, public_key, last_sequence_number) VALUES
('DEV-NODE-ALPHA', '00000000-0000-0000-0000-000000000002', 'NODE-ALPHA-MED', 'ed25519_pk_3f9b2a7c8e9f1a0b5c4d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b', 42),
('DEV-NODE-BRAVO', '00000000-0000-0000-0000-000000000003', 'NODE-BRAVO-SAR', 'ed25519_pk_7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5e6f7a8b', 18),
('DEV-NODE-CHARLIE', '00000000-0000-0000-0000-000000000004', 'NODE-CHARLIE-CITIZEN', 'ed25519_pk_1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b', 5)
ON CONFLICT (device_id) DO NOTHING;

-- 4. Insert Responders
INSERT INTO public.responders (responder_id, team_designation, capabilities, status, current_latitude, current_longitude, last_location_update) VALUES
('00000000-0000-0000-0000-000000000002', 'Medical Emergency Team Alpha', ARRAY['medical', 'triage', 'trauma_care'], 'assigned', 19.0760, 72.8777, NOW()),
('00000000-0000-0000-0000-000000000003', 'Search & Rescue Bravo', ARRAY['search_and_rescue', 'firefighting', 'evacuation'], 'available', 19.0820, 72.8850, NOW())
ON CONFLICT (responder_id) DO NOTHING;

-- 5. Insert Incidents
INSERT INTO public.incidents (
    incident_id, origin_device_id, incident_type, severity, commander_priority, status,
    latitude, longitude, victim_count, victim_condition, description, origin_sequence, ttl, signature
) VALUES
(
    '11111111-1111-1111-1111-111111111111',
    'DEV-NODE-CHARLIE',
    'medical',
    'critical',
    'P0',
    'claimed',
    19.0755,
    72.8770,
    3,
    '{"injured": 2, "unconscious": 1, "trauma_level": "severe"}'::jsonb,
    'Building roof collapse following heavy flood waters. Multiple casualties trapped.',
    1,
    86400,
    'sig_ed25519_mock_signature_11111111'
),
(
    '22222222-2222-2222-2222-222222222222',
    'DEV-NODE-CHARLIE',
    'structural_collapse',
    'critical',
    'P0',
    'unassigned',
    19.0810,
    72.8800,
    5,
    '{"trapped": 5, "bleeding": 2, "airway_obstruction": 0}'::jsonb,
    'Residential apartment structure collapse near central market square.',
    2,
    86400,
    'sig_ed25519_mock_signature_22222222'
),
(
    '33333333-3333-3333-3333-333333333333',
    'DEV-NODE-BRAVO',
    'water_rescue',
    'high',
    'P1',
    'en_route',
    19.0880,
    72.8910,
    2,
    '{"stranded": 2, "hypothermia_risk": true}'::jsonb,
    'Stranded vehicles surrounded by rapidly rising flash flood stream.',
    3,
    86400,
    'sig_ed25519_mock_signature_33333333'
),
(
    '44444444-4444-4444-4444-444444444444',
    'DEV-NODE-ALPHA',
    'hazmat',
    'medium',
    NULL,
    'resolved',
    19.0650,
    72.8650,
    0,
    '{"gas_leak_contained": true}'::jsonb,
    'Minor industrial LPG storage valve leakage. Sector evacuated and valve shut.',
    4,
    86400,
    'sig_ed25519_mock_signature_44444444'
)
ON CONFLICT (incident_id) DO NOTHING;

-- 6. Insert Incident Events
INSERT INTO public.incident_events (event_id, incident_id, event_type, actor_id, payload) VALUES
(
    gen_random_uuid(),
    '11111111-1111-1111-1111-111111111111',
    'created',
    '00000000-0000-0000-0000-000000000004',
    '{"source": "ble_ dtn_mesh", "hops": 2}'::jsonb
),
(
    gen_random_uuid(),
    '11111111-1111-1111-1111-111111111111',
    'priority_override',
    '00000000-0000-0000-0000-000000000001',
    '{"old_priority": null, "new_priority": "P0", "reason": "Commander manual triage elevation"}'::jsonb
),
(
    gen_random_uuid(),
    '11111111-1111-1111-1111-111111111111',
    'claimed',
    '00000000-0000-0000-0000-000000000002',
    '{"claimed_by": "Dr. Sarah Chen", "claim_method": "online_atomic_claim"}'::jsonb
)
ON CONFLICT DO NOTHING;

-- 7. Insert Assignments
INSERT INTO public.assignments (assignment_id, incident_id, responder_id, claim_status, offline_signed_intent, conflict_resolved_by) VALUES
(
    gen_random_uuid(),
    '11111111-1111-1111-1111-111111111111',
    '00000000-0000-0000-0000-000000000002',
    'confirmed',
    NULL,
    NULL
)
ON CONFLICT DO NOTHING;

-- 8. Insert Geolocation Hazards
INSERT INTO public.hazards (hazard_id, hazard_type, severity, latitude, longitude, description, created_by, active) VALUES
(
    gen_random_uuid(),
    'downed_power_line',
    'severe',
    19.0765,
    72.8780,
    'High voltage 11kV distribution wire downed across main access avenue. Electrocution risk.',
    '00000000-0000-0000-0000-000000000002',
    TRUE
),
(
    gen_random_uuid(),
    'road_blocked',
    'moderate',
    19.0800,
    72.8820,
    'Uprooted banyan tree blocking emergency vehicle ingress to Sector 4.',
    '00000000-0000-0000-0000-000000000003',
    TRUE
)
ON CONFLICT DO NOTHING;

-- 9. Insert Emergency Resources
INSERT INTO public.resources (resource_id, name, category, quantity, unit, latitude, longitude, assigned_incident_id) VALUES
(
    gen_random_uuid(),
    'Advanced Trauma First-Aid Kits',
    'medical',
    25,
    'kits',
    19.0760,
    72.8777,
    '11111111-1111-1111-1111-111111111111'
),
(
    gen_random_uuid(),
    'Inflatable Rescue Rafts',
    'water',
    4,
    'units',
    19.0880,
    72.8910,
    '33333333-3333-3333-3333-333333333333'
),
(
    gen_random_uuid(),
    'Portable Hydraulic Cutter & Spreader',
    'equipment',
    2,
    'units',
    19.0820,
    72.8850,
    NULL
)
ON CONFLICT DO NOTHING;
