import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
import type { PointOfInterestDTO } from '../../dto/point-of-interest-dto';
import './interactive-map.css';
import { useEffect } from 'react';

delete (L.Icon.Default.prototype as unknown as { _getIconUrl?: unknown })._getIconUrl;
L.Icon.Default.mergeOptions({
    iconRetinaUrl: markerIcon2x,
    iconUrl: markerIcon,
    shadowUrl: markerShadow,
});

interface InteractiveMapProps {
    className?: string;
    pois?: PointOfInterestDTO[];
}

function getCoordsTuple(coords: string): [number, number] | null {
    const [latitude, longitude] = coords.split(',');
    if (!latitude?.trim() || !longitude?.trim())
        return null;

    const lat = Number(latitude);
    const long = Number(longitude);
    if (!Number.isFinite(lat) || !Number.isFinite(long) || Math.abs(lat) > 90 || Math.abs(long) > 180)
        return null;

    return [lat, long];
}

// This is an auxiliary private component, that will control
// map adjustments when adding new markers to the interactive map,
// so the urser don't need to navigate manually througth the map to get
// the marked point of interests
function MapCameraController({ pois }: InteractiveMapProps) {
    const map = useMap();
    useEffect(() => {
        const coordsList = pois?.flatMap((poi) => {
            const coords = getCoordsTuple(poi.coords);
            return coords ? [coords] : [];
        }) ?? [];

        if (coordsList.length === 0)
            map.flyTo([20, 0], 2);
        else if (coordsList.length === 1) {
            map.flyTo(coordsList[0], 14);
        } else {
            const bounds = L.latLngBounds(coordsList);
            map.fitBounds(bounds, { padding: [50, 50], maxZoom: 15 });
        }
    }, [pois, map]);

    return null;
}

export default function InteractiveMap({ className = '', pois }: InteractiveMapProps) {
    const MARKER_COLORS = [
        '#26D12A',
        '#0D6EFD',
        '#FD7E14',
        '#6F42C1',
        '#E63946',
        '#00B4D8',
    ];

    function getColoredPinIcon(index: number) {
        const color = MARKER_COLORS[index % MARKER_COLORS.length];

        const svgHtml = `
        <svg width="28" height="40" viewBox="0 0 24 36" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 0C5.37 0 0 5.37 0 12C0 21 12 36 12 36C12 36 24 21 24 12C24 5.37 18.63 0 12 0Z" fill="${color}" stroke="#ffffff" stroke-width="1.5"/>
            <circle cx="12" cy="12" r="4.5" fill="#ffffff"/>
        </svg>
    `;

        return L.divIcon({
            html: svgHtml,
            className: '',
            iconSize: [28, 40],
            iconAnchor: [14, 40],
            popupAnchor: [0, -38],
        });
    }

    const defaultCenter: [number, number] = [20, 0];

    return (
        <div className={`ot-map ${className}`}>
            <MapContainer center={defaultCenter} zoom={2} className="ot-map__frame">
                <MapCameraController pois={pois} />
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />

                {pois?.map((poi, index) => {
                    const coords = getCoordsTuple(poi.coords);
                    if (!coords) return null;

                    return (
                        <Marker
                            key={poi.id}
                            position={coords}
                            icon={getColoredPinIcon(index)}
                        >
                            <Popup>{poi.name}</Popup>
                        </Marker>
                    );
                })}
            </MapContainer>
        </div>
    );
}