import React, { useState } from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { useDashboardStore } from '../../stores/useDashboardStore';
import { PriorityToggle } from './PriorityToggle';
import { 
  X, 
  MapPin, 
  Users, 
  Clock, 
  ShieldAlert, 
  Radio, 
  CheckCircle2, 
  Server, 
  Send, 
  UserCheck,
  AlertTriangle
} from 'lucide-react';

export const IncidentDetailModal: React.FC = () => {
  const { selectedIncidentId, setSelectedIncidentId } = useDashboardStore();
  const { incidents, responders, dispatchResponder } = useMockDataStore();
  const [showOverrideModal, setShowOverrideModal] = useState(false);
  const [selectedResponderToAssign, setSelectedResponderToAssign] = useState<string>('');

  if (!selectedIncidentId) return null;

  const incident = incidents.find((i) => i.id === selectedIncidentId);
  if (!incident) return null;

  const availableResponders = responders.filter(r => r.status === 'AVAILABLE');

  const handleDispatch = () => {
    if (!selectedResponderToAssign) return;
    dispatchResponder(incident.id, selectedResponderToAssign);
    setSelectedResponderToAssign('');
  };

  return (
    <div className="fixed inset-0 z-40 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
      {/* Modal Card Container */}
      <div className="bg-dark-900 border border-dark-700 w-full max-w-3xl rounded-xl shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
        {/* Header Bar */}
        <div className="bg-dark-850 p-4 border-b border-dark-700 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <span className={`px-2.5 py-1 rounded text-xs font-mono font-bold ${
              incident.severity === 'P0_CRITICAL' 
                ? 'bg-priority-p0 text-white animate-pulse' 
                : 'bg-priority-p1 text-black'
            }`}>
              {incident.severity}
            </span>
            <div>
              <div className="flex items-center space-x-2">
                <h2 className="text-base font-mono font-bold text-slate-100">{incident.id}</h2>
                <span className="text-xs font-mono px-2 py-0.5 rounded bg-dark-700 text-slate-300">
                  {incident.incidentType}
                </span>
              </div>
              <p className="text-xs font-mono text-slate-400">
                Origin Device ID: <span className="text-brand-500">{incident.originDeviceId}</span> (Seq #{incident.originSequence})
              </p>
            </div>
          </div>

          <div className="flex items-center space-x-2">
            <button
              onClick={() => setShowOverrideModal(true)}
              className="bg-purple-500/20 text-purple-300 border border-purple-500/40 hover:bg-purple-500/30 px-3 py-1.5 rounded-lg text-xs font-mono transition-all flex items-center space-x-1.5"
            >
              <ShieldAlert className="w-3.5 h-3.5" />
              <span>Override Priority</span>
            </button>
            <button
              onClick={() => setSelectedIncidentId(null)}
              className="p-1.5 text-slate-400 hover:text-slate-100 hover:bg-dark-800 rounded-lg"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Modal Scrollable Body */}
        <div className="flex-1 overflow-y-auto p-5 space-y-5">
          {/* Commander Override Audit Banner if present */}
          {incident.commanderOverridden && (
            <div className="bg-purple-950/40 border border-purple-500/40 p-3 rounded-lg flex items-start space-x-3 text-xs font-mono text-purple-200">
              <ShieldAlert className="w-4 h-4 text-purple-400 shrink-0 mt-0.5" />
              <div>
                <span className="font-bold text-purple-300">Commander Priority Override Active:</span>
                <p className="mt-0.5">{incident.overrideNote}</p>
              </div>
            </div>
          )}

          {/* Victim Triage Breakdown */}
          <div className="bg-dark-950 p-4 rounded-lg border border-dark-700 space-y-3">
            <div className="flex items-center justify-between border-b border-dark-800 pb-2">
              <span className="text-xs font-mono font-bold text-slate-300">VICTIM TRIAGE QUESTIONNAIRE</span>
              <div className="flex items-center space-x-1.5 text-brand-500 text-xs font-mono font-bold">
                <Users className="w-4 h-4" />
                <span>{incident.victimCount} Victims Reported</span>
              </div>
            </div>

            {/* Condition Chips */}
            <div>
              <p className="text-[11px] font-mono text-slate-400 mb-1.5">Triage Condition Badges:</p>
              <div className="flex flex-wrap gap-1.5">
                {incident.victimConditionTags.map((tag, idx) => (
                  <span key={idx} className="bg-priority-p0/15 border border-priority-p0/30 text-priority-p0 text-xs font-mono px-2.5 py-1 rounded-full">
                    ⚠️ {tag}
                  </span>
                ))}
              </div>
            </div>

            {/* Location & Landmark */}
            <div className="space-y-1 pt-1">
              <p className="text-[11px] font-mono text-slate-400">Target Location & Landmark Context:</p>
              <div className="flex items-center space-x-2 text-xs font-mono text-slate-200 bg-dark-900 p-2.5 rounded border border-dark-800">
                <MapPin className="w-4 h-4 text-brand-500 shrink-0" />
                <span>{incident.location.landmarkText || 'No landmark text provided'}</span>
              </div>
              <p className="text-[10px] font-mono text-slate-500">
                PostGIS Coordinates: {incident.location.lat.toFixed(4)}°N, {incident.location.lng.toFixed(4)}°E (±{incident.location.accuracyMetres}m accuracy)
              </p>
            </div>
          </div>

          {/* DTN Store-Carry-Forward Mesh Timeline */}
          <div className="bg-dark-950 p-4 rounded-lg border border-dark-700 space-y-3">
            <div className="flex items-center justify-between border-b border-dark-800 pb-2">
              <span className="text-xs font-mono font-bold text-slate-300">DTN MESH HOP RELAY TIMELINE</span>
              <span className="text-xs font-mono text-emerald-400 font-bold">
                Reverse Delivery ACK: {incident.deliveryAckStatus}
              </span>
            </div>

            <div className="space-y-2">
              {incident.hops.map((hop, idx) => (
                <div key={idx} className="flex items-center space-x-3 text-xs font-mono bg-dark-900 p-2.5 rounded border border-dark-800">
                  <div className="w-6 h-6 rounded-full bg-brand-500/20 text-brand-500 border border-brand-500/40 flex items-center justify-center font-bold text-[11px]">
                    #{hop.hopNumber}
                  </div>
                  <div className="flex-1">
                    <div className="flex items-center justify-between">
                      <span className="text-slate-200 font-bold">{hop.deviceId}</span>
                      <span className="text-slate-500 text-[10px]">{new Date(hop.timestamp).toLocaleTimeString()}</span>
                    </div>
                    <div className="flex items-center space-x-3 text-[10px] text-slate-400 mt-0.5">
                      <span>Transport: <strong className="text-brand-500">{hop.transportType}</strong></span>
                      {hop.signalRssi && <span>RSSI: <strong>{hop.signalRssi} dBm</strong></span>}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Dispatch Responder Assignment Panel */}
          <div className="bg-dark-950 p-4 rounded-lg border border-dark-700 space-y-3">
            <span className="text-xs font-mono font-bold text-slate-300">RESPONDER UNIT DISPATCH</span>
            
            {incident.assignedResponderName ? (
              <div className="bg-emerald-950/30 border border-emerald-500/40 p-3 rounded-lg flex items-center justify-between text-xs font-mono">
                <div className="flex items-center space-x-2">
                  <UserCheck className="w-4 h-4 text-emerald-400" />
                  <span className="text-slate-200 font-bold">Assigned to: {incident.assignedResponderName}</span>
                </div>
                <span className="px-2 py-0.5 rounded bg-emerald-500/20 text-emerald-300 font-bold">
                  Status: {incident.status}
                </span>
              </div>
            ) : (
              <div className="flex items-center space-x-2">
                <select
                  value={selectedResponderToAssign}
                  onChange={(e) => setSelectedResponderToAssign(e.target.value)}
                  className="flex-1 bg-dark-900 border border-dark-700 focus:border-brand-500/50 rounded-lg p-2 text-xs font-mono text-slate-200 outline-none"
                >
                  <option value="">-- Select Available Responder Unit --</option>
                  {availableResponders.map((r) => (
                    <option key={r.id} value={r.id}>
                      {r.callSign} — {r.name} ({r.capabilities.join(', ')})
                    </option>
                  ))}
                </select>
                <button
                  onClick={handleDispatch}
                  disabled={!selectedResponderToAssign}
                  className="bg-brand-500 hover:bg-brand-600 disabled:opacity-50 text-dark-950 font-bold px-4 py-2 rounded-lg text-xs font-mono transition-all flex items-center space-x-1.5"
                >
                  <Send className="w-3.5 h-3.5" />
                  <span>Dispatch Unit</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Embedded Priority Override Sub-Modal */}
      {showOverrideModal && (
        <PriorityToggle
          incident={incident}
          onClose={() => setShowOverrideModal(false)}
        />
      )}
    </div>
  );
};
