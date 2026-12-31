import { useEffect, useRef, useState } from "react";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { useTheme } from "@/shared/components/theme/theme-provider";

export interface MapPin {
    id?: string;
    /** A coloured dot; without a colour the large pin is drawn. */
    color?: string;
    latitude: number;
    longitude: number;
    label: string;
    href?: string;
}

/** Iași, Piața Unirii. */
export const MAP_CENTER: [number, number] = [27.5806, 47.1656];

/** The same Positron / Dark Matter looks as Archivium, served by OpenFreeMap (no key). */
const STYLES = { light: "https://tiles.openfreemap.org/styles/positron", dark: "https://tiles.openfreemap.org/styles/dark" };

/** With onPick, a click chooses a location; focus moves the camera. */
export const LocationMap = ({ pins, onPick, onPinClick, focus, className = "h-72" }: {
    pins: MapPin[]; onPick?: (latitude: number, longitude: number) => void; onPinClick?: (pin: MapPin) => void;
    focus?: MapPin | null; className?: string;
}) => {
    const container = useRef<HTMLDivElement>(null);
    const map = useRef<maplibregl.Map | null>(null);
    const pick = useRef(onPick);
    const [failed, setFailed] = useState(false);
    const { theme } = useTheme();
    const dark = theme === "dark" || (theme === "system" && window.matchMedia("(prefers-color-scheme: dark)").matches);

    const pinClick = useRef(onPinClick);

    useEffect(() => { pick.current = onPick; pinClick.current = onPinClick; }, [onPick, onPinClick]);

    useEffect(() => {
        try {
            map.current = new maplibregl.Map({ container: container.current!, style: STYLES[dark ? "dark" : "light"], center: MAP_CENTER, zoom: 12 });
        } catch {
            setFailed(true); // no WebGL: the lists still work
            return;
        }
        map.current.addControl(new maplibregl.NavigationControl(), "top-right");
        map.current.addControl(new maplibregl.ScaleControl({ unit: "metric" }), "bottom-left");
        map.current.on("click", (e) => pick.current?.(Number(e.lngLat.lat.toFixed(6)), Number(e.lngLat.lng.toFixed(6))));
        return () => { map.current?.remove(); map.current = null; };
    }, [dark]);

    useEffect(() => {
        if (!map.current) return;
        const markers = pins.map((pin) => {
            const text = document.createElement(pin.href ? "a" : "span");
            text.textContent = pin.label;
            text.className = "text-black";
            if (pin.href) text.setAttribute("href", pin.href);
            let dot: HTMLButtonElement | undefined;
            if (pin.color) {
                dot = document.createElement("button");
                dot.type = "button";
                dot.title = pin.label;
                dot.setAttribute("aria-label", pin.label);
                dot.dataset.testid = "venue-dot";
                dot.style.cssText = `width:16px;height:16px;border-radius:9999px;border:2px solid #fff;box-shadow:0 1px 4px rgba(0,0,0,.4);cursor:pointer;background:${pin.color}`;
                dot.addEventListener("click", (event) => { event.stopPropagation(); pinClick.current?.(pin); });
            }
            const marker = new maplibregl.Marker(dot ? { element: dot } : { color: "#4c1d95" }).setLngLat([pin.longitude, pin.latitude]);
            if (!dot) marker.setPopup(new maplibregl.Popup().setDOMContent(text));
            return marker.addTo(map.current!);
        });
        return () => markers.forEach((marker) => marker.remove());
    }, [pins, dark]);

    useEffect(() => {
        if (focus) map.current?.flyTo({ center: [focus.longitude, focus.latitude], zoom: 15 });
    }, [focus]);

    return (
        <div className={`relative w-full overflow-hidden rounded-xl border ${className}`}>
            <div ref={container} className="size-full" />
            {failed && <p role="alert" className="empty-state absolute inset-0">The map needs a browser with WebGL.</p>}
        </div>
    );
};
