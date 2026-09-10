import { create } from 'zustand';
import { Incident, ResponderUnit, Hazard, GatewayNode, Severity, IncidentStatus, IncidentType } from '../types';
import { INITIAL_INCIDENTS, INITIAL_RESPONDERS, INITIAL_HAZARDS, INITIAL_GATEWAYS } from '../mock/seedData';

interface MockDataState {
  incidents: Incident[];
  responders: ResponderUnit[];
  hazards: Hazard[];
  gateways: GatewayNode[];
  isNetworkPartitioned: boolean;
  meshSyncRate: number; // Packets/min

  // Simulation Actions
  simulateNewSOS: (type?: IncidentType, severity?: Severity) => void;
  simulateGatewaySync: () => void;
  toggleNetworkPartition: () => void;
  
  // Commander Operations
  overridePriority: (incidentId: string, newSeverity: Severity, note: string) => void;
  dispatchResponder: (incidentId: string, responderId: string) => void;
  updateIncidentStatus: (incidentId: string, status: IncidentStatus) => void;
  resolveConflictClaim: (responderId: string, keepClaim: boolean) => void;
}

export const useMockDataStore = create<MockDataState>((set, get) => ({
  incidents: INITIAL_INCIDENTS,
  responders: INITIAL_RESPONDERS,
  hazards: INITIAL_HAZARDS,
  gateways: INITIAL_GATEWAYS,
  isNetworkPartitioned: false,
  meshSyncRate: 24,

  simulateNewSOS: (type = 'MEDICAL', severity = 'P0_CRITICAL') => {
    const randomLat = 19.0700 + (Math.random() - 0.5) * 0.03;
    const randomLng = 72.8700 + (Math.random() - 0.5) * 0.03;
    const newId = `INC-2026-${Math.floor(1000 + Math.random() * 9000)}`;

    const newIncident: Incident = {
      id: newId,
      originDeviceId: `DEV-${Math.random().toString(36).substring(2, 6).toUpperCase()}-${Math.random().toString(36).substring(2, 6).toUpperCase()}`,
      originSequence: 1,
      incidentType: type,
      severity,
      originalSeverity: severity,
      commanderOverridden: false,
      status: 'CREATED',
      location: {
        lat: randomLat,
        lng: randomLng,
        accuracyMetres: 6.0,
        landmarkText: `Simulated Field Emergency near Sector ${Math.floor(Math.random() * 12 + 1)}`,
      },
      victimCount: Math.floor(Math.random() * 4) + 1,
      victimConditionTags: ['Immediate Assistance Required', 'Mesh Relayed SOS'],
      description: 'Emergency SOS packet committed to Room DB via 2-step trigger. Relayed across 2 BLE mesh hops.',
      createdAt: new Date().toISOString(),
      lastUpdatedAt: new Date().toISOString(),
      hops: [
        { hopNumber: 1, deviceId: 'ORIGIN-NODE', timestamp: new Date().toISOString(), transportType: 'BLE', signalRssi: -58 },
        { hopNumber: 2, deviceId: 'GTW-KURLA-01', timestamp: new Date().toISOString(), transportType: 'GATEWAY_CELLULAR', signalRssi: -50 },
      ],
      deliveryAckStatus: 'SERVER_ACK',
    };

    set((state) => ({
      incidents: [newIncident, ...state.incidents],
      meshSyncRate: state.meshSyncRate + 2,
    }));
  },

  simulateGatewaySync: () => {
    set((state) => {
      const updatedGateways = state.gateways.map((gtw) => ({
        ...gtw,
        syncedBundles: gtw.syncedBundles + Math.floor(Math.random() * 3 + 1),
        queuedBundles: Math.max(0, gtw.queuedBundles - 1),
        lastSyncAt: new Date().toISOString(),
      }));

      const updatedIncidents = state.incidents.map((inc) => {
        if (inc.deliveryAckStatus === 'FORWARDING') {
          return { ...inc, deliveryAckStatus: 'SERVER_ACK' as const };
        }
        return inc;
      });

      return {
        gateways: updatedGateways,
        incidents: updatedIncidents,
        meshSyncRate: state.meshSyncRate + 8,
      };
    });
  },

  toggleNetworkPartition: () => {
    set((state) => ({ isNetworkPartitioned: !state.isNetworkPartitioned }));
  },

  overridePriority: (incidentId, newSeverity, note) => {
    set((state) => ({
      incidents: state.incidents.map((inc) => {
        if (inc.id === incidentId) {
          return {
            ...inc,
            severity: newSeverity,
            commanderOverridden: true,
            overrideNote: note,
            lastUpdatedAt: new Date().toISOString(),
          };
        }
        return inc;
      }),
    }));
  },

  dispatchResponder: (incidentId, responderId) => {
    set((state) => {
      const responder = state.responders.find((r) => r.id === responderId);
      if (!responder) return state;

      const updatedResponders = state.responders.map((r) => {
        if (r.id === responderId) {
          return {
            ...r,
            status: 'EN_ROUTE' as const,
            currentIncidentId: incidentId,
            lastHeartbeat: new Date().toISOString(),
          };
        }
        return r;
      });

      const updatedIncidents = state.incidents.map((inc) => {
        if (inc.id === incidentId) {
          return {
            ...inc,
            status: 'ASSIGNED' as const,
            assignedResponderId: responderId,
            assignedResponderName: responder.name,
            lastUpdatedAt: new Date().toISOString(),
          };
        }
        return inc;
      });

      return {
        responders: updatedResponders,
        incidents: updatedIncidents,
      };
    });
  },

  updateIncidentStatus: (incidentId, status) => {
    set((state) => ({
      incidents: state.incidents.map((inc) => {
        if (inc.id === incidentId) {
          return { ...inc, status, lastUpdatedAt: new Date().toISOString() };
        }
        return inc;
      }),
    }));
  },

  resolveConflictClaim: (responderId, keepClaim) => {
    set((state) => ({
      responders: state.responders.map((r) => {
        if (r.id === responderId) {
          return {
            ...r,
            hasConflictClaim: false,
            conflictNotes: keepClaim ? 'Conflict resolved by Commander. Claim confirmed.' : 'Conflict resolved. Claim dismissed.',
          };
        }
        return r;
      }),
    }));
  },
}));
