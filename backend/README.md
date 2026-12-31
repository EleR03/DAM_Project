# Elide Events – Backend (Sprint 4: REST API / Spring Data JPA / PostgreSQL)

Stack: **Java 17 + Spring Boot 2.7 + Spring MVC REST + PostgreSQL (+ React în sprinturile următoare)**.
Sprint 3 = persistență cu **Spring Data JPA**: interfețe care extind `JpaRepository<Entity, Integer>`, conexiune configurată în `application.properties`, servicii de workflow tranzacționale.

## Rulare
```bash
# 1) creează baza de date eliade_event în pgAdmin (src/test/resources/ScriptsDB.sql), user postgres/postgres
mvn test                    # testurile JUnit 5 pe PostgreSQL (Test_*REST* pornesc aplicația pe portul 8088)
mvn spring-boot:run         # pornește serviciile REST: http://localhost:8088/elide/rest/...
```

## Maparea pe template-ul de curs (msd.t2_c4.spring_domain)

| Template (Scrum)                                   | Elide Events                                              |
|----------------------------------------------------|-----------------------------------------------------------|
| `Project` (root) + `Release`, `Feature`            | `Event` (root) + `TicketType`, `EventSeat`                |
| `Team` (root) + `Member`                           | `Hall` (root) + `Seat`; `UserAccount` (entitate)          |
| `Sprint` + `Task`                                  | `SeatHold` + `SeatHoldItem`; `Order` + `OrderItem`; `Ticket` |
| Value objects (enum-uri)                           | `EventStatus`, `SeatStatus`, `HoldStatus`, `OrderStatus`, `TicketStatus`, `TicketScanResult`, `UserRole`, `AccountStatus` |
| `ProjectEntityFactoryBase`                         | `EventEntityFactoryBase` (+ `IEventEntityFactory`)        |
| `ProjectEntityRepositoryBase`                      | `I*Repository extends IEntityRepository<T>` → `JpaRepository<T,Integer>` (Spring Data generează implementarea) |
| `ValidatingProjectDomainService`                   | `ValidatingEventDomainServiceImpl`                        |
| `SummarizingProjectDomainService`                  | `SummarizingEventDomainServiceImpl` (câmpuri calculate)   |
| `ConsolidatingProjectCurrentReleaseView...`        | `ConsolidatingEventSalesViewDomainServiceImpl` (`EventSalesView`) |
| `PlanningProjectBusinessWorkflowService` (Facade)  | `EventTicketingBusinessWorkflowServiceImpl`               |
| `AppScanConfig`                                    | `org.elide.spring.org.elide.events.AppScanConfig`                   |
| `Test1..Test6`                                     | `Test1..Test7` din `src/test` (Test5 = concurență: 200 thread-uri pe același loc, 500 cereri pentru ultimele 50 de locuri, 5 din 8 locuri rămase, 20 de porți care scanează același bilet; Test6 = anulare vs ștergere eveniment; Test7 = limita de bilete per utilizator)                             |

## Agregate
- **Event** – root; componente: `TicketType`, `EventSeat` (loc pentru UN eveniment: AVAILABLE/HELD/SOLD/BLOCKED).
- **Hall** – root; componente: `Seat`. `Venue` e entitate referită.
- **SeatHold** – root; componente: `SeatHoldItem` (blocare de 10 minute).
- **Order** – root; componente: `OrderItem`. `Ticket` – entitate (QR token aleator).

## Reguli de business implementate
**Validare** (`IValidatingEventDomainService`): anotări JavaBean Validation pe `Event`, `TicketType`, `Order`, `OrderItem`
(titlu 3–200 caractere, `@Future` pe start, end > start, preț ≥ 0, ≥ 1 loc și ≥ 1 tip de bilet, comandă cu ≥ 1 loc) + regulă de agregat.

**Calcul** (`ISummarizing…`, `IPricing…`, `IConsolidating…`):
- `Event`: availableCount / heldCount / soldCount / blockedCount, `occupancyRate = vândute / capacitate × 100` (2 zecimale)
- `Order`: total = suma prețurilor locurilor
- view `EventSalesView`: capacitate, vândute, scanate, neprezentate, venit brut, grad ocupare

**Workflow** (`IEventTicketingBusinessWorkflowService`):
0. `approveOrganizer` (administratorul aprobă organizatorul: PENDING → ACTIVE)
1. `createDraftEvent` (organizator ACTIV sau PENDING; ciorna se poate pregăti înainte de aprobare) → 2. `publishEvent` (**blocat dacă organizatorul nu are contul aprobat**) / `reduceCategoryCapacity` (capacitatea unei categorii nu scade sub biletele vândute + rezervate) / `rescheduleEvent` (după publicare, fără modificare dacă există locuri vândute/blocate)
3. `holdSeats` (10 min, tot-sau-nimic, `SeatNoLongerAvailableException` = 409; maxim `MAX_TICKETS_PER_USER` = 8 bilete/utilizator/eveniment, rezervate + cumpărate, `TicketLimitExceededException`) → 4. `createOrder`
5. `startPayment` (**înainte de a încasa cardul**: dacă cele 10 minute au expirat, plata e respinsă cu `PaymentRejectedException` și banii nu se extrag; altfel comanda trece în PAYMENT_PROCESSING și locurile sunt protejate încă `PAYMENT_GRACE_MINUTES` = 5 min) → `confirmPayment` (locuri SOLD + bilete cu QR) / `failPayment` (locuri eliberate) → 6. `expireHolds` (jobul periodic)
7. `validateTicket` (VALID / ALREADY_USED / INVALID / WRONG_EVENT / CANCELLED) → 8. `getEventSalesReport`

**Anulare vs. ștergere eveniment**
- `cancelEvent` (operațional): permis oricând înainte de COMPLETED, **indiferent de biletele vândute**. Idempotent. Flux de compensare:
  evenimentul → CANCELLED; rezervările active și locurile HELD sunt eliberate; comenzile PENDING → CANCELLED;
  biletele ISSUED → REFUNDED (scanerul răspunde CANCELLED); comenzile PAID → REFUNDED și se returnează lista lor, ca stratul de plăți (Stripe, sprint viitor) să trimită rambursările.
  Nu se anulează un eveniment COMPLETED sau care s-a terminat deja.
- `deleteEvent` (ștergere de date): permis doar dacă **nu există bilete vândute** (altfel se pierde evidența financiară); rezervările active sunt eliberate.

## Persistență (Sprint 3)
- `application.properties`: `spring.datasource.url=jdbc:postgresql://localhost:5432/eliade_event`, `postgres/postgres`, pool HikariCP,
  `spring.jpa.hibernate.ddl-auto=update`. Suprascriere fără editare: `-Dspring.datasource.url=... -Dspring.datasource.username=... -Dspring.datasource.password=...`.
- Repository-uri: `IEntityRepository<T> extends JpaRepository<T,Integer>` (`@NoRepositoryBean`) + metode `default` (`getByIdOrNull`, `add`, `update`, `remove`, `size`, `toCollection`);
  interogări derivate din nume (`findByStatus`, `findByVenueCity`, ...), `@Query` + `@Param` (`findByTitleContaining`, numărări, id-uri scalare),
  `@Lock(PESSIMISTIC_WRITE)` (`UserAccount`, `Ticket.findByQrTokenForUpdate`) și `Event.getByIdForUpdate` (query nativ `select ... for update`).
- Entități: `@Entity`, `@Enumerated`, agregate cu `@OneToMany(mappedBy, EAGER, cascade=ALL, orphanRemoval)`; id-uri generate de bază
  (nu mai sunt locale agregatului). `Order` are numele JPQL `SalesOrder` (tabela `orders`).
- Listeners: `OrderComputationListener` (total calculat la insert/update), `DomainAuditListener` (audit ADDED/UPDATED/DELETED).
- `ITransactionManager`/`SpringTransactionManager`: `TransactionTemplate` peste `JpaTransactionManager` (configurat de Spring Boot); repository-urile Spring Data
  participă la aceeași tranzacție; pașii de workflow se alătură tranzacției apelantului (REQUIRED).
- Fiecare pas de workflow = o tranzacție. `holdSeats`, `createOrder`, `confirmPayment`, `cancelEvent` blochează rândul `Event`
  (`SELECT ... FOR UPDATE`), deci niciun loc nu e blocat/vândut de două ori; `validateTicket` blochează rândul biletului
  (un singur VALID chiar dacă 20 de porți scanează simultan). `createOrder` verifică că locurile din hold sunt încă HELD de acel hold.
  Cazurile „refuz dar păstrăm efectul” (hold expirat la `startPayment`/`createOrder`/`confirmPayment`) fac commit, apoi aruncă excepția.
- Teste noi: `Test8_JpaRepositoriesTest`, `Test9_TransactionIntegrityTest`; Test1–7 adaptate (locurile se adresează prin poziție, nu prin id fix).


## Sprint 4 – REST API (DTO model + RESTful services)
Șablon: `msd.t3_c7` (RestController-e) și `msd.t3_c8` (POST + `@RequestParam`). Base URL: `http://localhost:8088/elide`.

**DTO model cu serializare `@Json`** (entitățile sunt DTO-urile, ca în c7/c8):
- `@JsonManagedReference` pe `@OneToMany` din root + `@JsonBackReference` pe `@ManyToOne` din componentă: `Event.ticketTypes/eventSeats`, `Hall.seats`, `Order.items`, `SeatHold.items`.
- `@JsonIgnoreProperties` (`ignoreUnknown` pe entități; `Event.hall` fără `seats`), `@JsonProperty` + `@JsonCreator` pe view-urile imutabile `EventSalesView` și `TicketValidationView`.
- `IEventDTOFactory` / `EventDTOFactory`: `toDTO` = evenimentul fără componente (pentru colecție).

**Servicii REST** (`org.elide.events.application.rest`, `@RestController` + `@RequestMapping`):
- `EventRESTDataService` – `/rest/data/events`: GET (`?status`, `?organizerId`, `?text`), GET `/{id}` (agregat), POST (ciornă prin `createDraftEvent`), DELETE `/{id}` (`deleteEvent`).
- `EventTicketingWorkflowRESTService` – `/rest/service/workflow`: `approveOrganizer`, `createDraftEvent`, `publishEvent`, `reduceCategoryCapacity`, `rescheduleEvent`, `cancelEvent`, `holdSeats`, `createOrder`, `startPayment`, `confirmPayment`, `failPayment`, `expireHolds`, `validateTicket` (POST, parametri în query), `getEventSalesReport/{eventId}` (GET). Fără `@Transactional` pe controller: fiecare pas e deja o tranzacție.
- `RestExceptionHandler`: loc ocupat / limită bilete → 409, plată respinsă → 402, regulă de business → 422, validare → 400.

**Teste REST** (`RestTemplate`): `Test_EventRESTDataService`, `Test_EventTicketingWorkflowRESTService` (aprobare → ciornă → publicare → hold → comandă → plată → scanare → raport → anulare).

## Ce rămâne pentru sprinturile următoare
- RBAC pe server, Stripe + webhook, Redis, React.
