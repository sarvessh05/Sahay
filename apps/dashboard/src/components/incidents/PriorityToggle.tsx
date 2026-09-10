import React, { useState } from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { Severity, Incident } from '../../types';
import { ShieldAlert, AlertTriangle, Check, X } from 'lucide-react';

interface PriorityToggleProps {
  incident: Incident;
  onClose: () => void;
}

export const PriorityToggle: React.FC<PriorityToggleProps> = ({ incident, onClose }) => {
  const { overridePriority } = useMockDataStore();
  const [selectedSeverity, setSelectedSeverity] = useState<Severity>(incident.severity);
  const [note, setNote] = useState<string>(incident.overrideNote || '');
  const [error, setError] = useState<string>('');

  const handleSave = () => {
    if (!note.trim()) {
      setError('Commander audit log note is required for priority override.');
      return;
    }
    overridePriority(incident.id, selectedSeverity, note);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-md flex items-center justify-center p-4">
      <div className="bg-dark-900 border border-dark-700 w-full max-w-md rounded-xl p-5 shadow-2xl space-y-4">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-dark-700 pb-3">
          <div className="flex items-center space-x-2 text-priority-p0">
            <ShieldAlert className="w-5 h-5" />
            <h3 className="text-sm font-mono font-bold text-slate-100">Commander Priority Override</h3>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-200">
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Incident Summary Info */}
        <div className="bg-dark-950 p-3 rounded-lg border border-dark-700 text-xs font-mono space-y-1">
          <div className="flex justify-between">
            <span className="text-slate-400">Incident ID:</span>
            <span className="text-brand-500 font-bold">{incident.id}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-400">Current Severity:</span>
            <span className="text-priority-p0 font-bold">{incident.severity}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-400">Victim Count:</span>
            <span className="text-slate-200 font-bold">{incident.victimCount} People</span>
          </div>
        </div>

        {/* Severity Selector */}
        <div className="space-y-2">
          <label className="text-xs font-mono font-bold text-slate-300">Target Priority Level</label>
          <div className="grid grid-cols-2 gap-2">
            {(['P0_CRITICAL', 'P1_HIGH', 'P2_MEDIUM', 'P3_LOW'] as const).map((sev) => {
              const isActive = selectedSeverity === sev;
              const color = sev === 'P0_CRITICAL' 
                ? 'border-red-500 text-red-400' 
                : sev === 'P1_HIGH' 
                  ? 'border-amber-500 text-amber-400' 
                  : 'border-blue-500 text-blue-400';
              return (
                <button
                  key={sev}
                  onClick={() => setSelectedSeverity(sev)}
                  className={`p-2.5 rounded-lg border text-xs font-mono font-bold flex items-center justify-between transition-all ${
                    isActive 
                      ? `${color} bg-dark-800 shadow-md` 
                      : 'border-dark-700 text-slate-400 bg-dark-950 hover:bg-dark-850'
                  }`}
                >
                  <span>{sev.replace('_', ' ')}</span>
                  {isActive && <Check className="w-4 h-4" />}
                </button>
              );
            })}
          </div>
        </div>

        {/* Override Reason Audit Input */}
        <div className="space-y-1">
          <label className="text-xs font-mono font-bold text-slate-300">Commander Audit Note *</label>
          <textarea
            rows={3}
            placeholder="Document operational reason for override (e.g. rising flood surge near power transformer)..."
            value={note}
            onChange={(e) => {
              setNote(e.target.value);
              setError('');
            }}
            className="w-full bg-dark-950 border border-dark-700 focus:border-brand-500/50 rounded-lg p-2.5 text-xs font-mono text-slate-200 placeholder-slate-500 outline-none"
          />
          {error && <p className="text-[11px] font-mono text-red-400">{error}</p>}
        </div>

        {/* Action Buttons */}
        <div className="flex items-center space-x-2 pt-2 border-t border-dark-700">
          <button
            onClick={onClose}
            className="flex-1 bg-dark-800 hover:bg-dark-700 text-slate-300 py-2 rounded-lg text-xs font-mono transition-all"
          >
            Cancel
          </button>
          <button
            onClick={handleSave}
            className="flex-1 bg-brand-500 hover:bg-brand-600 text-dark-950 font-bold py-2 rounded-lg text-xs font-mono transition-all"
          >
            Confirm Override
          </button>
        </div>
      </div>
    </div>
  );
};
