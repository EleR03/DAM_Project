# Pornire în IntelliJ IDEA

Necesare: JDK 17, Node.js 22, PostgreSQL 16 (sau Docker).

1. Dezarhivează și alege **File → Open** pe folderul `elide-events` (nu pe `backend`).
2. Click dreapta pe `backend/pom.xml` → **Add as Maven Project**. Faci la fel cu `e2e-tests/pom.xml`.
3. **File → Project Structure → Project → SDK**: 17.
4. Baza de date, una din variante:
   - Docker: `docker compose up -d` în terminalul din IntelliJ;
   - PostgreSQL instalat: `CREATE DATABASE eliade_event;`, utilizator `postgres`, parolă `postgres`
     (altă parolă: modifici `backend/src/main/resources/application.properties`).
5. Sus, la configurații, alege **Backend** și apasă Run. API-ul: http://localhost:8088/elide/rest/health
6. Frontend, în Terminal: `cd web`, apoi `npm ci`, apoi `npm run dev`. Deschide http://localhost:5173
   (în IntelliJ Ultimate există și configurația **Frontend**).

După actualizare rulează din nou `npm ci` în `web` (sunt librării noi) și repornește Backend.

Administrator local: `admin@elide.test` / `Admin#12345` (din configurația Backend; doar pentru dezvoltare).

## Scenariu de demonstrație
1. Sign up (participant). 2. Profile → Become an organizer → completează datele și documentul.
3. Login **Administrator** → Administration → Requests → Approve.
4. Login organizator → My shows → Halls → Add show → Drafts → Publish.
5. Alt participant: Profile → Notifications (alege categoria) → Events → locuri → Pay (demo) → My tickets.

## Teste
- Backend (baza pornită, aplicația **oprită**): fereastra Maven → elide-events-backend → Lifecycle → `verify`.
- Selenium (aplicația pornită, Chrome instalat): în Terminal, cu variabilele `ADMIN_EMAIL` și `ADMIN_PASSWORD` setate,
  rulezi Maven pe `e2e-tests/pom.xml` cu goal `test` și `-Dbase.url=http://localhost:5173`.
