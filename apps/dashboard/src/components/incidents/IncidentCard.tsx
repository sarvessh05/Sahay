import React from 'react';
import { Incident } from '../../types';
import { useDashboardStore } from '../../stores/useDashboardStore';
import { AlertCircle, Clock, MapPin, Users, CheckCircle2, ShieldAlert } from 'lucide-react';

interface IncidentCardProps {
  incident: Incident;
}

export const IncidentCard: React.FC<IncidentCardProps> = ({ incident }) => {
  const { selectedIncidentId, setSelectedIncidentId } = useDashboardStore();
  const isSelected = selectedIncidentId === incident.id;

  const isP0 = incident.severity === 'P0_CRITICAL';
  const isP1 = incident.severity === 'P1_HIGH';

  const severityBadgeClass = isP0 
    ? 'bg-priority-p0 text-white border-red-500 shadow-sm shadow-red-500/30' 
    : isP1 
      ? 'bg-priority-p1/20 text-priority-p1 border-priority-p1/40' 
      : 'bg-priority-p2/20 text-priority-p2 border-priority-p2/40';

  const timeAgo = Math.floor((Date.now() - new Date(incident.createdAt).getTime()) / 60000);

  return (
    <div
      onClick={() => setSelectedIncidentId(incident.id)}
      className={`p-3 rounded-lg border transition-all cursor-pointer select-none ${
        isSelected
          ? 'bg-brand-500/10 border-brand-500 shadow-md shadow-brand-500/10'
          : 'bg-dark-850 hover:bg-dark-800 border-dark-700'
      }`}
    >
      {/* Top Header Row */}
      <div className="flex items-center justify-between mb-1.5">
        <div className="flex items-center space-x-2">
          <span className={`px-2 py-0.5 rounded text-[10px] font-mono font-bold border ${severityBadgeClass}`}>
            {incident.severity.replace('_', ' ')}
          </span>
          <span className="font-mono text-xs font-bold text-slate-200">{incident.id}</span>
          {incident.commanderOverridden && (
            <span className="text-[9px] font-mono px-1.5 py-0.5 rounded bg-purple-500/20 text-purple-300 border border-purple-500/30" title="Priority overridden by Incident Commander">
              OVERRIDDEN
            </span>
          )}
        </div>
        <div className="flex items-center space-x-1 text-[11px] font-mono text-slate-400">
          <Clock className="w-3 h-3 text-slate-500" />
          <span>{timeAgo}m ago</span>
        </div>
      </div>

      {/* Incident Type & Title */}
      <p className="text-xs font-semibold text-slate-100 mb-1 line-clamp-1">
        {incident.incidentType.replace('_', ' ')} — {incident.description || 'Emergency SOS Active'}
      </p>

      {/* Landmark & Victim Count */}
      <div className="space-y-1 text-[11px] font-mono text-slate-400">
        {incident.location.landmarkText && (
          <div className="flex items-start space-x-1.5">
            <MapPin className="w-3 h-3 text-slate-500 shrink-0 mt-0.5" />
            <span className="line-clamp-1 text-slate-300">{incident.location.landmarkText}</span>
          </div>
        )}
        <div className="flex items-center justify-between pt-1">
          <div className="flex items-center space-x-1 text-slate-300">
            <Users className="w-3 h-3 text-brand-500" />
            <span className="font-bold">{incident.victimCount} Affected</span>
          </div>
          <span className={`text-[10px] font-mono px-2 py-0.5 rounded ${
            incident.status === 'ON_SCENE' 
              ? 'bg-emerald-500/20 text-emerald-400' 
              : incident.status === 'ASSIGNED' 
                ? 'bg-indigo-500/20 text-indigo-300' 
                : 'bg-dark-700 text-slate-300'
          }`}>
            {incident.status}
          </span>
        </div>
      </div>
    </div>
  );
};
