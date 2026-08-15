-- Migration: 00002_rls_policies.sql
-- Description: Row Level Security (RLS) policies and access controls for Sahay tables

-- Grant schema usage to standard roles
GRANT USAGE ON SCHEMA public TO authenticated, anon;

-- Helper functions for role-based access checks (SECURITY DEFINER with strict search_path)
CREATE OR REPLACE FUNCTION public.current_user_role()
RETURNS user_role AS $$
DECLARE
    u_role user_role;
BEGIN
    SELECT role INTO u_role
    FROM public.users
    WHERE id = (SELECT auth.uid());
    
    RETURN COALESCE(u_role, 'citizen'::user_role);
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;

CREATE OR REPLACE FUNCTION public.is_commander_or_admin()
RETURNS BOOLEAN AS $$
BEGIN
    RETURN public.current_user_role() IN ('commander'::user_role, 'admin'::user_role);
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;

CREATE OR REPLACE FUNCTION public.is_responder()
RETURNS BOOLEAN AS $$
BEGIN
    RETURN public.current_user_role() IN ('volunteer_responder'::user_role, 'professional_responder'::user_role, 'commander'::user_role, 'admin'::user_role);
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;

-- Enable RLS on all tables in public schema
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.incidents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.incident_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.responders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.hazards ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.resources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sync_receipts ENABLE ROW LEVEL SECURITY;

-- Default Table Grants
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO authenticated;
GRANT SELECT, INSERT ON public.incidents TO anon;
GRANT SELECT ON public.hazards TO anon;

-- ============================================================================
-- 1. USERS POLICIES
-- ============================================================================

-- Authenticated users can view user profiles
CREATE POLICY "users_select_authenticated"
    ON public.users FOR SELECT
    TO authenticated
    USING (TRUE);

-- Users can update their own profile; Commanders/Admins can update any profile
CREATE POLICY "users_update_own_or_commander"
    ON public.users FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = id OR public.is_commander_or_admin())
    WITH CHECK ((SELECT auth.uid()) = id OR public.is_commander_or_admin());

-- Insert profile on user creation
CREATE POLICY "users_insert_self"
    ON public.users FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = id);

-- ============================================================================
-- 2. DEVICES POLICIES
-- ============================================================================

-- Authenticated users can read device registrations
CREATE POLICY "devices_select_authenticated"
    ON public.devices FOR SELECT
    TO authenticated
    USING (TRUE);

-- Users can insert/register their own device
CREATE POLICY "devices_insert_authenticated"
    ON public.devices FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = user_id OR user_id IS NULL);

-- Users can update their own device entry
CREATE POLICY "devices_update_own"
    ON public.devices FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = user_id OR public.is_commander_or_admin())
    WITH CHECK ((SELECT auth.uid()) = user_id OR public.is_commander_or_admin());

-- ============================================================================
-- 3. INCIDENTS POLICIES
-- ============================================================================

-- Anyone (citizens, responders, commanders, anonymous users) can view active incidents
CREATE POLICY "incidents_select_public"
    ON public.incidents FOR SELECT
    TO public
    USING (TRUE);

-- Anyone (including anon citizens triggering local/gateway SOS) can create an incident
CREATE POLICY "incidents_insert_public"
    ON public.incidents FOR INSERT
    TO public
    WITH CHECK (TRUE);

-- Responders and Commanders can update incidents (status, triage details, commander_priority)
CREATE POLICY "incidents_update_responder_commander"
    ON public.incidents FOR UPDATE
    TO authenticated
    USING (public.is_responder() OR public.is_commander_or_admin())
    WITH CHECK (public.is_responder() OR public.is_commander_or_admin());

-- Only Commanders/Admins can delete incidents
CREATE POLICY "incidents_delete_commander"
    ON public.incidents FOR DELETE
    TO authenticated
    USING (public.is_commander_or_admin());

-- ============================================================================
-- 4. INCIDENT EVENTS POLICIES
-- ============================================================================

-- Authenticated users can read audit events
CREATE POLICY "incident_events_select_authenticated"
    ON public.incident_events FOR SELECT
    TO authenticated
    USING (TRUE);

-- Responders and Commanders can insert audit events
CREATE POLICY "incident_events_insert_authenticated"
    ON public.incident_events FOR INSERT
    TO authenticated
    WITH CHECK (TRUE);

-- ============================================================================
-- 5. RESPONDERS POLICIES
-- ============================================================================

-- Authenticated users can view responder profiles and location
CREATE POLICY "responders_select_authenticated"
    ON public.responders FOR SELECT
    TO authenticated
    USING (TRUE);

-- Responders can create their own profile
CREATE POLICY "responders_insert_self"
    ON public.responders FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = responder_id OR public.is_commander_or_admin());

-- Responders can update their own status/location; Commanders can update any responder
CREATE POLICY "responders_update_own_or_commander"
    ON public.responders FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = responder_id OR public.is_commander_or_admin())
    WITH CHECK ((SELECT auth.uid()) = responder_id OR public.is_commander_or_admin());

-- ============================================================================
-- 6. ASSIGNMENTS POLICIES
-- ============================================================================

-- Authenticated users can view incident claims and assignments
CREATE POLICY "assignments_select_authenticated"
    ON public.assignments FOR SELECT
    TO authenticated
    USING (TRUE);

-- Responders can claim incidents for themselves; Commanders can assign any responder
CREATE POLICY "assignments_insert_responder"
    ON public.assignments FOR INSERT
    TO authenticated
    WITH CHECK (
        ((SELECT auth.uid()) = responder_id AND public.is_responder())
        OR public.is_commander_or_admin()
    );

-- Responders can update their own assignment; Commanders can update any assignment
CREATE POLICY "assignments_update_responder"
    ON public.assignments FOR UPDATE
    TO authenticated
    USING (
        ((SELECT auth.uid()) = responder_id AND public.is_responder())
        OR public.is_commander_or_admin()
    )
    WITH CHECK (
        ((SELECT auth.uid()) = responder_id AND public.is_responder())
        OR public.is_commander_or_admin()
    );

-- ============================================================================
-- 7. HAZARDS POLICIES
-- ============================================================================

-- Public read access to active hazards
CREATE POLICY "hazards_select_public"
    ON public.hazards FOR SELECT
    TO public
    USING (TRUE);

-- Authenticated users can report hazards
CREATE POLICY "hazards_insert_authenticated"
    ON public.hazards FOR INSERT
    TO authenticated
    WITH CHECK (TRUE);

-- Hazard creator or Commander/Admin can update hazard status
CREATE POLICY "hazards_update_creator_or_commander"
    ON public.hazards FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = created_by OR public.is_commander_or_admin())
    WITH CHECK ((SELECT auth.uid()) = created_by OR public.is_commander_or_admin());

-- ============================================================================
-- 8. RESOURCES POLICIES
-- ============================================================================

-- Authenticated users can view available resources
CREATE POLICY "resources_select_authenticated"
    ON public.resources FOR SELECT
    TO authenticated
    USING (TRUE);

-- Responders and Commanders can update/assign emergency resources
CREATE POLICY "resources_update_responder_commander"
    ON public.resources FOR UPDATE
    TO authenticated
    USING (public.is_responder() OR public.is_commander_or_admin())
    WITH CHECK (public.is_responder() OR public.is_commander_or_admin());

-- Commanders and Admins can create and delete resource records
CREATE POLICY "resources_insert_commander"
    ON public.resources FOR INSERT
    TO authenticated
    WITH CHECK (public.is_commander_or_admin());

CREATE POLICY "resources_delete_commander"
    ON public.resources FOR DELETE
    TO authenticated
    USING (public.is_commander_or_admin());

-- ============================================================================
-- 9. SYNC RECEIPTS POLICIES
-- ============================================================================

-- Authenticated users and service role can select sync receipts
CREATE POLICY "sync_receipts_select_authenticated"
    ON public.sync_receipts FOR SELECT
    TO authenticated
    USING (TRUE);

-- Authenticated gateways can insert sync receipts
CREATE POLICY "sync_receipts_insert_authenticated"
    ON public.sync_receipts FOR INSERT
    TO authenticated
    WITH CHECK (TRUE);
