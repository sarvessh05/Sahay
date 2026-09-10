import { create } from 'zustand';
import { Severity, IncidentStatus } from '../types';

interface DashboardState {
  selectedIncidentId: string | null;
  selectedResponderId: string | null;
  selectedHazardId: string | null;
  
  // Filters
  severityFilter: Severity | 'ALL';
  statusFilter: IncidentStatus | 'ALL';
  searchQuery: string;
  
  // Layer Toggles
  showClusters: boolean;
  showResponders: boolean;
  showHazards: boolean;
  showGateways: boolean;
  
  // Active Navigation Tab
  activeTab: 'MAP' | 'INCIDENTS' | 'DISPATCH' | 'RESOURCES' | 'GATEWAYS';
  
  // Actions
  setSelectedIncidentId: (id: string | null) => void;
  setSelectedResponderId: (id: string | null) => void;
  setSelectedHazardId: (id: string | null) => void;
  setSeverityFilter: (severity: Severity | 'ALL') => void;
  setStatusFilter: (status: IncidentStatus | 'ALL') => void;
  setSearchQuery: (query: string) => void;
  toggleLayer: (layer: 'showClusters' | 'showResponders' | 'showHazards' | 'showGateways') => void;
  setActiveTab: (tab: 'MAP' | 'INCIDENTS' | 'DISPATCH' | 'RESOURCES' | 'GATEWAYS') => void;
}

export const useDashboardStore = create<DashboardState>((set) => ({
  selectedIncidentId: null,
  selectedResponderId: null,
  selectedHazardId: null,
  
  severityFilter: 'ALL',
  statusFilter: 'ALL',
  searchQuery: '',
  
  showClusters: true,
  showResponders: true,
  showHazards: true,
  showGateways: true,
  
  activeTab: 'MAP',
  
  setSelectedIncidentId: (id) => set({ selectedIncidentId: id }),
  setSelectedResponderId: (id) => set({ selectedResponderId: id }),
  setSelectedHazardId: (id) => set({ selectedHazardId: id }),
  
  setSeverityFilter: (severityFilter) => set({ severityFilter }),
  setStatusFilter: (statusFilter) => set({ statusFilter }),
  setSearchQuery: (searchQuery) => set({ searchQuery }),
  
  toggleLayer: (layer) => set((state) => ({ [layer]: !state[layer] })),
  setActiveTab: (activeTab) => set({ activeTab }),
}));
