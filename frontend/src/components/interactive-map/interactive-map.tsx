import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
import type { PointOfInterestDTO } from '../../dto/point-of-interest-dto';
import './interactive-map.css';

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

    const defaultCenter: [number, number] = [40.4168, -3.7038];

    return (
        <div className={`ot-map ${className}`}>
            <MapContainer center={defaultCenter} zoom={13} className="ot-map__frame">
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />

                {pois?.map((poi, index) => {
                    const [lat, lon] = poi.coords.split(',').map(Number);
                    if (isNaN(lat) || isNaN(lon)) return null;

                    return (
                        <Marker
                            key={poi.id}
                            position={[lat, lon]}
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