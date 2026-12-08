import { useEffect, useRef, useState } from 'react';
import mapboxgl from 'mapbox-gl';
import 'mapbox-gl/dist/mapbox-gl.css';
import sampleData from './sampleData.json';
import './App.css';


mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN;
const waters = sampleData.waterBodies;
const position = (w) => [w.longitude, w.latitude];

export default function App() {
    const container = useRef(null);
    const map = useRef(null);
    const [search, setSearch] = useState('');
    const [selected, setSelected] = useState(null);
    const query = search.trim().toLowerCase();

    // Create the map and pins once
    useEffect(() => {
        const m = new mapboxgl.Map({
            container: container.current,
            style: 'mapbox://styles/mapbox/streets-v12',
            center: [-75.28, 40.16],
            zoom: 10,
        });
        waters.forEach((w) => {
            const pin = new mapboxgl.Marker().setLngLat(position(w)).addTo(m);
            pin.getElement().addEventListener('click', () => setSelected(w));
        });
        map.current = m;
        return () => m.remove();
    }, []);

    // Zoom to the selected waterway
    useEffect(() => {
        if (selected) map.current.flyTo({ center: position(selected), zoom: 12 });
    }, [selected]);

    return (
        <div className="page">
            <div ref={container} className="map" />

            <div className="search-box">
                <input
                    type="text"
                    placeholder="Search waterway..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />
                {query && (
                    <ul className="search-results">
                        {waters
                            .filter((w) => w.waterName.toLowerCase().includes(query))
                            .map((w) => (
                                <li key={w.id} onClick={() => setSelected(w)}>
                                    <strong>{w.waterName}</strong> — {w.stockingArea}
                                </li>
                            ))}
                    </ul>
                )}
            </div>

            {selected && <Details water={selected} onClose={() => setSelected(null)} />}
        </div>
    );
}

function Details({ water: w, onClose }) {
    const { weather, fishingRules: rules } = w;

    return (
        <div className="details-card">
            <button onClick={onClose}>Close</button>
            <h2>{w.waterName}</h2>
            <p>{w.stockingArea}</p>
            <p><strong>Water Level:</strong> {w.waterLevel != null ? `${w.waterLevel} ${w.waterLevelUnit}` : 'N/A'}</p>
            <p><strong>Water Temp:</strong> {w.waterTemp != null ? `${w.waterTemp}°F` : 'N/A'}</p>
            {weather && (
                <p><strong>Weather:</strong> {weather.airTempF}°F, {weather.windSpeedMph} mph, {weather.condition}</p>
            )}

            <h3>Stocked Fish</h3>
            <ul>
                {w.fishPopulation.map((fish) => (
                    <li key={fish.species}><strong>{fish.species}:</strong> {fish.description}</li>
                ))}
            </ul>

            {rules && (
                <>
                    <h3>Fishing Rules</h3>
                    <p>{rules.summary}</p>
                    {rules.regulationsUrl && (
                        <a href={rules.regulationsUrl} target="_blank" rel="noreferrer">Official Rules</a>
                    )}
                </>
            )}

            <p className="note">{w.historicalDataNote}</p>
        </div>
    );
}
