import { useEffect, useRef, useState } from 'react';
import mapboxgl from 'mapbox-gl';

mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN;

const DEFAULT_TROUT = [
  { species: 'Brown Trout', description: 'Golden-brown body with dark and red-orange spots.' },
  { species: 'Rainbow Trout', description: 'Silvery body with a distinct pink-red lateral stripe.' },
  { species: 'Golden Rainbow Trout', description: 'Bright gold-yellow hatchery-bred variant.' },
];

const WATER_BODIES = [
  {
    id: 'USGS-01467042',
    usgsStationId: 'USGS-01467042',
    waterName: 'Pennypack Creek',
    stockingArea: '8600 Pine Rd Parking Lot / Lorimer Park Stocked Section',
    latitude: 40.0897,
    longitude: -75.0691,
  },
  {
    id: 'USGS-01473000',
    usgsStationId: 'USGS-01473000',
    waterName: 'Perkiomen Creek',
    stockingArea: 'Graterford & Upper Perkiomen Stocked Sections',
    latitude: 40.2294,
    longitude: -75.4519,
  },
  {
    id: 'USGS-01473900',
    usgsStationId: 'USGS-01473900',
    waterName: 'Wissahickon Creek',
    stockingArea: 'Fort Washington State Park / Militia Hill Stocked Section',
    latitude: 40.1237,
    longitude: -75.2202,
  },
  {
    id: 'USGS-01473470',
    usgsStationId: 'USGS-01473470',
    waterName: 'Stony Creek',
    stockingArea: 'Norristown Farm Park / Germantown Pike Stocked Section',
    latitude: 40.1365,
    longitude: -75.3446,
  },
  {
    id: 'USGS-01473000-UNAMI',
    usgsStationId: 'USGS-01473000', // Uses regional Perkiomen USGS gage
    waterName: 'Unami Creek',
    stockingArea: 'Swamp Creek Rd / Sumneytown Stocked Section',
    latitude: 40.3420,
    longitude: -75.4350,
  },
];

const HISTORICAL_NOTE =
    'Note: Stocked trout species and stocking areas are based on seasonal PFBC records. Water and weather metrics are live.';

const FISHING_RULES = {
  summary: 'Stocked Trout Waters — PA Fishing License & Trout Permit Required.',
  regulationsUrl: 'https://www.pa.gov/agencies/fishandboat/fishing/stocking/trout-stocking',
};

/**
 * Extracts a numeric value from USGS API response data.
 * Handles multiple possible data structures from USGS water data endpoints.
 * @param {Object} data - The USGS API response data
 * @returns {number|null} The extracted numeric value, or null if not found
 */
function extractUsgsValue(data) {
  if (!data) return null;
  if (typeof data.value === 'number' || typeof data.value === 'string') return Number(data.value);
  const firstFeature = data?.features?.[0]?.properties?.value;
  if (firstFeature !== undefined && firstFeature !== null) return Number(firstFeature);
  return null;
}

/**
 * Main Fish Finder application component.
 * Displays an interactive map of Montgomery County, PA creeks with stocked trout.
 * Shows live water levels, temperatures, and weather conditions for each location.
 * Includes search functionality and Google Maps directions integration.
 */
export default function App() {
  const mapContainer = useRef(null);
  const map = useRef(null);
  const markersRef = useRef({});
  const [status, setStatus] = useState('Loading all 5 Montgomery County creeks...');
  const [search, setSearch] = useState('');

  const filteredCreeks = WATER_BODIES.filter((spot) =>
      spot.waterName.toLowerCase().includes(search.trim().toLowerCase())
  );

  /**
   * Flies the map to the selected creek location and opens its popup.
   * Closes any other open popups before opening the selected one.
   * @param {Object} spot - The water body object containing id, latitude, longitude, and waterName
   */
  function handleSelectCreek(spot) {
    setSearch(spot.waterName);
    if (!map.current) return;

    map.current.flyTo({
      center: [spot.longitude, spot.latitude],
      zoom: 13,
      essential: true,
    });

    // Close other popups and open the selected one
    Object.values(markersRef.current).forEach((m) => {
      if (m.getPopup().isOpen()) m.togglePopup();
    });
    const targetMarker = markersRef.current[spot.id];
    if (targetMarker && !targetMarker.getPopup().isOpen()) {
      targetMarker.togglePopup();
    }
  }

  useEffect(() => {
    if (map.current) return;

    // Center the initial view across Montgomery County so all 5 pins are visible
    map.current = new mapboxgl.Map({
      container: mapContainer.current,
      style: 'mapbox://styles/mapbox/outdoors-v12',
      center: [-75.29, 40.19],
      zoom: 10.2,
    });

    map.current.addControl(new mapboxgl.NavigationControl(), 'top-right');

    /**
     * Loads all water body data from the backend API.
     * Fetches stocking data, water levels, water temperatures, and weather conditions
     * for each creek. Creates map markers with popups displaying the collected data.
     * Falls back to default trout data if backend is unavailable.
     */
    async function loadAllWaterBodies() {
      try {
        // Fetch stocking data once
        const stockingRes = await fetch('http://localhost:8080/api/stocking').catch(() => null);
        const stockingJson = stockingRes && stockingRes.ok ? await stockingRes.json() : null;
        const fishList =
            Array.isArray(stockingJson?.fishPopulation) && stockingJson.fishPopulation.length > 0
                ? stockingJson.fishPopulation
                : DEFAULT_TROUT;

        let anyConnected = Boolean(stockingJson);

        // Fetch live water & weather data for each of the 5 creeks
        await Promise.all(
            WATER_BODIES.map(async (spot) => {
              const [levelRes, tempRes, weatherRes] = await Promise.allSettled([
                fetch(
                    `http://localhost:8080/api/water-data?siteId=${spot.usgsStationId}&parameterCode=00065&limit=3`
                ),
                fetch(
                    `http://localhost:8080/api/water-data?siteId=${spot.usgsStationId}&parameterCode=00010&limit=3`
                ),
                fetch(
                    `http://localhost:8080/api/weather?lat=${spot.latitude}&lon=${spot.longitude}`
                ),
              ]);

              const levelJson =
                  levelRes.status === 'fulfilled' && levelRes.value.ok ? await levelRes.value.json() : null;
              const tempJson =
                  tempRes.status === 'fulfilled' && tempRes.value.ok ? await tempRes.value.json() : null;
              const weatherJson =
                  weatherRes.status === 'fulfilled' && weatherRes.value.ok
                      ? await weatherRes.value.json()
                      : null;

              if (levelJson || tempJson || weatherJson) anyConnected = true;

              const rawLevel = extractUsgsValue(levelJson) ?? levelJson?.waterLevel ?? null;
              const waterLevel =
                  rawLevel !== null && !Number.isNaN(rawLevel) ? rawLevel.toFixed(2) : '--';

              const rawTempC = extractUsgsValue(tempJson);
              const waterTemp =
                  rawTempC !== null && !Number.isNaN(rawTempC)
                      ? ((rawTempC * 9) / 5 + 32).toFixed(1)
                      : tempJson?.waterTemp ?? '--';

              const period =
                  weatherJson?.properties?.periods?.[0] ?? weatherJson?.periods?.[0] ?? weatherJson;
              const airTemp = period?.airTempF ?? period?.temperature ?? '--';
              const windSpeed = period?.windSpeedMph ?? period?.windSpeed ?? '--';
              const condition = period?.condition ?? period?.shortForecast ?? 'Unavailable';

              const fishHtml = fishList
                  .map((f) => `<li><strong>${f.species}:</strong> ${f.description || 'Stocked'}</li>`)
                  .join('');

              // Google Maps Directions link from user's current location to this pin
              const directionsUrl = `https://www.google.com/maps/dir/?api=1&destination=${spot.latitude},${spot.longitude}`;

              const popupHtml = `
              <div style="font-family: system-ui, sans-serif; max-width: 290px; color: #1e293b;">
                <h3 style="margin: 0 0 4px; color: #0f766e;">${spot.waterName}</h3>
                <p style="margin: 0 0 8px; font-size: 12px; color: #475569;">${spot.stockingArea}</p>

                <div style="background: #f1f5f9; padding: 8px; border-radius: 6px; font-size: 13px; margin-bottom: 8px;">
                  <div><strong>Water Level:</strong> ${waterLevel} ft</div>
                  <div><strong>Water Temp:</strong> ${waterTemp} °F</div>
                  <div><strong>Weather:</strong> ${airTemp} °F · ${condition}</div>
                  <div><strong>Wind:</strong> ${windSpeed}</div>
                </div>

                <div style="font-size: 13px; margin-bottom: 8px;">
                  <strong>Stocked Trout:</strong>
                  <ul style="margin: 4px 0 0; padding-left: 18px;">${fishHtml}</ul>
                </div>

                <div style="background: #fef3c7; padding: 6px; border-radius: 4px; font-size: 11px; margin-bottom: 8px;">
                  ${HISTORICAL_NOTE}
                </div>

                <div style="font-size: 12px; border-top: 1px solid #e2e8f0; padding-top: 6px; margin-bottom: 8px;">
                  <strong>Rules:</strong> ${FISHING_RULES.summary}
                  <a href="${FISHING_RULES.regulationsUrl}" target="_blank" rel="noreferrer" style="color: #0284c7; display: block; margin-top: 2px;">
                    View PFBC Regulations →
                  </a>
                </div>

                <a
                  href="${directionsUrl}"
                  target="_blank"
                  rel="noreferrer"
                  style="
                    display: block;
                    text-align: center;
                    background: #0284c7;
                    color: white;
                    text-decoration: none;
                    font-weight: 600;
                    font-size: 13px;
                    padding: 8px 10px;
                    border-radius: 6px;
                  "
                >
                  📍 Get Directions (Google Maps)
                </a>
              </div>
            `;

              const popup = new mapboxgl.Popup({ offset: 25 }).setHTML(popupHtml);

              const marker = new mapboxgl.Marker({ color: '#dc2626' })
                  .setLngLat([spot.longitude, spot.latitude])
                  .setPopup(popup)
                  .addTo(map.current);

              markersRef.current[spot.id] = marker;
            })
        );

        setStatus(
            anyConnected
                ? 'Live Backend Connected (5 Montgomery County Creeks)'
                : 'Fallback Mode — Check Backend'
        );
      } catch (err) {
        console.error('Error loading waterways:', err);
        setStatus('Backend Offline — Check localhost:8080');
      }
    }

    loadAllWaterBodies();
  }, []);

  return (
      <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', width: '100vw' }}>
        <header
            style={{
              background: '#0f172a',
              color: 'white',
              padding: '12px 20px',
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              position: 'relative',
              zIndex: 10,
            }}
        >
          <div>
            <h1 style={{ margin: 0, fontSize: '1.2rem' }}>Fish Finder — Montgomery County, PA</h1>
            <span style={{ fontSize: '0.8rem', color: '#38bdf8' }}>{status}</span>
          </div>

          <div style={{ position: 'relative', width: '260px' }}>
            <input
                type="text"
                placeholder="Search creek (e.g. Perkiomen)..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' && filteredCreeks.length > 0) {
                    handleSelectCreek(filteredCreeks[0]);
                  }
                }}
                style={{
                  padding: '7px 12px',
                  borderRadius: '6px',
                  border: 'none',
                  width: '100%',
                  fontSize: '0.9rem',
                }}
            />

            {search.trim() !== '' && (
                <div
                    style={{
                      position: 'absolute',
                      top: '100%',
                      left: 0,
                      right: 0,
                      background: 'white',
                      color: '#0f172a',
                      borderRadius: '6px',
                      marginTop: '4px',
                      boxShadow: '0 4px 12px rgba(0,0,0,0.2)',
                      overflow: 'hidden',
                    }}
                >
                  {filteredCreeks.length > 0 ? (
                      filteredCreeks.map((spot) => (
                          <div
                              key={spot.id}
                              onClick={() => handleSelectCreek(spot)}
                              style={{
                                padding: '8px 12px',
                                cursor: 'pointer',
                                borderBottom: '1px solid #e2e8f0',
                                fontSize: '0.88rem',
                              }}
                          >
                            <strong>{spot.waterName}</strong>
                          </div>
                      ))
                  ) : (
                      <div style={{ padding: '8px 12px', fontSize: '0.85rem', color: '#64748b' }}>
                        No matching creek found
                      </div>
                  )}
                </div>
            )}
          </div>
        </header>

        <div ref={mapContainer} style={{ flex: 1, width: '100%' }} />
      </div>
  );
}