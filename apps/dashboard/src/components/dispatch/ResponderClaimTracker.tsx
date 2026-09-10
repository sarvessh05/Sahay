import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { AlertTriangle, CheckCircle, ShieldAlert, Battery, Clock, Users } from 'lucide-react';

export const ResponderClaimTracker: React.FC = () => {
  const { responders, resolveConflictClaim } = useMockDataStore();

  const conflictResponders = responders.filter(r => r.hasConflictClaim);

  if (conflictResponders.length === 0) return null;

  return (
    <div className="bg-amber-950/30 border border-amber-500/40 p-4 rounded-xl space-y-3 mb-4 select-none">
      <div className="flex items-center space-x-2 text-amber-400">
        <AlertTriangle className="w-5 h-5 animate-bounce" />
        <h3 className="text-xs font-mono font-bold uppercase tracking-wider">
          Anti-Collision Alert: Duplicate Offline Responder Claims Detected
        </h3>
      </div>

      <div className="space-y-2">
        {conflictResponders.map((resp) => (
          <div key={resp.id} className="bg-dark-900 border border-amber-500/30 p-3 rounded-lg flex items-center justify-between text-xs font-mono">
            <div className="space-y-1">
              <div className="flex items-center space-x-2">
                <span className="font-bold text-slate-100">{resp.callSign} ({resp.name})</span>
                <span className="bg-amber-500/20 text-amber-300 text-[10px] px-2 py-0.5 rounded">
                  Double Claim Risk
                </span>
              </div>
              <p className="text-[11px] text-slate-400">{resp.conflictNotes}</p>
            </div>

            <div className="flex items-center space-x-2">
              <button
                onClick={() => resolveConflictClaim(resp.id, true)}
                className="bg-emerald-500/20 text-emerald-400 border border-emerald-500/40 hover:bg-emerald-500/30 px-3 py-1.5 rounded text-xs font-bold transition-all"
              >
                Confirm Claim
              </button>
              <button
                onClick={() => resolveConflictClaim(resp.id, false)}
                className="bg-dark-800 text-slate-400 hover:text-slate-200 border border-dark-700 px-3 py-1.5 rounded text-xs transition-all"
              >
                Dismiss
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
