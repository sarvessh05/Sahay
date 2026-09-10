import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { Boxes, Shield, Activity, AlertCircle } from 'lucide-react';
import { ResponderCapability } from '../../types';

export const ResourceAllocationPanel: React.FC = () => {
  const { responders, incidents } = useMockDataStore();

  const capabilitiesList: { type: ResponderCapability; label: string; icon: string }[] = [
    { type: 'MEDICAL', label: 'Medical & Trauma Care', icon: '🚑' },
    { type: 'SEARCH_AND_RESCUE', label: 'Search & Rescue (SAR)', icon: '🐕' },
    { type: 'WATER_RESCUE', label: 'Flood & Boat Rescue', icon: '🚤' },
    { type: 'STRUCTURAL_RESCUE', label: 'Structural Collapse Rescue', icon: '🏗️' },
    { type: 'FIRE', label: 'Fire Suppression', icon: '🚒' },
    { type: 'HEAVY_TRANSPORT', label: 'Heavy Equipment & Cranes', icon: '🚜' },
  ];

  return (
    <div className="flex-1 bg-dark-950 p-6 overflow-y-auto space-y-6 select-none">
      {/* Header */}
      <div className="border-b border-dark-700 pb-4">
        <h2 className="text-base font-mono font-bold text-slate-100 flex items-center space-x-2">
          <Boxes className="w-5 h-5 text-brand-500" />
          <span>RESOURCE CAPABILITY ALLOCATION MATRIX</span>
        </h2>
        <p className="text-xs font-mono text-slate-400 mt-0.5">
          Matching specialized responder capabilities against active emergency incident demands.
        </p>
      </div>

      {/* Capability Cards Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {capabilitiesList.map((cap) => {
          const matchingUnits = responders.filter(r => r.capabilities.includes(cap.type));
          const availableUnits = matchingUnits.filter(r => r.status === 'AVAILABLE');
          const deployedUnits = matchingUnits.filter(r => r.status !== 'AVAILABLE');

          return (
            <div key={cap.type} className="bg-dark-900 border border-dark-700 p-4 rounded-xl space-y-3 shadow-lg">
              <div className="flex items-center justify-between border-b border-dark-800 pb-2">
                <div className="flex items-center space-x-2">
                  <span className="text-xl">{cap.icon}</span>
                  <span className="text-xs font-mono font-bold text-slate-100">{cap.label}</span>
                </div>
                <span className="text-[11px] font-mono px-2 py-0.5 rounded bg-brand-500/20 text-brand-500 font-bold">
                  {matchingUnits.length} Units
                </span>
              </div>

              {/* Counts Breakdown */}
              <div className="grid grid-cols-2 gap-2 text-xs font-mono">
                <div className="bg-dark-950 p-2.5 rounded border border-dark-800">
                  <span className="text-slate-400 text-[10px]">Ready / Available:</span>
                  <p className="text-emerald-400 font-bold text-sm mt-0.5">{availableUnits.length}</p>
                </div>
                <div className="bg-dark-950 p-2.5 rounded border border-dark-800">
                  <span className="text-slate-400 text-[10px]">Currently Deployed:</span>
                  <p className="text-amber-400 font-bold text-sm mt-0.5">{deployedUnits.length}</p>
                </div>
              </div>

              {/* Units List */}
              <div className="space-y-1 text-[11px] font-mono">
                <p className="text-slate-500 text-[10px]">Registered Squads:</p>
                {matchingUnits.map(u => (
                  <div key={u.id} className="flex justify-between items-center bg-dark-950/60 p-1.5 rounded">
                    <span className="text-slate-300 font-medium">{u.callSign}</span>
                    <span className={`text-[9px] px-1.5 py-0.5 rounded ${
                      u.status === 'AVAILABLE' ? 'text-emerald-400 bg-emerald-500/10' : 'text-amber-300 bg-amber-500/10'
                    }`}>
                      {u.status}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};
