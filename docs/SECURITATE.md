# Securitate (CNF01–CNF07), CI/CD și deployment

## Cerințe și unde sunt implementate
| ID | Implementare | Observații |
|----|--------------|------------|
| CNF01 | `security/SecurityConfig`, `JwtAuthenticationFilter`, `AuthService` | access token JWT 15 min (în memorie în browser); refresh token 7 zile, cookie HttpOnly + SameSite=Strict, rotit la fiecare folosire, în DB doar SHA-256 |
| CNF02 | BCrypt cost 12, `UserAccount.passwordHash` | politică: 8–72 caractere, majusculă, cifră, caracter special |
| CNF03 | reguli pe rol în `SecurityConfig` | rolul se citește din DB, nu din parametri |
| CNF04 | profilul `prod`: HTTPS obligatoriu, HSTS; TLS oferit de Render | |
| CNF05 | Spring Data JPA cu parametri legați + Bean Validation pe cererile de autentificare | |
| CNF06 | `RateLimiter`: 5 încercări / 15 min pe IP+email, 30 pe IP; resetare parolă 3/h pe email; răspuns 429 | în memorie, pentru o singură instanță |
| CNF07 | `AccessGuard` (proprietar sau administrator), ciornele ascunse, datele de blocare a locurilor ascunse | |

## Modificări de API
`adminId`, `organizerId`, `userId` vin din token, nu din parametri. Permisiunile sunt în tabelele
`Role`, `Permission`, `RolePermission`. Rularea în IntelliJ: vezi `PORNIRE_INTELLIJ.md`.

## Deployment (Render + GitHub Actions)
1. Urcă conținutul acestui folder într-un repository GitHub, pe ramura `main`.
2. Render: New → Blueprint → alege repository-ul (citește `render.yaml`).
3. Completează `APP_PUBLIC_URL` (adresa serviciului, `https://...onrender.com`), `ADMIN_EMAIL`, `ADMIN_PASSWORD`.
4. Render → serviciu → Settings → copiază Deploy Hook.
5. GitHub → Settings → Secrets and variables → Actions → secret `RENDER_DEPLOY_HOOK`.
6. Push pe `main` (sau Re-run al pipeline-ului): teste → lint/build → imagine Docker → deploy.

E-mail pentru resetarea parolei (opțional): adaugă în Render `SPRING_MAIL_HOST`, `SMTP_PORT`, `SMTP_USER`,
`SMTP_PASSWORD`, `MAIL_FROM`. Fără ele, linkul de resetare nu se trimite. Verifică și dacă planul ales
permite conexiuni SMTP: planul gratuit Render blochează porturile 25, 465 și 587.

Planul gratuit are limitări (serviciul adoarme în inactivitate, baza de date gratuită expiră); pentru
demonstrația finală verifică pe render.com condițiile curente.

## Baza de date existentă
`ddl-auto=update` adaugă coloana `passwordHash` și tabela `AuthToken`. Conturile vechi nu au parolă:
o setează prin „Forgot password”. Emailurile trebuie să fie unice și scrise cu litere mici.

## Ce lipsește
Vezi `CERINTE.md`.
