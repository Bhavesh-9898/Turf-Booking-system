# Turf Reservation System
## File-by-File Reference Guide

**Version:** 1.0.0  
**Application:** TurfDesk (`turf-desk-reservation`)  
**Document date:** 15 December 2026  
**Purpose:** Explains the role and responsibility of every file in the project.

---

## Table of Contents

1. [How to Read This Guide](#1-how-to-read-this-guide)
2. [Root and Build Files](#2-root-and-build-files)
3. [Documentation and SQL Files](#3-documentation-and-sql-files)
4. [Application Entry and Configuration Java Files](#4-application-entry-and-configuration-java-files)
5. [REST API Controllers](#5-rest-api-controllers)
6. [Web Controllers](#6-web-controllers)
7. [DTOs and Form Objects](#7-dtos-and-form-objects)
8. [Entities and Enums](#8-entities-and-enums)
9. [Exceptions and Error Handling](#9-exceptions-and-error-handling)
10. [Repositories](#10-repositories)
11. [Security Components](#11-security-components)
12. [Service Layer](#12-service-layer)
13. [Resources Configuration Files](#13-resources-configuration-files)
14. [JSP View Files](#14-jsp-view-files)
15. [Test Files](#15-test-files)

---

## 1. How to Read This Guide

The project follows a layered Spring Boot architecture:

```
JSP views / REST clients
        -> Controllers (web + API)
        -> Services (business logic)
        -> Repositories (Spring Data JPA)
        -> Entities -> MySQL tables
```

Each section below lists the files in that layer and explains:

- **Responsibility** — what the file is for in the project.
- **Key details** — important methods, routes, rules or contents.

IDE metadata files (`.settings/`, `.project`, `.classpath`) are also listed briefly for
completeness, though they do not affect runtime behavior.

---

## 2. Root and Build Files

| File | Responsibility | Key details |
|---|---|---|
| `pom.xml` | Maven project descriptor and dependency management | Parent `spring-boot-starter-parent` 3.3.5; artifact `turf-desk-reservation` version `1.0.0`; packaging `war`; dependencies: web, data-jpa, security, security-taglibs, validation, MySQL connector, JSP/Jasper (provided), JJWT 0.12.5, H2 (test), spring-boot-starter-test; Spring Boot Maven plugin; final WAR `target/turf-desk-reservation-1.0.0.war`. |
| `mvnw` | Maven Wrapper launcher for Unix/macOS | Downloads/uses the pinned Maven distribution so Maven need not be installed globally. |
| `mvnw.cmd` | Maven Wrapper launcher for Windows | Same as above for Windows cmd/PowerShell (`.\mvnw.cmd spring-boot:run`, `test`, `package`). |
| `.mvn/wrapper/maven-wrapper.properties` | Maven Wrapper configuration | Declares Maven distribution URL/version used by the wrapper scripts. |
| `.mvn/wrapper/maven-wrapper.jar` (if present) | Maven Wrapper bootstrap JAR | Downloads and launches the configured Maven distribution. |
| `.gitignore` | Git ignore rules | Excludes build output (`target/`), IDE files and local artifacts from version control. |
| `.gitattributes` | Git line-ending rules | Normalizes text line endings for cross-platform development. |
| `.project` | Eclipse/STS project metadata | Project name, natures and builders used when importing into Eclipse/Spring Tool Suite. |
| `.classpath` | Eclipse/STS classpath configuration | Source folders, libraries and output folders used by the IDE. |
| `.settings/` | Eclipse/STS workspace settings | Compiler, encoding and facet configuration for the IDE project. |
| `app.log` | Runtime log output from a previous run | Contains Spring Boot startup, Hibernate SQL logging and shutdown messages; not part of the application runtime logic. |
| `README.md` | Project overview and quick-start guide | Summarizes stack, roles, setup steps, database design, security, API endpoints, web pages, validation and tests. |

---

## 3. Documentation and SQL Files

| File | Responsibility | Key details |
|---|---|---|
| `sql/turf_desk_sample_data.sql` | Complete MySQL database setup and sample dataset | Creates database `turf_desk_db`, tables `users`, `venues`, `time_slots`, `bookings`, `notifications`; inserts admin, 25 owners, demo user, 25 Maharashtra venues, hourly slots for today/tomorrow and one confirmed booking; safe to re-run with `INSERT IGNORE`. |
| `docs/TurfDesk.postman_collection.json` | Postman API test collection | Contains folders/requests for authentication, venue CRUD, slot generation, booking, cancellation, cleanup and `401`/`403` security checks; stores JWTs in collection variables. |
| `docs/TurfDesk-Documentation.md` | Full project documentation (Markdown) | Detailed guide covering architecture, database, security, API, notifications, setup, testing and troubleshooting. |
| `docs/TurfDesk-Documentation.html` | Styled HTML rendering of project documentation | Print-ready HTML used to generate the PDF version. |
| `docs/TurfDesk-Documentation.pdf` | Full project documentation (PDF) | 21-page A4 PDF version of the project guide. |
| `docs/TurfDesk-File-Reference.md` | File-by-file reference guide (Markdown) | This document describing every project file. |
| `docs/TurfDesk-File-Reference.html` | Styled HTML rendering of file reference | Print-ready HTML used to generate the file-reference PDF. |
| `docs/TurfDesk-File-Reference.pdf` | File-by-file reference guide (PDF) | PDF version of this file reference. |

---

## 4. Application Entry and Configuration Java Files

### `src/main/java/com/reservation/TurfDeskApplication.java`
- **Responsibility:** Spring Boot entry point.
- **Details:** Annotated with `@SpringBootApplication`; `main()` delegates to
  `SpringApplication.run()`. Extends `SpringBootServletInitializer` and overrides
  `configure()` so the WAR can also be deployed to an external Servlet container
  (Tomcat 10+).

### `src/main/java/com/reservation/config/SecurityConfig.java`
- **Responsibility:** Defines the two Spring Security filter chains and shared security beans.
- **Details:**
  - `passwordEncoder()` — `BCryptPasswordEncoder` bean for hashing/verifying passwords.
  - `authenticationManager()` — exposes Spring's `AuthenticationManager` for API login.
  - `apiSecurityFilterChain()` (`@Order(1)`, matches `/api/**`) — stateless JWT API chain;
    CSRF disabled; permits login/register and public `GET /api/v1/venues/**`; restricts
    venue writes to OWNER/ADMIN, booking delete to ADMIN, `/api/v1/admin/**` to ADMIN;
    JSON 401/403 handlers; adds `JwtAuthenticationFilter`.
  - `webSecurityFilterChain()` (`@Order(2)`) — session form-login chain for JSP pages;
    public pages `/`, `/login`, `/register`, `/venues/**`, static assets; `/owner/**`
    OWNER/ADMIN; `/admin/**` ADMIN; CSRF enabled (ignored only for `/api/**`); logout at
    `POST /logout`; adds JWT filter so Bearer tokens also work on pages.
  - `roleBasedSuccessHandler()` — redirects after form login: ADMIN → `/admin/venues`,
    OWNER → `/owner/dashboard`, USER → `/`.

### `src/main/java/com/reservation/config/CustomUserDetailsService.java`
- **Responsibility:** Bridges application `User` records to Spring Security `UserDetails`.
- **Details:** Implements `UserDetailsService.loadUserByUsername(email)`; looks up user
  case-insensitively via `UserRepository`; builds Spring `User` with email, BCrypt hash
  and `ROLE_<ROLE>` authority (e.g. `ROLE_ADMIN`, `ROLE_OWNER`, `ROLE_USER`); throws
  `UsernameNotFoundException` when missing. Used by both form login and JWT filter.

### `src/main/java/com/reservation/config/DataSeeder.java`
- **Responsibility:** Idempotent demo-data bootstrap on application startup (non-test profile).
- **Details:** Implements `CommandLineRunner`; annotated `@Component` and
  `@Profile("!test")`. Ensures accounts `admin@example.com`, `owner@example.com`,
  `user@example.com` (password `password123`), venue "GreenField 5-a-Side Turf",
  hourly slots 08:00–20:00 for today/tomorrow, and one demo booking if the bookings
  table is empty. Uses `PasswordEncoder` to hash passwords.

### `src/main/java/com/reservation/config/NotificationScheduler.java`
- **Responsibility:** Background reminder job for upcoming confirmed bookings.
- **Details:** `@Component`, `@EnableScheduling`; `sendUpcomingBookingReminders()` runs
  every 60 seconds (`@Scheduled(fixedRate = 60_000)`) inside a transaction. Queries
  confirmed bookings whose slot starts 29–31 minutes from now via
  `BookingRepository.findConfirmedBookingsInTimeWindow()`. Skips bookings that already
  have a notification (`NotificationRepository.findRelatedBookingIds()`). Creates a
  "Reminder: ... arrive 15 minutes early ..." `Notification` for `booking.getUser()`
  (the booking customer, never the venue owner) with `relatedBookingId = booking.id`.

---

## 5. REST API Controllers

All API controllers are annotated `@RestController` and return JSON. Errors are handled
by `GlobalExceptionHandler`.

### `src/main/java/com/reservation/controller/api/AuthRestController.java`
- **Responsibility:** JWT authentication and account API under `/api/v1/auth`.
- **Endpoints:**
  - `POST /login` — validates `LoginRequest`, authenticates via `AuthenticationManager`,
    returns `AuthResponse` (JWT, `Bearer`, expiry seconds, user profile).
  - `POST /register` — validates `RegisterRequest`, creates USER/OWNER via
    `UserService.register()`, returns `201 Created` with token + profile.
  - `GET /me` — returns current authenticated user's `UserProfileResponse`.
  - `POST /logout` — returns message that JWT logout is client-side token discard.
- **Details:** `buildResponse()` creates token using `JwtService.generateToken()`.

### `src/main/java/com/reservation/controller/api/VenueRestController.java`
- **Responsibility:** Venue and time-slot API under `/api/v1/venues`.
- **Endpoints:**
  - `GET /` — search active venues with optional `type` and `city` filters.
  - `GET /{id}` — venue details by id.
  - `POST /` — create venue for current OWNER/ADMIN (`201`).
  - `PUT /{id}` — update venue (owner of venue or admin).
  - `DELETE /{id}` — delete venue (`204`; blocked if bookings exist).
  - `GET /{id}/slots?date=YYYY-MM-DD` — slots for a date (defaults today) with
    availability flag.
  - `POST /{id}/slots/generate` — bulk-generate hourly slots (`201`).
- **Details:** Resolves authenticated actor through `UserService.getByEmail()`;
  delegates business logic to `VenueService` and `TimeSlotService`.

### `src/main/java/com/reservation/controller/api/BookingRestController.java`
- **Responsibility:** Booking API under `/api/v1/bookings`.
- **Endpoints:**
  - `POST /` — create booking from `{slotId}` for authenticated user (`201 Created`);
    returns `409` if slot already booked.
  - `GET /my` — list current user's bookings.
  - `GET /{id}` — single booking (booker, venue owner or admin only).
  - `PATCH /{id}/cancel` — cancel booking.
  - `DELETE /{id}` — hard delete booking (ADMIN only; `204`).
- **Details:** Delegates to `BookingService`; maps current `UserDetails` principal to
  `User` entity.

---

## 6. Web Controllers

These controllers return JSP view names or redirects and are part of the server-rendered
browser UI.

### `src/main/java/com/reservation/controller/web/HomeController.java`
- **Responsibility:** Public pages for browsing venues and viewing slots.
- **Routes:**
  - `GET /` — loads active venues filtered by optional `type`/`city`, returns `index` view.
  - `GET /venues/{id}?date=` — loads venue details and slots for selected date (default
    today), returns `venue-detail` view.

### `src/main/java/com/reservation/controller/web/AuthController.java`
- **Responsibility:** Custom register/login page handlers (login POST is handled by
  Spring Security).
- **Routes:**
  - `GET /login` — shows `login.jsp`.
  - `GET /register` — shows registration form.
  - `POST /register` — validates `RegisterRequest`, calls `UserService.register()`;
    on validation/business error redisplays form with error message; on success
    redirects to `/login` with success flash message.

### `src/main/java/com/reservation/controller/web/BookingWebController.java`
- **Responsibility:** Browser booking actions under `/bookings`.
- **Routes:**
  - `GET /bookings/my` — current user's bookings (`my-bookings.jsp`).
  - `POST /bookings/book` — books a slot for authenticated user, redirects to
    `/bookings/my` on success or back to venue detail with error flash on failure.
  - `POST /bookings/{id}/cancel` — cancels own/owned booking, redirects to
    `/bookings/my` with success/error flash.

### `src/main/java/com/reservation/controller/web/OwnerWebController.java`
- **Responsibility:** Owner dashboard and owner venue/slot management under `/owner`.
- **Routes:**
  - `GET /owner/dashboard` — own venues, owner reservations, venue types, today's date.
  - `GET /owner/venues/new`, `POST /owner/venues` — create venue form/save.
  - `GET /owner/venues/{id}/edit`, `POST /owner/venues/{id}` — edit/update own venue.
  - `POST /owner/venues/{id}/delete` — delete own venue (blocked if bookings exist).
  - `POST /owner/venues/{id}/slots` — generate hourly slots for a date/hour range.
- **Details:** Validates `VenueForm` with `@Valid`; renders shared `venue-form.jsp`;
  catches `RuntimeException` to display friendly flash messages; enforces ownership
  via `VenueService.assertCanManage()`.

### `src/main/java/com/reservation/controller/web/AdminWebController.java`
- **Responsibility:** Admin management pages under `/admin` (all routes require ADMIN).
- **Routes:**
  - `GET /admin` / `GET /admin/` — redirect to `/admin/venues`.
  - `GET /admin/venues` — list all venues including inactive with type/city filters.
  - `GET /admin/venues/new`, `POST /admin/venues` — create venue.
  - `GET /admin/venues/{id}/edit`, `POST /admin/venues/{id}` — edit/update venue.
  - `POST /admin/venues/{id}/delete` — delete venue if no bookings.
  - `POST /admin/venues/{id}/toggle` — activate/deactivate venue via `VenueService.setActive()`.
  - `GET /admin/slots` — list slots for selected venue/date.
  - `POST /admin/slots` — create a single slot from `SlotForm`.
  - `GET /admin/slots/{id}/edit`, `POST /admin/slots/{id}` — edit/update slot.
  - `POST /admin/slots/{id}/delete` — delete slot if no booking history.
  - `POST /admin/slots/generate` — bulk generate hourly slots.
  - `GET /admin/bookings` — list all bookings with user/venue details.
  - `POST /admin/bookings/{id}/cancel` — cancel any booking.
- **Details:** Uses `VenueService`, `TimeSlotService`, `BookingService`, `UserService`;
  renders admin JSPs and shared `venue-form.jsp`.

### `src/main/java/com/reservation/controller/web/NotificationWebController.java`
- **Responsibility:** Notification page and read actions for logged-in web users.
- **Routes:**
  - `GET /notifications` — lists notifications newest-first, adds unread count, returns
    `notifications.jsp`.
  - `POST /notifications/{id}/read` — marks one notification read (checks ownership);
    redirects back with error flash if not found/unauthorized.
  - `POST /notifications/read-all` — marks all current user's unread notifications read.
- **Details:** Resolves current `User` via principal email and `UserService`.

### `src/main/java/com/reservation/controller/web/GlobalModelAttributes.java`
- **Responsibility:** Global `@ControllerAdvice` adding data to every web view.
- **Details:** `@ModelAttribute("unreadNotificationCount")` returns `0L` when
  unauthenticated, otherwise looks up the current user and returns
  `NotificationService.getUnreadCount(user)`; failures safely default to `0L`. Used by
  `header.jsp` to render the red notification badge.

---

## 7. DTOs and Form Objects

DTOs isolate API/form payloads from database entities. Java records are immutable API
payloads/responses; mutable beans are used for JSP form binding.

### `src/main/java/com/reservation/dto/ApiErrorResponse.java`
- **Responsibility:** Standard JSON error payload returned by API exception handlers/handlers.
- **Details:** Record with `status`, `error`, `message`, `timestamp`, optional
  `fieldErrors` map; convenience 3-arg constructor fills `Instant.now()`.

### `src/main/java/com/reservation/dto/AuthResponse.java`
- **Responsibility:** Response body for login/registration.
- **Details:** Contains `token`, `tokenType` ("Bearer"), `expiresInSeconds`, and nested
  `UserProfileResponse user`.

### `src/main/java/com/reservation/dto/UserProfileResponse.java`
- **Responsibility:** Safe public user representation.
- **Details:** `id`, `name`, `email`, `role`; `from(User)` factory; never exposes
  password hash.

### `src/main/java/com/reservation/dto/LoginRequest.java`
- **Responsibility:** Validated login payload for `POST /api/v1/auth/login`.
- **Details:** Record with `@NotBlank`/`@Email` email and `@NotBlank`/`@Size(min=6)`
  password.

### `src/main/java/com/reservation/dto/RegisterRequest.java`
- **Responsibility:** Shared registration payload for web form and REST endpoint.
- **Details:** Mutable bean with `@NotBlank` name, `@Email` email, `@Size(6..100)`
  password, `@NotNull` `Role` defaulting to `USER`; role is restricted to USER/OWNER
  in `UserService.register()`.

### `src/main/java/com/reservation/dto/CreateVenueRequest.java`
- **Responsibility:** Venue create/update payload for REST API.
- **Details:** Record with validation: name 1–150, `VenueType type` required, address
  ≤255, city ≤100, hourlyRate `@DecimalMin("0.01")`, optional description.

### `src/main/java/com/reservation/dto/VenueForm.java`
- **Responsibility:** Mutable JSP form-backing bean for admin/owner venue create/edit.
- **Details:** Validation annotations similar to `CreateVenueRequest` plus description
  ≤2000; `from(Venue)` pre-populates edit form; `toCreateRequest()` converts to service
  DTO; carries `id` and `active`.

### `src/main/java/com/reservation/dto/GenerateSlotsRequest.java`
- **Responsibility:** Bulk slot generation payload (`POST /venues/{id}/slots/generate`).
- **Details:** `slotDate` required/future-or-present, `startHour` 0–23, `endHour` 1–24.

### `src/main/java/com/reservation/dto/SlotForm.java`
- **Responsibility:** Mutable form bean for admin single-slot create/edit pages.
- **Details:** Validates venueId, slotDate (`@FutureOrPresent`), startHour/endHour ranges
  and price ≥0.01; `from(TimeSlot)` maps entity to form, converting end time 23:59/MIDNIGHT
  to endHour 24.

### `src/main/java/com/reservation/dto/TimeSlotResponse.java`
- **Responsibility:** Slot API response including availability.
- **Details:** Record with id, venueId, slotDate, startTime, endTime, price and
  `available` boolean; `from(slot, available)` factory.

### `src/main/java/com/reservation/dto/VenueResponse.java`
- **Responsibility:** Venue API/web response DTO.
- **Details:** Record with id, name, type, `typeLabel` display name, address, city,
  hourlyRate, description, ownerName, active; `from(Venue)` factory.

### `src/main/java/com/reservation/dto/CreateBookingRequest.java`
- **Responsibility:** Booking creation payload.
- **Details:** Record `{ @NotNull Long slotId }`.

### `src/main/java/com/reservation/dto/BookingResponse.java`
- **Responsibility:** Booking API response DTO.
- **Details:** Flattens booking + slot + venue + user into id, slotId, venueId/name/city,
  userName, date/time, price, status, createdAt, cancelledAt; `from(Booking)` factory.

---

## 8. Entities and Enums

### `src/main/java/com/reservation/entity/User.java`
- **Responsibility:** JPA entity for table `users` (all account types).
- **Details:** Fields `id`, `name`, `email` (unique), `passwordHash`, `role` (enum
  string), `createdAt`; `@OneToMany` lazy collections `venues` (owned venues) and
  `bookings` (user's bookings).

### `src/main/java/com/reservation/entity/Venue.java`
- **Responsibility:** JPA entity for table `venues`.
- **Details:** Fields `id`, `owner` (`@ManyToOne` → User), `name`, `type` (`VenueType`),
  `address`, `city`, `hourlyRate`, `description`, `active` (`is_active`), `createdAt`;
  `@OneToMany` lazy `slots`.

### `src/main/java/com/reservation/entity/TimeSlot.java`
- **Responsibility:** JPA entity for table `time_slots`.
- **Details:** Fields `id`, `venue` (`@ManyToOne`), `slotDate`, `startTime`, `endTime`,
  `price`; unique constraint `uq_venue_date_start (venue_id, slot_date, start_time)`;
  `@OneToMany` lazy `bookings`.

### `src/main/java/com/reservation/entity/Booking.java`
- **Responsibility:** JPA entity for table `bookings`.
- **Details:** Fields `id`, `user` (booking customer), `slot`, `status` (default
  `CONFIRMED`), `createdAt`, `cancelledAt`; database generated `active_lock` column
  (not mapped, enforced by schema) prevents double-booking.

### `src/main/java/com/reservation/entity/Notification.java`
- **Responsibility:** JPA entity for table `notifications`.
- **Details:** Fields `id`, recipient `user` (`@ManyToOne`), `message` ≤500,
  `read` mapped to `is_read` default false, `createdAt`, optional
  `relatedBookingId`.

### `src/main/java/com/reservation/entity/Role.java`
- **Responsibility:** User role enum.
- **Details:** Values `USER`, `OWNER`, `ADMIN`; stored as string in `users.role`.

### `src/main/java/com/reservation/entity/VenueType.java`
- **Responsibility:** Venue type enum with display label.
- **Details:** Currently `TURF("Sports Turf")`; exposes `getDisplayName()` used in
  `VenueResponse.typeLabel` and JSP badges.

### `src/main/java/com/reservation/entity/BookingStatus.java`
- **Responsibility:** Booking status enum.
- **Details:** Values `CONFIRMED`, `CANCELLED`; stored as string; drives availability
  and generated lock column behavior.

---

## 9. Exceptions and Error Handling

| File | Responsibility | Details |
|---|---|---|
| `exception/ResourceNotFoundException.java` | RuntimeException for missing entities | Mapped to HTTP `404 Not Found` in API; used for missing venue/slot/booking/user. |
| `exception/BusinessRuleException.java` | RuntimeException for business-rule violations | Mapped to `400 Bad Request`; used for inactive venue, past booking/cancel, duplicate slots, delete-with-bookings, etc. |
| `exception/SlotAlreadyBookedException.java` | RuntimeException for slot conflicts | Mapped to `409 Conflict`; thrown on duplicate confirmed booking. |
| `exception/UnauthorizedActionException.java` | RuntimeException for ownership/permission failures | Mapped to `403 Forbidden`; e.g. editing someone else's venue or booking. |
| `exception/GlobalExceptionHandler.java` | `@RestControllerAdvice` scoped to API controllers | Converts domain exceptions, validation errors (`MethodArgumentNotValidException` → fieldErrors map), auth errors, malformed JSON/type/parameter errors into `ApiErrorResponse` with correct status; also maps `DataIntegrityViolationException` to `409`. |

---

## 10. Repositories

All repositories extend `JpaRepository` and are Spring Data proxies.

### `src/main/java/com/reservation/repository/UserRepository.java`
- **Responsibility:** Database access for `User`.
- **Methods:** `findByEmailIgnoreCase(String)`, `existsByEmailIgnoreCase(String)` plus
  standard CRUD/paging methods from `JpaRepository`.

### `src/main/java/com/reservation/repository/VenueRepository.java`
- **Responsibility:** Database access for `Venue`.
- **Methods:** `findByOwnerIdOrderByCreatedAtDesc`, `findAllByOrderByCreatedAtDesc`,
  `existsByNameIgnoreCaseAndOwnerId`, and JPQL `searchActiveVenues(type, city)` which
  filters active venues, optional type, case-insensitive city substring, ordered newest
  first.

### `src/main/java/com/reservation/repository/TimeSlotRepository.java`
- **Responsibility:** Database access for `TimeSlot`.
- **Methods:** `findByVenueIdAndSlotDateOrderByStartTimeAsc`,
  `existsByVenueIdAndSlotDateAndStartTime`, `existsByVenueIdAndSlotDateAndStartTimeAndIdNot`,
  `findByIdWithVenue` (join-fetch venue), and `findByIdWithLock` annotated
  `@Lock(PESSIMISTIC_WRITE)` to serialize booking attempts on the same slot.

### `src/main/java/com/reservation/repository/BookingRepository.java`
- **Responsibility:** Database access and booking queries.
- **Methods:** `existsBySlotIdAndStatus`, `existsBySlotId`,
  `findConfirmedSlotIds(venueId, slotDate)`, `findByUserIdWithDetails`,
  `findByOwnerIdWithDetails`, `findAllWithDetails`, `findByIdWithDetails`,
  `countBookingsForVenue`, and `findConfirmedBookingsInTimeWindow(startDate, endDate,
  startTime, endTime)` used by the reminder scheduler. Uses `JOIN FETCH` to avoid lazy
  loading issues with `open-in-view=false`.

### `src/main/java/com/reservation/repository/NotificationRepository.java`
- **Responsibility:** Database access for notifications.
- **Methods:** `findByUserOrderByCreatedAtDesc`,
  `findByUserAndReadFalseOrderByCreatedAtDesc`,
  `findTop5ByUserAndReadFalseOrderByCreatedAtDesc` (JPQL),
  `countByUserAndReadFalse`, and `findRelatedBookingIds(bookingIds)` to prevent duplicate
  reminder notifications per booking.

---

## 11. Security Components

### `src/main/java/com/reservation/security/JwtService.java`
- **Responsibility:** JWT creation, parsing and validation (HS256).
- **Details:** Builds signing key from `app.jwt.secret`; `generateToken(User)` sets
  subject=email and claims `uid`, `name`, `role`, `iat`, `exp`; `parseClaims(token)`
  verifies signature; `extractUsername`, `isTokenValid(token, userDetails)` verify
  subject match and expiry; `getExpirationSeconds()` used in `AuthResponse`.

### `src/main/java/com/reservation/security/JwtAuthenticationFilter.java`
- **Responsibility:** Servlet filter reading `Authorization: Bearer <token>` on every request.
- **Details:** Extends `OncePerRequestFilter`; if header present, extracts email, loads
  `UserDetails`, validates token, sets `UsernamePasswordAuthenticationToken` in
  `SecurityContextHolder`; invalid/expired tokens are ignored (context cleared) and
  normal authorization decides. Registered before `UsernamePasswordAuthenticationFilter`
  in both security chains.

### `src/main/java/com/reservation/security/RestAuthenticationEntryPoint.java`
- **Responsibility:** JSON `401 Unauthorized` response for unauthenticated API requests.
- **Details:** Writes `ApiErrorResponse(401, "Unauthorized", ...)` as
  `application/json`.

### `src/main/java/com/reservation/security/RestAccessDeniedHandler.java`
- **Responsibility:** JSON `403 Forbidden` response for authenticated API callers lacking
  role/permission.
- **Details:** Writes `ApiErrorResponse(403, "Forbidden", ...)` JSON.

---

## 12. Service Layer

### `src/main/java/com/reservation/service/UserService.java`
- **Responsibility:** User lookup and registration logic.
- **Details:** `@Transactional` methods: `register(RegisterRequest)` rejects duplicate
  emails, normalizes email lower-case, limits role to USER/OWNER, hashes password with
  BCrypt and saves; `getByEmail`, `getById`, `getAllUsers` with `readOnly` transactions;
  throws `BusinessRuleException`/`ResourceNotFoundException`.

### `src/main/java/com/reservation/service/VenueService.java`
- **Responsibility:** Venue search, CRUD, ownership checks and activation.
- **Details:** `searchVenues(type, city)` active-only search; `getAllVenues` includes
  inactive for admin; `getVenueEntity/getVenue/getOwnerVenues`; `createVenue` requires
  OWNER/ADMIN; `updateVenue` and `setActive` enforce ownership via `assertCanManage`;
  `deleteVenue` blocks when `BookingRepository.countBookingsForVenue() > 0`; trims text
  inputs.

### `src/main/java/com/reservation/service/TimeSlotService.java`
- **Responsibility:** Slot availability, generation and CRUD.
- **Details:** `getSlotsForDate(venueId, date)` joins confirmed booked slot IDs to mark
  `available`; `getSlotEntity`; `generateHourlySlots(venueId, request, actor)` checks
  ownership and hour range, creates one slot per hour skipping duplicates; `createSlot`,
  `updateSlot` (cannot move venue; uniqueness check excluding self), `deleteSlot`
  (blocked if any booking history); `validateHours` and `endTimeFor(24 → 23:59)` helpers.

### `src/main/java/com/reservation/service/BookingService.java`
- **Responsibility:** Core booking rules and lifecycle.
- **Details:**
  - `bookSlot(slotId, user)` locks slot with `findByIdWithLock`, validates venue active,
    future slot, not already booked; saves booking; maps concurrent unique violation to
    `SlotAlreadyBookedException`; creates immediate confirmation `Notification` for the
    booking user via `NotificationService`.
  - `cancelBooking(bookingId, actor)` checks permission, not already cancelled, not past;
    sets `CANCELLED` and `cancelledAt`.
  - `getBooking`, `deleteBooking` (ADMIN only), `getUserBookings`, `getOwnerBookings`,
    `getAllBookings`.
  - `canView` allows booker, venue owner or ADMIN.

### `src/main/java/com/reservation/service/NotificationService.java`
- **Responsibility:** Notification persistence and read operations.
- **Details:** `create(user, message, relatedBookingId)`;
  `getUserNotifications`, `getUnreadNotifications`, `getRecentUnreadNotifications`,
  `getUnreadCount`; `markAsRead(notificationId, user)` verifies notification belongs to
  user, else throws `SecurityException`; `markAllAsRead(user)` marks all unread as read;
  transactional annotations applied.

---

## 13. Resources Configuration Files

### `src/main/resources/application.properties`
- **Responsibility:** Main runtime configuration.
- **Details:** Server port `8080`; MySQL datasource URL/user/password with environment
  overrides `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; `ddl-auto=validate`,
  `show-sql=true`, `open-in-view=false`; `spring.sql.init.mode=always` runs
  `schema.sql`; JSP view resolver prefix `/WEB-INF/jsp/` and suffix `.jsp`; JWT secret
  (`JWT_SECRET`) and expiry (`JWT_EXPIRATION_MS`, default 86400000 ms).

### `src/main/resources/schema.sql`
- **Responsibility:** MySQL schema DDL executed at startup.
- **Details:** Creates tables `users`, `venues`, `time_slots`, `bookings`,
  `notifications` with foreign keys, check constraints, unique constraints and the
  `bookings.active_lock` generated column + unique `(slot_id, active_lock)` that enforces
  no double-booking at DB level.

### `src/main/resources/messages.properties`
- **Responsibility:** Friendly form conversion/type-mismatch messages.
- **Details:** Maps `typeMismatch.*` codes for `hourlyRate`, `startHour`, `endHour`,
  `price`, `slotDate`, `role`, `type` to readable validation messages shown by JSP forms.

---

## 14. JSP View Files

All JSPs live under `src/main/webapp/WEB-INF/jsp`. They use JSTL/Spring Security
taglibs and Bootstrap 5.

### Shared fragments

| File | Responsibility | Details |
|---|---|---|
| `includes/header.jsp` | Global page head, navigation and layout start | Adds Bootstrap CSS, small custom styles (slot card hover, notification badge), navbar with role-aware links, unread notification counter badge, current username, logout form with CSRF, alert rendering for `successMessage`/`errorMessage`, opens main container. |
| `includes/footer.jsp` | Closes main container and document | Loads Bootstrap JS bundle and closes `body`/`html`. |

### Public and customer pages

| File | Responsibility | Details |
|---|---|---|
| `index.jsp` | Home/venue browsing page | Search form for venue type/city, venue cards/list with name, type badge, city, rate and link to venue detail. |
| `venue-detail.jsp` | Venue details and slot booking page | Displays venue info/owner; date picker form; slot cards marked available/booked; authenticated users get a `POST /bookings/book` form with hidden slotId, venueId, date and CSRF token; guests see Login to Book link. |
| `login.jsp` | Login page | Login form posting `email`/`password` to `/login` with CSRF; error/logout messages; demo account hints. |
| `register.jsp` | Registration page | Spring form bound to `registerRequest` with inline validation errors; allows USER/OWNER selection. |
| `my-bookings.jsp` | Current user's bookings page | Table of venue, date, time, price, status badge; cancel form (`POST /bookings/{id}/cancel` with CSRF and confirmation) for CONFIRMED bookings; empty-state message. |
| `notifications.jsp` | Notification inbox | Unread count heading, "Mark all as read" form (with CSRF); table of messages, related booking link to My Bookings, read/unread status badge, timestamp, per-notification "Mark as read" POST form (with CSRF). |

### Owner pages

| File | Responsibility | Details |
|---|---|---|
| `owner-dashboard.jsp` | Owner landing dashboard | Lists owner's venues with edit/delete actions, create-venue button, slot generation form per venue (date/start/end hour), and reservations table for owner's venues. |
| `venue-form.jsp` | Shared venue create/edit form | Used by both admin and owner routes; binds `venueForm` with Spring form tags, inline errors, type options, rate/address/city/description fields; action/cancel URLs supplied by controller. |

### Admin pages

| File | Responsibility | Details |
|---|---|---|
| `admin/venues.jsp` | Admin venue list | Filter by type/city, table of all venues including inactive, create/edit/delete/toggle actions with CSRF forms. |
| `admin/slots.jsp` | Admin slot management list | Venue/date selector, slot table with edit/delete actions, create-slot link and bulk slot generation form. |
| `admin/slot-form.jsp` | Admin slot create/edit form | Binds `SlotForm` with venue/date/start/end/price fields and validation errors. |
| `admin/bookings.jsp` | Admin bookings list | Table of all bookings across venues with status and cancel action form. |

---

## 15. Test Files

### `src/test/resources/application-test.properties`
- **Responsibility:** Test profile configuration.
- **Details:** Uses in-memory H2 (`jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1`),
  `ddl-auto=create-drop`, SQL init disabled; keeps tests independent of MySQL.

### `src/test/java/com/reservation/BookingServiceTest.java`
- **Responsibility:** Integration test for booking business rules.
- **Details:** `@SpringBootTest`, `@ActiveProfiles("test")`, `@Transactional`. Creates
  owner, two users, venue and slot; asserts booking succeeds and creates exactly one
  confirmation notification for the booking user (and none for the venue owner);
  asserts duplicate booking raises `SlotAlreadyBookedException`; cancels booking and
  verifies second user can re-book.

### `src/test/java/com/reservation/JwtServiceTest.java`
- **Responsibility:** Unit tests for `JwtService`.
- **Details:** Verifies generated token claims (subject/email, uid, name, role), expiry
  metadata and validity, and rejection of tampered tokens, tokens signed with a different
  secret, expired tokens and tokens validated against the wrong user.

---

## Summary

- **Controllers** handle HTTP routing for browser JSP pages and JSON APIs.
- **Services** contain all business rules (ownership, availability, double-booking
  prevention, notifications).
- **Repositories** provide typed database access through Spring Data JPA.
- **Entities** map Java objects to MySQL tables; **DTOs** define request/response and
  form contracts with validation.
- **Security** provides BCrypt password hashing, session form login with CSRF for pages,
  and stateless JWT authentication for REST APIs.
- **Config** wires security chains, database schema/seed data and the reminder scheduler.
- **JSP views** render the role-aware Bootstrap user interface.
- **Tests** validate booking concurrency/business rules and JWT security.

*End of file reference — TurfDesk Reservation System v1.0.0*
