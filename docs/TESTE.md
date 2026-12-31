# e2e-tests și load-tests: ce sunt și dacă trebuie

Niciunul nu este necesar ca să pornești aplicația.

| Folder | Ce face | Trebuie? |
|--------|---------|----------|
| `backend/src/test` | teste JUnit pentru domeniu și REST | da |
| `e2e-tests` | Selenium: un browser face singur înregistrare, aprobare, publicare, cumpărare | da: Sprint 5 cere teste pentru frontend („e.g. Selenium”) |
| `load-tests/browse.js` | scenariu k6 cu 200 de utilizatori simultani (doar citire) | nu pentru Sprint 5; da dacă vrei să demonstrezi CNF10 |

## Rulare e2e
Necesar: Google Chrome, aplicația pornită (Backend + `npm run dev`), administratorul creat.

În terminalul IntelliJ (PowerShell), din `elide-events`:

    $env:ADMIN_EMAIL="admin@elide.test"; $env:ADMIN_PASSWORD="Admin#12345"

Apoi în fereastra Maven, proiectul `elide-events-e2e` → Lifecycle → `test`
(din terminal, dacă ai Maven instalat: `mvn -f e2e-tests/pom.xml test`).
Variabilele de mediu trebuie văzute de procesul Maven, deci varianta din terminal e cea sigură.
Testele creează date noi în baza de date la fiecare rulare.

## Rulare load test
Instalează k6 (`winget install k6`), pornește backend-ul, apoi:

    k6 run load-tests/browse.js

`p(95)<2000` înseamnă că 95% din cereri trebuie să răspundă sub 2 secunde.
