import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { Server, Wifi, WifiOff, Battery, RefreshCw, CheckCircle2 } from 'lucide-react';

export const GatewayMonitor: React.FC = () => {
  const { gateways } = useMockDataStore();

  return (
    <div className="flex-1 bg-dark-950 p-6 overflow-y-auto space-y-6 select-none">
      {/* Header */}
      <div className="border-b border-dark-700 pb-4">
        <h2 className="text-base font-mono font-bold text-slate-100 flex items-center space-x-2">
          <Server className="w-5 h-5 text-status-gateway" />
          <span>OPPORTUNISTIC FIELD GATEWAY NODES MONITOR</span>
        </h2>
        <p className="text-xs font-mono text-slate-400 mt-0.5">
          Any connected Android or field terminal acts as an opportunistic sync gateway to upload DTN bundles to FastAPI & Supabase.
        </p>
      </div>

      {/* Gateway Cards Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {gateways.map((gtw) => (
          <div key={gtw.id} className="bg-dark-900 border border-dark-700 p-4 rounded-xl space-y-3 shadow-lg">
            <div className="flex items-center justify-between border-b border-dark-800 pb-2">
              <div className="flex items-center space-x-2">
                <Server className="w-4 h-4 text-status-gateway" />
                <span className="text-xs font-mono font-bold text-slate-100">{gtw.id}</span>
              </div>
              <span className={`px-2 py-0.5 rounded text-[10px] font-mono font-bold flex items-center space-x-1 ${
                gtw.isOnline 
                  ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30' 
                  : 'bg-slate-800 text-slate-400'
              }`}>
                {gtw.isOnline ? <Wifi className="w-3 h-3" /> : <WifiOff className="w-3 h-3" />}
                <span>{gtw.isOnline ? 'ONLINE GATEWAY' : 'OFFLINE (MESH ONLY)'}</span>
              </span>
            </div>

            <p className="text-xs font-mono font-semibold text-slate-200">{gtw.deviceName}</p>

            {/* Metrics */}
            <div className="grid grid-cols-2 gap-2 text-xs font-mono">
              <div className="bg-dark-950 p-2.5 rounded border border-dark-800">
                <span className="text-slate-500 text-[10px]">Synced Bundles:</span>
                <p className="text-brand-500 font-bold text-sm mt-0.5">{gtw.syncedBundles} pkts</p>
              </div>
              <div className="bg-dark-950 p-2.5 rounded border border-dark-800">
                <span className="text-slate-500 text-[10px]">Queued Bundles:</span>
                <p className="text-amber-400 font-bold text-sm mt-0.5">{gtw.queuedBundles} pkts</p>
              </div>
            </div>

            <div className="flex items-center justify-between text-[11px] font-mono text-slate-400 pt-1 border-t border-dark-800">
              <div className="flex items-center space-x-1">
                <Battery className={`w-3.5 h-3.5 ${gtw.batteryPct < 30 ? 'text-red-400' : 'text-emerald-400'}`} />
                <span>Battery: {gtw.batteryPct}%</span>
              </div>
              <span>Last Sync: {new Date(gtw.lastSyncAt).toLocaleTimeString()}</span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
