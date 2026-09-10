import React from 'react';
import { Header } from './Header';
import { Sidebar } from './Sidebar';
import { DisasterMap } from '../map/DisasterMap';
import { IncidentQueue } from '../incidents/IncidentQueue';
import { IncidentDetailModal } from '../incidents/IncidentDetailModal';
import { DispatchPanel } from '../dispatch/DispatchPanel';
import { ResourceAllocationPanel } from '../resources/ResourceAllocationPanel';
import { GatewayMonitor } from '../resources/GatewayMonitor';
import { useDashboardStore } from '../../stores/useDashboardStore';

export const Layout: React.FC = () => {
  const { activeTab } = useDashboardStore();

  return (
    <div className="w-screen h-screen flex flex-col bg-dark-950 text-slate-100 overflow-hidden font-sans">
      {/* Top Tactical Header */}
      <Header />

      {/* Main Container */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left Sidebar Navigation */}
        <Sidebar />

        {/* Dynamic Tab Body View */}
        <main className="flex-1 flex overflow-hidden relative">
          {activeTab === 'MAP' && (
            <>
              {/* Incident Queue Side Panel */}
              <IncidentQueue />
              {/* GIS Disaster Map View */}
              <DisasterMap />
            </>
          )}

          {activeTab === 'INCIDENTS' && (
            <div className="flex-1 flex overflow-hidden bg-dark-950">
              <IncidentQueue />
              <div className="flex-1 flex items-center justify-center p-8 text-center text-slate-500 font-mono text-xs">
                Select an incident from the queue to view full victim questionnaire, DTN hops, and dispatch controls.
              </div>
            </div>
          )}

          {activeTab === 'DISPATCH' && <DispatchPanel />}

          {activeTab === 'RESOURCES' && <ResourceAllocationPanel />}

          {activeTab === 'GATEWAYS' && <GatewayMonitor />}
        </main>
      </div>

      {/* Global Incident Detail Modal Overlay */}
      <IncidentDetailModal />
    </div>
  );
};
