import React from 'react';
import { useDashboardStore } from '../../stores/useDashboardStore';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { 
  Map, 
  ListFilter, 
  Radio, 
  Boxes, 
  Wifi, 
  Layers, 
  CheckSquare, 
  Square,
  AlertOctagon,
  Users,
  ShieldAlert,
  Server
} from 'lucide-react';
import { Severity } from '../../types';

export const Sidebar: React.FC = () => {
  const { 
    activeTab, 
    setActiveTab,
    severityFilter,
    setSeverityFilter,
    showClusters,
    showResponders,
    showHazards,
    showGateways,
    toggleLayer
  } = useDashboardStore();

  const { incidents, responders, hazards, gateways } = useMockDataStore();

  const p0Count = incidents.filter(i => i.severity === 'P0_CRITICAL').length;
  const p1Count = incidents.filter(i => i.severity === 'P1_HIGH').length;

  const navItems = [
    { id: 'MAP', label: 'GIS Disaster Map', icon: Map, badge: null },
    { id: 'INCIDENTS', label: 'Incident Queue', icon: ListFilter, badge: incidents.length },
    { id: 'DISPATCH', label: 'Responder Dispatch', icon: Users, badge: responders.length },
    { id: 'RESOURCES', label: 'Resource Matrix', icon: Boxes, badge: null },
    { id: 'GATEWAYS', label: 'Mesh Gateways', icon: Server, badge: gateways.length },
  ] as const;

  const severities: { label: string; value: Severity | 'ALL'; color: string }[] = [
    { label: 'ALL SEVERITIES', value: 'ALL', color: 'text-slate-300' },
    { label: 'P0 CRITICAL', value: 'P0_CRITICAL', color: 'text-priority-p0' },
    { label: 'P1 HIGH', value: 'P1_HIGH', color: 'text-priority-p1' },
    { label: 'P2 MEDIUM', value: 'P2_MEDIUM', color: 'text-priority-p2' },
    { label: 'P3 LOW', value: 'P3_LOW', color: 'text-priority-p3' },
  ];

  return (
    <aside className="w-64 bg-dark-900 border-r border-dark-700 flex flex-col shrink-0 z-20 select-none">
      {/* Navigation Links */}
      <div className="p-3 space-y-1">
        <p className="px-3 text-[10px] font-mono font-semibold uppercase tracking-wider text-slate-500 mb-2">
          Operations Navigation
        </p>
        {navItems.map((item) => {
          const Icon = item.icon;
          const isActive = activeTab === item.id;
          return (
            <button
              key={item.id}
              onClick={() => setActiveTab(item.id)}
              className={`w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-xs font-mono font-medium transition-all ${
                isActive
                  ? 'bg-brand-500/15 text-brand-500 border border-brand-500/30 shadow-md shadow-brand-500/5'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-dark-800 border border-transparent'
              }`}
            >
              <div className="flex items-center space-x-2.5">
                <Icon className={`w-4 h-4 ${isActive ? 'text-brand-500' : 'text-slate-400'}`} />
                <span>{item.label}</span>
              </div>
              {item.badge !== null && (
                <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                  isActive ? 'bg-brand-500 text-dark-950' : 'bg-dark-800 text-slate-400'
                }`}>
                  {item.badge}
                </span>
              )}
            </button>
          );
        })}
      </div>

      <hr className="border-dark-700 my-2 mx-3" />

      {/* Severity Filter Controls */}
      <div className="p-3 space-y-1">
        <p className="px-3 text-[10px] font-mono font-semibold uppercase tracking-wider text-slate-500 mb-2 flex items-center justify-between">
          <span>Priority Filter</span>
          <span className="text-priority-p0 text-[9px] font-bold">{p0Count} P0</span>
        </p>
        {severities.map((sev) => (
          <button
            key={sev.value}
            onClick={() => setSeverityFilter(sev.value)}
            className={`w-full flex items-center justify-between px-3 py-1.5 rounded-md text-xs font-mono transition-all ${
              severityFilter === sev.value
                ? 'bg-dark-800 text-slate-100 border border-dark-600 font-bold'
                : 'text-slate-400 hover:text-slate-200 hover:bg-dark-800/50'
            }`}
          >
            <span className={sev.color}>{sev.label}</span>
            {severityFilter === sev.value && <span className="w-1.5 h-1.5 rounded-full bg-brand-500" />}
          </button>
        ))}
      </div>

      <hr className="border-dark-700 my-2 mx-3" />

      {/* GIS Layer Controls */}
      <div className="p-3 space-y-1">
        <p className="px-3 text-[10px] font-mono font-semibold uppercase tracking-wider text-slate-500 mb-2 flex items-center space-x-1.5">
          <Layers className="w-3.5 h-3.5" />
          <span>GIS Map Layers</span>
        </p>

        <button
          onClick={() => toggleLayer('showClusters')}
          className="w-full flex items-center justify-between px-3 py-1.5 rounded text-xs font-mono text-slate-300 hover:bg-dark-800"
        >
          <div className="flex items-center space-x-2">
            <span className="w-2 h-2 rounded-full bg-priority-p0" />
            <span>Spatial Clusters (~100m)</span>
          </div>
          {showClusters ? <CheckSquare className="w-4 h-4 text-brand-500" /> : <Square className="w-4 h-4 text-slate-600" />}
        </button>

        <button
          onClick={() => toggleLayer('showResponders')}
          className="w-full flex items-center justify-between px-3 py-1.5 rounded text-xs font-mono text-slate-300 hover:bg-dark-800"
        >
          <div className="flex items-center space-x-2">
            <span className="w-2 h-2 rounded-full bg-status-responder" />
            <span>Active Responders</span>
          </div>
          {showResponders ? <CheckSquare className="w-4 h-4 text-brand-500" /> : <Square className="w-4 h-4 text-slate-600" />}
        </button>

        <button
          onClick={() => toggleLayer('showHazards')}
          className="w-full flex items-center justify-between px-3 py-1.5 rounded text-xs font-mono text-slate-300 hover:bg-dark-800"
        >
          <div className="flex items-center space-x-2">
            <span className="w-2 h-2 rounded-full bg-status-hazard" />
            <span>Reported Hazards</span>
          </div>
          {showHazards ? <CheckSquare className="w-4 h-4 text-brand-500" /> : <Square className="w-4 h-4 text-slate-600" />}
        </button>

        <button
          onClick={() => toggleLayer('showGateways')}
          className="w-full flex items-center justify-between px-3 py-1.5 rounded text-xs font-mono text-slate-300 hover:bg-dark-800"
        >
          <div className="flex items-center space-x-2">
            <span className="w-2 h-2 rounded-full bg-status-gateway" />
            <span>Opportunistic Gateways</span>
          </div>
          {showGateways ? <CheckSquare className="w-4 h-4 text-brand-500" /> : <Square className="w-4 h-4 text-slate-600" />}
        </button>
      </div>

      {/* Footer Info */}
      <div className="mt-auto p-3 border-t border-dark-700 bg-dark-950/60">
        <div className="flex items-center justify-between text-[11px] font-mono text-slate-400">
          <span>DTN Mesh Transport</span>
          <span className="text-brand-500 font-bold">BLE + Wi-Fi</span>
        </div>
        <p className="text-[10px] text-slate-500 font-mono mt-0.5">PostGIS Spatial Clustering Active</p>
      </div>
    </aside>
  );
};
