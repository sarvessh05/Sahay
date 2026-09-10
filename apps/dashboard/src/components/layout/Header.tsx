import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { 
  ShieldAlert, 
  Radio, 
  Activity, 
  Wifi, 
  WifiOff, 
  PlusCircle, 
  RefreshCw, 
  AlertTriangle,
  Users,
  Server
} from 'lucide-react';

export const Header: React.FC = () => {
  const { 
    incidents, 
    responders, 
    gateways, 
    isNetworkPartitioned, 
    meshSyncRate,
    simulateNewSOS,
    simulateGatewaySync,
    toggleNetworkPartition
  } = useMockDataStore();

  const activeP0Count = incidents.filter(i => i.severity === 'P0_CRITICAL' && i.status !== 'RESOLVED' && i.status !== 'CANCELLED').length;
  const activeP1Count = incidents.filter(i => i.severity === 'P1_HIGH' && i.status !== 'RESOLVED' && i.status !== 'CANCELLED').length;
  const deployedRespondersCount = responders.filter(r => r.status === 'EN_ROUTE' || r.status === 'ON_SCENE').length;
  const onlineGatewaysCount = gateways.filter(g => g.isOnline).length;

  return (
    <header className="h-16 bg-dark-900 border-b border-dark-700 px-4 flex items-center justify-between z-30 shrink-0 select-none">
      {/* Brand & System Title */}
      <div className="flex items-center space-x-3">
        <div className="w-9 h-9 rounded-lg bg-brand-500/10 border border-brand-500/30 flex items-center justify-center text-brand-500 shadow-lg shadow-brand-500/10">
          <ShieldAlert className="w-5 h-5 animate-pulse" />
        </div>
        <div>
          <div className="flex items-center space-x-2">
            <span className="font-mono font-bold tracking-wider text-slate-100 text-lg">SAHAY</span>
            <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-brand-500/20 text-brand-500 border border-brand-500/30">
              TACTICAL V2.0
            </span>
          </div>
          <p className="text-[11px] text-slate-400 font-mono">Emergency Command & Response Coordination Center</p>
        </div>
      </div>

      {/* Real-time System Metrics */}
      <div className="hidden md:flex items-center space-x-6">
        {/* P0 / P1 Stats */}
        <div className="flex items-center space-x-2 bg-dark-850 px-3 py-1.5 rounded-lg border border-dark-700">
          <div className="w-2.5 h-2.5 rounded-full bg-priority-p0 animate-ping" />
          <div className="text-xs font-mono">
            <span className="text-priority-p0 font-bold">{activeP0Count}</span>
            <span className="text-slate-400 ml-1">P0 Critical</span>
          </div>
          <span className="text-dark-700">|</span>
          <div className="text-xs font-mono">
            <span className="text-priority-p1 font-bold">{activeP1Count}</span>
            <span className="text-slate-400 ml-1">P1 High</span>
          </div>
        </div>

        {/* Deployed Responders */}
        <div className="flex items-center space-x-2 bg-dark-850 px-3 py-1.5 rounded-lg border border-dark-700">
          <Users className="w-4 h-4 text-status-responder" />
          <div className="text-xs font-mono">
            <span className="text-slate-100 font-bold">{deployedRespondersCount}</span>
            <span className="text-slate-400 ml-1">Units Deployed</span>
          </div>
        </div>

        {/* Active Mesh Gateways */}
        <div className="flex items-center space-x-2 bg-dark-850 px-3 py-1.5 rounded-lg border border-dark-700">
          <Server className="w-4 h-4 text-status-gateway" />
          <div className="text-xs font-mono">
            <span className="text-status-gateway font-bold">{onlineGatewaysCount}</span>
            <span className="text-slate-400 ml-1">Active Gateways</span>
          </div>
        </div>

        {/* Mesh Sync Traffic Rate */}
        <div className="flex items-center space-x-2 bg-dark-850 px-3 py-1.5 rounded-lg border border-dark-700">
          <Activity className="w-4 h-4 text-brand-500" />
          <div className="text-xs font-mono">
            <span className="text-brand-500 font-bold">{meshSyncRate}</span>
            <span className="text-slate-400 ml-1">pkts/min</span>
          </div>
        </div>

        {/* Network Partition Alert Status */}
        <div className={`flex items-center space-x-2 px-3 py-1.5 rounded-lg border font-mono text-xs ${
          isNetworkPartitioned 
            ? 'bg-amber-500/10 text-amber-400 border-amber-500/30 animate-pulse' 
            : 'bg-emerald-500/10 text-emerald-400 border-emerald-500/30'
        }`}>
          {isNetworkPartitioned ? <WifiOff className="w-4 h-4" /> : <Wifi className="w-4 h-4" />}
          <span>{isNetworkPartitioned ? 'PARTITIONED MESH' : 'GATEWAY CONNECTED'}</span>
        </div>
      </div>

      {/* Interactive Scenario Controls */}
      <div className="flex items-center space-x-2">
        <button
          onClick={() => simulateNewSOS('STRUCTURAL_COLLAPSE', 'P0_CRITICAL')}
          className="flex items-center space-x-1.5 bg-priority-p0 hover:bg-red-600 text-white px-3 py-1.5 rounded-lg text-xs font-mono font-medium shadow-md shadow-priority-p0/20 transition-all"
          title="Inject a new emergency SOS into the mesh map"
        >
          <PlusCircle className="w-3.5 h-3.5" />
          <span>+ Simulate SOS</span>
        </button>

        <button
          onClick={simulateGatewaySync}
          className="flex items-center space-x-1.5 bg-dark-800 hover:bg-dark-700 text-brand-500 border border-brand-500/30 px-3 py-1.5 rounded-lg text-xs font-mono transition-all"
          title="Simulate opportunistic gateway upload & server delivery ACK propagation"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Gateway Sync</span>
        </button>

        <button
          onClick={toggleNetworkPartition}
          className={`p-1.5 rounded-lg border text-xs font-mono transition-all ${
            isNetworkPartitioned 
              ? 'bg-amber-500 text-black border-amber-400' 
              : 'bg-dark-800 text-slate-300 border-dark-700 hover:bg-dark-700'
          }`}
          title="Toggle simulated network blackout / partition"
        >
          <AlertTriangle className="w-4 h-4" />
        </button>
      </div>
    </header>
  );
};
