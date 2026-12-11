import { useEffect, useRef, useState } from 'react';
import mapboxgl from 'mapbox-gl';
import 'mapbox-gl/dist/mapbox-gl.css';
import FishingAssistant from './components/FishingAssistant';
import './App.css';

mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN;
const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

/**
 * Main application component for Fish Finder.
 * Displays an interactive map of Montgomery County creeks with live water and weather data.
 *
 * @returns {JSX.Element} The rendered Fish Finder application
 */
export default function App() {
    const container = useRef(null);
    const map = useRef(null);

    /** @type {[Array<{id: string, name: string, lat: number, lon: number, usgsStationId: string, parkingAccess: string, stockedSpecies: string[], regulationSummary: string, regulationsUrl: string}>, Function]} */
    const [waters, setWaters] = useState([]);


    /** @type {[string, Function]} Search query for filtering creeks */
    const [search, setSearch] = useState('');

    /** @type {[Object|null, Function]} Currently selected water body/creek */
    const [selected, setSelected] = useState(null);

    /** @type {[Object|null, Function]} Live data for selected creek (water level, temp, weather) */
    const [liveData, setLiveData] = useState(null);

    /** @type {[boolean, Function]} Loading state for fetching live data */
    const [loadingDetails, setLoadingDetails] = useState(false);

    const query = search.trim().toLowerCase();

    /**
     * Initializes the Mapbox map and loads parking lot pins from the backend API.
     * Fetches water bodies from /api/waters and adds markers to the map.
     * Each marker is clickable and sets the selected water body.
     */
    useEffect(() => {
        const m = new mapboxgl.Map({
            container: container.current,
            style: 'mapbox://styles/mapbox/streets-v12',
            center: [-75.31, 40.19],
            zoom: 10
        });
        map.current = m;

        fetch(`${API_BASE}/api/waters`)
            .then((res) => res.json())
            .then((data) => {
                setWaters(data);

                data.forEach((w) => {
                    const pin = new mapboxgl.Marker({ color: '#dc2626' })
                        .setLngLat([w.lon, w.lat])
                        .addTo(m);
                    pin.getElement().style.cursor = 'pointer';
                    pin.getElement().addEventListener('click', () => setSelected(w));
                });
            })
            .catch(() => setStatus('Backend Offline — Check localhost:8080'));

        return () => m.remove();
    }, []);

    /**
     * Handles selection of a creek.
     * Flies the map to the selected location and fetches live data from USGS and NWS APIs.
     * Data includes water level, water temperature, air temperature, wind speed, and weather conditions.
     */
    useEffect(() => {
        if (!selected) {
            setLiveData(null);
            return;
        }

        if (map.current) {
            map.current.flyTo({ center: [selected.lon, selected.lat], zoom: 13 });
        }

        setLoadingDetails(true);
        Promise.all([
            fetch(`${API_BASE}/api/water-data?siteId=${selected.usgsStationId}&parameterCode=00065&limit=1`).then((r) => r.json()).catch(() => null),
            fetch(`${API_BASE}/api/water-data?siteId=${selected.usgsStationId}&parameterCode=00010&limit=1`).then((r) => r.json()).catch(() => null),
            fetch(`${API_BASE}/api/weather?lat=${selected.lat}&lon=${selected.lon}`).then((r) => r.json()).catch(() => null)
        ]).then(([levelRes, tempRes, weatherRes]) => {
            const levelVal = levelRes?.features?.[0]?.properties?.value ?? null;
            const tempC = tempRes?.features?.[0]?.properties?.value ?? null;
            const tempF = tempC != null ? ((tempC * 9) / 5 + 32).toFixed(1) : null;
            const period = weatherRes?.properties?.periods?.[0] ?? null;

            setLiveData({
                waterLevel: levelVal != null ? Number(levelVal).toFixed(2) : '--',
                waterTemp: tempF ?? '--',
                airTemp: period?.temperature ?? '--',
                windSpeed: period?.windSpeed ?? '--',
                condition: period?.shortForecast ?? '--'
            });
            setLoadingDetails(false);
        });
    }, [selected]);

    return (
        <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', width: '100vw', fontFamily: 'system-ui, sans-serif' }}>
            <header style={{ background: '#0f172a', color: '#ffffff', padding: '12px 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', zIndex: 10 }}>
                <div>
                    <h1 style={{ margin: 0, fontSize: '1.25rem', color: '#ffffff' }}>
                        Fish Finder — Montgomery County, PA
                    </h1>
                    <p style={{ margin: '2px 0 0', fontSize: '0.82rem', color: '#cbd5e1' }}>
                        Live USGS stream conditions, NWS weather, PFBC trout stocking access points, and AI angling tips.
                    </p>
                </div>

                <div style={{ position: 'relative', width: '260px' }}>
                    <input
                        type="text"
                        placeholder="Search creek (e.g. Perkiomen)..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                        style={{ padding: '7px 12px', borderRadius: '6px', border: 'none', width: '100%', fontSize: '0.9rem' }}
                    />
                    {query && (
                        <ul style={{ position: 'absolute', top: '100%', left: 0, right: 0, background: 'white', color: '#0f172a', listStyle: 'none', margin: '4px 0 0', padding: 0, borderRadius: '6px', boxShadow: '0 4px 12px rgba(0,0,0,0.2)', overflow: 'hidden' }}>
                            {waters
                                .filter((w) => w.name.toLowerCase().includes(query))
                                .map((w) => (
                                    <li
                                        key={w.id}
                                        onClick={() => { setSelected(w); setSearch(''); }}
                                        style={{ padding: '8px 12px', cursor: 'pointer', borderBottom: '1px solid #e2e8f0', fontSize: '0.88rem' }}
                                    >
                                        <strong>{w.name}</strong>
                                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{w.parkingAccess}</div>
                                    </li>
                                ))}
                        </ul>
                    )}
                </div>
            </header>

            <div style={{ position: 'relative', flex: 1 }}>
                <div ref={container} style={{ height: '100%', width: '100%' }} />

                {selected && (
                    <div style={{ position: 'absolute', top: 16, left: 16, width: 320, background: 'white', color: '#0f172a', borderRadius: 10, padding: 16, boxShadow: '0 8px 24px rgba(0,0,0,0.22)', zIndex: 20 }}>
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                            <h2 style={{ margin: '0 0 4px', fontSize: '1.15rem', color: '#0f766e' }}>{selected.name}</h2>
                            <button onClick={() => setSelected(null)} style={{ background: 'none', border: 'none', fontSize: 16, cursor: 'pointer', color: '#64748b' }}>✕</button>
                        </div>
                        <p style={{ margin: '0 0 10px', fontSize: '0.82rem', color: '#475569' }}>
                            <strong>Parking / Access:</strong> {selected.parkingAccess}
                        </p>

                        <div style={{ background: '#f1f5f9', padding: 10, borderRadius: 6, fontSize: '0.85rem', marginBottom: 10 }}>
                            {loadingDetails ? (
                                <div>Loading live USGS & NWS data...</div>
                            ) : (
                                <>
                                    <div><strong>Water Level:</strong> {liveData?.waterLevel} ft</div>
                                    <div><strong>Water Temp:</strong> {liveData?.waterTemp} °F</div>
                                    <div><strong>Weather:</strong> {liveData?.airTemp} °F · {liveData?.condition}</div>
                                    <div><strong>Wind:</strong> {liveData?.windSpeed}</div>
                                </>
                            )}
                        </div>

                        <div style={{ fontSize: '0.85rem', marginBottom: 10 }}>
                            <strong>Stocked Trout:</strong>
                            <ul style={{ margin: '4px 0 0', paddingLeft: 18 }}>
                                {(selected.stockedSpecies || []).map((sp) => (
                                    <li key={sp}>{sp}</li>
                                ))}
                            </ul>
                        </div>

                        <div style={{ fontSize: '0.8rem', borderTop: '1px solid #e2e8f0', paddingTop: 8, marginBottom: 10 }}>
                            <strong>Rules:</strong> {selected.regulationSummary}
                            {selected.regulationsUrl && (
                                <div>
                                    <a href={selected.regulationsUrl} target="_blank" rel="noreferrer" style={{ color: '#0284c7' }}>
                                        View PFBC Regulations →
                                    </a>
                                </div>
                            )}
                        </div>

                        <a
                            href={`https://www.google.com/maps/dir/?api=1&destination=${selected.lat},${selected.lon}`}
                            target="_blank"
                            rel="noreferrer"
                            style={{ display: 'block', textAlign: 'center', background: '#0284c7', color: 'white', padding: '9px 12px', borderRadius: 6, textDecoration: 'none', fontWeight: 600, fontSize: '0.88rem' }}
                        >
                            Get Directions to Parking Lot
                        </a>
                    </div>
                )}
            </div>

            <FishingAssistant selectedWater={selected} liveData={liveData} />
        </div>
    );
}