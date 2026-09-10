export type Severity = 'P0_CRITICAL' | 'P1_HIGH' | 'P2_MEDIUM' | 'P3_LOW';

export type IncidentStatus = 
  | 'CREATED' 
  | 'TRIAGED' 
  | 'ASSIGNED' 
  | 'EN_ROUTE' 
  | 'ON_SCENE' 
  | 'RESOLVED' 
  | 'CANCELLED' 
  | 'EXPIRED';

export type IncidentType = 
  | 'MEDICAL' 
  | 'FIRE' 
  | 'FLOOD' 
  | 'ACCIDENT' 
  | 'STRUCTURAL_COLLAPSE' 
  | 'EARTHQUAKE' 
  | 'OTHER';

export interface DTNHop {
  hopNumber: number;
  deviceId: string;
  timestamp: string;
  transportType: 'BLE' | 'WIFI_DIRECT' | 'GATEWAY_CELLULAR';
  signalRssi?: number;
}

export interface Incident {
  id: string;
  originDeviceId: string;
  originSequence: number;
  incidentType: IncidentType;
  severity: Severity;
  originalSeverity: Severity;
  commanderOverridden: boolean;
  overrideNote?: string;
  status: IncidentStatus;
  location: {
    lat: number;
    lng: number;
    accuracyMetres: number;
    landmarkText?: string;
  };
  victimCount: number;
  victimConditionTags: string[];
  description?: string;
  createdAt: string;
  lastUpdatedAt: string;
  hops: DTNHop[];
  deliveryAckStatus: 'LOCAL_COMMIT' | 'FORWARDING' | 'GATEWAY_RECEIVED' | 'SERVER_ACK';
  assignedResponderId?: string;
  assignedResponderName?: string;
  conflictClaimedBy?: string[];
}

export type ResponderStatus = 'AVAILABLE' | 'ASSIGNED' | 'EN_ROUTE' | 'ON_SCENE' | 'OFFLINE';

export type ResponderCapability = 
  | 'MEDICAL' 
  | 'TRAUMA' 
  | 'FIRE' 
  | 'SEARCH_AND_RESCUE' 
  | 'WATER_RESCUE' 
  | 'STRUCTURAL_RESCUE' 
  | 'HEAVY_TRANSPORT';

export interface ResponderUnit {
  id: string;
  name: string;
  callSign: string;
  status: ResponderStatus;
  capabilities: ResponderCapability[];
  location: {
    lat: number;
    lng: number;
  };
  currentIncidentId?: string;
  batteryLevel: number;
  lastHeartbeat: string;
  hasConflictClaim?: boolean;
  conflictNotes?: string;
}

export type HazardType = 'FLOOD_ZONE' | 'FIRE_FRONT' | 'BRIDGE_COLLAPSE' | 'POWER_OUTAGE' | 'ROAD_BLOCK';

export interface Hazard {
  id: string;
  type: HazardType;
  title: string;
  location: {
    lat: number;
    lng: number;
  };
  radiusMetres: number;
  reportedAt: string;
  severity: 'CRITICAL' | 'WARNING' | 'INFO';
}

export interface GatewayNode {
  id: string;
  deviceName: string;
  batteryPct: number;
  isOnline: boolean;
  queuedBundles: number;
  syncedBundles: number;
  lastSyncAt: string;
  location: {
    lat: number;
    lng: number;
  };
}

export interface SystemStats {
  activeP0: number;
  activeP1: number;
  totalIncidents: number;
  activeResponders: number;
  activeGateways: number;
  meshSyncRate: number; // packets per min
  isNetworkPartitioned: boolean;
}
