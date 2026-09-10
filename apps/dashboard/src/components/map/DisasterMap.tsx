import React, { useEffect, useRef } from 'react';
import maplibregl from 'maplibre-gl';
import 'maplibre-gl/dist/maplibre-gl.css';
import { useMockDataStore } from '../../stores/useMockDataStore';
import { useDashboardStore } from '../../stores/useDashboardStore';
import { Incident, ResponderUnit, Hazard, GatewayNode } from '../../types';

export const DisasterMap: React.FC = () => {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const markersRef = useRef<maplibregl.Marker[]>([]);

  const { incidents, responders, hazards, gateways } = useMockDataStore();
  const { 
    showClusters, 
    showResponders, 
    showHazards, 
    showGateways,
    severityFilter,
    setSelectedIncidentId,
    setSelectedResponderId
  } = useDashboardStore();

  // Initialize MapLibre Instance
  useEffect(() => {
    if (!mapContainerRef.current) return;

    const map = new maplibregl.Map({
      container: mapContainerRef.current,
      style: {
        version: 8,
        sources: {
          'carto-dark': {
            type: 'raster',
            tiles: [
              'https://a.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png',
              'https://b.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png',
              'https://c.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png',
            ],
            tileSize: 256,
            attribution: '&copy; CartoDB &copy; OpenStreetMap',
          },
        },
        layers: [
          {
            id: 'carto-dark-layer',
            type: 'raster',
            source: 'carto-dark',
            minzoom: 0,
            maxzoom: 19,
          },
        ],
      },
      center: [72.8777, 19.0760], // Mumbai Center
      zoom: 13,
      pitch: 35,
    });

    map.addControl(new maplibregl.NavigationControl(), 'top-right');
    mapRef.current = map;

    return () => {
      map.remove();
    };
  }, []);

  // Update Markers dynamically when state changes
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    // Clear existing markers
    markersRef.current.forEach((marker) => marker.remove());
    markersRef.current = [];

    // Filter Incidents by Severity
    const filteredIncidents = incidents.filter((inc) => {
      if (severityFilter === 'ALL') return true;
      return inc.severity === severityFilter;
    });

    // 1. Render Incident Markers
    if (showClusters) {
      filteredIncidents.forEach((inc) => {
        const el = document.createElement('div');
        el.className = 'cursor-pointer transform hover:scale-110 transition-all';

        const isP0 = inc.severity === 'P0_CRITICAL';
        const isP1 = inc.severity === 'P1_HIGH';

        const colorClass = isP0 
          ? 'bg-priority-p0 text-white border-red-300' 
          : isP1 
            ? 'bg-priority-p1 text-black border-amber-300' 
            : 'bg-priority-p2 text-black border-yellow-300';

        el.innerHTML = `
          <div className="relative group">
            ${isP0 ? '<div class="absolute -inset-2 rounded-full bg-red-500/40 animate-ping"></div>' : ''}
            <div class="relative w-8 h-8 rounded-full ${colorClass} border-2 font-mono text-xs font-bold flex items-center justify-center shadow-lg shadow-black/50">
              ${isP0 ? 'P0' : isP1 ? 'P1' : 'P2'}
            </div>
            <div class="absolute bottom-full mb-1 left-1/2 -translate-x-1/2 hidden group-hover:block bg-dark-900 text-slate-100 text-[10px] font-mono p-1.5 rounded shadow-xl border border-dark-700 whitespace-nowrap z-50">
              <div class="font-bold text-priority-p0">${inc.id}</div>
              <div>${inc.victimCount} Victims | ${inc.incidentType}</div>
            </div>
          </div>
        `;

        el.addEventListener('click', () => {
          setSelectedIncidentId(inc.id);
        });

        const marker = new maplibregl.Marker({ element: el })
          .setLngLat([inc.location.lng, inc.location.lat])
          .addTo(map);

        markersRef.current.push(marker);
      });
    }

    // 2. Render Responder Markers
    if (showResponders) {
      responders.forEach((resp) => {
        const el = document.createElement('div');
        el.className = 'cursor-pointer transform hover:scale-110 transition-all';

        el.innerHTML = `
          <div class="flex items-center space-x-1 bg-indigo-950/90 text-indigo-300 border border-indigo-500/50 px-2 py-1 rounded-full text-[10px] font-mono font-bold shadow-lg shadow-black/60">
            <span class="w-2 h-2 rounded-full ${resp.status === 'EN_ROUTE' ? 'bg-amber-400 animate-pulse' : 'bg-emerald-400'}"></span>
            <span>${resp.callSign}</span>
          </div>
        `;

        el.addEventListener('click', () => {
          setSelectedResponderId(resp.id);
        });

        const marker = new maplibregl.Marker({ element: el })
          .setLngLat([resp.location.lng, resp.location.lat])
          .addTo(map);

        markersRef.current.push(marker);
      });
    }

    // 3. Render Hazard Markers
    if (showHazards) {
      hazards.forEach((haz) => {
        const el = document.createElement('div');
        el.className = 'cursor-pointer';

        el.innerHTML = `
          <div class="flex items-center space-x-1 bg-amber-950/90 text-amber-400 border border-amber-500/60 px-2 py-0.5 rounded text-[9px] font-mono font-bold shadow-md">
            <span>⚠️</span>
            <span>${haz.type}</span>
          </div>
        `;

        const marker = new maplibregl.Marker({ element: el })
          .setLngLat([haz.location.lng, haz.location.lat])
          .addTo(map);

        markersRef.current.push(marker);
      });
    }

    // 4. Render Gateway Markers
    if (showGateways) {
      gateways.forEach((gtw) => {
        const el = document.createElement('div');
        el.className = 'cursor-pointer';

        el.innerHTML = `
          <div class="flex items-center space-x-1 bg-cyan-950/90 text-cyan-400 border border-cyan-500/50 px-2 py-0.5 rounded text-[9px] font-mono font-bold shadow-md">
            <span class="w-1.5 h-1.5 rounded-full ${gtw.isOnline ? 'bg-cyan-400 animate-pulse' : 'bg-slate-500'}"></span>
            <span>GTW</span>
          </div>
        `;

        const marker = new maplibregl.Marker({ element: el })
          .setLngLat([gtw.location.lng, gtw.location.lat])
          .addTo(map);

        markersRef.current.push(marker);
      });
    }
  }, [
    incidents, 
    responders, 
    hazards, 
    gateways, 
    showClusters, 
    showResponders, 
    showHazards, 
    showGateways, 
    severityFilter, 
    setSelectedIncidentId, 
    setSelectedResponderId
  ]);

  return (
    <div className="relative w-full h-full bg-dark-950 overflow-hidden">
      {/* Map Container */}
      <div ref={mapContainerRef} className="w-full h-full" />

      {/* Floating Tactical Overlay Info Badge */}
      <div className="absolute top-4 left-4 z-10 glass-panel px-3 py-2 rounded-lg border border-dark-700 flex items-center space-x-3 pointer-events-none select-none">
        <div className="w-2 h-2 rounded-full bg-brand-500 animate-ping" />
        <div>
          <p className="text-xs font-mono font-bold text-slate-100">SECTOR ALPHA-KURLA</p>
          <p className="text-[10px] font-mono text-slate-400">PostGIS Geography Radius: 5.0 km</p>
        </div>
      </div>
    </div>
  );
};
