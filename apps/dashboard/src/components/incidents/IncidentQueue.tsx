import React from 'react';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { useDashboardStore } from '../../stores/useDashboardStore';
import { IncidentCard } from './IncidentCard';
import { Search, Filter, AlertTriangle } from 'lucide-react';
import { Severity } from '../../types';

export const IncidentQueue: React.FC = () => {
  const { incidents } = useMockDataStore();
  const { 
    severityFilter, 
    setSeverityFilter, 
    searchQuery, 
    setSearchQuery 
  } = useDashboardStore();

  const filteredIncidents = incidents.filter((inc) => {
    // Severity Filter
    if (severityFilter !== 'ALL' && inc.severity !== severityFilter) {
      return false;
    }
    // Search Query
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      const matchId = inc.id.toLowerCase().includes(q);
      const matchLandmark = inc.location.landmarkText?.toLowerCase().includes(q);
      const matchType = inc.incidentType.toLowerCase().includes(q);
      const matchDesc = inc.description?.toLowerCase().includes(q);
      return matchId || matchLandmark || matchType || matchDesc;
    }
    return true;
  });

  return (
    <div className="w-80 bg-dark-900 border-r border-dark-700 flex flex-col shrink-0 z-10 select-none">
      {/* Header & Search */}
      <div className="p-3 border-b border-dark-700 space-y-2">
        <div className="flex items-center justify-between">
          <span className="text-xs font-mono font-bold tracking-wider text-slate-200">INCIDENT QUEUE</span>
          <span className="text-[11px] font-mono px-2 py-0.5 rounded bg-dark-800 text-brand-500 font-bold border border-dark-700">
            {filteredIncidents.length} Active
          </span>
        </div>

        {/* Search Input */}
        <div className="relative">
          <Search className="w-3.5 h-3.5 absolute left-3 top-2.5 text-slate-500" />
          <input
            type="text"
            placeholder="Search by ID, location, or type..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full bg-dark-950 border border-dark-700 focus:border-brand-500/50 rounded-lg pl-8 pr-3 py-1.5 text-xs font-mono text-slate-200 placeholder-slate-500 outline-none transition-all"
          />
        </div>

        {/* Quick Filter Tabs */}
        <div className="grid grid-cols-5 gap-1 pt-1">
          {(['ALL', 'P0_CRITICAL', 'P1_HIGH', 'P2_MEDIUM', 'P3_LOW'] as const).map((sev) => {
            const label = sev === 'ALL' ? 'ALL' : sev.split('_')[0];
            const isActive = severityFilter === sev;
            return (
              <button
                key={sev}
                onClick={() => setSeverityFilter(sev as Severity | 'ALL')}
                className={`py-1 text-[10px] font-mono font-bold rounded border transition-all ${
                  isActive
                    ? 'bg-brand-500/20 text-brand-500 border-brand-500/40'
                    : 'bg-dark-950 text-slate-400 border-dark-700 hover:text-slate-200'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Incidents List */}
      <div className="flex-1 overflow-y-auto p-3 space-y-2">
        {filteredIncidents.length === 0 ? (
          <div className="text-center py-10 space-y-2">
            <AlertTriangle className="w-6 h-6 text-slate-600 mx-auto" />
            <p className="text-xs font-mono text-slate-500">No incidents match current filter.</p>
          </div>
        ) : (
          filteredIncidents.map((incident) => (
            <IncidentCard key={incident.id} incident={incident} />
          ))
        )}
      </div>
    </div>
  );
};
