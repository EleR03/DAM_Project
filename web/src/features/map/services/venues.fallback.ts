/** Iași museums from the Archivium seed data; shown only if OpenStreetMap does not answer. */
import type { VenuePoint } from "../types/venue.types";

export const FALLBACK_VENUES: VenuePoint[] = [
    {
        "id": "place-palace-culture-iasi",
        "name": "Palatul Culturii din Iasi",
        "address": "Piata Stefan cel Mare si Sfant 1",
        "category": "ART",
        "latitude": 47.157,
        "longitude": 27.5869
    },
    {
        "id": "place-union-museum-iasi",
        "name": "Muzeul Unirii",
        "address": "Strada Lapusneanu 14",
        "category": "ART",
        "latitude": 47.1689,
        "longitude": 27.5803
    },
    {
        "id": "place-galeria-cupola-iasi",
        "name": "Galeria de Arta Cupola",
        "address": "Strada Vasile Alecsandri 6",
        "category": "ART",
        "latitude": 47.1634,
        "longitude": 27.5845
    },
    {
        "id": "place-eminescu-statue-iasi",
        "name": "Statuia lui Mihai Eminescu",
        "address": "Piata Mihai Eminescu",
        "category": "ART",
        "latitude": 47.1742,
        "longitude": 27.5749
    }
];
