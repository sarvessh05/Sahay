import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { ResponderClaimTracker } from './ResponderClaimTracker';
import { Users, Battery, Shield, Navigation, CheckCircle2 } from 'lucide-react';

export const DispatchPanel: React.FC = () => {
  const { responders } = useMockDataStore();

  return (
    <div className="flex-1 bg-dark-950 p-6 overflow-y-auto space-y-6 select-none">
      {/* Header Title */}
      <div className="flex items-center justify-between border-b border-dark-700 pb-4">
        <div>
          <h2 className="text-base font-mono font-bold text-slate-100 flex items-center space-x-2">
            <Users className="w-5 h-5 text-brand-500" />
            <span>FIELD RESPONDER DISPATCH & ANTI-COLLISION MONITOR</span>
          </h2>
          <p className="text-xs font-mono text-slate-400 mt-0.5">
            Real-time tracking of active responder units, capability tags, and signed offline claim intents.
          </p>
        </div>
        <div className="flex items-center space-x-3 text-xs font-mono">
          <span className="px-3 py-1 rounded bg-dark-850 border border-dark-700 text-slate-300">
            Total Units: <strong className="text-brand-500">{responders.length}</strong>
          </span>
        </div>
      </div>

      {/* Anti-Collision Claims Notification */}
      <ResponderClaimTracker />

      {/* Responders Table */}
      <div className="bg-dark-900 border border-dark-700 rounded-xl overflow-hidden shadow-xl">
        <table className="w-full text-left font-mono text-xs">
          <thead className="bg-dark-850 border-b border-dark-700 text-slate-400 uppercase text-[10px]">
            <tr>
              <th className="p-3.5">Unit CallSign / Name</th>
              <th className="p-3.5">Status</th>
              <th className="p-3.5">Capabilities</th>
              <th className="p-3.5">Assigned Incident</th>
              <th className="p-3.5">Battery</th>
              <th className="p-3.5">Last Heartbeat</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-dark-800 text-slate-200">
            {responders.map((resp) => (
              <tr key={resp.id} className="hover:bg-dark-850/60 transition-colors">
                <td className="p-3.5 font-bold">
                  <div className="flex items-center space-x-2">
                    <span className="text-brand-500">{resp.callSign}</span>
                    <span className="text-slate-400 text-[11px]">({resp.name})</span>
                  </div>
                </td>
                <td className="p-3.5">
                  <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                    resp.status === 'ON_SCENE'
                      ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                      : resp.status === 'EN_ROUTE'
                        ? 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
                        : 'bg-indigo-500/20 text-indigo-300 border border-indigo-500/30'
                  }`}>
                    {resp.status}
                  </span>
                </td>
                <td className="p-3.5">
                  <div className="flex flex-wrap gap-1">
                    {resp.capabilities.map((cap, idx) => (
                      <span key={idx} className="bg-dark-800 text-slate-400 text-[9px] px-1.5 py-0.5 rounded border border-dark-700">
                        {cap.replace('_', ' ')}
                      </span>
                    ))}
                  </div>
                </td>
                <td className="p-3.5">
                  {resp.currentIncidentId ? (
                    <span className="text-brand-500 font-bold">{resp.currentIncidentId}</span>
                  ) : (
                    <span className="text-slate-500">Unassigned</span>
                  )}
                </td>
                <td className="p-3.5">
                  <div className="flex items-center space-x-1">
                    <Battery className={`w-4 h-4 ${resp.batteryLevel < 30 ? 'text-red-400' : 'text-emerald-400'}`} />
                    <span className="font-bold">{resp.batteryLevel}%</span>
                  </div>
                </td>
                <td className="p-3.5 text-slate-400 text-[11px]">
                  {new Date(resp.lastHeartbeat).toLocaleTimeString()}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
