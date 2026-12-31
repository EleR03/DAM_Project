# Stadiul cerințelor nefuncționale și lipsuri

„Implementat” înseamnă că există în cod. Backend-ul se verifică prin pipeline; performanța nu a fost măsurată.

| ID | Stadiu | Detalii / ce lipsește |
|----|--------|------------------------|
| CNF01–03, 05–07 | implementat | vezi SECURITATE.md |
| CNF04 | implementat în configurație | HTTPS există după deployment |
| CNF08 | parțial | lazy loading, compresie; nemăsurat |
| CNF09 | parțial | indexuri, program fără încărcarea locurilor; nemăsurat |
| CNF10 | nedemonstrat | există scriptul `load-tests/browse.js` (200 utilizatori, doar citire) |
| CNF11, 13 | implementat | blocare pe rândul evenimentului în tranzacție |
| CNF12 | parțial | program și bilete paginate; istoricul, statisticile, utilizatorii și `/rest/data/events` nu |
| CNF14 | implementat | job la 30 s |
| CNF15–16 | implementat pentru fluxul demo | nu există procesator de plăți real |
| CNF17 | lipsește | planul gratuit Render nu are backup |
| CNF18–21 | parțial | mesaje și validări; formularul de eveniment se bazează pe validarea serverului și a browserului |
| CNF22 | netestat | verificat automat doar în Chromium |
| CNF23–24 | parțial | layout adaptiv, butoane accesibile din tastatură; fără audit complet |
| CNF25 | parțial | etichete ARIA; contrastul nu a fost auditat |
| CNF26–27 | implementat | straturi domain / services / REST; feature-uri pe 4 straturi în React |
| CNF28 | parțial | limitarea încercărilor e în memorie: o singură instanță |
| CNF29 | parțial | loguri în consolă; fără colectare centralizată / Sentry |
| CNF30–31 | lipsește | fără monitorizare și procedură de restaurare |
| CNF32 | parțial | mesaje de eroare în interfață |

## Câți utilizatori poate ține
Nu se știe până la un test de încărcare. Planul gratuit Render are 0,1 CPU și 512 MB, serviciul adoarme după
15 minute fără trafic, iar baza de date gratuită expiră după 30 de zile și nu are backup. Estimarea mea: nu va
îndeplini CNF10, iar login-ul (BCrypt cost 12) poate dura câteva secunde. Pentru 200 de utilizatori ia cel puțin
1 CPU / 2 GB, apoi rulează `k6`. Atenție: login-ul este limitat la 30 de încercări / 15 min pe adresă IP, deci
o sală de curs aflată în spatele aceleiași adrese poate fi blocată.

## Funcționalități
Stadiul pe fiecare pagină din „structura de bază” și ce lipsește: `STRUCTURA.md`.
