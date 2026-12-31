# Arhitectură și stadiul față de „structura de bază”

## Straturi
- Java: `domain` (entități, `I*Repository`, `I*Service` + `*ServiceImpl`) → `application/rest` (`*RESTService`).
  Citiri: `/rest/data/...`; acțiuni de business: `/rest/service/...`; persoana autentificată: `/rest/me/...`.
- React (TypeScript), pe fiecare feature: `types` (DTO) → `services` (consumator REST) → `hooks` (controller) → pagini (view).

## Pagini
| Cod | Pagină | Stadiu |
|-----|--------|--------|
| P1–P7 | login, register, parolă, programme, căutare, filtre | gata |
| P8 | hartă | gata (OpenStreetMap, ca în Archivium, nu Google) |
| P9–P14, P16–P19 | detalii, favorite, istoric, locuri, checkout, bilete cu QR, comenzi | gata |
| P15 | plată | doar simulată |
| P20–P22 | cont, setări, ștergere | gata (notificări pe categorii în aplicație, fără e-mail) |
| O1–O6, O8–O16 | statistici, evenimente, hartă, locuri, participanți, validare, rapoarte | gata în mare parte; validare prin introducerea token-ului, nu cu camera; prețuri pe zone fixe (VIP +50%) |
| O7 | configurare sală | 3 modele, fără editor liber |
| O17–O18 | abonament, facturi | gata cu plată simulată; istoricul plăților nu este factură fiscală |
| O19–O21 | cont, setări, verificare firmă | gata (un singur document) |
| A1–A6, A9–A12 | dashboard, cereri, utilizatori, suspendare, evenimente, audit | gata, în formă simplă |
| A7–A8 | abonamente, plăți | gata (plată simulată) |
| A13 | notificări | gata, în aplicație |
| A14 | setări sistem | doar prețul abonamentului |

Lipsesc și: e-mail cu biletul, `EventOccurrence` (fiecare reprezentație este un eveniment),
Google OAuth, 2FA, confirmarea e-mailului.

## Sprint 5 (Presentation layer)
Consumatori REST, DTO, controllere UI (hooks), view-uri, controale, data binding, routing: în `web/src/features`.
Teste frontend Selenium: `e2e-tests`.

## Organizatori
Nu există sign up separat: participantul trimite cererea din **Profile → Become an organizer**, iar administratorul o aprobă.

## Ce face fiecare rol
- Participant: cumpără bilete, favorite, istoric, categorii urmărite; primește notificări despre evenimente noi și despre cererea de organizator.
- Organizator: publică evenimente, vede comenzile plătite și statisticile; nu cumpără; primește notificări de vânzări și de statut.
- Administrator: coordonează utilizatorii și cererile; primește notificare la fiecare cerere nouă.
Toate rolurile pornesc pe pagina de evenimente.

## Abonamente
- Primul eveniment publicat este gratuit (FREE_TRIAL); apoi MONTHLY (implicit 99 RON / 30 zile, modificabil de administrator).
- Neplată: PAST_DUE (zilele 0–3) → GRACE_PERIOD (până în ziua 10) → SUSPENDED (nu mai poate publica; evenimentele publicate rămân în vânzare).
- Plata este simulată (`payment.simulator`); pentru bani reali trebuie Stripe Billing cu webhook-uri.
